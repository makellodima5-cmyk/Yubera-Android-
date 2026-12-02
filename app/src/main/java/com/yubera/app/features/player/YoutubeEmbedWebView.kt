package com.yubera.app.features.player

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import com.yubera.app.core.network.YuberaEndpoints
import com.yubera.app.core.player.YoutubeEmbedPolicy
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaBackground
import com.yubera.app.core.ui.theme.YuberaPrimary
import kotlinx.coroutines.delay

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun YoutubeEmbedWebView(
    videoId: String,
    modifier: Modifier = Modifier
) {
    if (!YoutubeEmbedPolicy.isValidVideoId(videoId)) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Text("Видео недоступно.", color = YuberaMuted)
        }
        return
    }

    val context = LocalContext.current
    val backgroundColor = YuberaBackground.toArgb()
    val wrapperUrl = remember(videoId) {
        Uri.parse(YuberaEndpoints.SITE_ORIGIN)
            .buildUpon()
            .appendPath("api")
            .appendPath("android-player")
            .appendQueryParameter("youtubeId", videoId)
            .build()
            .toString()
    }
    val playerKey = videoId
    var loading by remember(videoId) { mutableStateOf(true) }
    var loadError by remember(videoId) { mutableStateOf(false) }
    var activeWebView by remember(videoId) { mutableStateOf<WebView?>(null) }

    LaunchedEffect(activeWebView, videoId) {
        val webView = activeWebView ?: return@LaunchedEffect
        while (activeWebView === webView) {
            webView.evaluateJavascript("(window.__yuberaYoutubeFrameStatus || 'loading')") { raw ->
                when (raw?.trim('"')) {
                    "loaded" -> {
                        loading = false
                        loadError = false
                    }
                    "error", "timeout" -> {
                        loading = false
                        loadError = true
                    }
                }
            }
            delay(1_000L)
        }
    }

    Box(modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { viewContext ->
                WebView(viewContext).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.databaseEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.javaScriptCanOpenWindowsAutomatically = false
                    settings.setSupportMultipleWindows(false)
                    settings.mediaPlaybackRequiresUserGesture = true
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    settings.safeBrowsingEnabled = true
                    CookieManager.getInstance().setAcceptCookie(true)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val navigation = request ?: return true
                            val target = navigation.url?.toString() ?: return true
                            return if (navigation.isForMainFrame) {
                                !YuberaEndpoints.isTrustedAndroidPlayerUrl(target)
                            } else {
                                !YoutubeEmbedPolicy.isAllowedNavigationUrl(target)
                            }
                        }

                        @Suppress("DEPRECATION")
                        override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean =
                            !YoutubeEmbedPolicy.isAllowedNavigationUrl(url.orEmpty())

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            if (request?.isForMainFrame == true) {
                                loading = false
                                loadError = true
                            }
                        }

                        override fun onReceivedHttpError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            errorResponse: WebResourceResponse?
                        ) {
                            if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 200) >= 400) {
                                loading = false
                                loadError = true
                            }
                        }
                    }
                    setBackgroundColor(backgroundColor)
                    tag = playerKey
                    activeWebView = this
                    loadUrl(wrapperUrl, mapOf("Referer" to (YuberaEndpoints.SITE_ORIGIN + "/")))
                }
            },
            update = { webView ->
                if (webView.tag != playerKey) {
                    webView.tag = playerKey
                    loading = true
                    loadError = false
                    activeWebView = webView
                    webView.stopLoading()
                    webView.loadUrl(wrapperUrl, mapOf("Referer" to (YuberaEndpoints.SITE_ORIGIN + "/")))
                }
            },
            onRelease = { webView ->
                webView.stopLoading()
                webView.loadUrl("about:blank")
                webView.webChromeClient = null
                webView.webViewClient = WebViewClient()
                webView.destroy()
            }
        )
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = YuberaPrimary
            )
        }
        if (loadError) {
            Text(
                "Не удалось загрузить трейлер. Проверьте соединение и попробуйте позже.",
                modifier = Modifier.align(Alignment.Center).padding(20.dp),
                color = YuberaMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
