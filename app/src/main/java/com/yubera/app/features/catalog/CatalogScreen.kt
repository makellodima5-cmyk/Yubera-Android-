package com.yubera.app.features.catalog

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.clickable
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.layout.ContentScale
import kotlin.math.roundToInt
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
import com.yubera.app.core.ui.theme.YuberaBackground
import com.yubera.app.core.ui.theme.YuberaOnAccent
import com.yubera.app.core.ui.theme.YuberaOverlayScrim
import com.yubera.app.core.ui.theme.YuberaOverlayStrong
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaOnBackground
import com.yubera.app.core.ui.theme.YuberaPrimary
import com.yubera.app.core.ui.theme.YuberaSurface
import com.yubera.app.core.ui.theme.YuberaSurfaceSecondary
import com.yubera.app.core.ui.theme.YuberaGold

@Composable
fun CatalogScreen(
    onAnimeClick: (AnimeCatalogItem) -> Unit,
    onNotificationsClick: () -> Unit = {},
    resetKey: Int = 0,
    viewModel: CatalogViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val motionAllowed = rememberSystemAnimationsEnabled()
    var panel by rememberSaveable { mutableStateOf(false) }
    var page by rememberSaveable { mutableIntStateOf(0) }
    var pendingScrollToTop by rememberSaveable { mutableStateOf(false) }
    var skipInitialQueryFilterReset by remember { mutableStateOf(true) }
    var lastResetKey by rememberSaveable { mutableIntStateOf(resetKey) }
    val grid = rememberLazyGridState()
    val actualPageCount = catalogPageCount(state.items.size)
    val count = maxOf(1, actualPageCount)

    LaunchedEffect(state.query, state.filters) {
        if (skipInitialQueryFilterReset) {
            skipInitialQueryFilterReset = false
        } else {
            page = 0
            pendingScrollToTop = true
        }
    }
    LaunchedEffect(page, pendingScrollToTop) {
        if (pendingScrollToTop) {
            grid.scrollToItem(0)
            pendingScrollToTop = false
        }
    }
    LaunchedEffect(actualPageCount) {
        if (actualPageCount > 0 && page >= actualPageCount) {
            page = (actualPageCount - 1).coerceAtLeast(0)
            pendingScrollToTop = true
        }
    }
    LaunchedEffect(resetKey) {
        if (resetKey != lastResetKey) {
            lastResetKey = resetKey
            page = 0
            panel = false
            viewModel.resetCatalog()
            pendingScrollToTop = true
        }
    }

    SharedTransitionLayout(Modifier.fillMaxSize()) {
        val sharedTransitionScope = this
        val filterCornerRadius by animateDpAsState(
            targetValue = if (panel) 20.dp else 12.dp,
            animationSpec = if (motionAllowed) tween(220) else snap(),
            label = "catalog-filter-corner-radius"
        )
        Column(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            YuberaLogo(width = 124.dp)
            val notificationInteraction = rememberYuberaPressInteractionSource()
            IconButton(onClick = onNotificationsClick, modifier = Modifier.align(Alignment.CenterEnd).yuberaPressScale(notificationInteraction), interactionSource = notificationInteraction) {
                Icon(Icons.Default.Notifications, contentDescription = "Уведомления", tint = YuberaOnBackground)
            }
        }
        Text(
            "Каталог",
            Modifier.padding(start = 16.dp),
            color = YuberaOnBackground,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Название аниме") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Поиск аниме") },
                shape = RoundedCornerShape(24.dp),
                singleLine = true
            )
            AnimatedContent(
                targetState = !panel,
                modifier = Modifier.padding(start = 6.dp).size(width = 62.dp, height = 56.dp),
                transitionSpec = {
                    if (motionAllowed) fadeIn(tween(140)) togetherWith fadeOut(tween(120))
                    else androidx.compose.animation.EnterTransition.None togetherWith androidx.compose.animation.ExitTransition.None
                },
                label = "catalog-filter-toggle-slot"
            ) { toggleVisible ->
                if (toggleVisible) {
                    CatalogFilterToggle(
                        opened = panel,
                        motionAllowed = motionAllowed,
                        cornerRadius = filterCornerRadius,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = this,
                        onClick = { panel = !panel }
                    )
                } else Spacer(Modifier.size(0.dp))
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (state.items.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    when {
                        state.isRefreshing -> CircularProgressIndicator(color = YuberaPrimary)
                        state.errorMessage != null -> Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Каталог пока недоступен", color = YuberaMuted)
                            Button(
                                onClick = viewModel::refresh,
                                enabled = !state.isRefreshing
                            ) {
                                Text(if (state.isRefreshing) "Загрузка…" else "Повторить")
                            }
                        }
                        state.query.isNotBlank() || state.filters.hasActiveFilters -> Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                if (state.query.isNotBlank() && state.filters.hasActiveFilters) "По запросу и фильтрам ничего не найдено"
                                else if (state.query.isNotBlank()) "По запросу ничего не найдено"
                                else "По выбранным фильтрам ничего не найдено",
                                color = YuberaMuted
                            )
                            Button(onClick = viewModel::resetCatalog) {
                                Text("Сбросить поиск и фильтры")
                            }
                        }
                        else -> Text("Каталог пуст", color = YuberaMuted)
                    }
                }
            } else {
                LazyVerticalGrid(
                    GridCells.Fixed(2),
                    state = grid,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(catalogPageItems(state.items, page), key = AnimeCatalogItem::id) { anime ->
                        PosterCard(anime) { onAnimeClick(anime) }
                    }
                }
            }
            AnimatedContent(
                targetState = panel,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    if (motionAllowed) fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                    else androidx.compose.animation.EnterTransition.None togetherWith androidx.compose.animation.ExitTransition.None
                },
                label = "catalog-filter-scrim"
            ) { scrimVisible ->
                if (scrimVisible) {
                    Box(
                        Modifier.fillMaxSize()
                            .background(YuberaOverlayScrim)
                            .clickable { /* Consume outside taps; filter panel closes only explicitly. */ }
                    )
                } else Spacer(Modifier.size(0.dp))
            }
            AnimatedContent(
                targetState = panel,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                contentAlignment = Alignment.TopEnd,
                transitionSpec = {
                    if (motionAllowed) fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                    else androidx.compose.animation.EnterTransition.None togetherWith androidx.compose.animation.ExitTransition.None
                },
                label = "catalog-filter-panel"
            ) { visible ->
                if (visible) {
                    FilterPanel(
                        state,
                        viewModel::updateDraft,
                        { viewModel.resetDraft(); page = 0; pendingScrollToTop = true },
                        { viewModel.applyFilters(); panel = false; page = 0; pendingScrollToTop = true },
                        { panel = false },
                        cornerRadius = filterCornerRadius,
                        modifier = with(sharedTransitionScope) {
                            Modifier.sharedBounds(
                                sharedContentState = rememberSharedContentState(key = "catalog-filter-container"),
                                animatedVisibilityScope = this@AnimatedContent,
                                enter = fadeIn(tween(140)),
                                exit = fadeOut(tween(120)),
                                resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds()
                            )
                        }
                    )
                } else Spacer(Modifier.size(0.dp))
            }
        }
        if (state.items.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                val previousInteraction = rememberYuberaPressInteractionSource()
                TextButton(onClick = { page = (page - 1).coerceAtLeast(0); panel = false; pendingScrollToTop = true }, modifier = Modifier.yuberaPressScale(previousInteraction), interactionSource = previousInteraction, enabled = page > 0) { Text("‹") }
                PaginationNumbers(page, count) { selected -> page = selected; panel = false; pendingScrollToTop = true }
                val nextInteraction = rememberYuberaPressInteractionSource()
                TextButton(onClick = { page = (page + 1).coerceAtMost(count - 1); panel = false; pendingScrollToTop = true }, modifier = Modifier.yuberaPressScale(nextInteraction), interactionSource = nextInteraction, enabled = page < count - 1) { Text("›") }
            }
        }
        }
    }
}

@Composable
private fun CatalogFilterToggle(
    opened: Boolean,
    motionAllowed: Boolean,
    cornerRadius: androidx.compose.ui.unit.Dp,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(cornerRadius)
    val sharedBoundsModifier = with(sharedTransitionScope) {
        Modifier.sharedBounds(
            sharedContentState = rememberSharedContentState(key = "catalog-filter-container"),
            animatedVisibilityScope = animatedVisibilityScope,
            enter = fadeIn(tween(140)),
            exit = fadeOut(tween(120)),
            resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds()
        )
    }
    val background by animateColorAsState(
        targetValue = if (opened) YuberaPrimary.copy(alpha = 0.18f) else YuberaSurfaceSecondary,
        animationSpec = if (motionAllowed) tween(180) else snap(),
        label = "filter-toggle-background"
    )
    val borderColor by animateColorAsState(
        targetValue = if (opened) YuberaPrimary else YuberaMuted.copy(alpha = 0.28f),
        animationSpec = if (motionAllowed) tween(180) else snap(),
        label = "filter-toggle-border"
    )
    val glow by animateFloatAsState(
        targetValue = if (opened) 1f else 0f,
        animationSpec = if (motionAllowed) tween(220) else snap(),
        label = "filter-toggle-glow"
    )
    val interaction = rememberYuberaPressInteractionSource()
    val glowColor = YuberaPrimary
    Box(
        modifier = modifier
            .then(sharedBoundsModifier)
            .size(56.dp)
            .drawBehind {
                if (glow > 0f) {
                    val radius = size.maxDimension * 0.72f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor.copy(alpha = 0.42f * glow), Color.Transparent),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = radius
                        ),
                        radius = radius,
                        center = Offset(size.width / 2f, size.height / 2f)
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(background, shape)
                .border(1.dp, borderColor, shape)
                .yuberaPressScale(interaction),
            contentAlignment = Alignment.Center
        ) {
            IconButton(onClick = onClick, interactionSource = interaction) {
                AnimatedContent(
                    targetState = opened,
                    transitionSpec = {
                        if (motionAllowed) {
                            (androidx.compose.animation.fadeIn(tween(160)) + scaleIn(initialScale = 0.72f, animationSpec = tween(160))) togetherWith
                                (androidx.compose.animation.fadeOut(tween(100)) + scaleOut(targetScale = 0.72f, animationSpec = tween(100)))
                        } else EnterTransition.None togetherWith ExitTransition.None
                    },
                    label = "filter-toggle-icon"
                ) { isOpened ->
                    Icon(
                        if (isOpened) Icons.Default.Close else Icons.Default.FilterList,
                        contentDescription = if (isOpened) "Закрыть фильтры" else "Открыть фильтры",
                        tint = YuberaPrimary
                    )
                }
            }
        }
    }
}


@Composable
private fun SiteRatingSlider(
    value: Float,
    onValueChange: (Float) -> Unit
) {
    val safeValue = (value.coerceIn(0f, 10f) * 2f).roundToInt() / 2f
    val density = androidx.compose.ui.platform.LocalDensity.current
    val trackHeight = with(density) { 8.dp.toPx() }
    val thumbRadius = with(density) { 8.dp.toPx() }
    val thumbGlowRadius = thumbRadius + with(density) { 2.dp.toPx() }
    val thumbStrokeWidth = with(density) { 1.5.dp.toPx() }
    val trackColor = YuberaPrimary.copy(alpha = 0.22f)
    val activeColor = YuberaPrimary
    val thumbBackground = YuberaBackground
    var widthPx by remember { mutableFloatStateOf(1f) }

    fun updateFromPosition(x: Float) {
        val usable = (widthPx - thumbRadius * 2f).coerceAtLeast(1f)
        val fraction = ((x - thumbRadius) / usable).coerceIn(0f, 1f)
        val stepped = (fraction * 20f).roundToInt() / 2f
        onValueChange(stepped)
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Canvas(
            Modifier.fillMaxWidth()
                .height(32.dp)
                .pointerInput(widthPx) {
                    detectTapGestures { position -> updateFromPosition(position.x) }
                }
                .pointerInput(widthPx) {
                    detectDragGestures { change, _ ->
                        updateFromPosition(change.position.x)
                        change.consume()
                    }
                }
        ) {
            widthPx = size.width
            val start = thumbRadius
            val end = (size.width - thumbRadius).coerceAtLeast(start + 1f)
            val centerY = size.height / 2f
            val fraction = safeValue / 10f
            val thumbX = start + (end - start) * fraction

            drawLine(
                color = trackColor,
                start = Offset(start, centerY),
                end = Offset(end, centerY),
                strokeWidth = trackHeight,
                cap = StrokeCap.Round
            )
            drawLine(
                color = activeColor,
                start = Offset(start, centerY),
                end = Offset(thumbX, centerY),
                strokeWidth = trackHeight,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = activeColor.copy(alpha = 0.18f),
                radius = thumbGlowRadius,
                center = Offset(thumbX, centerY)
            )
            drawCircle(
                color = thumbBackground,
                radius = thumbRadius,
                center = Offset(thumbX, centerY)
            )
            drawCircle(
                color = activeColor,
                radius = thumbRadius,
                center = Offset(thumbX, centerY),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = thumbStrokeWidth)
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("0", color = YuberaMuted, style = MaterialTheme.typography.labelSmall)
            Text("10", color = YuberaMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable private fun PosterCard(anime:AnimeCatalogItem,onClick:()->Unit){
 val interaction = rememberYuberaPressInteractionSource()
  Column(Modifier.fillMaxWidth().yuberaPressScale(interaction).clickable(interactionSource=interaction,indication=LocalIndication.current,onClick=onClick).padding(bottom=4.dp)){
 Box(Modifier.fillMaxWidth().aspectRatio(.68f).clip(RoundedCornerShape(14.dp)).background(YuberaSurface)){
 if(!anime.posterUrl.isNullOrBlank())AsyncImage(anime.posterUrl,"Постер: "+anime.title,Modifier.fillMaxSize(),contentScale=ContentScale.Crop)
 else Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text(anime.title.take(1),color=YuberaPrimary)}
 anime.rating?.let{Text("★ "+String.format("%.1f",it),Modifier.align(Alignment.TopStart).padding(5.dp).background(YuberaOverlayStrong,RoundedCornerShape(6.dp)).padding(5.dp),color=YuberaGold)}
 anime.ageRating?.takeIf(String::isNotBlank)?.let{Text(it,Modifier.align(Alignment.TopEnd).padding(5.dp).background(YuberaOverlayStrong,RoundedCornerShape(6.dp)).padding(5.dp),color=YuberaOnAccent)}
 }
 Text(anime.title,color=YuberaOnBackground,fontWeight=FontWeight.SemiBold,maxLines=2,overflow=TextOverflow.Ellipsis)
 val metadata=catalogCardMetadata(anime)
 if(metadata.isNotBlank())Text(metadata,color=YuberaMuted,maxLines=1,style=MaterialTheme.typography.labelSmall)
 }
}

@Composable
private fun FilterPanel(
    state: CatalogUiState,
    onDraft: (CatalogFilters) -> Unit,
    onReset: () -> Unit,
    onApply: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: androidx.compose.ui.unit.Dp = 20.dp
) {
    val f = state.draftFilters
    var from by remember(f.yearFrom) { mutableStateOf(f.yearFrom?.toString().orEmpty()) }
    var to by remember(f.yearTo) { mutableStateOf(f.yearTo?.toString().orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    var expandedFilter by remember { mutableStateOf<String?>(null) }
    val maxYear = (state.years.maxOrNull() ?: 2026) + 1
    val fromYear = from.toIntOrNull()
    val toYear = to.toIntOrNull()
    val fromError = fromYear?.takeIf { it !in 1900..maxYear }?.let { "Год должен быть от 1900 до $maxYear." }
    val toError = toYear?.takeIf { it !in 1900..maxYear }?.let { "Год должен быть от 1900 до $maxYear." }
    val rangeError = if (fromYear != null && toYear != null && fromYear > toYear) "Год «От» не может быть больше года «До»." else null

    Surface(
        modifier.widthIn(max = 350.dp).fillMaxWidth(),
        color = YuberaSurface,
        shape = RoundedCornerShape(cornerRadius),
        border = androidx.compose.foundation.BorderStroke(1.dp, YuberaPrimary.copy(.45f)),
        shadowElevation = 12.dp
    ) {
        val screenHeight = LocalConfiguration.current.screenHeightDp.dp
        Column(Modifier.padding(12.dp).heightIn(max = screenHeight * 0.85f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FilterList, contentDescription = null, tint = YuberaPrimary)
                Text("Фильтры", Modifier.weight(1f).padding(start = 8.dp), color = YuberaOnBackground, fontWeight = FontWeight.Bold)
                val closeInteraction = rememberYuberaPressInteractionSource()
                IconButton(onClick = onClose, modifier = Modifier.yuberaPressScale(closeInteraction), interactionSource = closeInteraction) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть фильтры", tint = YuberaOnBackground)
                }
            }
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectFilter("Статус", "status", f.status, state.statuses, expandedFilter, { expandedFilter = it }) { onDraft(f.copy(status = it)) }
                SelectFilter("Тип", "kind", f.kind, state.kinds, expandedFilter, { expandedFilter = it }) { onDraft(f.copy(kind = it)) }
                SelectFilter("Возраст", "age", f.ageRating, state.ageRatings, expandedFilter, { expandedFilter = it }) { onDraft(f.copy(ageRating = it)) }
                GenreFilter(state.genres, f.genres, expandedFilter, { expandedFilter = it }) { selected -> onDraft(f.copy(genres = selected)) }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(from, { from = it.filter(Char::isDigit); onDraft(f.copy(yearFrom = from.toIntOrNull())) }, Modifier.weight(1f), label = { Text("Год от") }, singleLine = true, isError = fromError != null)
                    OutlinedTextField(to, { to = it.filter(Char::isDigit); onDraft(f.copy(yearTo = to.toIntOrNull())) }, Modifier.weight(1f), label = { Text("Год до") }, singleLine = true, isError = toError != null)
                }
                fromError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                toError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                rangeError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Минимальная оценка", color = YuberaOnBackground, style = MaterialTheme.typography.bodySmall)
                    Text(String.format("%.1f", f.minRating), color = YuberaOnBackground, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
                SiteRatingSlider(value = f.minRating.toFloat(), onValueChange = { onDraft(f.copy(minRating = it.toDouble())) })
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val resetInteraction = rememberYuberaPressInteractionSource()
                OutlinedButton(onClick = { onReset(); from = ""; to = ""; error = null }, Modifier.weight(1f).yuberaPressScale(resetInteraction), interactionSource = resetInteraction) { Text("Сброс") }
                val applyInteraction = rememberYuberaPressInteractionSource()
                Button(onClick = { error = f.validate(maxYear) ?: fromError ?: toError ?: rangeError; if (error == null) onApply() }, Modifier.weight(1f).yuberaPressScale(applyInteraction), interactionSource = applyInteraction) { Text("Применить") }
            }
        }
    }
}

@Composable
private fun GenreFilter(options: List<String>, selected: Set<String>, expandedFilter: String?, setExpandedFilter: (String?) -> Unit, onChange: (Set<String>) -> Unit) {
    val expanded = expandedFilter == "genres"
    val interaction = rememberYuberaPressInteractionSource()
    Box {
        OutlinedButton(onClick = { setExpandedFilter(if (expanded) null else "genres") }, modifier = Modifier.fillMaxWidth().yuberaPressScale(interaction), interactionSource = interaction) {
            Text(if (selected.isEmpty()) "Жанры: не выбрано" else "Жанры: ${selected.size}", Modifier.weight(1f), maxLines = 1)
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { setExpandedFilter(null) }, modifier = Modifier.heightIn(max = 300.dp)) {
            options.forEach { genre ->
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = genre in selected,
                                onCheckedChange = null,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = YuberaPrimary,
                                    uncheckedColor = YuberaMuted,
                                    checkmarkColor = YuberaBackground
                                )
                            )
                            Text(genre)
                        }
                    },
                    onClick = { onChange(if (genre in selected) selected - genre else selected + genre) }
                )
            }
            DropdownMenuItem(text = { Text("Готово") }, onClick = { setExpandedFilter(null) })
        }
    }
}

@Composable
private fun SelectFilter(
    title: String,
    key: String,
    value: String?,
    options: List<String>,
    expandedFilter: String?,
    setExpandedFilter: (String?) -> Unit,
    onSelect: (String?) -> Unit
) {
    val expanded = expandedFilter == key
    val interaction = rememberYuberaPressInteractionSource()
    Box {
        OutlinedButton(onClick = { setExpandedFilter(if (expanded) null else key) }, Modifier.fillMaxWidth().yuberaPressScale(interaction), interactionSource = interaction) {
            Text("$title: ${value ?: "Не выбрано"}", Modifier.weight(1f), maxLines = 1)
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded, onDismissRequest = { setExpandedFilter(null) }, modifier = Modifier.heightIn(max = 260.dp)) {
            DropdownMenuItem(text = { Text("Не выбрано") }, onClick = { onSelect(null); setExpandedFilter(null) })
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); setExpandedFilter(null) })
            }
        }
    }
}


@Composable
private fun PaginationNumbers(page: Int, pageCount: Int, onPage: (Int) -> Unit) {
    val numbers = when {
        pageCount <= 5 -> (0 until pageCount).toList()
        page <= 1 -> listOf(0, 1, 2, pageCount - 1).distinct()
        page >= pageCount - 2 -> listOf(0, pageCount - 3, pageCount - 2, pageCount - 1).distinct()
        else -> listOf(0, page - 1, page, page + 1, pageCount - 1).distinct()
    }
    numbers.forEachIndexed { index, number ->
        if (index > 0 && number - numbers[index - 1] > 1) {
            Text("…", color = YuberaMuted)
        }
        val interaction = rememberYuberaPressInteractionSource()
        TextButton(onClick = { onPage(number) }, modifier = Modifier.yuberaPressScale(interaction), interactionSource = interaction) {
            Text(
                (number + 1).toString(),
                color = if (number == page) YuberaPrimary else YuberaMuted,
                fontWeight = if (number == page) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}


