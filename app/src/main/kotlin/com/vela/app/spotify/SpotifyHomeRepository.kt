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

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import com.vela.app.constants.SpotifySpDcKey
import com.vela.app.spotify.models.SpotifyHomeFeed
import com.vela.app.spotify.models.SpotifyTrack
import com.vela.app.utils.dataStore
import com.vela.app.utils.reportException

/**
 * Loads the personalized Spotify home feed (Daily Mixes, Jump back in, made
 * for you shelves) that open.spotify.com shows, using the sp_dc session
 * established through the hosted login.
 *
 * The feed is only surfaced on the Home screen while a Spotify account is
 * connected and the user has not hidden the section.
 */
@Singleton
class SpotifyHomeRepository
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val libraryRepository: SpotifyLibraryRepository,
    ) {
        private val _feed = MutableStateFlow<SpotifyHomeFeed?>(null)
        val feed: StateFlow<SpotifyHomeFeed?> = _feed.asStateFlow()

        private val _isLoading = MutableStateFlow(false)
        val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

        private val _errorMessage = MutableStateFlow<String?>(null)
        val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

        /** True while an sp_dc cookie is stored, i.e. a Spotify account is connected. */
        val isConnected: Flow<Boolean> =
            context.dataStore.data
                .map { !it[SpotifySpDcKey].isNullOrBlank() }
                .distinctUntilChanged()

        fun clear() {
            _feed.value = null
            _errorMessage.value = null
        }

        /** Loads the (first page of) tracks of a Spotify album, for direct playback. */
        suspend fun albumTracks(albumId: String): List<SpotifyTrack> =
            withContext(Dispatchers.IO) {
                val album =
                    libraryRepository.withSpotifyAuth {
                        Spotify.album(albumId).getOrThrow()
                    }
                album.tracks?.items.orEmpty().filterNot(SpotifyTrack::isLocal)
            }

        /**
         * Fetches the home feed. Safe to call repeatedly: the request is
         * skipped while one is in flight and when no account is connected.
         */
        suspend fun refresh() {
            if (_isLoading.value) return

            val connected = isConnected.first()
            if (!connected) {
                clear()
                return
            }

            withContext(Dispatchers.IO) {
                _isLoading.value = true
                _errorMessage.value = null
                try {
                    val loaded = libraryRepository.withSpotifyAuth {
                        Spotify.home().getOrThrow()
                    }
                    _feed.value = loaded
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Throwable) {
                    reportException(error)
                    _errorMessage.value = error.message
                } finally {
                    _isLoading.value = false
                }
            }
        }
    }
