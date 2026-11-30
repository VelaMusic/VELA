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

package com.vela.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.material3.MaterialTheme
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.vela.app.innertube.utils.hasYouTubeLoginCookie
import com.vela.app.LocalPlayerAwareWindowInsets
import com.vela.app.LocalPlayerConnection
import com.vela.app.R
import com.vela.app.constants.InnerTubeCookieKey
import com.vela.app.constants.DisableBlurKey
import com.vela.app.constants.QuickPicksDisplayMode
import com.vela.app.constants.QuickPicksDisplayModeKey
import com.vela.app.constants.ShowHomeCategoryChipsKey
import com.vela.app.ui.component.ExpressivePullToRefreshBox
import com.vela.app.ui.component.LocalBottomSheetPageState
import com.vela.app.ui.component.LocalMenuState
import com.vela.app.ui.component.NavigationTitle
import com.vela.app.ui.utils.SnapLayoutInfoProvider
import com.vela.app.spotify.SpotifyHomeViewModel
import com.vela.app.utils.rememberPreference
import com.vela.app.utils.rememberEnumPreference
import com.vela.app.viewmodels.HomeViewModel
import kotlinx.coroutines.launch


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel(),
    spotifyHomeViewModel: SpotifyHomeViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val bottomSheetPageState = LocalBottomSheetPageState.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val haptic = LocalHapticFeedback.current

    val isPlaying by playerConnection.isPlaying.collectAsStateWithLifecycle()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsStateWithLifecycle()

    val quickPicks by viewModel.quickPicks.collectAsStateWithLifecycle()
    val speedDialItems by viewModel.speedDialItems.collectAsStateWithLifecycle()
    val forgottenFavorites by viewModel.forgottenFavorites.collectAsStateWithLifecycle()
    val keepListening by viewModel.keepListening.collectAsStateWithLifecycle()
    val homePage by viewModel.homePage.collectAsStateWithLifecycle()

    val selectedChip by viewModel.selectedChip.collectAsStateWithLifecycle()

    val isLoading: Boolean by viewModel.isLoading.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

    val forgottenFavoritesLazyGridState = rememberLazyGridState()

    val accountName by viewModel.accountName.collectAsStateWithLifecycle()
    val accountImageUrl by viewModel.accountImageUrl.collectAsStateWithLifecycle()
    val innerTubeCookie by rememberPreference(InnerTubeCookieKey, "")
    val (disableBlur) = rememberPreference(DisableBlurKey, false)
    val (showHomeCategoryChips) = rememberPreference(ShowHomeCategoryChipsKey, true)
    val (quickPicksDisplayMode) = rememberEnumPreference(QuickPicksDisplayModeKey, QuickPicksDisplayMode.CARD)
    val isLoggedIn = remember(innerTubeCookie) {
        hasYouTubeLoginCookie(innerTubeCookie)
    }
    val url = if (isLoggedIn) accountImageUrl else null

    val scope = rememberCoroutineScope()
    val lazylistState = rememberLazyListState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val scrollToTop =
        backStackEntry?.savedStateHandle?.getStateFlow("scrollToTop", false)?.collectAsStateWithLifecycle()

    LaunchedEffect(scrollToTop?.value) {
        if (scrollToTop?.value == true) {
            lazylistState.animateScrollToItem(0)
            backStackEntry?.savedStateHandle?.set("scrollToTop", false)
        }
    }

    LaunchedEffect(Unit) {
        snapshotFlow { lazylistState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisibleIndex ->
                val len = lazylistState.layoutInfo.totalItemsCount
                if (lastVisibleIndex != null && lastVisibleIndex >= len - 3) {
                    viewModel.loadMoreYouTubeItems(homePage?.continuation)
                }
            }
    }

    if (selectedChip != null) {
        BackHandler {
            // if a chip is selected, go back to the normal homepage first
            viewModel.toggleChip(selectedChip)
        }
    }

    LaunchedEffect(showHomeCategoryChips, selectedChip) {
        if (!showHomeCategoryChips && selectedChip != null) {
            viewModel.toggleChip(selectedChip)
        }
    }

    LaunchedEffect(forgottenFavorites) {
        forgottenFavoritesLazyGridState.scrollToItem(0)
    }

    // Capture ambient colors from the theme outside drawWithCache
    val color1 = MaterialTheme.colorScheme.primary
    val color2 = MaterialTheme.colorScheme.secondary
    val surfaceColor = MaterialTheme.colorScheme.surface
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Lightweight ambient background layer at the top
        if (!disableBlur) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxSize(0.7f) // Cover top 70% of screen
                    .align(Alignment.TopCenter)
                    .zIndex(-1f) // Place behind all content
                    .drawWithCache {
                        val width = this.size.width
                        val height = this.size.height

                        // Keep the home ambience lightweight: one cached radial wash and one fade.
                        val ambientBrush = Brush.radialGradient(
                            colors = listOf(
                                color1.copy(alpha = 0.30f),
                                color2.copy(alpha = 0.16f),
                                Color.Transparent,
                            ),
                            center = Offset(width * 0.5f, height * 0.18f),
                            radius = width * 0.95f,
                        )

                        val overlayBrush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                surfaceColor.copy(alpha = 0.28f),
                                surfaceColor,
                            ),
                            startY = height * 0.38f,
                            endY = height,
                        )

                        onDrawBehind {
                            drawRect(brush = ambientBrush)
                            drawRect(brush = overlayBrush)
                        }
                    }
            ) {}
        }
        
        ExpressivePullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val horizontalLazyGridItemWidthFactor = if (maxWidth * 0.475f >= 320.dp) 0.475f else 0.9f
                val horizontalLazyGridItemWidth = maxWidth * horizontalLazyGridItemWidthFactor
                val forgottenFavoritesSnapLayoutInfoProvider = remember(forgottenFavoritesLazyGridState) {
                    SnapLayoutInfoProvider(
                        lazyGridState = forgottenFavoritesLazyGridState,
                        positionInLayout = { layoutSize, itemSize ->
                            (layoutSize * horizontalLazyGridItemWidthFactor / 2f - itemSize / 2f)
                        }
                    )
                }

                LazyColumn(
                    state = lazylistState,
                    contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues()
                ) {
                    if (showHomeCategoryChips) {
                        // ArchiveTune renders these as ToggleButton pills in a horizontal scroller
                        // (HomeCategoryChips), not the older ChipsRow. That is the difference in
                        // the shape/spacing of the row under the app title.
                        item(
                            key = "home_category_chips",
                            contentType = "category_chips",
                        ) {
                            HomeCategoryChips(
                                chips = homePage?.chips.orEmpty(),
                                selectedChip = selectedChip,
                                onChipSelected = { viewModel.toggleChip(it) },
                            )
                        }
                    }

                    quickPicks?.takeIf { it.isNotEmpty() }?.let { picks ->
                /*
                    item {
                        NavigationTitle(
                            title = stringResource(R.string.quick_picks),
                        )
                    }
                */

                    item(
                        key = "home_quick_picks",
                        contentType = "quick_picks",
                    ) {
                        QuickPicksSection(
                            quickPicks = picks,
                            mediaMetadata = mediaMetadata,
                            isPlaying = isPlaying,
                            displayMode = quickPicksDisplayMode,
                            navController = navController,
                            playerConnection = playerConnection,
                            menuState = menuState,
                            haptic = haptic
                        )
                    }
                }

                speedDialItems.takeIf { it.isNotEmpty() }?.let { items ->
                    item(key = "home_speed_dial_title", contentType = "section_title") {
                        NavigationTitle(
                            title = stringResource(R.string.speed_dial),
                        )
                    }

                    item(key = "home_speed_dial", contentType = "speed_dial") {
                        SpeedDialSection(
                            speedDialItems = items,
                            mediaMetadata = mediaMetadata,
                            isPlaying = isPlaying,
                            navController = navController,
                            playerConnection = playerConnection,
                            menuState = menuState,
                            haptic = haptic,
                            scope = scope
                        )
                    }
                }

                keepListening?.takeIf { it.isNotEmpty() }?.let { items ->
                    item(key = "home_keep_listening_title", contentType = "section_title") {
                        NavigationTitle(title = stringResource(R.string.keep_listening))
                    }

                    item(key = "home_keep_listening", contentType = "keep_listening") {
                        KeepListeningSection(
                            keepListening = items,
                            mediaMetadata = mediaMetadata,
                            isPlaying = isPlaying,
                            navController = navController,
                            playerConnection = playerConnection,
                            menuState = menuState,
                            haptic = haptic,
                            scope = scope
                        )
                    }
                }

                AccountPlaylistsContainer(
                    viewModel = viewModel,
                    accountName = accountName,
                    accountImageUrl = url,
                    mediaMetadata = mediaMetadata,
                    isPlaying = isPlaying,
                    navController = navController,
                    playerConnection = playerConnection,
                    menuState = menuState,
                    haptic = haptic,
                    scope = scope
                )

                SpotifyHomeContainer(
                    viewModel = spotifyHomeViewModel,
                    navController = navController,
                    playerConnection = playerConnection,
                )

                forgottenFavorites?.takeIf { it.isNotEmpty() }?.let { favorites ->
                    item(key = "home_forgotten_favorites_title", contentType = "section_title") {
                        NavigationTitle(title = stringResource(R.string.forgotten_favorites))
                    }

                    item(key = "home_forgotten_favorites", contentType = "forgotten_favorites") {
                        ForgottenFavoritesSection(
                            forgottenFavorites = favorites,
                            mediaMetadata = mediaMetadata,
                            isPlaying = isPlaying,
                            horizontalLazyGridItemWidth = horizontalLazyGridItemWidth,
                            lazyGridState = forgottenFavoritesLazyGridState,
                            snapLayoutInfoProvider = forgottenFavoritesSnapLayoutInfoProvider,
                            navController = navController,
                            playerConnection = playerConnection,
                            menuState = menuState,
                            haptic = haptic
                        )
                    }
                }

                SimilarRecommendationsContainer(
                    viewModel = viewModel,
                    mediaMetadata = mediaMetadata,
                    isPlaying = isPlaying,
                    navController = navController,
                    playerConnection = playerConnection,
                    menuState = menuState,
                    haptic = haptic,
                    scope = scope
                )

                homePage?.sections?.forEachIndexed { index, section ->
                    item(key = "home_page_title_$index", contentType = "home_section_title") {
                        HomePageSectionTitle(
                            section = section,
                            navController = navController,
                        )
                    }

                    item(key = "home_page_content_$index", contentType = "home_section_content") {
                        HomePageSectionContent(
                            section = section,
                            mediaMetadata = mediaMetadata,
                            isPlaying = isPlaying,
                            navController = navController,
                            playerConnection = playerConnection,
                            menuState = menuState,
                            haptic = haptic,
                            scope = scope
                        )
                    }
                }

                if (isLoading || homePage?.continuation != null && homePage?.sections?.isNotEmpty() == true) {
                    item(key = "home_loading_shimmer", contentType = "loading_shimmer") {
                        HomeLoadingShimmer()
                    }
                }
                }
            }
        }
    }
}
