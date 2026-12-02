package com.yubera.app.features.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.yubera.app.core.catalog.AnimeCatalogItem
import com.yubera.app.core.ui.components.YuberaLogo
import com.yubera.app.core.ui.components.rememberYuberaPressInteractionSource
import com.yubera.app.core.ui.components.yuberaPressScale
import com.yubera.app.core.ui.theme.YuberaBackground
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaOnBackground
import com.yubera.app.core.ui.theme.YuberaPrimary
import com.yubera.app.core.ui.theme.YuberaSurface
import com.yubera.app.data.auth.YuberaCollectionSummary
import com.yubera.app.data.auth.YuberaCommunityActionRequest
import com.yubera.app.data.auth.YuberaCommunityProfile
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException

@Composable
fun PublicProfileScreen(
    userId: String,
    onBack: () -> Unit,
    onCollectionClick: (String) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()
    val catalog by viewModel.catalog.collectAsState()
    var profile by remember(userId) { mutableStateOf<YuberaCommunityProfile?>(null) }
    var collections by remember(userId) { mutableStateOf<List<YuberaCollectionSummary>>(emptyList()) }
    var loading by remember(userId) { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableStateOf(0) }
    var coverDay by remember(userId) { mutableStateOf(collectionCoverUtcDay(System.currentTimeMillis())) }

    LaunchedEffect(userId) {
        while (true) {
            val now = System.currentTimeMillis()
            val nextUtcDay = (collectionCoverUtcDay(now) + 1L) * 86_400_000L
            delay((nextUtcDay - now).coerceAtLeast(1L))
            coverDay = collectionCoverUtcDay(System.currentTimeMillis())
        }
    }
    val coverIds = rememberCollectionCoverIds(collections, catalog, coverDay)

    LaunchedEffect(userId, refresh) {
        loading = true
        error = null
        try {
            val response = viewModel.loadPublicProfile(userId)
            profile = response.profile
            collections = response.collections
            if (response.profile == null) error = response.error ?: "Профиль недоступен."
        } catch (cause: Exception) {
            if (cause is CancellationException) throw cause
            error = cause.message ?: "Не удалось загрузить профиль."
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(YuberaBackground)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) { YuberaLogo(width = 126.dp) }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                val interaction = rememberYuberaPressInteractionSource()
                TextButton(onBack, modifier = Modifier.yuberaPressScale(interaction), interactionSource = interaction) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = YuberaOnBackground)
                }
                Text("Профиль пользователя", color = YuberaOnBackground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = YuberaPrimary) }
            profile == null -> Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(error ?: "Профиль недоступен.", color = YuberaMuted)
                OutlinedButton(onClick = { refresh++ }) { Text("Повторить") }
            }
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = YuberaSurface)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            AsyncImage(
                                model = profile?.photoUrl ?: profile?.avatarUrl,
                                contentDescription = profile?.displayName,
                                modifier = Modifier.size(88.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Text(profile?.customName?.takeIf(String::isNotBlank) ?: profile?.displayName.orEmpty(), color = YuberaOnBackground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            profile?.username?.takeIf(String::isNotBlank)?.let { Text("@$it", color = YuberaMuted, style = MaterialTheme.typography.labelMedium) }
                            profile?.bio?.takeIf(String::isNotBlank)?.let { Text(it, color = YuberaOnBackground, style = MaterialTheme.typography.bodyMedium) }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                PublicProfileStat(profile?.followers ?: 0, "Подписчики")
                                PublicProfileStat(profile?.following ?: 0, "Подписки")
                                PublicProfileStat(profile?.publicCollections ?: 0, "Подборки")
                            }
                            Button(
                                onClick = {
                                    val current = profile ?: return@Button
                                    if (busy) return@Button
                                    scope.launch {
                                        busy = true
                                        try {
                                            viewModel.followPerson(current.id, !current.isFollowing)
                                            refresh++
                                        } catch (cause: Exception) {
                                            error = cause.message ?: "Не удалось изменить подписку."
                                        } finally {
                                            busy = false
                                        }
                                    }
                                },
                                enabled = !busy,
                                colors = ButtonDefaults.buttonColors(containerColor = YuberaPrimary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                else Icon(Icons.Default.Group, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(if (profile?.isFollowing == true) "Отписаться" else "Подписаться", modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    }
                }
                item { Text("Публичные подборки", color = YuberaOnBackground, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                if (collections.isEmpty()) {
                    item { Text("Публичных подборок пока нет.", color = YuberaMuted) }
                } else {
                    items(collections, key = YuberaCollectionSummary::id) { collection ->
                        val coverId = coverIds[collection.id]
                        val coverUrl = catalog.firstOrNull { it.id == coverId }?.posterUrl
                        Card(
                            onClick = { onCollectionClick(collection.id) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = YuberaSurface),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                AsyncImage(model = coverUrl, contentDescription = collection.title, modifier = Modifier.size(width = 92.dp, height = 76.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(collection.title, color = YuberaOnBackground, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(collection.description, color = YuberaMuted, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("${collection.title_count} тайтлов · ${collection.like_count} лайков", color = YuberaMuted, style = MaterialTheme.typography.labelSmall)
                                }
                                Icon(Icons.Default.Public, contentDescription = "Публичная", tint = YuberaPrimary)
                            }
                        }
                    }
                }
            }
        }
        error?.takeIf { profile != null }?.let {
            Text(it, color = YuberaMuted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(12.dp))
        }
    }
}

@Composable
private fun PublicProfileStat(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), color = YuberaOnBackground, fontWeight = FontWeight.Bold)
        Text(label, color = YuberaMuted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun PublicCollectionDetailScreen(
    collectionId: String,
    onBack: () -> Unit,
    onAnimeClick: (String) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()
    val catalog by viewModel.catalog.collectAsState()
    var collection by remember(collectionId) { mutableStateOf<YuberaCollectionSummary?>(null) }
    var loading by remember(collectionId) { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var liked by remember(collectionId) { mutableStateOf(false) }
    var likeCount by remember(collectionId) { mutableStateOf(0) }
    var refresh by remember { mutableStateOf(0) }

    LaunchedEffect(collectionId, refresh) {
        loading = true
        error = null
        try {
            val response = viewModel.loadCollection(collectionId)
            collection = response.collection
            liked = response.collection?.liked == true
            likeCount = response.collection?.like_count ?: 0
            if (response.collection == null) error = response.error ?: "Подборка не найдена."
        } catch (cause: Exception) {
            error = cause.message ?: "Не удалось загрузить подборку."
        } finally {
            loading = false
        }
    }
    val titles = collection?.animeIds.orEmpty().mapNotNull { id -> catalog.firstOrNull { it.id == id } }

    Column(Modifier.fillMaxSize().background(YuberaBackground)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) { YuberaLogo(width = 126.dp) }
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                val interaction = rememberYuberaPressInteractionSource()
                TextButton(onBack, modifier = Modifier.yuberaPressScale(interaction), interactionSource = interaction) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = YuberaOnBackground)
                }
                Text(collection?.title ?: "Подборка", color = YuberaOnBackground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = YuberaPrimary) }
            collection == null -> Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(error.orEmpty(), color = YuberaMuted)
                OutlinedButton(onClick = { refresh++ }) { Text("Повторить") }
            }
            else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = YuberaSurface), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(collection?.description.orEmpty(), color = YuberaMuted)
                            OutlinedButton(
                                onClick = {
                                    if (busy) return@OutlinedButton
                                    scope.launch {
                                        busy = true
                                        try {
                                            val target = !liked
                                            viewModel.performCommunityAction(YuberaCommunityActionRequest(action = "collection.like", id = collectionId, liked = target))
                                            refresh++
                                        } catch (cause: Exception) {
                                            error = cause.message ?: "Не удалось обновить отметку."
                                        } finally {
                                            busy = false
                                        }
                                    }
                                },
                                enabled = !busy,
                                border = BorderStroke(1.dp, YuberaPrimary)
                            ) {
                                Icon(if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = null, tint = YuberaPrimary)
                                Text("$likeCount", color = YuberaOnBackground, modifier = Modifier.padding(start = 6.dp))
                            }
                            Text("${collection?.title_count ?: titles.size} тайтлов", color = YuberaMuted, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                if (titles.isEmpty()) {
                    item { Text("В подборке пока нет тайтлов в каталоге приложения.", color = YuberaMuted) }
                } else {
                    items(titles, key = AnimeCatalogItem::id) { anime ->
                        Card(
                            onClick = { onAnimeClick(anime.id) },
                            colors = CardDefaults.cardColors(containerColor = YuberaSurface),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                AsyncImage(model = anime.posterUrl, contentDescription = anime.title, modifier = Modifier.size(width = 72.dp, height = 100.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Fit)
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(anime.title, color = YuberaOnBackground, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(listOfNotNull(anime.kind, anime.year.takeIf { it > 0 }?.toString()).joinToString(" · "), color = YuberaMuted, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
        error?.takeIf { collection != null }?.let {
            Text(it, color = YuberaMuted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(12.dp))
        }
    }
}
