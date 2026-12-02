package com.yubera.app.features.my

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.yubera.app.core.catalog.AnimeCatalogItem
import com.yubera.app.core.ui.components.YuberaLogo
import com.yubera.app.core.ui.components.yuberaPressScale
import com.yubera.app.core.ui.components.rememberYuberaPressInteractionSource
import com.yubera.app.core.ui.components.rememberSystemAnimationsEnabled
import com.yubera.app.core.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlin.math.abs

@Composable
fun MyScreen(
    onAnimeClick: (String) -> Unit,
    onOpenSection: (String) -> Unit = {},
    section: String? = null,
    onNotificationsClick: () -> Unit = {},
    resetKey: Int = 0,
    viewModel: MyViewModel = hiltViewModel()
) {
    val s by viewModel.uiState.collectAsState()
    var centerIndex by rememberSaveable { mutableIntStateOf(0) }
    val pageListState = rememberLazyListState()
    LaunchedEffect(resetKey, section) { if (section == null) { pageListState.scrollToItem(0); centerIndex = 0 } }
    val rows = when (section) { "watch-later" -> s.watchLater; "history" -> s.history; "subscriptions" -> s.subscriptions; else -> emptyList() }
    val sectionTitle = when (section) { "watch-later" -> "Смотреть позже"; "history" -> "История просмотра"; "subscriptions" -> "Подписки"; else -> "Моё" }
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp).height(42.dp)) {
            YuberaLogo(Modifier.align(Alignment.Center), 124.dp)
            Box(Modifier.align(Alignment.CenterEnd)) {
                val myNotificationsInteraction = rememberYuberaPressInteractionSource()
                IconButton(onNotificationsClick, modifier = Modifier.size(42.dp).yuberaPressScale(myNotificationsInteraction), interactionSource = myNotificationsInteraction) { Icon(Icons.Default.Notifications, "Уведомления", tint = YuberaOnBackground) }
                if (s.unreadNotificationCount > 0) Box(Modifier.align(Alignment.TopEnd).padding(top = 5.dp, end = 5.dp).size(8.dp).background(YuberaRed, CircleShape))
            }
        }
        if (section != null) {
            Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                val backInteraction = rememberYuberaPressInteractionSource()
                TextButton({ onOpenSection("") }, modifier = Modifier.yuberaPressScale(backInteraction), interactionSource = backInteraction) { Text("‹ Моё") }
                Text(sectionTitle, color = YuberaOnBackground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            if (rows.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) { if (s.isCatalogLoading) CircularProgressIndicator(color = YuberaPrimary) else Text(s.catalogError ?: "Здесь пока нет тайтлов.", color = YuberaMuted); if (!s.isCatalogLoading && s.catalogError != null) { val retryInteraction = rememberYuberaPressInteractionSource(); Button(onClick = viewModel::refreshCatalog, modifier = Modifier.yuberaPressScale(retryInteraction), interactionSource = retryInteraction) { Text("Повторить") } } } }
            else LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(rows, key = { it.anime.id }) { row -> MyAnimeCard(row) { onAnimeClick(row.anime.id) } }
            }
        } else {
            LazyColumn(state = pageListState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item { Text("Моё", Modifier.padding(horizontal = 18.dp), color = YuberaOnBackground, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
                if (s.catalogError != null) item { Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) { Text(s.catalogError.orEmpty(), color = YuberaMuted, modifier = Modifier.weight(1f)); val retryInteraction = rememberYuberaPressInteractionSource(); TextButton(onClick = viewModel::refreshCatalog, modifier = Modifier.yuberaPressScale(retryInteraction), interactionSource = retryInteraction) { Text("Повторить") } } }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Favorite, null, tint = YuberaPrimary)
                            Text("Избранное", color = YuberaOnBackground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        if (s.isCatalogLoading && s.favorites.isEmpty()) MyFavoriteSkeleton()
                        else if (s.favorites.isEmpty()) Card(Modifier.fillMaxWidth().padding(horizontal = 18.dp), colors = CardDefaults.cardColors(containerColor = YuberaSurface)) {
                            Column(Modifier.padding(18.dp)) { Text("Избранное пока пусто", color = YuberaOnBackground, fontWeight = FontWeight.SemiBold); Text("Добавляйте тайтлы с помощью сердечка на странице аниме.", color = YuberaMuted) }
                        } else Carousel(s.favorites, centerIndex.coerceIn(0, s.favorites.lastIndex), { centerIndex = it }, onAnimeClick, viewModel::removeFavorite)
                    }
                }
                item { Tile(Icons.Default.Bookmark, "Смотреть позже", "Тайтлы, которые вы отложили") { onOpenSection("watch-later") } }
                item { Tile(Icons.Default.Notifications, "Подписки", "Тайтлы, за которыми вы следите") { onOpenSection("subscriptions") } }
                item { Tile(Icons.Default.History, "История просмотра", "Ранее просмотренные тайтлы") { onOpenSection("history") } }
            }
        }
    }
}

@Composable
private fun Carousel(fav: List<MyLibraryItem>, initial: Int, onCenter: (Int) -> Unit, onOpen: (String) -> Unit, onRemove: (String) -> Unit) {
    val motionAllowed = rememberSystemAnimationsEnabled()
    val scope = rememberCoroutineScope()
    var pendingNavigation by remember { mutableStateOf<Job?>(null) }
    var center by rememberSaveable { mutableIntStateOf(initial) }
    var drag by remember { mutableFloatStateOf(0f) }
    val n = fav.size
    LaunchedEffect(n, initial, fav.map { it.anime.id }) { center = if (n == 0) 0 else initial.coerceIn(0, n - 1) }
    val offsets = favoriteCarouselOffsets(n)
    val cards = offsets.mapNotNull { offset -> if (n == 0) null else { val index = ((center + offset) % n + n) % n; Triple(index, offset, fav[index]) } }
    Box(
        Modifier.fillMaxWidth().height(350.dp).pointerInput(n) {
            detectHorizontalDragGestures(
                onDragStart = { pendingNavigation?.cancel(); pendingNavigation = null; drag = 0f },
                onHorizontalDrag = { change, delta -> change.consume(); drag += delta },
                onDragEnd = { if (abs(drag) > 72 && n > 1) { center = (center + (if (drag < 0) 1 else -1) + n) % n; onCenter(center) }; drag = 0f },
                onDragCancel = { pendingNavigation?.cancel(); pendingNavigation = null; drag = 0f }
            )
        },
        contentAlignment = Alignment.Center
    ) {
        cards.forEach { (index, offset, item) ->
            val visualOffset = offset + (drag / 120f).coerceIn(-0.9f, 0.9f)
            val visual = favoriteCarouselVisual(visualOffset, motionAllowed)
            val springSpec = androidx.compose.animation.core.spring<Float>(
                dampingRatio = androidx.compose.animation.core.Spring.DampingRatioNoBouncy,
                stiffness = androidx.compose.animation.core.Spring.StiffnessLow
            )
            val scale by animateFloatAsState(visual.scale, springSpec, label = "carousel-scale")
            val rotation by animateFloatAsState(visual.rotation, springSpec, label = "carousel-rotation")
            val blur by animateFloatAsState(visual.blur, springSpec, label = "carousel-blur")
            val alpha by animateFloatAsState(visual.alpha, springSpec, label = "carousel-alpha")
            val animatedTranslationX by animateFloatAsState(visual.translationXdp, springSpec, label = "carousel-translation")
            val animatedTranslationY by animateFloatAsState(visual.translationYdp, springSpec, label = "carousel-vertical-translation")
            val targetCardWidth = (174f - abs(visualOffset) * 39f).coerceAtLeast(96f).dp
            val cardWidth by animateDpAsState(
                targetCardWidth,
                androidx.compose.animation.core.spring(
                    dampingRatio = androidx.compose.animation.core.Spring.DampingRatioNoBouncy,
                    stiffness = androidx.compose.animation.core.Spring.StiffnessLow
                ),
                label = "carousel-card-width"
            )
            Poster(
                item.anime,
                Modifier.width(cardWidth).height(cardWidth * 1.5f).graphicsLayer {
                    this.translationX = animatedTranslationX.dp.toPx()
                    translationY = animatedTranslationY.dp.toPx()
                    scaleX = scale; scaleY = scale; rotationY = rotation; cameraDistance = 24 * density; this.alpha = alpha
                }.blur(blur.dp).zIndex(-abs(visualOffset).toFloat()),
                offset == 0,
                click = {
                    if (offset == 0) { pendingNavigation?.cancel(); pendingNavigation = null; onOpen(item.anime.id) }
                    else {
                        pendingNavigation?.cancel()
                        val selectedAnimeId = item.anime.id
                        center = index
                        onCenter(index)
                        pendingNavigation = scope.launch {
                            delay(420L)
                            if (center == index && fav.getOrNull(center)?.anime?.id == selectedAnimeId) {
                                onOpen(selectedAnimeId)
                            }
                        }
                    }
                },
                remove = {
                    pendingNavigation?.cancel(); pendingNavigation = null
                    val removedIndex = fav.indexOfFirst { it.anime.id == item.anime.id }
                    if (removedIndex >= 0) {
                        val next = centerIndexAfterFavoriteRemoval(center, removedIndex, fav.size)
                        center = next
                        onCenter(next)
                    }
                    onRemove(item.anime.id)
                }
            )
        }
    }
}

@Composable
private fun Poster(a: AnimeCatalogItem, modifier: Modifier, central: Boolean, click: () -> Unit, remove: () -> Unit) {
    val interaction = rememberYuberaPressInteractionSource()
    Card(onClick = click, modifier = modifier.yuberaPressScale(interaction), interactionSource = interaction, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = YuberaSurface), border = BorderStroke(1.dp, YuberaBorder), elevation = CardDefaults.cardElevation(if (central) 8.dp else 2.dp)) {
        Box(Modifier.fillMaxSize()) {
            if (!a.posterUrl.isNullOrBlank()) AsyncImage(a.posterUrl, "Постер: ${a.title}", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else Box(Modifier.fillMaxSize().background(YuberaSurfaceElevated), contentAlignment = Alignment.Center) { Text(a.title.take(1), color = YuberaPrimary, style = MaterialTheme.typography.displayLarge) }
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, YuberaScrim))))
            Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) { a.rating?.let { Badge("★ %.1f".format(it), YuberaGold) }; a.ageRating?.takeIf(String::isNotBlank)?.let { Badge(it, YuberaOnAccent) } }
            Column(Modifier.align(Alignment.BottomStart).padding(start = 12.dp, end = 48.dp, bottom = 12.dp)) {
                Text(a.title, color = YuberaOnAccent, fontWeight = FontWeight.Bold, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            val removeInteraction = rememberYuberaPressInteractionSource()
            IconButton(remove, Modifier.align(Alignment.BottomEnd).padding(8.dp).size(38.dp).background(YuberaOverlay, RoundedCornerShape(50)).yuberaPressScale(removeInteraction), interactionSource = removeInteraction) { Icon(Icons.Default.Favorite, "Удалить из избранного", tint = YuberaRed) }
        }
    }
}

@Composable private fun Badge(text: String, color: Color) { Box(Modifier.clip(RoundedCornerShape(7.dp)).background(YuberaOverlayStrong).padding(horizontal = 7.dp, vertical = 4.dp)) { Text(text, color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold) } }

@Composable
private fun Tile(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    val interaction = rememberYuberaPressInteractionSource()
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).yuberaPressScale(interaction), interactionSource = interaction, colors = CardDefaults.cardColors(containerColor = YuberaSurface), shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, YuberaBorder)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, contentDescription = null, tint = YuberaPrimary, modifier = Modifier.size(28.dp))
            Column(Modifier.weight(1f)) { Text(title, color = YuberaOnBackground, fontWeight = FontWeight.Bold); Text(subtitle, color = YuberaMuted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = YuberaMuted)
        }
    }
}

internal data class FavoriteCarouselVisual(
    val scale: Float,
    val rotation: Float,
    val blur: Float,
    val alpha: Float,
    val translationXdp: Float,
    val translationYdp: Float
)

internal fun favoriteCarouselVisual(visualOffset: Float, motionAllowed: Boolean): FavoriteCarouselVisual {
    val depth = abs(visualOffset)
    val boundedDepth = depth.coerceAtMost(3f)
    return FavoriteCarouselVisual(
        scale = (1f - boundedDepth * .14f).coerceIn(.58f, 1f),
        rotation = visualOffset * if (motionAllowed) -16f else -2f,
        blur = if (motionAllowed) (depth * 1.6f).coerceIn(0f, 4f) else 0f,
        alpha = (1f - depth * .22f).coerceIn(.24f, 1f),
        translationXdp = visualOffset * 108f,
        translationYdp = (1f - kotlin.math.cos(visualOffset * .48f)) * 18f
    )
}

internal fun centerIndexAfterFavoriteRemoval(centerIndex: Int, removedIndex: Int, itemCount: Int): Int {
    if (itemCount <= 1 || removedIndex !in 0 until itemCount) return 0
    val center = centerIndex.coerceIn(0, itemCount - 1)
    return when {
        removedIndex == center -> if (center >= itemCount - 1) 0 else center
        removedIndex < center -> center - 1
        else -> center
    }.coerceIn(0, itemCount - 2)
}

internal fun favoriteCarouselOffsets(itemCount: Int): List<Int> = when {
    itemCount <= 0 -> emptyList()
    itemCount == 1 -> listOf(0)
    itemCount == 2 -> listOf(0, 1)
    itemCount <= 4 -> listOf(-1, 0, 1)
    else -> listOf(-2, -1, 0, 1, 2)
}

@Composable
private fun MyFavoriteSkeleton() {
    Row(Modifier.fillMaxWidth().height(300.dp).padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(230.dp).clip(RoundedCornerShape(16.dp)).background(YuberaSurface))
        Box(Modifier.weight(1.35f).height(270.dp).clip(RoundedCornerShape(18.dp)).background(YuberaSurface))
        Box(Modifier.weight(1f).height(230.dp).clip(RoundedCornerShape(16.dp)).background(YuberaSurface))
    }
}
