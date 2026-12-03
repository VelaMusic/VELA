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

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.ConsoleMessage
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.vela.app.LocalPlayerAwareWindowInsets
import com.vela.app.R
import com.vela.app.spotify.SpotifyAccountSession
import com.vela.app.spotify.SpotifyAuth
import com.vela.app.spotify.SpotifyLibraryRepository
import com.vela.app.ui.component.IconButton
import com.vela.app.ui.utils.backToMain
import com.vela.app.utils.reportException
import com.vela.app.utils.resetAuthWebViewSession
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

const val SPOTIFY_LOGIN_ROUTE = "spotify_login"

/**
 * Drives the hosted Spotify sign-in. The app never sees or asks for the
 * password: the WebView loads Spotify's own login page and VELA only reads
 * the resulting sp_dc / sp_key cookies once the browser lands on
 * open.spotify.com, then validates them through [SpotifyLibraryRepository].
 */
@HiltViewModel
class SpotifyLoginViewModel
    @Inject
    constructor(
        private val repository: SpotifyLibraryRepository,
    ) : ViewModel() {
        sealed interface ConnectionState {
            data object WaitingForLogin : ConnectionState

            data object Connecting : ConnectionState

            data class Success(
                val session: SpotifyAccountSession,
            ) : ConnectionState

            data class Failed(
                val message: String,
            ) : ConnectionState
        }

        private val _connectionState =
            MutableStateFlow<ConnectionState>(ConnectionState.WaitingForLogin)
        val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

        fun connectWithCookies(
            spDc: String,
            spKey: String,
        ) {
            if (_connectionState.value is ConnectionState.Connecting) return
            _connectionState.value = ConnectionState.Connecting
            viewModelScope.launch {
                runCatching { repository.connectWithCookies(spDc = spDc, spKey = spKey) }
                    .onSuccess { session ->
                        _connectionState.value = ConnectionState.Success(session)
                    }
                    .onFailure { error ->
                        if (error is CancellationException) throw error
                        reportException(error)
                        _connectionState.value =
                            ConnectionState.Failed(error.message ?: "Unknown error")
                    }
            }
        }

        fun retry() {
            _connectionState.value = ConnectionState.WaitingForLogin
        }

        fun failWith(message: String) {
            if (_connectionState.value is ConnectionState.Connecting) return
            if (_connectionState.value is ConnectionState.Success) return
            _connectionState.value = ConnectionState.Failed(message)
        }

        fun failIfWaiting(message: String) {
            if (_connectionState.value !is ConnectionState.WaitingForLogin) return
            _connectionState.value = ConnectionState.Failed(message)
        }
    }

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotifyLoginScreen(
    navController: NavController,
    viewModel: SpotifyLoginViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    var hasNavigated by remember { mutableStateOf(false) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var pageFinished by remember { mutableStateOf(false) }
    var lastConsoleError by remember { mutableStateOf<String?>(null) }
    var lastPageHost by remember { mutableStateOf<String?>(null) }
    var pageProgress by remember { mutableStateOf(0) }
    var pageProbe by remember { mutableStateOf<String?>(null) }
    var loginAttempt by remember { mutableStateOf(0) }

    // Only time out a navigation that never finishes. A user may need longer than
    // 25 seconds to complete Spotify's login, so don't time out a rendered form.
    val latestLoadState by rememberUpdatedState(
        Triple(pageFinished, lastPageHost, pageProgress),
    )
    LaunchedEffect(loginAttempt) {
        delay(25_000)
        val (finished, host, progress) = latestLoadState
        if (!finished) {
            viewModel.failIfWaiting(
                "Spotify's sign-in page did not finish loading. " +
                    "Host: ${host ?: "unknown"}, progress: $progress%.",
            )
        }
    }

    LaunchedEffect(connectionState) {
        when (val state = connectionState) {
            is SpotifyLoginViewModel.ConnectionState.Success -> {
                if (!hasNavigated) {
                    hasNavigated = true
                    Toast.makeText(
                        context,
                        context.getString(R.string.spotify_login_success),
                        Toast.LENGTH_SHORT,
                    ).show()
                    navController.navigateUp()
                }
            }
            is SpotifyLoginViewModel.ConnectionState.Failed -> {
                Toast.makeText(
                    context,
                    context.getString(R.string.spotify_login_failed, state.message),
                    Toast.LENGTH_LONG,
                ).show()
            }
            else -> Unit
        }
    }

    AndroidView(
        modifier = Modifier
            .windowInsetsPadding(LocalPlayerAwareWindowInsets.current)
            .fillMaxSize(),
        factory = { viewContext ->
            WebView(viewContext).apply {
                val cookieManager = CookieManager.getInstance()
                webViewClient = object : WebViewClient() {
                    override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                        pageFinished = false
                        pageProbe = null
                        lastPageHost = url?.let { runCatching { Uri.parse(it).host }.getOrNull() }
                        pageProgress = 0
                    }

                    override fun onPageFinished(view: WebView, url: String?) {
                        pageFinished = true
                        val finishedHost = url?.let { runCatching { Uri.parse(it).host }.getOrNull() }
                        if (finishedHost == "accounts.spotify.com") {
                            // A successful HTTP response can still be an empty React shell.
                            // Probe the DOM after hydration so a blank page reports evidence.
                            view.postDelayed({
                                view.evaluateJavascript(
                                    """
                                    (() => {
                                        const body = document.body;
                                        const style = body ? getComputedStyle(body) : null;
                                        return {
                                            readyState: document.readyState,
                                            title: document.title,
                                            textLength: body ? (body.innerText || "").trim().length : -1,
                                            bodyChildren: body ? body.children.length : -1,
                                            htmlLength: body ? body.innerHTML.length : -1,
                                            visibility: style?.visibility || "missing",
                                            display: style?.display || "missing"
                                        };
                                    })()
                                    """.trimIndent(),
                                ) { result ->
                                    pageProbe = result
                                    val textLength = Regex("\"textLength\":(-?\\d+)")
                                        .find(result.orEmpty())
                                        ?.groupValues
                                        ?.getOrNull(1)
                                        ?.toIntOrNull()
                                    if (view.url == url && textLength == 0) {
                                        viewModel.failIfWaiting(
                                            "Spotify returned a blank login page. " +
                                                "DOM probe: $result. " +
                                                "JavaScript: ${lastConsoleError ?: "none"}",
                                        )
                                    }
                                }
                            }, 7_000)
                        }
                        val state = connectionState
                        if (state is SpotifyLoginViewModel.ConnectionState.Connecting ||
                            state is SpotifyLoginViewModel.ConnectionState.Success
                        ) {
                            return
                        }

                        // Only capture once the hosted flow lands on the web player:
                        // that redirect only happens after a successful sign-in.
                        val isOpenSpotifyPlayer =
                            url?.startsWith("https://open.spotify.com", ignoreCase = true) == true
                        if (!isOpenSpotifyPlayer) return

                        val cookies = readSpotifyCookies(cookieManager, url)
                        val spDc = cookies["sp_dc"].orEmpty()
                        if (spDc.isBlank()) return

                        cookieManager.flush()
                        viewModel.connectWithCookies(
                            spDc = spDc,
                            spKey = cookies["sp_key"].orEmpty(),
                        )
                    }

                    override fun onReceivedError(
                        view: WebView,
                        request: WebResourceRequest,
                        error: WebResourceError,
                    ) {
                        // Sub-frame or sub-resource failures (analytics, fonts…) must not
                        // abort the sign-in page; only the main document matters.
                        if (!request.isForMainFrame) return

                        val state = connectionState
                        if (state is SpotifyLoginViewModel.ConnectionState.Connecting ||
                            state is SpotifyLoginViewModel.ConnectionState.Success
                        ) {
                            return
                        }

                        viewModel.failWith(
                            "HTTP ${error.errorCode}: ${error.description}" +
                                lastConsoleError?.let { " Page error: $it" }.orEmpty(),
                        )
                    }

                    override fun onReceivedHttpError(
                        view: WebView,
                        request: WebResourceRequest,
                        errorResponse: WebResourceResponse,
                    ) {
                        // HTTP error statuses (403/429/5xx) never reach onReceivedError,
                        // so without this the page sits blank with no error shown.
                        if (!request.isForMainFrame) return

                        val state = connectionState
                        if (state is SpotifyLoginViewModel.ConnectionState.Connecting ||
                            state is SpotifyLoginViewModel.ConnectionState.Success
                        ) {
                            return
                        }

                        viewModel.failWith(
                            "Spotify answered HTTP ${errorResponse.statusCode} " +
                                "for the sign-in page" +
                                lastConsoleError?.let { " Page error: $it" }.orEmpty(),
                        )
                    }
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView, newProgress: Int) {
                        pageProgress = newProgress
                    }

                    override fun onConsoleMessage(message: ConsoleMessage): Boolean {
                        // The login page is a client-rendered app: when its JS dies
                        // during hydration the page stays an empty dark shell, so keep
                        // the last JS error to show it in the failure message.
                        if (message.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                            lastConsoleError =
                                "${message.message()} " +
                                    "(${message.sourceId()}:${message.lineNumber()})"
                        }
                        return super.onConsoleMessage(message)
                    }
                }
                settings.apply {
                    javaScriptEnabled = true
                    // accounts.spotify.com is a client-rendered Next.js app that reads
                    // window.localStorage during hydration; without DOM storage the
                    // page never leaves its empty dark shell (black screen).
                    domStorageEnabled = true
                    databaseEnabled = true
                    // Spotify serves degraded/blocked content to the "wv" WebView
                    // user agent; present as plain mobile Chrome instead so the
                    // page is served (and renders) like it does in the browser.
                    userAgentString =
                        WebSettings.getDefaultUserAgent(viewContext).replace("; wv)", ")")
                    setSupportZoom(true)
                    builtInZoomControls = true
                    displayZoomControls = false
                }
                webView = this
                resetAuthWebViewSession(viewContext, this, clearCookies = true) {
                    loadUrl(SpotifyAuth.LOGIN_URL)
                }
            }
        }
    )

    when (val state = connectionState) {
        is SpotifyLoginViewModel.ConnectionState.WaitingForLogin -> {
            // While the page is still loading, show a spinner instead of the
            // empty dark shell so a slow load never looks like a dead one.
            if (!pageFinished) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }
            }
        }
        is SpotifyLoginViewModel.ConnectionState.Connecting -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 4.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(32.dp))
                        Text(
                            text = stringResource(R.string.spotify_login_finishing),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
        is SpotifyLoginViewModel.ConnectionState.Failed -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 4.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 28.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.spotify_login_error_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = navController::navigateUp) {
                                Text(stringResource(R.string.cancel))
                            }
                            Button(
                                onClick = {
                                    viewModel.retry()
                                    pageFinished = false
                                    lastConsoleError = null
                                    lastPageHost = null
                                    pageProgress = 0
                                    pageProbe = null
                                    loginAttempt += 1
                                    webView?.loadUrl(SpotifyAuth.LOGIN_URL)
                                },
                            ) {
                                Text(stringResource(R.string.retry_button))
                            }
                        }
                    }
                }
            }
        }
        else -> Unit
    }

    TopAppBar(
        title = { Text(stringResource(R.string.spotify_login_title)) },
        navigationIcon = {
            IconButton(
                onClick = navController::navigateUp,
                onLongClick = navController::backToMain,
            ) {
                Icon(
                    painterResource(R.drawable.arrow_back),
                    contentDescription = null,
                )
            }
        },
    )

    BackHandler(enabled = webView?.canGoBack() == true) {
        webView?.goBack()
    }
}

private val SPOTIFY_COOKIE_URLS = listOf(
    "https://open.spotify.com",
    "https://accounts.spotify.com",
    "https://spotify.com",
)

private fun readSpotifyCookies(
    cookieManager: CookieManager,
    currentUrl: String? = null,
): Map<String, String> {
    val cookieParts = linkedMapOf<String, String>()
    val candidateUrls = linkedSetOf<String>()

    currentUrl.toSpotifyCookieOrigin()?.let(candidateUrls::add)
    candidateUrls.addAll(SPOTIFY_COOKIE_URLS)

    cookieManager.flush()

    candidateUrls.forEach { url ->
        cookieManager.getCookie(url)
            ?.split(";")
            ?.map(String::trim)
            ?.filter(String::isNotBlank)
            ?.forEach { part ->
                val separatorIndex = part.indexOf('=')
                if (separatorIndex <= 0) return@forEach

                val key = part.substring(0, separatorIndex).trim()
                val value = part.substring(separatorIndex + 1).trim()
                if (key.isNotEmpty()) {
                    cookieParts[key] = value
                }
            }
    }

    return cookieParts
}

private fun String?.toSpotifyCookieOrigin(): String? {
    val parsed = this?.let(Uri::parse) ?: return null
    val host = parsed.host?.lowercase() ?: return null
    if (host != "spotify.com" && !host.endsWith(".spotify.com")) return null

    val scheme = parsed.scheme
        ?.takeIf { it.equals("https", ignoreCase = true) || it.equals("http", ignoreCase = true) }
        ?: "https"

    return "$scheme://$host"
}
