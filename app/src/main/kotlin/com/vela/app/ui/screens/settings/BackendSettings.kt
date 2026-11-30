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

package com.vela.app.ui.screens.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.vela.app.LocalPlayerAwareWindowInsets
import com.vela.app.R
import com.vela.app.constants.PlayerStreamClient
import com.vela.app.constants.PlayerStreamClientKey
import com.vela.app.ui.component.EnumListPreference
import com.vela.app.ui.component.IconButton
import com.vela.app.ui.component.PreferenceEntry
import com.vela.app.ui.component.PreferenceGroup
import com.vela.app.ui.utils.backToMain
import com.vela.app.utils.rememberEnumPreference

/**
 * Streaming backend controls: which InnerTube client is tried first when
 * streams are resolved natively, plus links to the PoToken and network
 * screens that keep the stream pipeline alive.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackendSettings(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    val (preferredClient, onPreferredClientChange) =
        rememberEnumPreference(
            key = PlayerStreamClientKey,
            defaultValue = PlayerStreamClient.WEB_REMIX,
        )

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .windowInsetsPadding(LocalPlayerAwareWindowInsets.current)
                .verticalScroll(rememberScrollState())
                .padding(bottom = SettingsDimensions.ScreenBottomPadding),
        ) {
            PreferenceGroup(title = stringResource(R.string.settings_backend_group_title)) {
                item {
                    EnumListPreference(
                        title = { Text(stringResource(R.string.backend_stream_client)) },
                        description = stringResource(R.string.backend_stream_client_desc),
                        icon = { Icon(painterResource(R.drawable.tune), null) },
                        selectedValue = preferredClient,
                        valueText = { it.displayName() },
                        onValueSelected = onPreferredClientChange,
                    )
                }

                item {
                    PreferenceEntry(
                        title = { Text(stringResource(R.string.po_token_generation)) },
                        description = stringResource(R.string.settings_po_token_subtitle),
                        icon = { Icon(painterResource(R.drawable.token), null) },
                        onClick = { navController.navigate("settings/po_token") },
                    )
                }

                item {
                    PreferenceEntry(
                        title = { Text(stringResource(R.string.internet)) },
                        description = stringResource(R.string.settings_internet_subtitle),
                        icon = { Icon(painterResource(R.drawable.wifi_proxy), null) },
                        onClick = { navController.navigate("settings/internet") },
                    )
                }
            }
        }

        TopAppBar(
            title = { Text(stringResource(R.string.settings_backend_title)) },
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
}

@Composable
private fun PlayerStreamClient.displayName(): String =
    when (this) {
        PlayerStreamClient.ANDROID_VR -> stringResource(R.string.backend_client_android_vr)
        PlayerStreamClient.WEB_REMIX -> stringResource(R.string.backend_client_web_remix)
        PlayerStreamClient.HI_RES_LOSSLESS -> stringResource(R.string.backend_client_hi_res)
        PlayerStreamClient.IOS -> stringResource(R.string.backend_client_ios)
        PlayerStreamClient.TVHTML5 -> stringResource(R.string.backend_client_tvhtml5)
        PlayerStreamClient.ANDROID_MUSIC -> stringResource(R.string.backend_client_android_music)
    }
