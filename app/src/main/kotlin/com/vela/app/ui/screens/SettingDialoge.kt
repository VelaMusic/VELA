package com.vela.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.music.innertube.utils.parseCookieString
import com.vela.app.BuildConfig
import com.vela.app.R
import com.vela.app.spotifyimport.SpotifyImportViewModel
import com.vela.app.constants.AccountEmailKey
import com.vela.app.constants.InnerTubeCookieKey
import com.vela.app.constants.UseLoginForBrowse
import com.vela.app.constants.YtmSyncKey
import com.vela.app.constants.AudioQualityKey
import com.vela.app.constants.AudioQuality
import com.vela.app.ui.component.Material3SettingsGroup
import com.vela.app.ui.component.Material3SettingsItem
import com.vela.app.utils.rememberEnumPreference
import com.vela.app.utils.rememberPreference
import com.vela.app.viewmodels.HomeViewModel
import com.vela.app.extensions.toEnum

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingDialoge(
    onDismissRequest: () -> Unit,
    onNavigate: (String) -> Unit,
    homeViewModel: HomeViewModel
) {
    val uriHandler = LocalUriHandler.current
    val (audioQuality) = rememberEnumPreference(
        AudioQualityKey,
        defaultValue = com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultAudioQuality.toEnum(defaultValue = AudioQuality.OPUS)
    )
    val (innerTubeCookie, _) = rememberPreference(InnerTubeCookieKey, "")
    val isLoggedIn = remember(innerTubeCookie) {
        innerTubeCookie.isNotEmpty() && "SAPISID" in parseCookieString(innerTubeCookie)
    }

    val (accountEmail, _) = rememberPreference(AccountEmailKey, "")
    val accountName by homeViewModel.accountName.collectAsState()
    val accountImageUrl by homeViewModel.accountImageUrl.collectAsState()

    val (useLoginForBrowse, onUseLoginForBrowseChange) = rememberPreference(UseLoginForBrowse, com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultUseLoginForBrowse)
    val (ytmSync, onYtmSyncChange) = rememberPreference(YtmSyncKey, com.vela.app.utils.remoteconfig.RemoteConfigManager.defaultYtmSync)

    val spotifyImportViewModel: SpotifyImportViewModel = hiltViewModel()
    val spotifyState by spotifyImportViewModel.uiState.collectAsState()
    var showSpotifyLogin by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        val primaryColor = MaterialTheme.colorScheme.onSurface
        val onSecondaryColor = MaterialTheme.colorScheme.onSurfaceVariant

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Text(
                text = "VELA",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = primaryColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            // Account Group
            Material3SettingsGroup(
                title = "Account",
                compact = true,
                items = buildList {
                    add(
                        Material3SettingsItem(
                            title = { Text(if (isLoggedIn) accountName else "Login with YouTube") },
                            description = { Text(if (isLoggedIn) accountEmail.ifEmpty { "Logged In" } else "Tap to sign in with your YouTube account") },
                            icon = painterResource(R.drawable.account),
                            trailingContent = if (isLoggedIn && !accountImageUrl.isNullOrBlank()) {
                                {
                                    AsyncImage(
                                        model = accountImageUrl,
                                        contentDescription = "Profile Photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            } else null,
                            onClick = {
                                onDismissRequest()
                                if (isLoggedIn) onNavigate("settings/account") else onNavigate("login")
                            }
                        )
                    )
                    add(
                        Material3SettingsItem(
                            title = { Text(androidx.compose.ui.res.stringResource(R.string.ai_lyrics_translation)) },
                            description = { Text(androidx.compose.ui.res.stringResource(R.string.setting_desc_ai)) },
                            customIcon = {
                                Text(
                                    text = "Ai",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                                )
                            },
                            onClick = {
                                onDismissRequest()
                                onNavigate("settings/ai")
                            }
                        )
                    )
                }
            )

            // Services — login rows for YouTube and Spotify.
            // YouTube mirrors the Settings > Account row: logged out it offers
            // login, logged in it shows the account and opens account
            // management (logout / switch) instead of a blind login button.
            // Spotify mirrors the Settings > Account row: logged out it opens
            // the same Spotify login sheet, logged in it shows the connected
            // account and opens the Spotify import screen.
            Material3SettingsGroup(
                title = "Services",
                compact = true,
                items = listOf(
                    Material3SettingsItem(
                        title = {
                            Text(
                                if (isLoggedIn) "YouTube"
                                else stringResource(R.string.login_with_youtube)
                            )
                        },
                        description = {
                            Text(
                                if (isLoggedIn) {
                                    if (accountName.isNotBlank()) "Connected as $accountName"
                                    else "Logged In"
                                } else stringResource(R.string.login_with_youtube_desc)
                            )
                        },
                        icon = painterResource(R.drawable.ic_youtube),
                        // Logos keep their own colours (not the onSurface tint).
                        tintIcon = false,
                        onClick = {
                            onDismissRequest()
                            if (isLoggedIn) onNavigate("settings/account") else onNavigate("login")
                        }
                    ),
                    Material3SettingsItem(
                        title = {
                            Text(
                                if (spotifyState.isAuthenticated) {
                                    if (spotifyState.accountName.isNotBlank()) stringResource(
                                        R.string.spotify_connected_as,
                                        spotifyState.accountName
                                    )
                                    else stringResource(R.string.spotify_account)
                                } else stringResource(R.string.login_with_spotify)
                            )
                        },
                        description = {
                            Text(
                                if (spotifyState.isAuthenticated) stringResource(R.string.spotify_connected_status)
                                else stringResource(R.string.login_with_spotify_desc)
                            )
                        },
                        icon = painterResource(R.drawable.ic_spotify),
                        // Logos keep their own colours (not the onSurface tint).
                        tintIcon = false,
                        onClick = {
                            if (spotifyState.isAuthenticated) {
                                onDismissRequest()
                                onNavigate("settings/spotify_import")
                            } else {
                                showSpotifyLogin = true
                            }
                        }
                    )
                )
            )

            if (isLoggedIn) {
                Material3SettingsGroup(
                    title = "Preferences",
                    compact = true,
                    items = listOf(
                        Material3SettingsItem(
                            title = { Text("Use Account for Browsing") },
                            icon = painterResource(R.drawable.add_circle),
                            trailingContent = {
                                Switch(
                                    checked = useLoginForBrowse,
                                    onCheckedChange = {
                                        com.music.innertube.YouTube.useLoginForBrowse = it
                                        onUseLoginForBrowseChange(it)
                                    },
                                    modifier = Modifier.scale(0.8f)
                                )
                            },
                            onClick = {
                                val newVal = !useLoginForBrowse
                                com.music.innertube.YouTube.useLoginForBrowse = newVal
                                onUseLoginForBrowseChange(newVal)
                            }
                        ),
                        Material3SettingsItem(
                            title = { Text("YouTube Music Sync") },
                            icon = painterResource(R.drawable.cached),
                            trailingContent = {
                                Switch(
                                    checked = ytmSync,
                                    onCheckedChange = onYtmSyncChange,
                                    modifier = Modifier.scale(0.8f)
                                )
                            },
                            onClick = { onYtmSyncChange(!ytmSync) }
                        )
                    )
                )
            }

            Material3SettingsGroup(
                title = "App",
                compact = true,
                items = listOf(
                    Material3SettingsItem(
                        title = { Text(androidx.compose.ui.res.stringResource(R.string.settings)) },
                        description = { Text(androidx.compose.ui.res.stringResource(R.string.setting_desc_settings_main)) },
                        icon = painterResource(R.drawable.settings),
                        onClick = { 
                            onDismissRequest()
                            onNavigate("settings") 
                        }
                    ),
                    Material3SettingsItem(
                        title = { Text("About") },
                        icon = painterResource(R.drawable.info),
                        trailingContent = { Text(BuildConfig.VERSION_NAME, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        onClick = { 
                            onDismissRequest()
                            onNavigate("settings/about") 
                        }
                    )
                )
            )

            // Footer Links
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Privacy Policy",
                    style = MaterialTheme.typography.bodySmall,
                    color = onSecondaryColor,
                    modifier = Modifier.clickable { uriHandler.openUri("https://github.com/VelaMusic/VELA/blob/main/PRIVACY.md") }.padding(4.dp)
                )
                Text(text = " • ", color = onSecondaryColor, style = MaterialTheme.typography.bodySmall)
                Text(
                    text = "Terms of Service",
                    style = MaterialTheme.typography.bodySmall,
                    color = onSecondaryColor,
                    modifier = Modifier.clickable { uriHandler.openUri("https://github.com/VelaMusic/VELA/blob/main/LICENSE") }.padding(4.dp)
                )
            }
        }
    }

    // Spotify login sheet — same flow as Settings > Account. Rendered as a
    // sibling dialog of the account sheet (not nested inside its content),
    // so it opens above the account sheet and dismissing it returns here
    // with the row now showing the connected account.
    if (showSpotifyLogin) {
        SpotifyLoginSheet(
            onDismiss = { showSpotifyLogin = false },
            onCookiesCaptured = { spDc, spKey ->
                showSpotifyLogin = false
                spotifyImportViewModel.connectWithCookies(spDc = spDc, spKey = spKey)
            },
        )
    }
}
