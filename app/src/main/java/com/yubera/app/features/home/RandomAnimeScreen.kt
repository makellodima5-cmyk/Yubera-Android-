package com.yubera.app.features.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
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
import com.yubera.app.core.ui.components.rememberSystemAnimationsEnabled
import com.yubera.app.core.ui.components.rememberYuberaPressInteractionSource
import com.yubera.app.core.ui.components.yuberaPressScale
import com.yubera.app.core.ui.theme.YuberaBackground
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaOnBackground
import com.yubera.app.core.ui.theme.YuberaPrimary
import com.yubera.app.core.ui.theme.YuberaSurface
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class RandomAnimeUiState(
    val isLoading: Boolean = false,
    val anime: AnimeCatalogItem? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class RandomAnimeViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository
) : ViewModel() {
    private val mutableState = MutableStateFlow(RandomAnimeUiState())
    val state = mutableState.asStateFlow()

    init { chooseAnother() }

    fun chooseAnother() {
        val current = mutableState.value
        if (current.isLoading) return
        mutableState.value = current.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            val result = runCatching {
                runCatching { catalogRepository.refreshIfStale() }
                val available = catalogRepository.observeCatalog().first().filter { anime ->
                    anime.title.isNotBlank() && !anime.posterUrl.isNullOrBlank()
                }
                check(available.isNotEmpty()) {
                    "В каталоге пока нет доступных тайтлов. Проверьте подключение и повторите попытку."
                }
                RandomAnimeSelectionPolicy.choose(available, current.anime?.id)
                    ?: error("В каталоге пока нет доступных тайтлов. Проверьте подключение и повторите попытку.")
            }
            result.onSuccess { anime ->
                mutableState.value = RandomAnimeUiState(isLoading = false, anime = anime)
            }.onFailure { error ->
                if (error is CancellationException) throw error
                mutableState.value = mutableState.value.copy(
                    isLoading = false,
                    errorMessage = error.message?.takeIf(String::isNotBlank)
                        ?: "Не удалось подобрать тайтл. Попробуйте ещё раз."
                )
            }
        }
    }
}

@Composable
fun RandomAnimeScreen(
    onBack: () -> Unit,
    onAnimeClick: (String) -> Unit,
    viewModel: RandomAnimeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val motionEnabled = rememberSystemAnimationsEnabled()
    val cardAlpha by animateFloatAsState(
        targetValue = if (state.isLoading && state.anime != null) 0.68f else 1f,
        animationSpec = tween(if (motionEnabled) 160 else 0),
        label = "randomAnimeCardAlpha"
    )
    val diceRotation by animateFloatAsState(
        targetValue = if (state.isLoading) 360f else 0f,
        animationSpec = tween(if (motionEnabled) 650 else 0),
        label = "randomAnimeDiceRotation"
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(YuberaBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            YuberaLogo(width = 126.dp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            val backInteraction = rememberYuberaPressInteractionSource()
            TextButton(
                onClick = onBack,
                modifier = Modifier.yuberaPressScale(backInteraction),
                interactionSource = backInteraction,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
            ) { Text("‹", color = YuberaOnBackground, style = MaterialTheme.typography.headlineSmall) }
            Icon(Icons.Default.Casino, contentDescription = null, tint = YuberaPrimary, modifier = Modifier.size(22.dp))
            Text(
                "Случайное аниме",
                color = YuberaOnBackground,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        Text(
            "Мы выбрали для тебя тайтл из нашего каталога",
            color = YuberaMuted,
            style = MaterialTheme.typography.bodyMedium
        )

        Card(
            Modifier.fillMaxWidth().alpha(cardAlpha),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, YuberaMuted.copy(alpha = 0.5f)),
            colors = CardDefaults.cardColors(containerColor = YuberaSurface)
        ) {
            when {
                state.isLoading && state.anime == null -> Box(
                    Modifier.fillMaxWidth().height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = YuberaPrimary)
                }

                state.anime != null -> AnimatedVisibility(
                    visible = true,
                    enter = if (motionEnabled) fadeIn(tween(240)) else fadeIn(tween(0))
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RandomAnimeDetails(anime = state.anime!!)
                        Button(
                            onClick = { onAnimeClick(state.anime!!.id) },
                            enabled = !state.isLoading,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = YuberaPrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Text("Открыть аниме", modifier = Modifier.padding(start = 8.dp))
                        }
                        OutlinedButton(
                            onClick = viewModel::chooseAnother,
                            enabled = !state.isLoading,
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, YuberaPrimary),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            Icon(
                                Icons.Default.Casino,
                                contentDescription = null,
                                tint = YuberaPrimary,
                                modifier = Modifier.graphicsLayer { rotationZ = diceRotation }
                            )
                            Text("Ещё раз", color = YuberaOnBackground, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }

                else -> Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        state.errorMessage ?: "Не удалось подобрать тайтл.",
                        color = YuberaMuted
                    )
                    OutlinedButton(
                        onClick = viewModel::chooseAnother,
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, YuberaPrimary)
                    ) {
                        Icon(Icons.Default.Casino, contentDescription = null, tint = YuberaPrimary)
                        Text("Повторить", color = YuberaOnBackground, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun RandomAnimeDetails(anime: AnimeCatalogItem) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model = anime.posterUrl,
            contentDescription = anime.title,
            modifier = Modifier
                .width(164.dp)
                .height(250.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, YuberaPrimary, RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Fit
        )
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                anime.title,
                color = YuberaOnBackground,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (anime.originalTitle.isNotBlank() && anime.originalTitle != anime.title) {
                Text(
                    anime.originalTitle,
                    color = YuberaMuted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (anime.rating != null) {
                    Row(
                        Modifier.clip(RoundedCornerShape(50)).background(YuberaBackground).padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = "Рейтинг", tint = YuberaPrimary, modifier = Modifier.size(15.dp))
                        Text(String.format("%.1f", anime.rating), color = YuberaPrimary, style = MaterialTheme.typography.labelMedium)
                    }
                }
                if (anime.year > 0) MetaPill(anime.year.toString())
            }
            val metadata = listOfNotNull(
                anime.kind?.takeIf(String::isNotBlank),
                anime.episodes.takeIf { it > 0 }?.let { "$it сер." },
                anime.status.takeIf(String::isNotBlank)
            )
            metadata.forEach { MetaPill(it) }
            if (anime.genres.isNotEmpty()) {
                Text(
                    "Жанры: ${anime.genres.joinToString()}",
                    color = YuberaMuted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
    if (anime.description.isNotBlank()) {
        Text(
            anime.description,
            color = YuberaMuted,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MetaPill(value: String) {
    Box(
        Modifier.clip(RoundedCornerShape(50)).background(YuberaBackground).padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            value,
            color = YuberaOnBackground,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}
