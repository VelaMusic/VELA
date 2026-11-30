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

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import android.content.Context
import com.vela.app.constants.SpotifySpDcKey
import com.vela.app.utils.dataStore
import com.vela.app.utils.reportException
import javax.inject.Inject

@HiltViewModel
class SpotifyAccountViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: SpotifyLibraryRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SpotifyAccountUiState(isLoading = true))
    val uiState: StateFlow<SpotifyAccountUiState> = _uiState.asStateFlow()

    init {
        restoreSession()

        // Keep the state in sync with the stored sp_dc session, so screens
        // refresh automatically after the hosted login flow returns.
        viewModelScope.launch {
            context.dataStore.data
                .map { !it[SpotifySpDcKey].isNullOrBlank() }
                .distinctUntilChanged()
                .collect { connected ->
                    when {
                        connected && !_uiState.value.isAuthenticated ->
                            restoreSession()

                        !connected && _uiState.value.isAuthenticated ->
                            _uiState.value = SpotifyAccountUiState(isLoading = false)
                    }
                }
        }
    }

    fun restoreSession() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.restoreSession() }
                .onSuccess { session ->
                    _uiState.update {
                        it.copy(
                            isAuthenticated = session.isAuthenticated,
                            accountName = session.accountName,
                            accountAvatarUrl = session.accountAvatarUrl,
                            isLoading = false,
                        )
                    }
                    if (session.isAuthenticated) reloadPlaylists()
                }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    reportException(error)
                    _uiState.update {
                        it.copy(
                            isAuthenticated = false,
                            isLoading = false,
                            errorMessage = error.message,
                        )
                    }
                }
        }
    }

    fun connectWithCookies(
        spDc: String,
        spKey: String,
    ) {
        if (spDc.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { repository.connectWithCookies(spDc = spDc, spKey = spKey) }
                .onSuccess { session ->
                    _uiState.update {
                        it.copy(
                            isAuthenticated = true,
                            accountName = session.accountName,
                            accountAvatarUrl = session.accountAvatarUrl,
                            isLoading = false,
                        )
                    }
                    reloadPlaylists()
                }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    reportException(error)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message,
                        )
                    }
                }
        }
    }

    fun reloadPlaylists() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val playlists = repository.refreshPlaylists()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    playlistCount = playlists.size,
                    errorMessage = repository.errorMessage.value,
                )
            }
        }
    }

    fun logout() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { repository.logout() }
                .onSuccess {
                    _uiState.value = SpotifyAccountUiState()
                }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    reportException(error)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message,
                        )
                    }
                }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

@Immutable
data class SpotifyAccountUiState(
    val isAuthenticated: Boolean = false,
    val accountName: String = "",
    val accountAvatarUrl: String? = null,
    val playlistCount: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
