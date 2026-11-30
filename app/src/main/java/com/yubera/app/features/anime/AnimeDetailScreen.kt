package com.yubera.app.features.anime

import android.annotation.SuppressLint
import android.os.Build
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import com.yubera.app.core.ui.theme.YuberaOnAccent
import com.yubera.app.core.ui.theme.YuberaGold
import com.yubera.app.core.ui.theme.YuberaOverlayStrong
import com.yubera.app.core.ui.theme.YuberaScrim
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.yubera.app.core.catalog.AnimeCatalogItem
import com.yubera.app.core.catalog.AnimeScreenshot
import com.yubera.app.data.anime.AnimeCommentDto
import com.yubera.app.data.anime.AnimeCommentThreadDto
import com.yubera.app.data.anime.AnimeRatingResponse
import com.yubera.app.core.player.KodikLinkPolicy
import com.yubera.app.features.player.KodikEmbedWebView
import com.yubera.app.core.ui.components.YuberaLogo
import com.yubera.app.core.ui.components.yuberaPressScale
import com.yubera.app.core.ui.components.rememberYuberaPressInteractionSource
import com.yubera.app.core.ui.theme.YuberaBackground
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaOnBackground
import com.yubera.app.core.ui.theme.YuberaPrimary
import com.yubera.app.core.ui.theme.YuberaSurface
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
private fun AnimeDetailLoadingPlaceholder() {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
            Box(
                Modifier.width(136.dp).height(194.dp)
                    .clip(RoundedCornerShape(14.dp)).background(YuberaSurface)
            )
            Column(
                Modifier.weight(1f).height(194.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LoadingPlaceholderLine(0.94f, 22.dp)
                LoadingPlaceholderLine(0.72f, 16.dp)
                LoadingPlaceholderLine(0.48f, 14.dp)
                LoadingPlaceholderLine(0.86f, 14.dp)
                LoadingPlaceholderLine(0.66f, 14.dp)
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(26.dp).align(Alignment.End), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = YuberaPrimary, strokeWidth = 2.dp)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(2) {
                Box(Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(14.dp)).background(YuberaSurface))
            }
        }
        repeat(5) { index ->
            Column(verticalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                LoadingPlaceholderLine(0.42f, 18.dp)
                if (index == 0 || index == 2 || index == 3) {
                    LoadingPlaceholderLine(1f, if (index == 0) 86.dp else 56.dp)
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(3) { Box(Modifier.weight(1f).height(112.dp).clip(RoundedCornerShape(12.dp)).background(YuberaSurface)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingPlaceholderLine(widthFraction: Float, height: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier.fillMaxWidth(widthFraction).height(height)
            .clip(RoundedCornerShape(8.dp)).background(YuberaSurface)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimeDetailScreen(
    onBack: () -> Unit,
    onWatchClick: () -> Unit,
    onAnimeClick: (String) -> Unit = {},
    viewModel: AnimeDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val related by viewModel.relatedAnime.collectAsState()
    var expandedDescription by remember { mutableStateOf(false) }
    var descriptionHasOverflow by remember { mutableStateOf(false) }
    var selectedFrame by remember { mutableIntStateOf(-1) }
    var showSubscribeDialog by remember { mutableStateOf(false) }
    var showDeleteDialogFor by remember { mutableStateOf<String?>(null) }
    var commentDraft by remember { mutableStateOf("") }
    var replyDraft by remember { mutableStateOf("") }
    var replyParentId by remember { mutableStateOf<String?>(null) }
    var trailerMode by remember { mutableStateOf(false) }
    var selectedVoiceId by remember { mutableStateOf<String?>(null) }
    var playerVoiceId by remember { mutableStateOf<String?>(null) }
    var playerEpisodeNumber by remember { mutableIntStateOf(1) }
    var voiceMenuExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val backInteraction = rememberYuberaPressInteractionSource()
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp).yuberaPressScale(backInteraction), interactionSource = backInteraction) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = YuberaOnBackground)
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { YuberaLogo(width = 122.dp) }
            Spacer(Modifier.width(44.dp))
        }

        val anime = state.anime
        if (anime == null) {
            if (state.isLoading) {
                AnimeDetailLoadingPlaceholder()
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(state.catalogError ?: "Тайтл не найден в каталоге.", color = YuberaMuted)
                        if (state.catalogError != null) {
                            val retryInteraction = rememberYuberaPressInteractionSource()
                            Button(onClick = viewModel::retryCatalog, modifier = Modifier.yuberaPressScale(retryInteraction), interactionSource = retryInteraction) {
                                Text("Повторить")
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                TitleHero(anime)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    maxItemsInEachRow = if (LocalConfiguration.current.screenWidthDp < 360) 1 else 3,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val favoriteInteraction = rememberYuberaPressInteractionSource()
                    OutlinedButton(
                        onClick = { viewModel.toggleFavorite(!state.isFavorite) },
                        modifier = Modifier.weight(1f).yuberaPressScale(favoriteInteraction),
                        interactionSource = favoriteInteraction,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 12.dp)
                    ) {
                        Text(if (state.isFavorite) "♥ Избранное" else "♡ В избранное", maxLines = 1)
                    }
                    val watchLaterInteraction = rememberYuberaPressInteractionSource()
                    OutlinedButton(
                        onClick = { viewModel.toggleWatchLater(!state.isInWatchLater) },
                        modifier = Modifier.weight(1f).yuberaPressScale(watchLaterInteraction),
                        interactionSource = watchLaterInteraction,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 12.dp)
                    ) {
                        Text(if (state.isInWatchLater) "✓ В списке" else "+ Позже", maxLines = 1)
                    }
                    if (anime.status.contains("ongoing", true) || anime.status.contains("онгоинг", true) || anime.nextEpisodeAt != null) {
                        val subscribeInteraction = rememberYuberaPressInteractionSource()
                        Button(
                            onClick = { selectedVoiceId = state.subscribedVoiceId; viewModel.loadSubscriptionSources(); showSubscribeDialog = true },
                            modifier = Modifier.weight(1f).yuberaPressScale(subscribeInteraction),
                            interactionSource = subscribeInteraction,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (state.isSubscribed) "Подписка" else "Подписаться", maxLines = 1)
                        }
                    }
                }
                RatingSection(anime.rating, state.social.rating, state.social.ratingLoading, state.social.ratingSaving, state.social.ratingError, viewModel::saveRating)

                if (anime.description.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionTitle("Описание")
                        Text(
                            anime.description,
                            color = YuberaOnBackground.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = if (expandedDescription) Int.MAX_VALUE else 5,
                            overflow = TextOverflow.Ellipsis,
                            onTextLayout = { descriptionHasOverflow = it.hasVisualOverflow }
                        )
                        if (descriptionHasOverflow || expandedDescription) {
                            val descriptionInteraction = rememberYuberaPressInteractionSource()
                            TextButton(
                                onClick = { expandedDescription = !expandedDescription },
                                modifier = Modifier.yuberaPressScale(descriptionInteraction),
                                interactionSource = descriptionInteraction
                            ) {
                                Text(if (expandedDescription) "Свернуть" else "Развернуть")
                            }
                        }
                    }
                }

                if (anime.screenshots.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionTitle("Кадры из аниме")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(end = 4.dp)) {
                            items(anime.screenshots.take(10), key = { it.previewUrl + it.originalUrl }) { frame ->
                                AsyncImage(model = frame.previewUrl.ifBlank { frame.originalUrl }, contentDescription = "Кадр из ${anime.title}",
                                    modifier = Modifier.width(230.dp).height(132.dp).clip(RoundedCornerShape(14.dp)).clickable { selectedFrame = anime.screenshots.indexOf(frame) },
                                    contentScale = ContentScale.Crop)
                            }
                        }
                    }
                }

                LaunchedEffect(anime.id, anime.kodikAvailable) {
                    if (anime.kodikAvailable == true) viewModel.loadSubscriptionSources()
                }
                LaunchedEffect(anime.id) {
                    playerVoiceId = null
                    playerEpisodeNumber = 1
                }
                val safeTrailerId = anime.youtubeTrailerId?.takeIf { it.matches(Regex("[A-Za-z0-9_-]{6,20}")) }
                val hasTrailer = safeTrailerId != null
                LaunchedEffect(anime.id, state.availableSources, state.progress) {
                    val selected = chooseAnimeDetailSource(state.availableSources, playerVoiceId, state.progress?.preferredSourceId, state.progress?.episodeNumber)
                    if (selected != null) {
                        if (playerVoiceId == null) {
                            playerVoiceId = selected.id
                            val preferredEpisode = state.progress?.episodeNumber
                            playerEpisodeNumber = selected.episodes.firstOrNull { it.number == preferredEpisode }?.number
                                ?: selected.episodes.firstOrNull()?.number ?: 1
                        } else if (selected.episodes.none { it.number == playerEpisodeNumber }) {
                            playerEpisodeNumber = selected.episodes.firstOrNull()?.number ?: 1
                        }
                    }
                }
                LaunchedEffect(anime.id, playerVoiceId, playerEpisodeNumber, state.availableSources) {
                    playerVoiceId?.let { sourceId -> viewModel.recordEpisodeOpened(sourceId, playerEpisodeNumber) }
                }
                if (anime.kodikAvailable == true || hasTrailer) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle("Видео")
                        if (anime.kodikAvailable == true && hasTrailer) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val watchModeInteraction = rememberYuberaPressInteractionSource()
                                FilterChip(selected = !trailerMode, onClick = { trailerMode = false }, modifier = Modifier.yuberaPressScale(watchModeInteraction), interactionSource = watchModeInteraction, label = { Text("Смотреть аниме") })
                                val trailerModeInteraction = rememberYuberaPressInteractionSource()
                                FilterChip(selected = trailerMode, onClick = { trailerMode = true }, modifier = Modifier.yuberaPressScale(trailerModeInteraction), interactionSource = trailerModeInteraction, label = { Text("Трейлер") })
                            }
                        }
                        if (trailerMode && hasTrailer) {
                            YoutubeTrailer(safeTrailerId.orEmpty())
                        } else if (anime.kodikAvailable == true) {
                            val selectedSource = state.availableSources.firstOrNull { it.id == playerVoiceId }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Озвучка", color = YuberaMuted, style = MaterialTheme.typography.labelMedium)
                                Box(Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { voiceMenuExpanded = true },
                                        enabled = !state.sourcesLoading && state.availableSources.isNotEmpty(),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            selectedSource?.title ?: if (state.sourcesLoading) "Загрузка озвучек…" else "Озвучка недоступна",
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Выбрать озвучку")
                                    }
                                    DropdownMenu(
                                        expanded = voiceMenuExpanded,
                                        onDismissRequest = { voiceMenuExpanded = false }
                                    ) {
                                        state.availableSources.forEach { source ->
                                            DropdownMenuItem(
                                                text = { Text(source.title, maxLines = 1) },
                                                onClick = {
                                                    playerVoiceId = source.id
                                                    playerEpisodeNumber = source.episodes.firstOrNull { it.number == playerEpisodeNumber }?.number
                                                        ?: source.episodes.firstOrNull()?.number ?: 1
                                                    voiceMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                Text("Серия", color = YuberaMuted, style = MaterialTheme.typography.labelMedium)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(end = 4.dp)) {
                                    items(selectedSource?.episodes.orEmpty(), key = { it.number }) { episode ->
                                        val progress = episodeProgressPresentation(state.progress, episode.number)
                                        EpisodeProgressCard(
                                            episodeNumber = episode.number,
                                            selected = playerEpisodeNumber == episode.number,
                                            completed = progress.completed,
                                            progressFraction = progress.fraction,
                                            onClick = { playerEpisodeNumber = episode.number }
                                        )
                                    }
                                }
                                val selectedEpisode = selectedSource?.episodes?.firstOrNull { it.number == playerEpisodeNumber }
                                if (selectedEpisode != null && KodikLinkPolicy.isTrustedHttpsUrl(selectedEpisode.link)) {
                                    KodikEmbedWebView(
                                        url = selectedEpisode.link,
                                        retryNonce = 0,
                                        resumeAtMillis = state.progress?.takeIf {
                                            it.episodeNumber == playerEpisodeNumber &&
                                                it.preferredSourceId == playerVoiceId &&
                                                (it.completedEpisodeNumber ?: 0) < (it.episodeNumber ?: 0)
                                        }?.positionMillis ?: 0L,
                                        modifier = Modifier.fillMaxWidth().height(250.dp),
                                        onFullscreenChanged = {},
                                        onPlaybackSnapshot = { snapshot ->
                                            playerVoiceId?.let { sourceId ->
                                                viewModel.recordPlaybackSnapshot(sourceId, playerEpisodeNumber, snapshot)
                                            }
                                        }
                                    )
                                } else {
                                    Card(colors = CardDefaults.cardColors(containerColor = YuberaSurface), shape = RoundedCornerShape(14.dp)) {
                                        Text(
                                            if (state.sourcesLoading) "Загружаем доступные озвучки и серии…" else "Для выбранной озвучки нет доступных серий.",
                                            color = YuberaMuted,
                                            modifier = Modifier.fillMaxWidth().padding(18.dp)
                                        )
                                    }
                                }
                            }
                        } else if (hasTrailer) {
                            YoutubeTrailer(anime.youtubeTrailerId.orEmpty())
                        }
                    }
                }

                if (related.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionTitle("Похожие тайтлы")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(end = 4.dp)) {
                            items(related, key = AnimeCatalogItem::id) { item -> RelatedAnimeCard(item, onClick = { onAnimeClick(item.id) }) }
                        }
                    }
                }
                CommentsSection(
                    comments = state.social.comments,
                    totalCount = state.social.commentsCount,
                    loading = state.social.commentsLoading,
                    hasMore = state.social.commentsHasMore,
                    error = state.social.commentError,
                    viewerId = state.social.viewer,
                    hasSession = state.social.hasLocalSession,
                    submitting = state.social.commentsSubmitting,
                    repliesLoadingFor = state.social.repliesLoadingFor,
                    draft = commentDraft,
                    replyDraft = replyDraft,
                    replyParentId = replyParentId,
                    onDraftChange = { commentDraft = it.take(1000) },
                    onReplyDraftChange = { replyDraft = it.take(1000) },
                    onSend = { viewModel.addComment(commentDraft); commentDraft = "" },
                    onReply = { parentId -> viewModel.replyTo(parentId, replyDraft); replyDraft = ""; replyParentId = null },
                    onReplyClick = { parentId -> replyParentId = parentId; replyDraft = "" },
                    onCancelReply = { replyParentId = null; replyDraft = "" },
                    onLikeRoot = viewModel::toggleRootLike,
                    onLikeReply = viewModel::toggleCommentLike,
                    onDelete = { showDeleteDialogFor = it },
                    onLoadMore = viewModel::loadMoreComments,
                    onLoadMoreReplies = viewModel::loadMoreReplies,
                    onRetry = viewModel::retryComments,
                    onClearError = viewModel::clearCommentError
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (selectedFrame >= 0) state.anime?.let { loadedAnime -> FrameViewer(loadedAnime.screenshots, selectedFrame) { selectedFrame = -1 } }

    LaunchedEffect(showSubscribeDialog, state.availableSources, state.subscribedVoiceId) {
        if (showSubscribeDialog && selectedVoiceId == null) {
            selectedVoiceId = state.subscribedVoiceId?.takeIf { id -> state.availableSources.any { it.id == id } }
                ?: state.availableSources.firstOrNull()?.id
        }
    }

    if (showSubscribeDialog) {
        AlertDialog(onDismissRequest = { showSubscribeDialog = false }, title = { Text("Подписка на серии") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.sourcesLoading) CircularProgressIndicator(color = YuberaPrimary)
                    else if (state.availableSources.isEmpty()) Text("Не удалось получить доступные озвучки. Подписку пока нельзя оформить.")
                    else {
                        Text("Выберите озвучку, за выходом серий которой нужно следить.")
                        state.availableSources.forEach { source ->
                            val voiceInteraction = rememberYuberaPressInteractionSource()
                            FilterChip(selected = selectedVoiceId == source.id, onClick = { selectedVoiceId = source.id }, modifier = Modifier.yuberaPressScale(voiceInteraction), interactionSource = voiceInteraction, label = { Text(source.title) })
                        }
                    }
                }
            },
            confirmButton = {
                val confirmSubInteraction = rememberYuberaPressInteractionSource()
                TextButton(
                    enabled = !state.sourcesLoading && selectedVoiceId != null && state.availableSources.any { it.id == selectedVoiceId },
                    onClick = { viewModel.toggleSubscription(true, selectedVoiceId); showSubscribeDialog = false },
                    modifier = Modifier.yuberaPressScale(confirmSubInteraction), interactionSource = confirmSubInteraction
                ) { Text(if (state.isSubscribed) "Сохранить" else "Подписаться") }
            },
            dismissButton = {
                Row {
                    if (state.isSubscribed) {
                        val unsubscribeInteraction = rememberYuberaPressInteractionSource()
                        TextButton(
                            onClick = { viewModel.toggleSubscription(false); showSubscribeDialog = false },
                            modifier = Modifier.yuberaPressScale(unsubscribeInteraction), interactionSource = unsubscribeInteraction
                        ) { Text("Отписаться") }
                    }
                    val dismissSubInteraction = rememberYuberaPressInteractionSource()
                    TextButton(onClick = { showSubscribeDialog = false }, modifier = Modifier.yuberaPressScale(dismissSubInteraction), interactionSource = dismissSubInteraction) { Text("Отмена") }
                }
            }
        )
    }

    showDeleteDialogFor?.let { id ->
        AlertDialog(onDismissRequest = { showDeleteDialogFor = null }, title = { Text("Удалить комментарий?") },
            text = { Text("Комментарий будет удалён из обсуждения YUBERA.") },
            confirmButton = { val deleteConfirmInteraction = rememberYuberaPressInteractionSource(); TextButton(onClick = { viewModel.deleteComment(id); showDeleteDialogFor = null }, modifier = Modifier.yuberaPressScale(deleteConfirmInteraction), interactionSource = deleteConfirmInteraction) { Text("Удалить") } },
            dismissButton = { val deleteDismissInteraction = rememberYuberaPressInteractionSource(); TextButton(onClick = { showDeleteDialogFor = null }, modifier = Modifier.yuberaPressScale(deleteDismissInteraction), interactionSource = deleteDismissInteraction) { Text("Отмена") } })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TitleHero(anime: AnimeCatalogItem) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
        Box {
            AsyncImage(model = anime.posterUrl, contentDescription = "Постер ${anime.title}", modifier = Modifier.width(142.dp).height(205.dp).clip(RoundedCornerShape(16.dp)), contentScale = ContentScale.Crop)
            anime.rating?.let { Surface(color = YuberaBackground.copy(alpha = 0.92f), shape = RoundedCornerShape(8.dp), modifier = Modifier.align(Alignment.TopStart).padding(7.dp)) {
                Text("★ %.1f".format(it), color = YuberaPrimary, modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium)
            } }
            anime.ageRating?.takeIf(String::isNotBlank)?.let { Surface(color = YuberaBackground.copy(alpha = 0.92f), shape = RoundedCornerShape(7.dp), modifier = Modifier.align(Alignment.BottomEnd).padding(7.dp)) {
                Text(it, color = YuberaOnBackground, modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
            } }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(anime.title, color = YuberaOnBackground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            anime.originalTitle.takeIf(String::isNotBlank)?.let { Text(it, color = YuberaMuted, style = MaterialTheme.typography.bodySmall) }
            anime.englishTitle?.takeIf(String::isNotBlank)?.let { Text(it, color = YuberaMuted, style = MaterialTheme.typography.bodySmall) }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOfNotNull(
                    anime.status.takeIf(String::isNotBlank),
                    anime.kind?.takeIf(String::isNotBlank),
                    anime.year.takeIf { it > 0 }?.toString(),
                    anime.episodes.takeIf { it > 0 }?.let { "${it} сер." },
                    anime.episodesAired?.takeIf { it > 0 }?.let { "Вышло ${it}" }
                ).forEach { MetaPill(it) }
                anime.genres.forEach { MetaPill(it) }
            }
        }
    }
}

@Composable
private fun EpisodeProgressCard(
    episodeNumber: Int,
    selected: Boolean,
    completed: Boolean,
    progressFraction: Float,
    onClick: () -> Unit
) {
    val interaction = rememberYuberaPressInteractionSource()
    Card(
        onClick = onClick,
        modifier = Modifier.width(64.dp).height(68.dp).yuberaPressScale(interaction),
        interactionSource = interaction,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (selected) YuberaSurface else YuberaSurface.copy(alpha = 0.7f)),
        border = BorderStroke(1.dp, if (selected) YuberaPrimary else YuberaSurface.copy(alpha = 0.45f))
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 8.dp), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (completed) "✓" else episodeNumber.toString(), color = if (completed || selected) YuberaPrimary else YuberaOnBackground, fontWeight = FontWeight.SemiBold)
            LinearProgressIndicator(progress = { progressFraction.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(3.dp), color = YuberaPrimary, trackColor = YuberaSurface.copy(alpha = 0.65f))
        }
    }
}

@Composable
private fun MetaPill(text: String) { Surface(color = YuberaSurface, shape = RoundedCornerShape(8.dp)) {
    Text(text, color = YuberaMuted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
} }

@Composable
private fun RatingSection(
    catalogueRating: Double?,
    rating: AnimeRatingResponse,
    loading: Boolean,
    saving: Boolean,
    error: String?,
    onRate: (Int) -> Unit
) {
    val displayedRating = rating.averageRating ?: catalogueRating
    Card(colors = CardDefaults.cardColors(containerColor = YuberaSurface), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle("Оценка пользователей")
                displayedRating?.let { Text("★ %.1f".format(it), color = YuberaPrimary, fontWeight = FontWeight.Bold) }
            }
            Text(if (rating.voteCount > 0) "Оценок YUBERA: ${rating.voteCount}" else "Пока нет оценок YUBERA. Будьте первым.", color = YuberaMuted, style = MaterialTheme.typography.bodySmall)
            Text(if (rating.authenticated) "Ваша оценка:" else "Войдите через Telegram, чтобы оценивать аниме.", color = YuberaMuted, style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                (1..10).forEach { value ->
                    val ratingInteraction = rememberYuberaPressInteractionSource()
                    IconButton(onClick = { onRate(value) }, enabled = rating.authenticated && !loading && !saving, modifier = Modifier.size(34.dp).yuberaPressScale(ratingInteraction), interactionSource = ratingInteraction) {
                        Icon(Icons.Default.Star, contentDescription = "Оценка ${value} из 10", tint = if (value <= (rating.myRating ?: 0)) YuberaPrimary else YuberaMuted.copy(alpha = 0.45f))
                    }
                }
                if (saving || (loading && rating.myRating == null)) CircularProgressIndicator(color = YuberaPrimary, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            }
            rating.myRating?.let { Text("Вы поставили ${it}/10", color = YuberaPrimary, style = MaterialTheme.typography.labelMedium) }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, color = YuberaOnBackground, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun RelatedAnimeCard(anime: AnimeCatalogItem, onClick: () -> Unit) {
    val interaction = rememberYuberaPressInteractionSource()
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = YuberaSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.width(146.dp).yuberaPressScale(interaction),
        interactionSource = interaction
    ) {
        Box(Modifier.fillMaxWidth().height(206.dp).clip(RoundedCornerShape(12.dp))) {
            AsyncImage(
                model = anime.posterUrl,
                contentDescription = anime.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, YuberaScrim))))
            anime.rating?.let {
                Surface(
                    color = YuberaOverlayStrong,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                ) { Text("★ %.1f".format(it), color = YuberaGold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) }
            }
            anime.ageRating?.takeIf(String::isNotBlank)?.let {
                Surface(
                    color = YuberaOverlayStrong,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                ) { Text(it, color = YuberaOnAccent, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) }
            }
            Text(
                anime.title,
                color = YuberaOnAccent,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(8.dp)
            )
        }
    }
}

@Composable
private fun CommentsSection(
    comments: List<AnimeCommentThreadDto>,
    totalCount: Int,
    loading: Boolean,
    hasMore: Boolean,
    error: String?,
    viewerId: String?,
    hasSession: Boolean,
    submitting: Boolean,
    repliesLoadingFor: String?,
    draft: String,
    replyDraft: String,
    replyParentId: String?,
    onDraftChange: (String) -> Unit,
    onReplyDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onReply: (String) -> Unit,
    onReplyClick: (String) -> Unit,
    onCancelReply: () -> Unit,
    onLikeRoot: (AnimeCommentThreadDto) -> Unit,
    onLikeReply: (AnimeCommentDto) -> Unit,
    onDelete: (String) -> Unit,
    onLoadMore: () -> Unit,
    onLoadMoreReplies: (String) -> Unit,
    onRetry: () -> Unit,
    onClearError: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle("Комментарии")
            Text(totalCount.toString(), color = YuberaMuted, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.weight(1f))
            val retryInteraction = rememberYuberaPressInteractionSource()
            TextButton(onClick = onRetry, enabled = !loading, modifier = Modifier.yuberaPressScale(retryInteraction), interactionSource = retryInteraction) { Text("Обновить") }
        }
        if (!hasSession) {
            Text("Читать обсуждение можно без входа. Войдите через Telegram, чтобы писать комментарии и ставить лайки.", color = YuberaMuted, style = MaterialTheme.typography.bodySmall)
        }
        OutlinedTextField(
            value = draft,
            onValueChange = onDraftChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            placeholder = { Text("Написать комментарий…") },
            supportingText = { Text(if (hasSession) "${draft.length}/1000" else "Войдите через Telegram, чтобы отправить комментарий.") },
            maxLines = 4,
            enabled = hasSession && !submitting,
            trailingIcon = {
                val sendInteraction = rememberYuberaPressInteractionSource()
                IconButton(onClick = onSend, enabled = hasSession && draft.isNotBlank() && !submitting, modifier = Modifier.yuberaPressScale(sendInteraction), interactionSource = sendInteraction) {
                    Icon(Icons.Default.Send, contentDescription = "Опубликовать комментарий", tint = YuberaPrimary)
                }
            }
        )
        error?.let {
            Card(colors = CardDefaults.cardColors(containerColor = YuberaSurface), shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    val clearErrorInteraction = rememberYuberaPressInteractionSource()
                    TextButton(onClick = onClearError, modifier = Modifier.yuberaPressScale(clearErrorInteraction), interactionSource = clearErrorInteraction) { Text("Закрыть") }
                }
            }
        }
        if (loading && comments.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(18.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = YuberaPrimary)
            }
        } else if (comments.isEmpty()) {
            Text("Пока нет комментариев. Будьте первым.", color = YuberaMuted)
        }
        comments.forEach { root ->
            Card(colors = CardDefaults.cardColors(containerColor = YuberaSurface), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CommentHeader(root.authorName, root.createdAt, root.avatarUrl, root.authorId != null && root.authorId == viewerId) { onDelete(root.id) }
                    Text(if (root.deleted) "Комментарий удалён" else root.body, color = if (root.deleted) YuberaMuted else YuberaOnBackground, style = MaterialTheme.typography.bodyMedium)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        val rootLikeInteraction = rememberYuberaPressInteractionSource()
                        IconButton(onClick = { onLikeRoot(root) }, enabled = hasSession && !root.deleted, modifier = Modifier.size(32.dp).yuberaPressScale(rootLikeInteraction), interactionSource = rootLikeInteraction) {
                            Icon(if (root.liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Нравится", tint = if (root.liked) YuberaPrimary else YuberaMuted)
                        }
                        Text(root.likeCount.toString(), color = YuberaMuted, style = MaterialTheme.typography.labelMedium)
                        if (hasSession && !root.deleted) { val rootReplyInteraction = rememberYuberaPressInteractionSource(); TextButton(onClick = { onReplyClick(root.id) }, modifier = Modifier.yuberaPressScale(rootReplyInteraction), interactionSource = rootReplyInteraction) { Text("Ответить") } }
                        if (root.replyCount > 0) Text("${root.replyCount} ответов", color = YuberaMuted, style = MaterialTheme.typography.labelSmall)
                    }
                    root.replies.forEach { reply ->
                        Row(Modifier.fillMaxWidth().padding(start = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.width(2.dp).height(58.dp).background(YuberaMuted.copy(alpha = 0.35f), RoundedCornerShape(2.dp)))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                CommentHeader(reply.authorName, reply.createdAt, reply.avatarUrl, reply.authorId != null && reply.authorId == viewerId) { onDelete(reply.id) }
                                if (!reply.replyToName.isNullOrBlank()) Text("Ответ для ${reply.replyToName}", color = YuberaPrimary, style = MaterialTheme.typography.labelSmall)
                                Text(if (reply.deleted) "Комментарий удалён" else reply.body, color = if (reply.deleted) YuberaMuted else YuberaOnBackground, style = MaterialTheme.typography.bodySmall)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val replyLikeInteraction = rememberYuberaPressInteractionSource()
                                    IconButton(onClick = { onLikeReply(reply) }, enabled = hasSession && !reply.deleted, modifier = Modifier.size(30.dp).yuberaPressScale(replyLikeInteraction), interactionSource = replyLikeInteraction) {
                                        Icon(if (reply.liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Нравится", tint = if (reply.liked) YuberaPrimary else YuberaMuted, modifier = Modifier.size(17.dp))
                                    }
                                    Text(reply.likeCount.toString(), color = YuberaMuted, style = MaterialTheme.typography.labelSmall)
                                    if (hasSession && !reply.deleted) { val replyTextInteraction = rememberYuberaPressInteractionSource(); TextButton(onClick = { onReplyClick(reply.id) }, modifier = Modifier.yuberaPressScale(replyTextInteraction), interactionSource = replyTextInteraction) { Text("Ответить") } }
                                }
                            }
                        }
                    }
                    if (root.hasMoreReplies) {
                        val loadRepliesInteraction = rememberYuberaPressInteractionSource()
                        TextButton(onClick = { onLoadMoreReplies(root.id) }, enabled = repliesLoadingFor != root.id, modifier = Modifier.yuberaPressScale(loadRepliesInteraction), interactionSource = loadRepliesInteraction) {
                            if (repliesLoadingFor == root.id) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            else Text("Показать ещё ответы")
                        }
                    }
                    if (replyParentId == root.id || root.replies.any { it.id == replyParentId }) {
                        OutlinedTextField(
                            value = replyDraft,
                            onValueChange = onReplyDraftChange,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Написать ответ…") },
                            maxLines = 3,
                            enabled = !submitting,
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val cancelReplyInteraction = rememberYuberaPressInteractionSource()
                                    TextButton(onClick = onCancelReply, modifier = Modifier.yuberaPressScale(cancelReplyInteraction), interactionSource = cancelReplyInteraction) { Text("Отмена") }
                                    val sendReplyInteraction = rememberYuberaPressInteractionSource()
                                    IconButton(onClick = { onReply(replyParentId ?: root.id) }, enabled = replyDraft.isNotBlank() && !submitting, modifier = Modifier.yuberaPressScale(sendReplyInteraction), interactionSource = sendReplyInteraction) {
                                        Icon(Icons.Default.Send, contentDescription = "Отправить ответ", tint = YuberaPrimary)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
        if (hasMore) {
            val loadCommentsInteraction = rememberYuberaPressInteractionSource()
            Button(onClick = onLoadMore, enabled = !loading, modifier = Modifier.fillMaxWidth().yuberaPressScale(loadCommentsInteraction), interactionSource = loadCommentsInteraction) {
                if (loading) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Показать ещё комментарии")
            }
        }
    }
}

@Composable
private fun CommentHeader(author: String, createdAt: String, avatarUrl: String?, isOwn: Boolean, onDelete: () -> Unit) {
    var actionsExpanded by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!avatarUrl.isNullOrBlank() && avatarUrl.startsWith("https://")) {
            AsyncImage(model = avatarUrl, contentDescription = "Аватар ${author.ifBlank { "пользователя" }}", modifier = Modifier.size(32.dp).clip(RoundedCornerShape(50)), contentScale = ContentScale.Crop)
        } else {
            Box(Modifier.size(32.dp).clip(RoundedCornerShape(50)).background(YuberaSurface), contentAlignment = Alignment.Center) { Text(author.take(1).ifBlank { "?" }, color = YuberaMuted) }
        }
        Text(author.ifBlank { "Пользователь YUBERA" }, color = YuberaOnBackground, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(formatCommentDate(createdAt), color = YuberaMuted, style = MaterialTheme.typography.labelSmall)
        if (isOwn) {
            IconButton(
                onClick = { actionsExpanded = true },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Default.MoreVert, contentDescription = "Действия комментария", tint = YuberaMuted, modifier = Modifier.size(18.dp))
            }
            DropdownMenu(expanded = actionsExpanded, onDismissRequest = { actionsExpanded = false }) {
                DropdownMenuItem(
                    text = { Text("Удалить комментарий") },
                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                    onClick = { actionsExpanded = false; onDelete() }
                )
            }
        }
    }
}

private fun formatCommentDate(value: String): String =
    runCatching {
        DateTimeFormatter.ofPattern("dd.MM.yyyy").format(Instant.parse(value).atZone(ZoneId.systemDefault()))
    }.getOrDefault("")

@Composable
private fun FrameViewer(frames: List<AnimeScreenshot>, initialIndex: Int, onClose: () -> Unit) {
    var index by remember(frames, initialIndex) { mutableIntStateOf(initialIndex.coerceIn(frames.indices)) }
    Dialog(onDismissRequest = onClose) {
        Surface(color = YuberaBackground, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().fillMaxHeight(0.92f)) {
            Column(modifier = Modifier.fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Кадр ${index + 1} из ${frames.size}", color = YuberaOnBackground, modifier = Modifier.weight(1f))
                    val closeFrameInteraction = rememberYuberaPressInteractionSource()
                    IconButton(onClick = onClose, modifier = Modifier.yuberaPressScale(closeFrameInteraction), interactionSource = closeFrameInteraction) { Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = YuberaOnBackground) }
                }
                AsyncImage(model = frames[index].originalUrl.ifBlank { frames[index].previewUrl }, contentDescription = null, modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 4.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Fit)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val prevFrameInteraction = rememberYuberaPressInteractionSource()
                    TextButton(onClick = { index = (index - 1).coerceAtLeast(0) }, enabled = index > 0, modifier = Modifier.yuberaPressScale(prevFrameInteraction), interactionSource = prevFrameInteraction) { Text("←") }
                    val nextFrameInteraction = rememberYuberaPressInteractionSource()
                    TextButton(onClick = { index = (index + 1).coerceAtMost(frames.lastIndex) }, enabled = index < frames.lastIndex, modifier = Modifier.yuberaPressScale(nextFrameInteraction), interactionSource = nextFrameInteraction) { Text("→") }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YoutubeTrailer(videoId: String) {
    val embedUrl = "https://www.youtube-nocookie.com/embed/${videoId}?playsinline=1&rel=0"
    AndroidView(modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(14.dp)),
        factory = { context -> WebView(context).apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = false
                allowFileAccess = false
                allowContentAccess = false
                javaScriptCanOpenWindowsAutomatically = false
                setSupportMultipleWindows(false)
                mediaPlaybackRequiresUserGesture = true
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) safeBrowsingEnabled = true
            }
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest): Boolean =
                    !isAllowedYoutubeTrailerUrl(request.url.toString())

                @Suppress("DEPRECATION")
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean =
                    !isAllowedYoutubeTrailerUrl(url.orEmpty())
            }
            loadUrl(embedUrl)
        } },
        update = { view -> if (view.url.isNullOrBlank()) view.loadUrl(embedUrl) },
        onRelease = { view -> view.stopLoading(); view.loadUrl("about:blank"); view.destroy() })
}

private fun isAllowedYoutubeTrailerUrl(value: String): Boolean =
    runCatching {
        val uri = android.net.Uri.parse(value)
        uri.scheme == "https" &&
            uri.host?.lowercase()?.let { it in setOf("youtube-nocookie.com", "www.youtube-nocookie.com", "youtube.com", "www.youtube.com") } == true &&
            uri.path?.startsWith("/embed/") == true
    }.getOrDefault(false)

