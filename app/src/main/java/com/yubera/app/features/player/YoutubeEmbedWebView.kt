package com.yubera.app.features.player

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.yubera.app.core.player.YoutubeEmbedPolicy
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaBackground

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun YoutubeEmbedWebView(
    videoId: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val backgroundColor = YuberaBackground.toArgb()
    val applicationId = context.packageName
    val baseUrl = remember(applicationId) { YoutubeEmbedPolicy.appReferrerBaseUrl(applicationId) }
    val document = remember(videoId, applicationId) {
        YoutubeEmbedPolicy.buildEmbedDocument(videoId, applicationId)
    }

    if (baseUrl == null || document == null) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Text("Видео недоступно.", color = YuberaMuted)
        }
        return
    }

    val playerKey = "$applicationId:$videoId"
    AndroidView(
        modifier = modifier,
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
                        return navigation.isForMainFrame ||
                            !YoutubeEmbedPolicy.isAllowedNavigationUrl(target)
                    }

                    @Suppress("DEPRECATION")
                    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean =
                        !YoutubeEmbedPolicy.isAllowedNavigationUrl(url.orEmpty())
                }
                setBackgroundColor(backgroundColor)
                tag = playerKey
                loadDataWithBaseURL(baseUrl, document, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            if (webView.tag != playerKey) {
                webView.tag = playerKey
                webView.stopLoading()
                webView.loadDataWithBaseURL(baseUrl, document, "text/html", "UTF-8", null)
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
}
