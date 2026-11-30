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
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.vela.app.constants.ShowSpotifyHomeKey
import com.vela.app.spotify.models.SpotifyHomeFeedSection
import com.vela.app.spotify.models.SpotifyTrack
import com.vela.app.utils.dataStore

@HiltViewModel
class SpotifyHomeViewModel
    @Inject
    constructor(
        @ApplicationContext context: Context,
        private val homeRepository: SpotifyHomeRepository,
    ) : ViewModel() {
        private val showOnHome =
            context.dataStore.data
                .map { it[ShowSpotifyHomeKey] ?: true }
                .distinctUntilChanged()

        val uiState: StateFlow<SpotifyHomeUiState> =
            combine(
                homeRepository.feed,
                homeRepository.isLoading,
                homeRepository.errorMessage,
                showOnHome,
                homeRepository.isConnected,
            ) { feed, isLoading, errorMessage, show, connected ->
                SpotifyHomeUiState(
                    visible = connected && show,
                    greeting = feed?.greeting,
                    sections = feed?.sections.orEmpty(),
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = SpotifyHomeUiState(),
            )

        init {
            refresh()

            // Load the feed as soon as an account appears (first connect or
            // coming back from the hosted login while Home is visible).
            viewModelScope.launch {
                homeRepository.isConnected.collect { connected ->
                    if (connected && homeRepository.feed.value == null) {
                        homeRepository.refresh()
                    }
                }
            }
        }

        fun refresh() {
            viewModelScope.launch { homeRepository.refresh() }
        }

        suspend fun loadAlbumTracks(albumId: String): List<SpotifyTrack> = homeRepository.albumTracks(albumId)
    }

@Immutable
data class SpotifyHomeUiState(
    val visible: Boolean = false,
    val greeting: String? = null,
    val sections: List<SpotifyHomeFeedSection> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
