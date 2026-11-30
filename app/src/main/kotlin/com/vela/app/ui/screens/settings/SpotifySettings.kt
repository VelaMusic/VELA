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

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.vela.app.ui.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.vela.app.LocalPlayerAwareWindowInsets
import com.vela.app.R
import com.vela.app.constants.ShowSpotifyHomeKey
import com.vela.app.constants.ShowSpotifyPlaylistsKey
import com.vela.app.spotify.SpotifyAccountUiState
import com.vela.app.spotify.SpotifyAccountViewModel
import com.vela.app.ui.component.DefaultDialog
import com.vela.app.ui.component.IconButton
import com.vela.app.ui.screens.SPOTIFY_LOGIN_ROUTE
import com.vela.app.ui.utils.backToMain
import com.vela.app.utils.rememberPreference
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

private val SpotifyBrandGreen = Color(0xFF1DB954)

/**
 * Dedicated Spotify settings: connection through the hosted login screen,
 * library visibility and the personalized Home feed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotifySettings(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    viewModel: SpotifyAccountViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val (showPlaylists, onShowPlaylistsChange) = rememberPreference(ShowSpotifyPlaylistsKey, false)
    val (showHome, onShowHomeChange) = rememberPreference(ShowSpotifyHomeKey, true)

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .windowInsetsPadding(LocalPlayerAwareWindowInsets.current)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = SettingsDimensions.ScreenBottomPadding),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            SpotifyConnectionCard(
                state = state,
                onConnect = { navController.navigate(SPOTIFY_LOGIN_ROUTE) },
            )

            if (state.isAuthenticated) {
                SpotifySectionCard(title = stringResource(R.string.spotify_settings_section_library)) {
                    SpotifySwitchRow(
                        icon = painterResource(R.drawable.playlist_play),
                        title = stringResource(R.string.spotify_show_playlist),
                        subtitle = stringResource(R.string.spotify_show_playlist_desc),
                        checked = showPlaylists,
                        onCheckedChange = onShowPlaylistsChange,
                    )

                    SpotifySwitchRow(
                        icon = painterResource(R.drawable.home_outlined),
                        title = stringResource(R.string.spotify_settings_show_home),
                        subtitle = stringResource(R.string.spotify_settings_show_home_desc),
                        checked = showHome,
                        onCheckedChange = onShowHomeChange,
                    )

                    SpotifyActionRow(
                        icon = painterResource(R.drawable.sync),
                        title = stringResource(R.string.spotify_reload_playlist),
                        subtitle = stringResource(R.string.spotify_reload_playlist_desc),
                        onClick = viewModel::reloadPlaylists,
                        enabled = !state.isLoading,
                    )
                }

                SpotifySectionCard(title = stringResource(R.string.spotify_settings_section_account)) {
                    SpotifyActionRow(
                        icon = painterResource(R.drawable.logout),
                        title = stringResource(R.string.action_logout),
                        subtitle = stringResource(R.string.spotify_settings_logout_desc),
                        onClick = viewModel::logout,
                        enabled = !state.isLoading,
                    )
                }
            }
        }

        TopAppBar(
            title = { Text(stringResource(R.string.settings_spotify_title)) },
            navigationIcon = {
                IconButton(
                    onClick = navController::navigateUp,
                    onLongClick = navController::backToMain,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.arrow_back),
                        contentDescription = null,
                    )
                }
            },
            scrollBehavior = scrollBehavior,
        )
    }

    state.errorMessage?.let { error ->
        DefaultDialog(
            onDismiss = viewModel::dismissError,
            title = { Text(stringResource(R.string.import_failed)) },
            buttons = {
                TextButton(onClick = viewModel::dismissError, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(android.R.string.ok))
                }
            },
        ) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SpotifyConnectionCard(
    state: SpotifyAccountUiState,
    onConnect: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(SpotifyBrandGreen.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.isAuthenticated && !state.accountAvatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = state.accountAvatarUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.spotify),
                            contentDescription = null,
                            tint = SpotifyBrandGreen,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text =
                            if (state.isAuthenticated && state.accountName.isNotBlank()) {
                                state.accountName
                            } else {
                                stringResource(R.string.settings_spotify_title)
                            },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text =
                            when {
                                state.isLoading -> stringResource(R.string.spotify_loading_library)
                                state.isAuthenticated -> stringResource(R.string.spotify_settings_connected)
                                else -> stringResource(R.string.spotify_not_connected)
                            },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (state.isLoading) {
                    CircularWavyProgressIndicator(
                        modifier = Modifier.size(26.dp),
                        color = SpotifyBrandGreen,
                    )
                }
            }

            if (!state.isAuthenticated) {
                Text(
                    text = stringResource(R.string.spotify_settings_connect_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Button(
                    onClick = onConnect,
                    enabled = !state.isLoading,
                    shapes = ButtonDefaults.shapes(),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = SpotifyBrandGreen,
                            contentColor = Color.White,
                        ),
                ) {
                    Text(
                        text = stringResource(R.string.spotify_connect),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun SpotifySectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 6.dp),
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(
                modifier = Modifier.padding(vertical = 4.dp),
                content = content,
            )
        }
    }
}

@Composable
private fun SpotifyActionRow(
    icon: Painter,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(22.dp))
                .clickable(enabled = enabled, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SpotifyRowIcon(icon = icon, tint = MaterialTheme.colorScheme.primary)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color =
                    if (enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SpotifySwitchRow(
    icon: Painter,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val containerColor by animateColorAsState(
        targetValue =
            if (checked) {
                SpotifyBrandGreen.copy(alpha = 0.12f)
            } else {
                Color.Transparent
            },
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "switchRowBg",
    )

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(containerColor)
                .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SpotifyRowIcon(
            icon = icon,
            tint =
                if (checked) {
                    SpotifyBrandGreen
                } else {
                    MaterialTheme.colorScheme.primary
                },
            emphasized = checked,
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors =
                SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = SpotifyBrandGreen,
                    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    uncheckedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.40f),
                ),
        )
    }
}

@Composable
private fun SpotifyRowIcon(
    icon: Painter,
    tint: Color,
    emphasized: Boolean = false,
) {
    val bgAlpha by animateFloatAsState(
        targetValue = if (emphasized) 0.20f else 0.10f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "iconBgAlpha",
    )

    Surface(
        modifier = Modifier.size(46.dp),
        shape = RoundedCornerShape(14.dp),
        color = tint.copy(alpha = bgAlpha),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = tint,
            )
        }
    }
}
