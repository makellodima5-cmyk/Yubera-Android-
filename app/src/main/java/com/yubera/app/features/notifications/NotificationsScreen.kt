package com.yubera.app.features.notifications

import android.text.format.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.yubera.app.core.database.dao.DeliveredEpisodeNotificationRow
import com.yubera.app.core.ui.components.YuberaLogo
import com.yubera.app.core.ui.components.rememberYuberaPressInteractionSource
import com.yubera.app.core.ui.components.yuberaPressScale
import com.yubera.app.core.ui.theme.YuberaBackground
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaOnBackground
import com.yubera.app.core.ui.theme.YuberaPrimary
import com.yubera.app.core.ui.theme.YuberaSurface

private val notificationFilters = listOf("Все", "Обновления", "Новости", "Система")

@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    onAnimeClick: (String) -> Unit,
    viewModel: NotificationsViewModel = hiltViewModel()
) {
    val notifications by viewModel.notifications.collectAsState()
    val catalog by viewModel.catalog.collectAsState()
    var selectedFilter by remember { mutableStateOf("Все") }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val visibleNotifications = when (selectedFilter) {
        "Все", "Обновления" -> notifications
        else -> emptyList()
    }

    Column(Modifier.fillMaxSize().background(YuberaBackground)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
                YuberaLogo(width = 126.dp)
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val backInteraction = rememberYuberaPressInteractionSource()
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.yuberaPressScale(backInteraction),
                    interactionSource = backInteraction,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                ) { Text("‹", color = YuberaOnBackground, style = MaterialTheme.typography.headlineSmall) }
                Text("Уведомления", color = YuberaOnBackground, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = viewModel::markAllRead,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, YuberaPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = YuberaOnBackground),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = YuberaPrimary, modifier = Modifier.size(16.dp))
                    Text("Прочитать все", maxLines = 1, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(start = 5.dp))
                }
                OutlinedButton(
                    onClick = viewModel::deleteRead,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, YuberaPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = YuberaOnBackground),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = YuberaPrimary, modifier = Modifier.size(16.dp))
                    Text("Удалить прочитанные", maxLines = 1, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(start = 5.dp))
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                notificationFilters.forEach { filter ->
                    val selected = filter == selectedFilter
                    OutlinedButton(
                        onClick = { selectedFilter = filter; expandedId = null },
                        border = BorderStroke(1.dp, if (selected) YuberaPrimary else YuberaMuted.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selected) YuberaPrimary.copy(alpha = 0.12f) else YuberaSurface,
                            contentColor = if (selected) YuberaPrimary else YuberaOnBackground
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                    ) { Text(filter, style = MaterialTheme.typography.labelMedium) }
                }
            }
        }

        if (visibleNotifications.isEmpty()) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    when (selectedFilter) {
                        "Новости" -> "Уведомлений о новостях пока нет."
                        "Система" -> "Системных уведомлений пока нет."
                        else -> "Уведомлений пока нет."
                    },
                    color = YuberaMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(visibleNotifications, key = { "${it.accountId}:${it.animeId}:${it.episodeNumber}" }) { item ->
                    val anime = catalog.firstOrNull { it.id == item.animeId }
                    val key = "${item.animeId}:${item.episodeNumber}"
                    EpisodeNotificationCard(
                        notification = item,
                        anime = anime,
                        expanded = expandedId == key,
                        onToggle = {
                            expandedId = if (expandedId == key) null else key
                            if (expandedId == key) viewModel.markRead(item)
                        },
                        onOpenAnime = { onAnimeClick(item.animeId) },
                        onDelete = { viewModel.delete(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EpisodeNotificationCard(
    notification: DeliveredEpisodeNotificationRow,
    anime: AnimeCatalogItem?,
    expanded: Boolean,
    onToggle: () -> Unit,
    onOpenAnime: () -> Unit,
    onDelete: () -> Unit
) {
    val poster = anime?.posterUrl
    Card(
        modifier = Modifier.fillMaxWidth().yuberaPressScale(rememberYuberaPressInteractionSource()),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (expanded) YuberaPrimary else YuberaMuted.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = YuberaSurface),
        onClick = onToggle
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (notification.readAtEpochMillis == null) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(YuberaPrimary))
                } else {
                    Spacer(Modifier.size(8.dp))
                }
                if (!poster.isNullOrBlank()) {
                    AsyncImage(
                        model = poster,
                        contentDescription = anime?.title,
                        modifier = Modifier.size(54.dp).clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        Modifier.size(54.dp).clip(RoundedCornerShape(10.dp)).background(YuberaBackground),
                        contentAlignment = Alignment.Center
                    ) { Text("♫", color = YuberaPrimary, style = MaterialTheme.typography.titleLarge) }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Вышла новая серия", color = YuberaOnBackground, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${anime?.title ?: "Аниме"} · серия ${notification.episodeNumber}",
                        color = YuberaMuted,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    DateUtils.getRelativeTimeSpanString(
                        notification.deliveredAtEpochMillis ?: notification.createdAtEpochMillis,
                        System.currentTimeMillis(),
                        DateUtils.MINUTE_IN_MILLIS
                    ).toString(),
                    color = YuberaMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
                Icon(
                    if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Свернуть уведомление" else "Раскрыть уведомление",
                    tint = YuberaPrimary
                )
            }
            if (expanded) {
                Divider(color = YuberaMuted.copy(alpha = 0.35f))
                Text(
                    "Для тайтла «${anime?.title ?: "Аниме"}» стала доступна серия ${notification.episodeNumber}.",
                    color = YuberaOnBackground,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onOpenAnime,
                        colors = ButtonDefaults.buttonColors(containerColor = YuberaPrimary),
                        modifier = Modifier.weight(1f)
                    ) { Text("Открыть аниме", maxLines = 1) }
                    OutlinedButton(
                            onClick = onDelete,
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, YuberaMuted.copy(alpha = 0.6f))
                        ) { 
                            Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Удалить", maxLines = 1, color = YuberaOnBackground, modifier = Modifier.padding(start = 4.dp))
                        }
                }
            }
        }
    }
}
