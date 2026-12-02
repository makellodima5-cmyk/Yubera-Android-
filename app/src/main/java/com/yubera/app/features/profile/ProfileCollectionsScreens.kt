package com.yubera.app.features.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.yubera.app.core.catalog.AnimeCatalogItem
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaOnBackground
import com.yubera.app.core.ui.theme.YuberaPrimary
import com.yubera.app.core.ui.theme.YuberaSurface
import com.yubera.app.core.ui.components.yuberaPressScale
import com.yubera.app.core.ui.components.YuberaLogo
import com.yubera.app.core.ui.components.rememberYuberaPressInteractionSource
import com.yubera.app.data.auth.YuberaCollectionSummary
import com.yubera.app.data.auth.YuberaCommunityActionRequest

@Composable
fun ProfileCollectionsScreen(
    onBack: () -> Unit,
    onCollectionClick: (String) -> Unit,
    onCreateCollection: () -> Unit,
    onEditCollection: (String) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val response by viewModel.communityData.collectAsState()
    val catalog by viewModel.catalog.collectAsState()
    var coverDay by remember { mutableStateOf(collectionCoverUtcDay(System.currentTimeMillis())) }
    var deleteTarget by remember { mutableStateOf<YuberaCollectionSummary?>(null) }
    var actionError by remember { mutableStateOf<String?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            val nextUtcDay = (collectionCoverUtcDay(now) + 1L) * 86_400_000L
            delay((nextUtcDay - now).coerceAtLeast(1L))
            coverDay = collectionCoverUtcDay(System.currentTimeMillis())
        }
    }
    LaunchedEffect(viewModel) {
        try {
            viewModel.refreshCommunityProfile()
            loadError = null
        } catch (cause: Exception) {
            if (cause is CancellationException) throw cause
            loadError = cause.message ?: "Не удалось загрузить подборки."
        }
    }
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) { YuberaLogo(width = 126.dp) }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            val backInteraction = rememberYuberaPressInteractionSource()
            TextButton(onBack, modifier = Modifier.yuberaPressScale(backInteraction), interactionSource = backInteraction) { Text("‹ Профиль") }
            Text("Все подборки", color = YuberaOnBackground, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        }
        OutlinedButton(
            onClick = onCreateCollection,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp),
            border = BorderStroke(1.5.dp, YuberaPrimary),
            shape = RoundedCornerShape(36.dp),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = YuberaSurface, contentColor = YuberaOnBackground)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = YuberaPrimary, modifier = Modifier.size(24.dp))
            Text("Создать подборку", modifier = Modifier.padding(start = 8.dp), fontWeight = FontWeight.SemiBold)
        }
        actionError?.let { Text(it, color = YuberaMuted, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) }
        val collections = response?.collections.orEmpty()
        val coverIds = rememberCollectionCoverIds(collections, catalog, coverDay)
        when {
            response == null -> Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (loadError == null) CircularProgressIndicator(color = YuberaPrimary)
                Text(loadError ?: "Загружаем подборки…", color = YuberaMuted)
                Button(onClick = { scope.launch {
                    loadError = null
                    try { viewModel.refreshCommunityProfile() } catch (cause: Exception) { loadError = cause.message ?: "Не удалось загрузить подборки." }
                } }, colors = ButtonDefaults.buttonColors(containerColor = YuberaPrimary)) { Text("Повторить загрузку") }
            }
            collections.isEmpty() -> Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Подборок пока нет.", color = YuberaMuted)
                Button(onClick = onCreateCollection, colors = ButtonDefaults.buttonColors(containerColor = YuberaPrimary)) { Text("Создать подборку") }
            }
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                gridItems(collections, key = YuberaCollectionSummary::id) { collection ->
                    val coverId = coverIds[collection.id]
                    val cover = catalog.firstOrNull { it.id == coverId }?.posterUrl
                    var menuOpen by remember(collection.id) { mutableStateOf(false) }
                    Card(
                        onClick = { onCollectionClick(collection.id) },
                        modifier = Modifier.fillMaxWidth().height(190.dp),
                        colors = CardDefaults.cardColors(containerColor = YuberaSurface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            ProfileCollectionPoster(cover, collection.title, Modifier.fillMaxSize())
                            Box(
                                Modifier.fillMaxSize().background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, YuberaSurface.copy(alpha = 0.38f), YuberaSurface.copy(alpha = 0.96f)),
                                        startY = 0f,
                                        endY = 720f
                                    )
                                )
                            )
                            Column(
                                Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(collection.title, color = YuberaOnBackground, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(if (collection.is_public == 1) Icons.Default.Public else Icons.Default.Lock, contentDescription = null, tint = YuberaMuted, modifier = Modifier.size(14.dp))
                                    Text(if (collection.is_public == 1) "Публичная" else "Приватная", color = YuberaMuted, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = YuberaPrimary, modifier = Modifier.size(15.dp))
                                    Text(collection.like_count.toString(), color = YuberaOnBackground, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            IconButton(onClick = { menuOpen = true }, modifier = Modifier.align(Alignment.TopEnd).size(40.dp)) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Действия с подборкой", tint = YuberaOnBackground)
                            }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                DropdownMenuItem(text = { Text("Редактировать") }, leadingIcon = { Icon(Icons.Default.Edit, null) }, onClick = { menuOpen = false; onEditCollection(collection.id) })
                                DropdownMenuItem(text = { Text("Удалить") }, leadingIcon = { Icon(Icons.Default.Delete, null) }, onClick = { menuOpen = false; deleteTarget = collection })
                            }
                        }
                    }
                }
            }
        }
    }
    deleteTarget?.let { collection ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Удалить подборку?") },
            text = { Text("Подборка «${collection.title}» будет удалена. Тайтлы и другие подборки не изменятся.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteTarget = null
                    scope.launch {
                        actionError = null
                        try {
                            viewModel.performCommunityAction(YuberaCommunityActionRequest(action = "collection.delete", id = collection.id))
                            viewModel.refreshCommunityProfile()
                        } catch (e: Exception) {
                            actionError = e.message ?: "Не удалось удалить подборку."
                        }
                    }
                }) { Text("Удалить", color = YuberaPrimary) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Отмена") } }
        )
    }
}

@Composable
fun CollectionFormScreen(
    collectionId: String?,
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val response by viewModel.communityData.collectAsState()
    val collection = response?.collections?.firstOrNull { it.id == collectionId }
    var title by remember(collectionId, collection?.title) { mutableStateOf(collection?.title.orEmpty()) }
    var isPublic by remember(collectionId, collection?.is_public) { mutableStateOf(collection?.is_public == 1) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    val initialTitle = collection?.title.orEmpty()
    val initialPublic = collection?.is_public == 1
    val hasUnsavedChanges = title.trim() != initialTitle || isPublic != initialPublic
    val attemptExit = { if (hasUnsavedChanges) showDiscardDialog = true else onBack() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(viewModel, collectionId) { viewModel.refreshAccountProfile() }
    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { YuberaLogo(width = 126.dp) }
        TextButton(onClick = attemptExit) { Text("‹ Назад") }
        Text(if (collectionId == null) "Создание подборки" else "Редактирование подборки", color = YuberaOnBackground, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = title,
            onValueChange = { title = it.take(50); error = null },
            label = { Text("Название подборки") },
            placeholder = { Text("Введите название подборки") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Text("Видимость", color = YuberaOnBackground, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = isPublic, onClick = { isPublic = true })
            Text("Публичная", color = YuberaOnBackground)
            RadioButton(selected = !isPublic, onClick = { isPublic = false })
            Text("Приватная", color = YuberaOnBackground)
        }
        error?.let { Text(it, color = YuberaPrimary) }
        if (collectionId != null && response == null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CircularProgressIndicator(color = YuberaPrimary)
                Text("Загружаем подборку…", color = YuberaMuted)
                Button(onClick = { scope.launch { viewModel.refreshCommunityProfile() } }, colors = ButtonDefaults.buttonColors(containerColor = YuberaPrimary)) { Text("Повторить загрузку") }
            }
        } else if (collectionId != null && collection == null) {
            Text("Подборка не найдена или недоступна.", color = YuberaMuted)
            Button(onClick = { scope.launch { viewModel.refreshCommunityProfile() } }) { Text("Повторить") }
        }
        Button(
            enabled = !saving && (collectionId == null || collection != null),
            onClick = {
                val validationError = CollectionFormPolicy.validationError(title)
                if (validationError != null) { error = validationError; return@Button }
                val normalized = CollectionFormPolicy.normalizeTitle(title)
                saving = true
                scope.launch {
                    try {
                        val action = if (collectionId == null) "collection.create" else "collection.update"
                        viewModel.performCommunityAction(
                            YuberaCommunityActionRequest(
                                action = action,
                                id = collectionId,
                                title = normalized,
                                description = collection?.description.orEmpty(),
                                coverKey = collection?.cover_key,
                                isPublic = isPublic
                            )
                        )
                        viewModel.refreshCommunityProfile()
                        onBack()
                    } catch (e: Exception) {
                        error = e.message ?: "Не удалось сохранить подборку."
                    } finally { saving = false }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = YuberaPrimary)
        ) { Text(if (saving) "Сохраняем…" else if (collectionId == null) "Создать подборку" else "Сохранить") }
        TextButton(onClick = attemptExit, modifier = Modifier.fillMaxWidth()) { Text("Отмена") }
    }
    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Отменить изменения?") },
            text = { Text("Несохранённые данные будут потеряны.") },
            confirmButton = { TextButton(onClick = { showDiscardDialog = false; onBack() }) { Text("Выйти", color = YuberaPrimary) } },
            dismissButton = { TextButton(onClick = { showDiscardDialog = false }) { Text("Остаться") } }
        )
    }

}

@Composable
fun ProfileCollectionDetailScreen(
    collectionId: String,
    onBack: () -> Unit,
    onAnimeClick: (String) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val response by viewModel.communityData.collectAsState()
    val catalog by viewModel.catalog.collectAsState()
    val scope = rememberCoroutineScope()
    var collectionDetail by remember(collectionId) { mutableStateOf<com.yubera.app.data.auth.YuberaCollectionDetailResponse?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }

    fun loadCollectionDetail() {
        scope.launch {
            loading = true
            loadError = null
            try {
                val detail = viewModel.loadCollection(collectionId)
                if (detail.collection == null) {
                    throw IllegalStateException(detail.error ?: "Подборка не найдена или недоступна.")
                }
                collectionDetail = detail
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (cause: Exception) {
                loadError = cause.message ?: "Не удалось загрузить подборку."
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(collectionId) { loadCollectionDetail() }

    val collection = collectionDetail?.collection
        ?: response?.collections?.firstOrNull { it.id == collectionId }
    val titles = resolveCollectionAnime(collectionDetail?.items.orEmpty(), catalog)
    Column(Modifier.fillMaxSize()) {
        val backDetailInteraction = rememberYuberaPressInteractionSource()
        TextButton(onBack, modifier = Modifier.yuberaPressScale(backDetailInteraction), interactionSource = backDetailInteraction) { Text("‹ Подборки") }
        Text(collection?.title ?: "Подборка", color = YuberaOnBackground, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp))
        when {
            loading -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = YuberaPrimary)
            }
            loadError != null -> Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(loadError.orEmpty(), color = YuberaMuted)
                Button(onClick = ::loadCollectionDetail, colors = ButtonDefaults.buttonColors(containerColor = YuberaPrimary)) { Text("Повторить") }
            }
            collection == null -> Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Подборка не найдена.", color = YuberaMuted)
                Button(onClick = ::loadCollectionDetail, colors = ButtonDefaults.buttonColors(containerColor = YuberaPrimary)) { Text("Повторить") }
            }
            titles.isEmpty() -> Text("В подборке пока нет доступных тайтлов.", color = YuberaMuted, modifier = Modifier.padding(18.dp))
            else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(titles, key = AnimeCatalogItem::id) { anime ->
                    val interaction = rememberYuberaPressInteractionSource()
                    Card(onClick = { onAnimeClick(anime.id) }, modifier = Modifier.fillMaxWidth().yuberaPressScale(interaction), interactionSource = interaction, colors = CardDefaults.cardColors(containerColor = YuberaSurface), shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ProfileCollectionPoster(anime.posterUrl, anime.title, Modifier.height(96.dp).weight(0.7f))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(anime.title, color = YuberaOnBackground, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(listOfNotNull(anime.kind, anime.year.takeIf { it > 0 }?.toString()).joinToString(" · "), color = YuberaMuted, style = MaterialTheme.typography.labelSmall)
                                anime.rating?.let { Text("★ %.1f".format(it), color = YuberaPrimary, style = MaterialTheme.typography.labelSmall) }
                            }
                        }
                    }
                }
            }
        }
    }

}
