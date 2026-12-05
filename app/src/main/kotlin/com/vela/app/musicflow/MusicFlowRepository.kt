package com.vela.app.musicflow

import android.content.Context
import com.music.innertube.YouTube
import com.music.innertube.models.SongItem
import com.music.innertube.models.WatchEndpoint
import com.music.innertube.models.filterBlockedArtists
import com.music.innertube.models.filterExplicit
import com.music.innertube.models.filterVideoSongs
import dagger.hilt.android.qualifiers.ApplicationContext
import com.vela.app.constants.DataSaverEnabledKey
import com.vela.app.constants.HideExplicitKey
import com.vela.app.constants.HideVideoSongsKey
import com.vela.app.constants.MusicFlowHideRecentKey
import com.vela.app.db.MusicDatabase
import com.vela.app.db.entities.Song
import com.vela.app.utils.dataStore
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import timber.log.Timber

class MusicFlowOfflineException(cause: Throwable?) : Exception(cause)

data class MusicFlowSignals(
  val filter: MusicFlowCandidateFilter,
  val likedArtists: Set<String>,
)

interface MusicFlowCursor {
  val hasMore: Boolean

  suspend fun next(): List<MusicFlowItem>
}

interface MusicFlowFeedSource {
  suspend fun signals(): MusicFlowSignals

  fun open(nowPlaying: SongItem?): MusicFlowCursor

  suspend fun offlineCandidates(): List<MusicFlowItem>
}

@Singleton
class MusicFlowRepository
@Inject
constructor(
  @ApplicationContext private val context: Context,
  private val database: MusicDatabase,
) : MusicFlowFeedSource {

  override suspend fun signals(): MusicFlowSignals =
    withContext(Dispatchers.IO) {
      val hideRecent = context.dataStore.data.first()[MusicFlowHideRecentKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultSwipeFlowHideRecent
      val liked = database.likedSongsByCreateDateAsc().first()
      MusicFlowSignals(
        filter =
          MusicFlowCandidateFilter(
            // VELA has no recommendation-exclusion table; "don't suggest again"
            // feedback is kept in-session only (see MusicFlowViewModel.notInterested).
            excludedTrackKeys = emptySet(),
            // VELA's song table has no hideFromQuickPicks column.
            hiddenSongIds = database.hiddenFromQuickPicksSongIds().first().toSet(),
            recentSongIds =
              if (hideRecent) {
                database.recentlyPlayedSongs(RECENT_EXCLUSION_LIMIT).first().map { it.id }.toSet()
              } else {
                emptySet()
              },
          ),
        likedArtists =
          liked.flatMap { song -> song.artists.map { it.id } }.toSet(),
      )
    }

  override fun open(nowPlaying: SongItem?): MusicFlowCursor = RadioCursor(nowPlaying)

  override suspend fun offlineCandidates(): List<MusicFlowItem> =
    withContext(Dispatchers.IO) {
      database.downloadedSongsByCreateDateAsc().first().shuffled()
        .map { it.toMusicFlowSongItem() }
        .applyContentFilters()
        .map { MusicFlowItem(it, MusicFlowSource.OFFLINE) }
    }

  private suspend fun List<SongItem>.applyContentFilters(): List<SongItem> {
    val preferences = context.dataStore.data.first()
    val hideVideos =
      (preferences[HideVideoSongsKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultHideVideoSongs) || (preferences[DataSaverEnabledKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultDataSaver)
    return filterExplicit(preferences[HideExplicitKey] ?: com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultHideExplicit)
      .filterVideoSongs(hideVideos)
      .filterBlockedArtists()
  }

  private data class Seed(val song: SongItem, val source: MusicFlowSource)

  private inner class RadioCursor(private val nowPlaying: SongItem?) : MusicFlowCursor {
    private var seeds: ArrayDeque<Seed>? = null
    private var tailEndpoint: WatchEndpoint? = null
    private var tailContinuation: String? = null
    private var tailSource = MusicFlowSource.CATALOG
    private var exhausted = false

    override val hasMore: Boolean
      get() = !exhausted

    override suspend fun next(): List<MusicFlowItem> =
      withContext(Dispatchers.IO) {
        val queue = seeds ?: loadSeeds().also { seeds = it }
        val batch = mutableListOf<List<MusicFlowItem>>()
        var networkFailure: Throwable? = null

        // The seed radios are independent network calls: run them concurrently
        // instead of one round-trip after another, so one batch costs ~1
        // round-trip instead of SEEDS_PER_BATCH. Results are applied in seed
        // order afterwards, so the tail endpoint/continuation ends up exactly
        // where the sequential version left it.
        val seedBatch = List(SEEDS_PER_BATCH) { queue.removeFirstOrNull() }
        val results =
          coroutineScope {
            seedBatch.map { seed ->
              async {
                seed ?: return@async null
                runCatching { radio(WatchEndpoint(videoId = seed.song.id, playlistId = "RDAMVM${seed.song.id}"), null) }
                  .onFailure {
                    if (it is CancellationException) throw it
                    networkFailure = it
                    Timber.tag(TAG).w(it, "Radio fetch failed for a swipe discovery seed")
                  }
                  .getOrNull()?.let { (songs, endpoint, continuation) ->
                    Triple(songs.map { MusicFlowItem(it, seed.source) }, endpoint, continuation) to seed.source
                  }
              }
            }.map { it.await() }
          }
        results.forEach { result ->
          if (result != null) {
            batch += result.first.first
            tailEndpoint = result.first.second
            tailContinuation = result.first.third
            tailSource = result.second
          }
        }

        if (batch.isEmpty()) {
          val endpoint = tailEndpoint
          val continuation = tailContinuation
          if (endpoint != null && continuation != null) {
            runCatching { radio(endpoint, continuation) }
              .onSuccess { (songs, nextEndpoint, nextContinuation) ->
                batch += songs.map { MusicFlowItem(it, tailSource) }
                tailEndpoint = nextEndpoint
                tailContinuation = nextContinuation
              }
              .onFailure {
                if (it is CancellationException) throw it
                networkFailure = it
                tailContinuation = null
              }
          }
        }

        if (batch.isEmpty() && networkFailure != null) {
          throw MusicFlowOfflineException(networkFailure)
        }
        if (queue.isEmpty() && tailContinuation == null) exhausted = true
        interleave(batch)
      }

    private suspend fun radio(
      endpoint: WatchEndpoint,
      continuation: String?,
    ): Triple<List<SongItem>, WatchEndpoint, String?> {
      val result = YouTube.next(endpoint, continuation).getOrThrow()
      return Triple(result.items.applyContentFilters(), result.endpoint, result.continuation)
    }

    private suspend fun loadSeeds(): ArrayDeque<Seed> {
      // The three library reads are independent: run them together instead of
      // one after another so opening the feed costs ~1 local query, not 3.
      val (recent, liked, quickPicks) =
        coroutineScope {
          val recentDeferred = async { database.recentlyPlayedSongs(SEED_LIMIT).first() }
          val likedDeferred =
            async { database.likedSongsByCreateDateAsc().first().takeLast(LIKED_POOL).shuffled().take(SEED_LIMIT) }
          val quickPicksDeferred = async { database.quickPicks().first().take(SEED_LIMIT) }
          Triple(recentDeferred.await(), likedDeferred.await(), quickPicksDeferred.await())
        }
      val recentSeeds = recent.map { it.seed(MusicFlowSource.HISTORY) }
      val likedSeeds = liked.map { it.seed(MusicFlowSource.LIKED) }
      val quickPickSeeds = quickPicks.map { it.seed(MusicFlowSource.QUICK_PICKS) }
      val personal =
        listOfNotNull(nowPlaying?.let { Seed(it, MusicFlowSource.NOW_PLAYING) }) +
          interleave(listOf(recentSeeds, likedSeeds, quickPickSeeds))
      val seeds = personal.ifEmpty { catalogSeeds() }
      return ArrayDeque(seeds.distinctBy { it.song.id })
    }

    private suspend fun catalogSeeds(): List<Seed> =
      runCatching { YouTube.home().getOrThrow() }
        .getOrNull()
        ?.sections
        ?.flatMap { section -> section.items.filterIsInstance<SongItem>() }
        ?.applyContentFilters()
        ?.take(SEED_LIMIT)
        ?.map { Seed(it, MusicFlowSource.CATALOG) }
        .orEmpty()

    private fun Song.seed(source: MusicFlowSource) = Seed(toMusicFlowSongItem(), source)
  }

  private companion object {
    const val TAG = "MusicFlowRepository"
    const val SEEDS_PER_BATCH = 2
    const val SEED_LIMIT = 6
    const val LIKED_POOL = 40
    const val RECENT_EXCLUSION_LIMIT = 30
  }
}

internal fun <T> interleave(sources: List<List<T>>): List<T> = buildList {
  for (index in 0 until (sources.maxOfOrNull { it.size } ?: 0)) {
    sources.forEach { source -> source.getOrNull(index)?.let { add(it) } }
  }
}
