package com.vela.app.spotify

import com.music.innertube.models.AlbumItem
import com.music.innertube.models.Artist
import com.music.innertube.models.ArtistItem
import com.music.innertube.models.PlaylistItem
import com.music.innertube.models.YTItem
import com.vela.app.spotify.models.SpotifyArtist
import com.vela.app.spotify.models.SpotifyHomeFeedItem
import com.vela.app.spotify.models.SpotifyHomeFeedSection
import com.vela.app.spotify.models.SpotifyImage
import com.vela.app.spotify.models.SpotifyPlaylist
import com.vela.app.spotifyimport.SpotifyImportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loads the user's FULL Spotify home feed for the Home screen when Spotify
 * is the chosen recommendation source — not just the "Similar to" rows.
 *
 * What Melo does on its Home (studied 2026-12-04, aarush-io/melo):
 * - Recently played, from every device (`recently-played/v3` in Melo;
 *   the public-REST equivalent `me/player/recently-played` here).
 * - The playlists Spotify made for the listener — Daily Mix, Discover
 *   Weekly, Release Radar, daylist — filtered out of the library by
 *   owner == "spotify" + mix/personal name (Melo `MixesDial::isSpotifyMix`).
 * - The listener's own playlists, top artists, and liked songs.
 *
 * Vela already had the first half of this: [Spotify.home] (the GQL `home`
 * operation — the same sections open.spotify.com shows: Daily Mix,
 * Discover Weekly, Release Radar, "Jump back in", "More like <artist>",
 * daylist, ~21 sections in one request) existed but nothing called it, so
 * Home only ever showed the recommendations row. This use case wires it up:
 * GQL `home` is the primary feed; when it comes back empty or fails, the
 * feed is rebuilt from the REST endpoints above (Melo's sections). The
 * recently-played row is resolved to playable YouTube matches and leads
 * the feed, as in Melo.
 *
 * Auth: no OAuth is needed. The existing cookie-capture login already
 * yields a web-player access token ([SpotifyAuth]) that authorizes both
 * the GQL home operation and the REST endpoints used here — the same
 * token the recommendations row already uses.
 */
@Singleton
class LoadSpotifyHomeFeedUseCase @Inject constructor(
    private val spotifyImportRepository: SpotifyImportRepository,
    private val spotifyPlaybackResolver: SpotifyPlaybackResolver,
) {
    /** One rendered row of the Spotify home feed. */
    data class SpotifyFeedSection(
        val title: String,
        val items: List<YTItem>,
    )

    suspend operator fun invoke(hideExplicit: Boolean): List<SpotifyFeedSection>? =
        withContext(Dispatchers.IO) {
            val session = spotifyImportRepository.restoreSession()
            if (!session.isAuthenticated) return@withContext null

            // Recently played is needed in both paths, so fetch it up front
            // while the home request runs; resolution to playable tracks
            // happens below, bounded so it cannot stall the feed.
            val recentDeferred = async { Spotify.recentlyPlayed(limit = 20).getOrNull().orEmpty() }

            val gqlSections =
                Spotify.home().getOrNull()?.sections.orEmpty()
                    .mapNotNull { it.toFeedSection() }

            val sections =
                if (gqlSections.isNotEmpty()) {
                    gqlSections
                } else {
                    // GQL home empty/failed: rebuild the feed from REST
                    // endpoints — the same sections Melo composes its
                    // Spotify home from.
                    coroutineScope {
                        val playlistsDeferred = async { Spotify.myPlaylists(limit = 50).getOrNull()?.items.orEmpty() }
                        val artistsDeferred = async { Spotify.topArtists(limit = 20).getOrNull()?.items.orEmpty() }
                        buildFallbackSections(playlistsDeferred.await(), artistsDeferred.await())
                    }
                }

            val recentTracks =
                withTimeoutOrNull(RECENT_RESOLVE_TIMEOUT_MS) {
                    spotifyPlaybackResolver.resolveAndFilter(
                        recentDeferred.await().take(RECENT_TRACKS),
                        hideExplicit,
                    )
                }.orEmpty()

            buildList {
                if (recentTracks.isNotEmpty()) {
                    add(SpotifyFeedSection("Recently played", recentTracks))
                }
                addAll(sections)
            }.ifEmpty { null }
        }

    private fun SpotifyHomeFeedSection.toFeedSection(): SpotifyFeedSection? {
        val title = title?.takeIf { it.isNotBlank() } ?: return null
        val items = items.mapNotNull { it.toYTItem() }
        if (items.isEmpty()) return null
        return SpotifyFeedSection(title = title, items = items)
    }

    private fun SpotifyHomeFeedItem.toYTItem(): YTItem? =
        when (this) {
            is SpotifyHomeFeedItem.Playlist ->
                PlaylistItem(
                    id = id,
                    title = name,
                    author = ownerName?.let { Artist(name = it, id = null) },
                    songCountText = totalCount.takeIf { it > 0 }?.let { "$it songs" },
                    thumbnail = imageUrl,
                    playEndpoint = null,
                    shuffleEndpoint = null,
                    radioEndpoint = null,
                )
            is SpotifyHomeFeedItem.Album ->
                AlbumItem(
                    browseId = id,
                    playlistId = "",
                    title = name,
                    artists = artists.map { Artist(name = it.name, id = it.id) },
                    thumbnail = imageUrl.orEmpty(),
                )
            is SpotifyHomeFeedItem.Artist ->
                ArtistItem(
                    id = id,
                    title = name,
                    thumbnail = imageUrl,
                    channelId = null,
                    playEndpoint = null,
                    shuffleEndpoint = null,
                    radioEndpoint = null,
                )
        }

    /**
     * Fallback feed from the REST endpoints, mirroring Melo's Spotify home
     * sections. The Liked Songs card is only added when at least one other
     * section loaded — an empty account (or a dead token) must surface as
     * "unavailable", not as a lone card that cannot load either.
     */
    private fun buildFallbackSections(
        playlists: List<SpotifyPlaylist>,
        artists: List<SpotifyArtist>,
    ): List<SpotifyFeedSection> {
        val sections = mutableListOf<SpotifyFeedSection>()

        val mixes = playlists.filter(::isSpotifyMix).map { it.toPlaylistItem() }
        if (mixes.isNotEmpty()) {
            sections.add(SpotifyFeedSection("Made for you", mixes))
        }

        val playlistItems = playlists.map { it.toPlaylistItem() }
        if (playlistItems.isNotEmpty()) {
            sections.add(SpotifyFeedSection("Your playlists", playlistItems))
        }

        val artistItems = artists.mapNotNull { it.toArtistItem() }
        if (artistItems.isNotEmpty()) {
            sections.add(SpotifyFeedSection("Your top artists", artistItems))
        }

        if (sections.isNotEmpty()) {
            sections.add(
                SpotifyFeedSection(
                    title = "Liked songs",
                    items = listOf(
                        PlaylistItem(
                            id = LIKED_SONGS_PLAYLIST_ID,
                            title = "Liked songs",
                            author = null,
                            songCountText = null,
                            thumbnail = null,
                            playEndpoint = null,
                            shuffleEndpoint = null,
                            radioEndpoint = null,
                        ),
                    ),
                ),
            )
        }

        return sections
    }

    private fun SpotifyPlaylist.toPlaylistItem(): PlaylistItem =
        PlaylistItem(
            id = id,
            title = name,
            author = owner?.displayName?.let { Artist(name = it, id = owner?.id) },
            songCountText = tracks?.total?.let { "$it songs" },
            thumbnail = SpotifyMapper.getPlaylistThumbnail(this),
            playEndpoint = null,
            shuffleEndpoint = null,
            radioEndpoint = null,
        )

    private fun SpotifyArtist.toArtistItem(): ArtistItem? {
        if (id.isBlank() || name.isBlank()) return null
        return ArtistItem(
            id = id,
            title = name,
            thumbnail = images.bestImageUrl(),
            channelId = null,
            playEndpoint = null,
            shuffleEndpoint = null,
            radioEndpoint = null,
        )
    }

    /**
     * Melo's `MixesDial::isSpotifyMix`: owned by Spotify, and either called
     * a mix or one of Spotify's personal playlists (Daily Mix is caught by
     * "mix"; Discover Weekly / Release Radar / daylist / On Repeat / ... by
     * name).
     */
    private fun isSpotifyMix(playlist: SpotifyPlaylist): Boolean {
        if (playlist.owner?.displayName?.equals("Spotify", ignoreCase = true) != true) return false
        val name = playlist.name.trim().lowercase()
        return "mix" in name || SPOTIFY_PERSONAL_NAMES.any { name.startsWith(it) }
    }

    private fun List<SpotifyImage>.bestImageUrl(): String? {
        if (isEmpty()) return null
        return firstOrNull { (it.width ?: 0) in 200..400 }?.url ?: firstOrNull()?.url
    }

    companion object {
        /** Matches the "liked" pseudo-id the Spotify playlist detail screen expects. */
        const val LIKED_SONGS_PLAYLIST_ID = "liked"

        private const val RECENT_TRACKS = 8
        private const val RECENT_RESOLVE_TIMEOUT_MS = 20_000L

        private val SPOTIFY_PERSONAL_NAMES =
            setOf(
                "discover weekly",
                "release radar",
                "on repeat",
                "repeat rewind",
                "daylist",
                "your top songs",
                "time capsule",
            )
    }
}
