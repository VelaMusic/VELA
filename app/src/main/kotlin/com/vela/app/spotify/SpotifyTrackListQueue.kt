/*
 * NomaTune (2026)
 * © Shahdullah — github.com/shahdullah
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 *
 * Based on ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.vela.app.spotify

import androidx.media3.common.MediaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import com.vela.app.models.MediaMetadata
import com.vela.app.playback.queues.Queue
import com.vela.app.spotify.models.SpotifyTrack

/**
 * A queue over a fixed list of Spotify tracks (an album, a shelf, a search
 * result). Each track is resolved to a playable YouTube Music item through
 * [SpotifyPlaybackResolver] in bounded parallel batches, mirroring the
 * resolution strategy of [SpotifyPlaylistQueue] without API paging.
 */
class SpotifyTrackListQueue(
    private val title: String? = null,
    private val tracks: List<SpotifyTrack>,
    private val startIndex: Int = 0,
    override val preloadItem: MediaMetadata? = null,
) : Queue {
    private var resolveOffset = 0

    override suspend fun getInitialStatus(): Queue.Status =
        withContext(Dispatchers.IO) {
            if (tracks.isEmpty()) {
                return@withContext Queue.Status(title = title, items = emptyList(), mediaItemIndex = 0)
            }

            val targetIndex = startIndex.coerceIn(tracks.indices)
            val resolvedEntries = resolveTrackEntries(tracks)
            val resolvedItems = resolvedEntries.map { it.second }

            resolveOffset = tracks.size
            if (resolvedItems.isEmpty()) {
                return@withContext Queue.Status(title = title, items = emptyList(), mediaItemIndex = 0)
            }

            Queue.Status(
                title = title,
                items = resolvedItems,
                mediaItemIndex = resolvedEntries
                    .indexOfFirst { it.first >= targetIndex }
                    .takeIf { it >= 0 }
                    ?: resolvedItems.lastIndex,
            )
        }

    override fun hasNextPage(): Boolean = resolveOffset < tracks.size

    override suspend fun nextPage(): List<MediaItem> =
        withContext(Dispatchers.IO) {
            if (resolveOffset >= tracks.size) return@withContext emptyList()

            val end = (resolveOffset + RESOLVE_BATCH_SIZE).coerceAtMost(tracks.size)
            val batch = tracks.subList(resolveOffset, end)
            resolveOffset = end
            resolveTrackEntries(batch).map { it.second }
        }

    private suspend fun resolveTrackEntries(tracks: List<SpotifyTrack>): List<Pair<Int, MediaItem>> =
        buildList {
            tracks.chunked(RESOLVE_BATCH_SIZE).forEachIndexed { chunkIndex, chunk ->
                val chunkOffset = chunkIndex * RESOLVE_BATCH_SIZE
                val resolvedChunk = coroutineScope {
                    chunk.mapIndexed { index, track ->
                        async {
                            SpotifyPlaybackResolver.resolveToMediaItem(track)
                                ?.let { mediaItem -> chunkOffset + index to mediaItem }
                        }
                    }.awaitAll().filterNotNull()
                }
                addAll(resolvedChunk)
            }
        }

    companion object {
        private const val RESOLVE_BATCH_SIZE = 20
    }
}
