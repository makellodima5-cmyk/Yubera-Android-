package com.yubera.app.features.home

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil3.compose.AsyncImage
import com.yubera.app.core.catalog.AnimeCatalogItem
import com.yubera.app.core.catalog.CatalogRepository
import com.yubera.app.core.ui.components.YuberaLogo
import com.yubera.app.core.ui.components.rememberYuberaPressInteractionSource
import com.yubera.app.core.ui.components.yuberaPressScale
import com.yubera.app.core.ui.theme.YuberaBackground
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaOnBackground
import com.yubera.app.core.ui.theme.YuberaPrimary
import com.yubera.app.core.ui.theme.YuberaSurface
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

data class EditorialCollectionTheme(
    val id: String,
    val title: String,
    val description: String,
    val keywords: List<String>
)

data class EditorialCollectionData(
    val theme: EditorialCollectionTheme,
    val anime: List<AnimeCatalogItem>,
    val posterAnime: List<AnimeCatalogItem>
)

object EditorialCollections {
    val themes = listOf(
        EditorialCollectionTheme("battles", "Эпичные сражения", "Динамичные сюжеты и масштабные битвы", listOf("action", "экшен", "боев", "military", "военн", "martial", "боевое искусство")),
        EditorialCollectionTheme("romance", "Романтика и тёплые истории", "О чувствах, доверии и важных встречах", listOf("romance", "романтик", "любов", "drama", "драм")),
        EditorialCollectionTheme("fantasy", "Мир фэнтези", "Волшебные миры, приключения и магия", listOf("fantasy", "фэнтези", "magic", "маг")),
        EditorialCollectionTheme("adventure", "Путешествия и приключения", "Неизведанные миры и большие открытия", listOf("adventure", "приключ", "travel", "путеше")),
        EditorialCollectionTheme("cozy", "Уютный вечер", "Спокойные истории для отдыха и настроения", listOf("slice of life", "повседнев", "comedy", "комед", "iyashikei", "исцел"))
    )

    fun matching(theme: EditorialCollectionTheme, catalog: List<AnimeCatalogItem>): List<AnimeCatalogItem> {
        return catalog.filter { anime ->
            anime.title.isNotBlank() && !anime.posterUrl.isNullOrBlank() &&
                anime.genres.any { genre -> theme.keywords.any { keyword -> genre.contains(keyword, ignoreCase = true) } }
        }
    }

    fun resolve(theme: EditorialCollectionTheme, catalog: List<AnimeCatalogItem>, storedIds: List<String>): EditorialCollectionData {
        val matching = matching(theme, catalog)
        val selected = storedIds.mapNotNull { id -> matching.firstOrNull { it.id == id } }.distinctBy { it.id }
        val expectedPosterCount = matching.size.coerceAtMost(3)
        val posters = when {
            expectedPosterCount == 0 -> emptyList()
            selected.size >= expectedPosterCount -> selected.take(expectedPosterCount)
            else -> {
                val selectedIds = selected.mapTo(hashSetOf()) { it.id }
                selected + matching.filterNot { it.id in selectedIds }.shuffled(Random.Default)
                    .take(expectedPosterCount - selected.size)
            }
        }
        return EditorialCollectionData(theme, matching, posters)
    }
}

@HiltViewModel
class EditorialCollectionsViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository,
    @ApplicationContext context: Context
) : ViewModel() {
    private val preferences = context.getSharedPreferences("yubera_editorial_collection_posters", Context.MODE_PRIVATE)
    val catalog = catalogRepository.observeCatalog().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch {
            try {
                catalogRepository.refreshIfStale()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // The cached catalog remains available; this screen can render it offline.
            }
        }
    }

    fun resolve(theme: EditorialCollectionTheme): EditorialCollectionData {
        val currentCatalog = catalog.value
        val key = "poster_ids_${theme.id}"
        val stored = preferences.getString(key, null)?.split("|")?.filter(String::isNotBlank).orEmpty()
        val resolved = EditorialCollections.resolve(theme, currentCatalog, stored)
        val posterIds = resolved.posterAnime.map { it.id }
        if (posterIds.isNotEmpty() && posterIds != stored) {
            preferences.edit().putString(key, posterIds.joinToString("|")).apply()
        }
        return resolved
    }
}

@Composable
fun EditorialCollectionsScreen(
    onBack: () -> Unit,
    onCollectionClick: (String) -> Unit,
    viewModel: EditorialCollectionsViewModel = hiltViewModel()
) {
    val catalog by viewModel.catalog.collectAsState()
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { YuberaLogo(width = 126.dp) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            val interaction = rememberYuberaPressInteractionSource()
            TextButton(onClick = onBack, modifier = Modifier.yuberaPressScale(interaction), interactionSource = interaction) { Icon(Icons.Default.ArrowBack, "Назад", tint = YuberaOnBackground) }
            Text("Подборки", color = YuberaOnBackground, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        Text("Тематические коллекции аниме от YUBERA", color = YuberaMuted, style = MaterialTheme.typography.bodySmall)
        if (catalog.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = YuberaPrimary) }
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(EditorialCollections.themes, key = EditorialCollectionTheme::id) { theme ->
                    val collection = remember(theme, catalog) { viewModel.resolve(theme) }
                    val interaction = rememberYuberaPressInteractionSource()
                    Card(onClick = { onCollectionClick(theme.id) }, modifier = Modifier.fillMaxWidth().yuberaPressScale(interaction), interactionSource = interaction, colors = CardDefaults.cardColors(containerColor = YuberaSurface), shape = RoundedCornerShape(16.dp)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PosterFan(collection.posterAnime, Modifier.width(116.dp).height(118.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(theme.title, color = YuberaOnBackground, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(theme.description, color = YuberaMuted, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${collection.anime.size} ${RussianTitleCount.label(collection.anime.size)}", color = YuberaPrimary, style = MaterialTheme.typography.labelSmall)
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = YuberaPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditorialCollectionDetailScreen(
    collectionId: String,
    onBack: () -> Unit,
    onAnimeClick: (String) -> Unit,
    viewModel: EditorialCollectionsViewModel = hiltViewModel()
) {
    val catalog by viewModel.catalog.collectAsState()
    val theme = EditorialCollections.themes.firstOrNull { it.id == collectionId }
    val collection = theme?.let { remember(it, catalog) { viewModel.resolve(it) } }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val interaction = rememberYuberaPressInteractionSource()
            TextButton(onClick = onBack, modifier = Modifier.yuberaPressScale(interaction), interactionSource = interaction) { Icon(Icons.Default.ArrowBack, "Назад", tint = YuberaOnBackground) }
            Text(theme?.title ?: "Подборка", color = YuberaOnBackground, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        if (collection == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = YuberaPrimary) }
        } else {
            PosterFan(collection.posterAnime, Modifier.fillMaxWidth().height(150.dp))
            Text(collection.theme.title, color = YuberaOnBackground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(collection.theme.description, color = YuberaMuted)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Layers, null, tint = YuberaPrimary)
                Text(" ${collection.anime.size} ${RussianTitleCount.label(collection.anime.size)}", color = YuberaPrimary)
            }
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(collection.anime, key = AnimeCatalogItem::id) { anime ->
                    val interaction = rememberYuberaPressInteractionSource()
                    Card(onClick = { onAnimeClick(anime.id) }, modifier = Modifier.fillMaxWidth().yuberaPressScale(interaction), interactionSource = interaction, colors = CardDefaults.cardColors(containerColor = YuberaSurface), shape = RoundedCornerShape(12.dp)) {
                        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(anime.posterUrl, anime.title, Modifier.width(72.dp).height(96.dp))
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

@Composable
private fun PosterFan(anime: List<AnimeCatalogItem>, modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        val posters = anime.take(3)
        if (posters.isNotEmpty()) {
            posters.getOrNull(0)?.let { AsyncImage(it.posterUrl, it.title, Modifier.align(Alignment.Center).offset(x = (-28).dp).width(64.dp).height(96.dp).graphicsLayer(rotationZ = -10f), contentScale = androidx.compose.ui.layout.ContentScale.Crop) }
            posters.getOrNull(1)?.let { AsyncImage(it.posterUrl, it.title, Modifier.align(Alignment.Center).width(70.dp).height(108.dp).graphicsLayer(rotationZ = 0f), contentScale = androidx.compose.ui.layout.ContentScale.Crop) }
            posters.getOrNull(2)?.let { AsyncImage(it.posterUrl, it.title, Modifier.align(Alignment.Center).offset(x = 28.dp).width(64.dp).height(96.dp).graphicsLayer(rotationZ = 10f), contentScale = androidx.compose.ui.layout.ContentScale.Crop) }
        }
    }
}

object RussianTitleCount {
    fun label(count: Int): String = when {
        count % 10 == 1 && count % 100 != 11 -> "тайтл"
        count % 10 in 2..4 && count % 100 !in 12..14 -> "тайтла"
        else -> "тайтлов"
    }
}
