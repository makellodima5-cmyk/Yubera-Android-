package com.yubera.app.features.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import com.yubera.app.core.catalog.AnimeCatalogItem
import kotlin.math.ceil
import com.yubera.app.core.ui.components.YuberaLogo
import com.yubera.app.core.ui.components.yuberaPressScale
import com.yubera.app.core.ui.components.rememberYuberaPressInteractionSource
import com.yubera.app.core.ui.components.rememberSystemAnimationsEnabled
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaOnBackground
import com.yubera.app.core.ui.theme.YuberaPrimary
import com.yubera.app.core.ui.theme.YuberaSurface
import com.yubera.app.core.ui.theme.YuberaRed

@Composable
fun HomeScreen(
    onAnimeClick:(String)->Unit,
    onContinueClick:(String,Int?)->Unit={id,_->onAnimeClick(id)},
    onNotificationsClick:()->Unit={},
    onRandomAnimeClick:()->Unit={},
    onCollectionsClick:()->Unit={},
    onViewAll:(String)->Unit={},
    onSupportClick:()->Unit={},
    viewModel:HomeViewModel=hiltViewModel()
) {
    val motionAllowed=rememberSystemAnimationsEnabled()
    val state by viewModel.uiState.collectAsState()
    Column(Modifier.fillMaxSize()) {
        androidx.compose.foundation.layout.Box(
            Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars).padding(horizontal=18.dp,vertical=8.dp)
        ) {
            YuberaLogo(modifier=Modifier.align(Alignment.Center),width=124.dp)
            Box(Modifier.align(Alignment.CenterEnd)) {
                val homeNotificationInteraction = rememberYuberaPressInteractionSource()
                IconButton(onClick=onNotificationsClick, modifier=Modifier.yuberaPressScale(homeNotificationInteraction), interactionSource=homeNotificationInteraction) {
                    Icon(Icons.Default.Notifications,contentDescription="Уведомления",tint=YuberaOnBackground)
                }
                if (state.unreadNotificationCount > 0) {
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(top=9.dp,end=10.dp).size(7.dp)
                            .background(YuberaRed,CircleShape)
                    )
                }
            }
        }
        LazyColumn(
            modifier=Modifier.fillMaxSize(),
            contentPadding=PaddingValues(bottom=24.dp),
            verticalArrangement=Arrangement.spacedBy(22.dp)
        ) {
            if(state.errorMessage!=null) item { Text(state.errorMessage.orEmpty(),color=YuberaMuted,modifier=Modifier.padding(horizontal=18.dp)) }
            item {
                Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    HomeSectionHeader("Рекомендуем")
                    if(state.recommended.isEmpty()) {
                        Text("Рекомендации появятся после загрузки каталога.",color=YuberaMuted,modifier=Modifier.padding(horizontal=18.dp))
                    } else {
                        val listState=rememberLazyListState()
                        val activeIndex by remember { derivedStateOf {
                            val visible=listState.layoutInfo.visibleItemsInfo
                            if(visible.isEmpty()) 0 else {
                                val center=listState.layoutInfo.viewportStartOffset+listState.layoutInfo.viewportEndOffset/2
                                visible.minByOrNull { kotlin.math.abs(it.offset+it.size/2-center) }?.index ?: 0
                            }
                        } }
                        LazyRow(
                            state=listState,
                            contentPadding=PaddingValues(horizontal=32.dp),
                            horizontalArrangement=Arrangement.spacedBy(10.dp),
                            flingBehavior = rememberSnapFlingBehavior(listState, SnapPosition.Center)
                        ) {
                            itemsIndexed(state.recommended,key={ _, anime -> anime.id }) { index, anime ->
                                val isActive = anime.id == state.recommended.getOrNull(activeIndex)?.id
                                val targetScale = if (isActive) 1f else .86f
                                val targetRotation = if (isActive) 0f else if (index < activeIndex) 7f else -7f
                                val scale by animateFloatAsState(targetScale,tween(if(motionAllowed) 260 else 0),label="recommendationScale")
                                val rotation by animateFloatAsState(targetRotation,tween(if(motionAllowed) 260 else 0),label="recommendationRotation")
                                val alpha by animateFloatAsState(if (isActive) 1f else .82f,tween(if(motionAllowed) 260 else 0),label="recommendationAlpha")
                                val offsetY by animateFloatAsState(if (isActive) 0f else 6f,tween(if(motionAllowed) 260 else 0),label="recommendationOffset")
                                RecommendedCard(anime,onClick={onAnimeClick(anime.id)},modifier=Modifier.graphicsLayer { rotationY=rotation; this.alpha=alpha; translationY=offsetY.dp.toPx(); cameraDistance=20*density }.scale(scale).zIndex(if(isActive)1f else 0f))
                            }
                        }
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically) {
                            state.recommended.indices.forEach { index ->
                                androidx.compose.foundation.layout.Box(Modifier.padding(horizontal=3.dp).size(if(index==activeIndex) 8.dp else 6.dp).background(if(index==activeIndex) YuberaPrimary else YuberaMuted.copy(.45f),CircleShape))
                            }
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    HomeSectionHeader("Продолжить просмотр",onAction={onViewAll("continue")})
                    if(state.continueWatching.isEmpty()) Text("Здесь появятся тайтлы, просмотр которых не завершён.",color=YuberaMuted,modifier=Modifier.padding(horizontal=18.dp))
                    else LazyRow(contentPadding=PaddingValues(horizontal=18.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                        items(state.continueWatching,key={it.anime.id}) { item -> HomeProgressCard(item.anime,item.progress){onContinueClick(item.anime.id,item.progress.episodeNumber)} }
                    }
                }
            }
            if(state.popular.isNotEmpty()) item { AnimeStrip("Популярное",state.popular,"popular",onAnimeClick,onViewAll) }
            if(state.newReleases.isNotEmpty()) item { AnimeStrip("Новинки",state.newReleases,"new",onAnimeClick,onViewAll) }
            if(state.announcements.isNotEmpty()) item { AnimeStrip("Анонсы",state.announcements,"announcements",onAnimeClick,onViewAll) }
            if(state.ongoing.isNotEmpty()) item { AnimeStrip("Онгоинги",state.ongoing,"ongoing",onAnimeClick,onViewAll) }
            item {
                Row(Modifier.fillMaxWidth().padding(horizontal=18.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    val randomInteraction = rememberYuberaPressInteractionSource()
                    Card(onClick=onRandomAnimeClick,modifier=Modifier.weight(1f).yuberaPressScale(randomInteraction),interactionSource=randomInteraction,colors=CardDefaults.cardColors(containerColor=YuberaSurface)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Casino,contentDescription="Случайный выбор",tint=YuberaPrimary)
                            Text("Случайное аниме",fontWeight=FontWeight.Bold,color=YuberaOnBackground)
                            Text("Подобрать тайтл",color=YuberaMuted,style=MaterialTheme.typography.bodySmall)
                        }
                    }
                    val collectionsInteraction = rememberYuberaPressInteractionSource()
                    Card(onClick=onCollectionsClick,modifier=Modifier.weight(1f).yuberaPressScale(collectionsInteraction),interactionSource=collectionsInteraction,colors=CardDefaults.cardColors(containerColor=YuberaSurface)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Bookmarks,contentDescription="Подборки",tint=YuberaPrimary)
                            Text("Подборки",fontWeight=FontWeight.Bold,color=YuberaOnBackground)
                            Text("Тематические коллекции",color=YuberaMuted,style=MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimeStrip(title:String,items:List<AnimeCatalogItem>,category:String,onAnimeClick:(String)->Unit,onViewAll:(String)->Unit) {
    Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
        HomeSectionHeader(title,onAction={onViewAll(category)})
        LazyRow(contentPadding=PaddingValues(horizontal=18.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            items(items,key=AnimeCatalogItem::id) { anime -> if(category=="announcements") HomeAnnouncementTile(anime,onClick={onAnimeClick(anime.id)}) else HomeAnimeTile(anime,onClick={onAnimeClick(anime.id)}) }
        }
    }
}

private const val HOME_CATEGORY_PAGE_SIZE = 50

internal fun homeCategoryPageCount(total: Int): Int =
    maxOf(1, ceil(total.coerceAtLeast(0) / HOME_CATEGORY_PAGE_SIZE.toDouble()).toInt())

internal fun <T> homeCategoryPage(items: List<T>, page: Int): List<T> {
    val safePage = page.coerceIn(0, homeCategoryPageCount(items.size) - 1)
    val from = safePage * HOME_CATEGORY_PAGE_SIZE
    return items.drop(from).take(HOME_CATEGORY_PAGE_SIZE)
}

@Composable
fun HomeCategoryScreen(
    category: String,
    onAnimeClick: (String) -> Unit,
    onContinueClick: (String, Int?) -> Unit,
    onBack: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var page by remember(category) { mutableIntStateOf(0) }
    val title = when (category) {
        "continue" -> "Продолжить просмотр"
        "popular" -> "Популярное"
        "new" -> "Новинки"
        "announcements" -> "Анонсы"
        "ongoing" -> "Онгоинги"
        else -> "Категория"
    }
    val items = when (category) {
        "continue" -> state.continueWatching.map { it.anime }
        "popular" -> state.popular
        "new" -> state.newReleases
        "announcements" -> state.announcements
        "ongoing" -> state.ongoing
        else -> emptyList()
    }
    val pageCount = homeCategoryPageCount(items.size)
    val safePage = page.coerceIn(0, pageCount - 1)

    LaunchedEffect(items.size) {
        if (page >= homeCategoryPageCount(items.size)) page = homeCategoryPageCount(items.size) - 1
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val categoryBackInteraction = rememberYuberaPressInteractionSource()
            Text(
                "‹",
                fontSize = 30.sp,
                color = YuberaPrimary,
                modifier = Modifier.yuberaPressScale(categoryBackInteraction)
                    .clickable(
                        interactionSource = categoryBackInteraction,
                        indication = androidx.compose.foundation.LocalIndication.current,
                        onClick = onBack
                    )
                    .padding(end = 14.dp)
            )
            Text(
                title,
                color = YuberaOnBackground,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
        }

        when {
            items.isEmpty() -> Text(
                "Здесь пока нет тайтлов.",
                color = YuberaMuted,
                modifier = Modifier.padding(18.dp)
            )
            category == "continue" -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.continueWatching, key = { it.anime.id }) { row ->
                    HomeProgressCard(row.anime, row.progress) {
                        onContinueClick(row.anime.id, row.progress.episodeNumber)
                    }
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(homeCategoryPage(items, safePage), key = AnimeCatalogItem::id) { anime ->
                        CatalogAnimeTile(
                            anime = anime,
                            onClick = { onAnimeClick(anime.id) },
                            badge = if (category == "announcements") "Анонс" else null
                        )
                    }
                }
                if (pageCount > 1) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val previousInteraction = rememberYuberaPressInteractionSource()
                        TextButton(
                            onClick = { page = (safePage - 1).coerceAtLeast(0) },
                            enabled = safePage > 0,
                            modifier = Modifier.yuberaPressScale(previousInteraction),
                            interactionSource = previousInteraction
                        ) { Text("‹") }
                        Text(
                            "${safePage + 1} / $pageCount",
                            color = YuberaMuted,
                            style = MaterialTheme.typography.labelMedium
                        )
                        val nextInteraction = rememberYuberaPressInteractionSource()
                        TextButton(
                            onClick = { page = (safePage + 1).coerceAtMost(pageCount - 1) },
                            enabled = safePage < pageCount - 1,
                            modifier = Modifier.yuberaPressScale(nextInteraction),
                            interactionSource = nextInteraction
                        ) { Text("›") }
                    }
                }
            }
        }
    }
}

