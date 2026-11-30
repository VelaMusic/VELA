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

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.vela.app.R
import com.vela.app.playback.PlayerConnection
import com.vela.app.spotify.SpotifyHomeViewModel
import com.vela.app.spotify.SpotifyTrackListQueue
import com.vela.app.spotify.models.SpotifyHomeFeedItem
import com.vela.app.spotify.models.SpotifyHomeFeedSection
import com.vela.app.ui.component.NavigationTitle
import com.vela.app.ui.component.shimmer.ShimmerHost
import com.vela.app.ui.component.shimmer.TextPlaceholder
import com.vela.app.ui.screens.search.onlineSearchResultRoute
import com.vela.app.utils.reportException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Personalized Spotify shelves (Daily Mixes, Jump back in, …) shown on the
 * Home screen while a Spotify account is connected and the section is not
 * hidden in Spotify settings.
 */
fun LazyListScope.SpotifyHomeContainer(
    viewModel: SpotifyHomeViewModel,
    navController: NavController,
    playerConnection: PlayerConnection,
) {
    item(key = "spotify_home", contentType = "spotify_home") {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        if (!uiState.visible) return@item

        val scope = rememberCoroutineScope()
        var resolvingAlbumUri by remember { mutableStateOf<String?>(null) }

        fun playAlbum(album: SpotifyHomeFeedItem.Album) {
            if (resolvingAlbumUri != null) return
            scope.launch {
                resolvingAlbumUri = album.uri
                try {
                    val tracks = viewModel.loadAlbumTracks(album.id)
                    if (tracks.isNotEmpty()) {
                        playerConnection.playQueue(
                            SpotifyTrackListQueue(
                                title = album.name,
                                tracks = tracks,
                            ),
                        )
                    }
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    reportException(error)
                } finally {
                    resolvingAlbumUri = null
                }
            }
        }

        val sections =
            uiState.sections
                .filter { it.items.isNotEmpty() }
                .take(MAX_SHELVES)

        Column {
            NavigationTitle(
                title = uiState.greeting
                    ?.takeIf { it.isNotBlank() }
                    ?: stringResource(R.string.spotify_home_title),
            )

            when {
                sections.isNotEmpty() ->
                    sections.forEach { section ->
                        SpotifyHomeShelfTitle(title = section.title)
                        SpotifyHomeShelf(
                            section = section,
                            resolvingAlbumUri = resolvingAlbumUri,
                            onAlbumPlay = { album -> playAlbum(album) },
                            onNavigate = navController::navigate,
                        )
                    }

                uiState.isLoading -> SpotifyHomeShimmer()

                uiState.errorMessage != null ->
                    SpotifyHomeMessage(text = stringResource(R.string.spotify_home_error))
            }
        }
    }
}

@Composable
private fun SpotifyHomeShelfTitle(title: String?) {
    if (title.isNullOrBlank()) return
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 10.dp, bottom = 4.dp),
    )
}

@Composable
private fun SpotifyHomeShelf(
    section: SpotifyHomeFeedSection,
    resolvingAlbumUri: String?,
    onAlbumPlay: (SpotifyHomeFeedItem.Album) -> Unit,
    onNavigate: (String) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = section.items,
            key = { it.uri },
        ) { item ->
            SpotifyHomeItemCard(
                item = item,
                isResolving = resolvingAlbumUri == item.uri,
                onClick = {
                    when (item) {
                        is SpotifyHomeFeedItem.Playlist ->
                            onNavigate("spotify_playlist/${item.id}")

                        is SpotifyHomeFeedItem.Album -> onAlbumPlay(item)

                        is SpotifyHomeFeedItem.Artist ->
                            onNavigate(onlineSearchResultRoute(item.name))
                    }
                },
            )
        }
    }
}

@Composable
private fun SpotifyHomeItemCard(
    item: SpotifyHomeFeedItem,
    isResolving: Boolean,
    onClick: () -> Unit,
) {
    val (title, subtitle, imageUrl) =
        when (item) {
            is SpotifyHomeFeedItem.Playlist ->
                Triple(
                    item.name,
                    item.description
                        ?.takeIf { it.isNotBlank() }
                        ?: item.ownerName.orEmpty(),
                    item.imageUrl,
                )

            is SpotifyHomeFeedItem.Album ->
                Triple(
                    item.name,
                    item.artists.joinToString { it.name },
                    item.imageUrl,
                )

            is SpotifyHomeFeedItem.Artist ->
                Triple(item.name, stringResource(R.string.spotify_home_artist), item.imageUrl)
        }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier =
            Modifier
                .width(156.dp)
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onClick),
    ) {
        Column {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                if (imageUrl != null) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.spotify),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier =
                            Modifier
                                .align(Alignment.Center)
                                .size(34.dp),
                    )
                }

                if (isResolving) {
                    Surface(
                        color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(30.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun SpotifyHomeShimmer() {
    ShimmerHost {
        TextPlaceholder(
            height = 24.dp,
            modifier =
                Modifier
                    .padding(horizontal = 16.dp)
                    .width(200.dp),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            repeat(3) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(width = 156.dp, height = 210.dp),
                ) {}
            }
        }
    }
}

@Composable
private fun SpotifyHomeMessage(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
    )
}

private const val MAX_SHELVES = 4
