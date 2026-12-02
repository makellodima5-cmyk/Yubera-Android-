package com.yubera.app.features.player

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import androidx.hilt.navigation.compose.hiltViewModel
import com.yubera.app.core.player.KodikLinkPolicy
import com.yubera.app.core.player.KodikPlaybackSnapshot
import com.yubera.app.core.player.parseKodikPlaybackSnapshot
import com.yubera.app.core.player.buildKodikResumeUrl
import com.yubera.app.core.network.YuberaEndpoints
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaOnBackground
import com.yubera.app.core.ui.theme.YuberaPrimary
import com.yubera.app.core.ui.components.yuberaPressScale
import com.yubera.app.core.ui.components.rememberYuberaPressInteractionSource

@Composable
fun PlayerScreen(
    onBack: () -> Unit,
    requestedEpisode: Int? = null,
    viewModel: PlayerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    androidx.compose.runtime.LaunchedEffect(requestedEpisode, state.sources) {
        requestedEpisode?.let(viewModel::selectEpisode)
    }
    var isFullscreen by remember { mutableStateOf(false) }
    var retryNonce by remember { mutableStateOf(0) }

    BackHandler(enabled = isFullscreen) { isFullscreen = false }

    Column(modifier = Modifier.fillMaxSize()) {
        if (!isFullscreen) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val backInteraction = rememberYuberaPressInteractionSource()
                IconButton(onClick = onBack, modifier = Modifier.yuberaPressScale(backInteraction), interactionSource = backInteraction) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = YuberaOnBackground)
                }
                Text(state.animeTitle, color = YuberaOnBackground, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            }
        }

        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = YuberaPrimary)
            }
        } else if (state.errorMessage != null) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(state.errorMessage.orEmpty(), color = YuberaMuted)
                    val retryInteraction = rememberYuberaPressInteractionSource()
                    Button(onClick = viewModel::retry, modifier = Modifier.yuberaPressScale(retryInteraction), interactionSource = retryInteraction) { Text("Повторить") }
                }
            }
        } else {
            if (!isFullscreen) {
                Text("Озвучка", color = YuberaMuted, modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
                ) {
                    items(state.sources, key = { it.id }) { source ->
                        val sourceInteraction = rememberYuberaPressInteractionSource()
                        FilterChip(
                            selected = state.selectedSourceId == source.id,
                            onClick = { viewModel.selectSource(source.id) },
                            modifier = Modifier.yuberaPressScale(sourceInteraction),
                            interactionSource = sourceInteraction,
                            label = { Text(source.title, maxLines = 1) }
                        )
                    }
                }
                val selectedSource = state.sources.firstOrNull { it.id == state.selectedSourceId }
                Text("Серия", color = YuberaMuted, modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
                ) {
                    items(selectedSource?.episodes.orEmpty(), key = { it.number }) { episode ->
                        val episodeInteraction = rememberYuberaPressInteractionSource()
                        FilterChip(
                            selected = state.selectedEpisodeNumber == episode.number,
                            onClick = { viewModel.selectEpisode(episode.number) },
                            modifier = Modifier.yuberaPressScale(episodeInteraction),
                            interactionSource = episodeInteraction,
                            label = { Text(episode.title.ifBlank { episode.number.toString() }) }
                        )
                    }
                }
            }
            val playerUrl = state.selectedEpisodeUrl
            if (playerUrl != null && KodikLinkPolicy.isTrustedHttpsUrl(playerUrl)) {
                key(playerUrl, retryNonce) {
                    KodikEmbedWebView(
                        url = playerUrl,
                        retryNonce = retryNonce,
                        resumeAtMillis = state.progress?.takeIf {
                            it.episodeNumber == state.selectedEpisodeNumber &&
                                it.preferredSourceId == state.selectedSourceId &&
                                (it.completedEpisodeNumber ?: 0) < (it.episodeNumber ?: 0)
                        }?.positionMillis ?: 0L,
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        onFullscreenChanged = { isFullscreen = it },
                        onPlaybackSnapshot = viewModel::recordPlaybackSnapshot
                    )
                }
                if (!isFullscreen) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        val refreshInteraction = rememberYuberaPressInteractionSource()
                        IconButton(onClick = { retryNonce += 1 }, modifier = Modifier.yuberaPressScale(refreshInteraction), interactionSource = refreshInteraction) {
                            Icon(Icons.Default.Refresh, contentDescription = "Перезагрузить плеер", tint = YuberaOnBackground)
                        }
                    }
                }
            } else {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("Ссылка на плеер недоступна.", color = YuberaMuted)
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun KodikEmbedWebView(
    url: String,
    retryNonce: Int,
    modifier: Modifier = Modifier,
    resumeAtMillis: Long = 0L,
    onFullscreenChanged: (Boolean) -> Unit,
    onPlaybackSnapshot: (KodikPlaybackSnapshot) -> Unit = {}
) {
    var loading by remember(url, retryNonce) { mutableStateOf(true) }
    var loadError by remember(url, retryNonce) { mutableStateOf<String?>(null) }
    var activeWebView by remember(url, retryNonce) { mutableStateOf<WebView?>(null) }
    val initialResumeAtMillis = remember(url, retryNonce) { resumeAtMillis }
    val latestPlaybackCallback by rememberUpdatedState(onPlaybackSnapshot)
    val context = LocalContext.current
    val chromeClient = remember(context) { FullscreenKodikWebChromeClient(context, onFullscreenChanged) }

    DisposableEffect(chromeClient) {
        onDispose { chromeClient.hideCustomView() }
    }

    LaunchedEffect(activeWebView, url, retryNonce) {
        val webView = activeWebView ?: return@LaunchedEffect
        var lastSnapshot: KodikPlaybackSnapshot? = null
        while (activeWebView === webView) {
            webView.evaluateJavascript("JSON.stringify(window.__yuberaKodikPlayback || null)") { raw ->
                val snapshot = parseKodikPlaybackSnapshot(raw)
                if (snapshot != null && snapshot != lastSnapshot) {
                    lastSnapshot = snapshot
                    latestPlaybackCallback(snapshot)
                }
            }
            delay(1_500L)
        }
    }

    Box(modifier = modifier) {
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
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    settings.safeBrowsingEnabled = true
                    settings.loadsImagesAutomatically = true
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    settings.userAgentString = WebSettings.getDefaultUserAgent(viewContext)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                    CookieManager.getInstance().setAcceptCookie(true)
                    webChromeClient = chromeClient
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                            val navigation = request ?: return true
                            val target = navigation.url?.toString() ?: return true
                            // Kodik is the only permitted top-level destination. Its nested player
                            // frames may use separate HTTPS streaming/CDN hosts.
                            return !KodikLinkPolicy.isAllowedNavigation(target, navigation.isForMainFrame)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean =
                            !KodikLinkPolicy.isSafeEmbeddedFrameUrl(url.orEmpty())

                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            loading = true
                            loadError = null
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            loading = false
                        }

                        override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                            if (request?.isForMainFrame == true) {
                                loading = false
                                loadError = error?.description?.toString() ?: "Не удалось загрузить страницу плеера."
                            }
                        }

                        override fun onReceivedHttpError(view: WebView?, request: WebResourceRequest?, errorResponse: WebResourceResponse?) {
                            if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 200) >= 400) {
                                loading = false
                                loadError = "Сервис плеера вернул HTTP ${errorResponse?.statusCode}."
                            }
                        }
                    }
                    val embedUrl = buildKodikResumeUrl(url, initialResumeAtMillis)
                    tag = embedUrl
                    if (KodikLinkPolicy.isTrustedHttpsUrl(url)) {
                        activeWebView = this
                        loadEmbedWrapper(url, initialResumeAtMillis)
                    }
                }
            },
            update = { webView ->
                val embedUrl = buildKodikResumeUrl(url, initialResumeAtMillis)
                if (webView.tag != embedUrl && KodikLinkPolicy.isTrustedHttpsUrl(url)) {
                    webView.tag = embedUrl
                    loading = true
                    loadError = null
                    webView.stopLoading()
                    webView.loadEmbedWrapper(url, initialResumeAtMillis)
                }
            },
            onRelease = { webView ->
                if (activeWebView === webView) activeWebView = null
                webView.stopLoading()
                chromeClient.hideCustomView()
                webView.webChromeClient = null
                webView.webViewClient = WebViewClient()
                webView.removeAllViews()
                webView.destroy()
            }
        )
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = YuberaPrimary)
        }
        loadError?.let { message ->
            Column(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(message, color = YuberaMuted)
                Text("Используйте кнопку перезагрузки, чтобы повторить попытку.", color = YuberaMuted)
            }
        }
    }
}
private fun WebView.loadEmbedWrapper(playerUrl: String, resumeAtMillis: Long) {
    if (!KodikLinkPolicy.isTrustedHttpsUrl(playerUrl)) return
    val embedUrl = buildKodikResumeUrl(playerUrl, resumeAtMillis)
    val safeUrl = embedUrl
        .replace("&", "&amp;")
        .replace("\"", "&quot;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
    val trustedHostsJson = KodikLinkPolicy.trustedHostsForEmbed.joinToString(prefix = "[", postfix = "]") { "\"$it\"" }
    val wrapper = """<!doctype html>
<html lang="ru"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<style>html,body{margin:0;width:100%;height:100%;background:#000;overflow:hidden}iframe{display:block;width:100%;height:100%;border:0}#fallback{display:none;color:#fff;font:16px sans-serif;text-align:center;padding:24px;position:absolute;inset:0;box-sizing:border-box;background:#000}</style></head>
<body><iframe id="kodik" src="$safeUrl" allow="autoplay; fullscreen; encrypted-media; picture-in-picture" allowfullscreen referrerpolicy="strict-origin-when-cross-origin"></iframe><div id="fallback">Не удалось загрузить встроенный плеер. Попробуйте перезагрузить.</div>
<script>
const f=document.getElementById('kodik'),e=document.getElementById('fallback');
window.__yuberaKodikPlayback={time:0,duration:0,ended:false,forceSave:false};
const trustedHosts=$trustedHostsJson;
function trustedOrigin(origin){try{const u=new URL(origin);return u.protocol==='https:'&&(u.port===''||u.port==='443')&&trustedHosts.some(h=>u.hostname===h||u.hostname.endsWith('.'+h));}catch(_){return false;}}
window.addEventListener('message',event=>{
 if(event.source!==f.contentWindow||!trustedOrigin(event.origin))return;
 const data=event.data;if(!data||typeof data!=='object'||typeof data.key!=='string')return;
 const value=data.value;
 switch(data.key){
  case 'kodik_player_time_update':if(typeof value==='number'&&Number.isFinite(value)&&value>=0){window.__yuberaKodikPlayback.time=value;window.__yuberaKodikPlayback.forceSave=false;}break;
  case 'kodik_player_duration_update':if(typeof value==='number'&&Number.isFinite(value)&&value>=0)window.__yuberaKodikPlayback.duration=value;break;
  case 'kodik_player_seek':if(typeof value==='number'&&Number.isFinite(value)&&value>=0){window.__yuberaKodikPlayback.time=value;window.__yuberaKodikPlayback.forceSave=true;}break;
  case 'kodik_player_pause':window.__yuberaKodikPlayback.forceSave=true;break;
  case 'kodik_player_video_started':window.__yuberaKodikPlayback.ended=false;window.__yuberaKodikPlayback.forceSave=false;break;
  case 'kodik_player_video_ended':window.__yuberaKodikPlayback.ended=true;window.__yuberaKodikPlayback.forceSave=true;if(window.__yuberaKodikPlayback.duration>0)window.__yuberaKodikPlayback.time=window.__yuberaKodikPlayback.duration;break;
 }
});
let done=false;f.addEventListener('load',()=>{done=true;e.style.display='none'});f.addEventListener('error',()=>{e.style.display='block'});setTimeout(()=>{if(!done)e.style.display='block'},20000);
</script></body></html>"""
    loadDataWithBaseURL(YuberaEndpoints.SITE_ORIGIN + "/android-player/", wrapper, "text/html", "UTF-8", null)
}
private class FullscreenKodikWebChromeClient(
    private val context: Context,
    private val onFullscreenChanged: (Boolean) -> Unit
) : WebChromeClient() {
    private var fullscreenDialog: Dialog? = null
    private var customViewCallback: CustomViewCallback? = null
    private var originalOrientation: Int? = null

    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
        if (view == null || fullscreenDialog != null) {
            callback?.onCustomViewHidden()
            return
        }

        val activity = context as? android.app.Activity
        originalOrientation = activity?.requestedOrientation
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE

        val dialog = Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        dialog.setContentView(view)
        dialog.window?.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        customViewCallback = callback
        fullscreenDialog = dialog
        dialog.setOnDismissListener {
            fullscreenDialog = null
            restoreOrientation()
            val activeCallback = customViewCallback
            customViewCallback = null
            onFullscreenChanged(false)
            activeCallback?.onCustomViewHidden()
        }
        dialog.show()
        dialog.window?.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
        onFullscreenChanged(true)
    }

    override fun onHideCustomView() = hideCustomView()

    override fun onShowCustomView(view: View?, requestedOrientation: Int, callback: CustomViewCallback?) {
        onShowCustomView(view, callback)
    }

    fun hideCustomView() {
        val dialog = fullscreenDialog ?: return
        fullscreenDialog = null
        dialog.setOnDismissListener(null)
        dialog.dismiss()
        restoreOrientation()
        val callback = customViewCallback
        customViewCallback = null
        onFullscreenChanged(false)
        callback?.onCustomViewHidden()
    }

    private fun restoreOrientation() {
        val activity = context as? android.app.Activity ?: return
        originalOrientation?.let { activity.requestedOrientation = it }
        originalOrientation = null
    }
}
