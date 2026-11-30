package com.yubera.app.features.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.yubera.app.core.ui.components.YuberaLogo
import com.yubera.app.core.ui.components.rememberYuberaPressInteractionSource
import com.yubera.app.core.ui.components.yuberaPressScale
import com.yubera.app.core.ui.theme.YuberaBackground
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaOnBackground
import com.yubera.app.core.ui.theme.YuberaPrimary
import com.yubera.app.core.ui.theme.YuberaSurface
import com.yubera.app.data.auth.YuberaCommunityPerson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class FriendsTab(val label: String, val direction: String?) {
    FOLLOWING("Подписки", null),
    FOLLOWERS("Подписчики", "followers")
}

@Composable
fun FriendsScreen(
    onBack: () -> Unit,
    onProfileClick: (String) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val account by viewModel.accountProfile.collectAsState()
    var tab by remember { mutableStateOf(FriendsTab.FOLLOWING) }
    var query by remember { mutableStateOf("") }
    var page by remember { mutableStateOf(0) }
    var hasMore by remember { mutableStateOf(false) }
    var total by remember { mutableStateOf(0) }
    var followingCount by remember { mutableStateOf<Int?>(null) }
    var followerCount by remember { mutableStateOf<Int?>(null) }
    var loading by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var mutationUserId by remember { mutableStateOf<String?>(null) }
    var requestNonce by remember { mutableStateOf(0) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val people = remember { mutableStateListOf<YuberaCommunityPerson>() }

    suspend fun fetchFirstPage(search: String) {
        val requestedTab = tab
        val requestedNonce = requestNonce
        val normalizedSearch = search.take(60)
        loading = true
        error = null
        page = 0
        try {
            val response = viewModel.loadPeoplePage(
                page = 0,
                direction = if (normalizedSearch.isBlank()) requestedTab.direction else null,
                query = normalizedSearch.takeIf(String::isNotBlank)
            )
            if (!response.error.isNullOrBlank()) {
                throw IllegalStateException(response.error)
            }
            // Ignore stale first-page responses after a tab/search change, even if the
            // underlying API call completes after the effect has been cancelled.
            if (requestedTab != tab || requestedNonce != requestNonce || normalizedSearch != query.trim().take(60)) return
            people.clear()
            people.addAll(response.users)
            total = response.total
            hasMore = response.hasMore
        } catch (cause: Exception) {
            if (cause is CancellationException) throw cause
            if (requestedTab != tab || requestedNonce != requestNonce || normalizedSearch != query.trim().take(60)) return
            people.clear()
            total = 0
            hasMore = false
            error = cause.message ?: "Не удалось загрузить пользователей."
        } finally {
            if (requestedTab == tab && requestedNonce == requestNonce && normalizedSearch == query.trim().take(60)) {
                loading = false
            }
        }
    }

    suspend fun refreshCounts() {
        try {
            followingCount = viewModel.loadPeoplePage(page = 0, direction = null).total
            followerCount = viewModel.loadPeoplePage(page = 0, direction = "followers").total
        } catch (cause: Exception) {
            if (cause is CancellationException) throw cause
            // Counts remain unavailable; the selected list still exposes its own total and retry state.
        }
    }

    LaunchedEffect(viewModel) { refreshCounts() }

    LaunchedEffect(query, tab, requestNonce) {
        val normalized = query.trim().take(60)
        if (normalized.isNotBlank()) delay(280)
        fetchFirstPage(normalized)
    }

    suspend fun loadMore() {
        if (loading || loadingMore || !hasMore) return
        loadingMore = true
        error = null
        val nextPage = page + 1
        try {
            val requestedQuery = query.trim().take(60)
            val requestedTab = tab
            val requestedNonce = requestNonce
            val response = viewModel.loadPeoplePage(
                page = nextPage,
                direction = if (requestedQuery.isBlank()) requestedTab.direction else null,
                query = requestedQuery.takeIf(String::isNotBlank)
            )
            if (!response.error.isNullOrBlank()) {
                throw IllegalStateException(response.error)
            }
            // Ignore a response if the user changed search/tab while the page was loading.
            if (requestedQuery != query.trim().take(60) || requestedTab != tab || requestedNonce != requestNonce) return
            val known = people.mapTo(hashSetOf()) { it.id }
            people.addAll(response.users.filterNot { it.id in known })
            page = nextPage
            hasMore = response.hasMore
            total = response.total
        } catch (cause: Exception) {
            if (cause is CancellationException) throw cause
            error = cause.message ?: "Не удалось загрузить следующую страницу."
        } finally {
            loadingMore = false
        }
    }

    suspend fun toggleFollow(person: YuberaCommunityPerson) {
        if (mutationUserId != null) return
        mutationUserId = person.id
        error = null
        try {
            val isFollowing = person.is_following || tab == FriendsTab.FOLLOWING && query.isBlank()
            viewModel.followPerson(person.id, !isFollowing)
            fetchFirstPage(query.trim())
            refreshCounts()
            viewModel.refreshCommunityProfile()
        } catch (cause: Exception) {
            if (cause is CancellationException) throw cause
            error = cause.message ?: "Не удалось обновить подписку."
        } finally {
            mutationUserId = null
        }
    }

    Column(Modifier.fillMaxSize().background(YuberaBackground)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
                YuberaLogo(width = 126.dp)
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val backInteraction = rememberYuberaPressInteractionSource()
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.yuberaPressScale(backInteraction),
                    interactionSource = backInteraction,
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = YuberaOnBackground)
                }
                Text(
                    "Друзья",
                    color = YuberaOnBackground,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
            }
            OutlinedTextField(
                shape = RoundedCornerShape(24.dp),
                value = query,
                onValueChange = { query = it.take(60); requestNonce++ },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Найти пользователя") }
            )
            TabRow(selectedTabIndex = if (tab == FriendsTab.FOLLOWING) 0 else 1) {
                FriendsTab.entries.forEach { item ->
                    val count = if (item == FriendsTab.FOLLOWING) followingCount else followerCount
                    Tab(
                        selected = tab == item,
                        onClick = { tab = item; query = ""; requestNonce++ },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(item.label)
                                count?.let {
                                    Text(
                                        it.toString(),
                                        color = if (tab == item) YuberaOnBackground else YuberaMuted,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.background(
                                            if (tab == item) YuberaPrimary.copy(alpha = 0.18f) else YuberaSurface,
                                            RoundedCornerShape(12.dp)
                                        ).padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    )
                }
            }
            if (query.isBlank() && tab == FriendsTab.FOLLOWING) {
                Text("Пользователи, на которых вы подписаны", color = YuberaMuted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
            } else if (query.isBlank()) {
                Text("Пользователи, которые подписаны на вас", color = YuberaMuted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
            }
            if (!loading && error == null) {
                Text("$total пользователей", color = YuberaMuted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 6.dp))
            }
        }

        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = YuberaPrimary)
            }
            error != null && people.isEmpty() -> Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(error.orEmpty(), color = YuberaMuted)
                OutlinedButton(onClick = { requestNonce++ }) { Text("Повторить") }
            }
            people.isEmpty() -> Column(Modifier.fillMaxWidth().padding(36.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.Group, contentDescription = null, tint = YuberaMuted, modifier = Modifier.size(40.dp))
                Text(
                    when {
                        query.isNotBlank() -> "Пользователи не найдены."
                        tab == FriendsTab.FOLLOWING -> "Вы пока ни на кого не подписаны."
                        else -> "Подписчиков пока нет."
                    },
                    color = YuberaMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(people, key = YuberaCommunityPerson::id) { person ->
                    FriendPersonCard(
                        person = person,
                        canToggle = true,
                        following = person.is_following || tab == FriendsTab.FOLLOWING && query.isBlank(),
                        busy = mutationUserId == person.id,
                        onClick = { onProfileClick(person.id) },
                        onFollow = { scope.launch { toggleFollow(person) } }
                    )
                }
                if (hasMore) {
                    item {
                        OutlinedButton(
                            onClick = { scope.launch { loadMore() } },
                            enabled = !loadingMore,
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, YuberaPrimary)
                        ) {
                            if (loadingMore) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            else Text("Загрузить ещё")
                        }
                    }
                }
                if (error != null) {
                    item { Text(error.orEmpty(), color = YuberaMuted, modifier = Modifier.padding(8.dp)) }
                }
            }
        }
        if (account.errorMessage != null) {
            Text(account.errorMessage.orEmpty(), color = YuberaMuted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(12.dp))
        }
    }
}

@Composable
private fun FriendPersonCard(
    person: YuberaCommunityPerson,
    canToggle: Boolean,
    following: Boolean,
    busy: Boolean,
    onClick: () -> Unit,
    onFollow: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, YuberaMuted.copy(alpha = 0.25f)),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = YuberaSurface)
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(52.dp)) {
                AsyncImage(
                    model = person.telegram_photo_url,
                    contentDescription = person.displayName,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                person.avatar_frame?.let { frame ->
                    profileFrameResource(frame)?.let { resource ->
                        Image(painterResource(resource), contentDescription = "Рамка аватара", modifier = Modifier.fillMaxSize())
                    }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(person.displayName, color = YuberaOnBackground, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                person.telegram_username?.takeIf(String::isNotBlank)?.let {
                    Text("@$it", color = YuberaMuted, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
                person.bio?.takeIf(String::isNotBlank)?.let {
                    Text(it, color = YuberaMuted, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            if (canToggle) {
                OutlinedButton(
                    onClick = onFollow,
                    enabled = !busy,
                    border = BorderStroke(1.dp, YuberaPrimary),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    if (busy) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    else {
                        Icon(if (following) Icons.Default.PersonRemove else Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(if (following) "Отписаться" else "Подписаться", modifier = Modifier.padding(start = 4.dp), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

