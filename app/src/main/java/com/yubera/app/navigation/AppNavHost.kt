package com.yubera.app.navigation

import android.net.Uri
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import com.yubera.app.PendingAnimeRoute
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.navArgument
import com.yubera.app.core.ui.theme.YuberaBackground
import com.yubera.app.core.ui.components.rememberSystemAnimationsEnabled
import com.yubera.app.core.ui.theme.YuberaMuted
import com.yubera.app.core.ui.theme.YuberaPrimary
import com.yubera.app.core.ui.theme.YuberaSurface
import com.yubera.app.features.anime.AnimeDetailScreen
import com.yubera.app.features.catalog.CatalogScreen
import com.yubera.app.features.home.RandomAnimeScreen
import com.yubera.app.features.home.EditorialCollectionsScreen
import com.yubera.app.features.home.EditorialCollectionDetailScreen
import com.yubera.app.features.home.HomeScreen
import com.yubera.app.features.home.HomeCategoryScreen
import com.yubera.app.features.home.HomeViewModel
import com.yubera.app.features.home.HomeSimpleDestination
import com.yubera.app.features.my.MyScreen
import com.yubera.app.features.news.NewsScreen
import com.yubera.app.features.news.NewsViewModel
import com.yubera.app.features.news.NewsDetailScreen
import com.yubera.app.features.news.NewsBookmarksScreen
import com.yubera.app.features.notifications.NotificationsScreen
import com.yubera.app.features.player.PlayerScreen
import com.yubera.app.features.profile.AboutScreen
import com.yubera.app.features.profile.FriendsScreen
import com.yubera.app.features.profile.PublicProfileScreen
import com.yubera.app.features.profile.PublicCollectionDetailScreen
import com.yubera.app.features.profile.ProfileScreen
import com.yubera.app.features.profile.ProfileEditScreen
import com.yubera.app.features.profile.ProfileCollectionsScreen
import com.yubera.app.features.profile.CollectionFormScreen
import com.yubera.app.features.profile.ProfileCollectionDetailScreen
import com.yubera.app.features.profile.SettingsViewModel
import com.yubera.app.features.support.SupportScreen

@Composable
fun AppNavHost(
    pendingAnimeRoute: PendingAnimeRoute? = null,
    onAnimeRouteHandled: () -> Unit = {},
    openNotificationsOnLaunch: Boolean = false,
    onNotificationsRouteHandled: () -> Unit = {}
) {
    val navController = rememberNavController()
    val systemAnimationsEnabled = rememberSystemAnimationsEnabled()
    LaunchedEffect(pendingAnimeRoute) {
        val route = pendingAnimeRoute ?: return@LaunchedEffect
        if (route.episodeNumber != null) {
            navController.navigate("player/${Uri.encode(route.animeId)}?episode=${route.episodeNumber}") { launchSingleTop = true }
        } else {
            navController.navigate("anime/${Uri.encode(route.animeId)}") { launchSingleTop = true }
        }
        onAnimeRouteHandled()
    }
    LaunchedEffect(openNotificationsOnLaunch) {
        if (openNotificationsOnLaunch) {
            navController.navigate("notifications") { launchSingleTop = true }
            onNotificationsRouteHandled()
        }
    }
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route
    var catalogResetNonce by remember { mutableIntStateOf(0) }
    var myResetNonce by remember { mutableIntStateOf(0) }
    var profileResetNonce by remember { mutableIntStateOf(0) }
    val isDetailRoute = currentRoute == "notifications" || currentRoute == "random-anime" || currentRoute?.startsWith("anime/") == true ||
        currentRoute?.startsWith("player/") == true || currentRoute?.startsWith("news/") == true || currentRoute?.startsWith("my-list/") == true || currentRoute == "news-bookmarks"

    Scaffold(
        containerColor = YuberaBackground,
        bottomBar = {
            if (!isDetailRoute) {
                NavigationBar(containerColor = YuberaBackground) {
                    AppDestination.all.forEach { destination ->
                        NavigationBarItem(
                            modifier = Modifier.testTag("bottom-nav-${destination.route}"),
                            selected = currentRoute == destination.route ||
                                (currentRoute?.startsWith("profile-") == true && destination.route == AppDestination.Profile.route) ||
                                (currentRoute == "support" && destination.route == AppDestination.Home.route),
                            onClick = {
                                if (currentRoute == destination.route) {
                                    when (destination.route) {
                                        AppDestination.Catalog.route -> catalogResetNonce++
                                        AppDestination.My.route -> myResetNonce++
                                        AppDestination.Profile.route -> profileResetNonce++
                                    }
                                } else {
                                    navController.navigate(destination.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                androidx.compose.material3.Icon(
                                    destination.icon,
                                    contentDescription = destination.label
                                )
                            },
                            label = { androidx.compose.material3.Text(destination.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = YuberaPrimary,
                                selectedTextColor = YuberaPrimary,
                                unselectedIconColor = YuberaMuted,
                                unselectedTextColor = YuberaMuted,
                                indicatorColor = YuberaSurface
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Home.route,
            modifier = Modifier.padding(padding),
            enterTransition = { if (systemAnimationsEnabled) fadeIn(tween(190)) + slideInHorizontally(tween(190), initialOffsetX = { it / 12 }) else EnterTransition.None },
            exitTransition = { if (systemAnimationsEnabled) fadeOut(tween(160)) + slideOutHorizontally(tween(160), targetOffsetX = { -it / 24 }) else ExitTransition.None },
            popEnterTransition = { if (systemAnimationsEnabled) fadeIn(tween(190)) + slideInHorizontally(tween(190), initialOffsetX = { -it / 12 }) else EnterTransition.None },
            popExitTransition = { if (systemAnimationsEnabled) fadeOut(tween(160)) + slideOutHorizontally(tween(160), targetOffsetX = { it / 24 }) else ExitTransition.None }
        ) {
            composable(AppDestination.Home.route) {
                HomeScreen(
                    onAnimeClick = { id -> navController.navigate("anime/${Uri.encode(id)}") },
                    onContinueClick = { id, episode ->
                        val route = "player/${Uri.encode(id)}" + (episode?.let { "?episode=$it" } ?: "")
                        navController.navigate(route)
                    },
                    onRandomAnimeClick = { navController.navigate("random-anime") },
                    onCollectionsClick = { navController.navigate("collections") },
                    onNotificationsClick = { navController.navigate("notifications") },
                    onViewAll = { category -> navController.navigate("home-list/${Uri.encode(category)}") },
                    onSupportClick = { navController.navigate("support") }
                )
            }
            composable(
                route = "home-list/{category}",
                arguments = listOf(navArgument("category") { type = NavType.StringType })
            ) { backStackEntry ->
                val category = backStackEntry.arguments?.getString("category").orEmpty()
                val homeEntry = remember(backStackEntry) { navController.getBackStackEntry(AppDestination.Home.route) }
                val sharedHomeViewModel: HomeViewModel = hiltViewModel(homeEntry)
                HomeCategoryScreen(
                    category = category,
                    onAnimeClick = { id -> navController.navigate("anime/${Uri.encode(id)}") },
                    onContinueClick = { id, episode ->
                        val route = "player/${Uri.encode(id)}" + (episode?.let { "?episode=$it" } ?: "")
                        navController.navigate(route)
                    },
                    onBack = { navController.popBackStack() },
                    viewModel = sharedHomeViewModel
                )
            }
            composable("random-anime") {
                RandomAnimeScreen(
                    onBack = { navController.popBackStack() },
                    onAnimeClick = { id -> navController.navigate("anime/${Uri.encode(id)}") }
                )
            }
            composable("collections") {
                EditorialCollectionsScreen(
                    onBack = { navController.popBackStack() },
                    onCollectionClick = { id -> navController.navigate("editorial-collection/${Uri.encode(id)}") }
                )
            }
            composable("editorial-collection/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                EditorialCollectionDetailScreen(
                    collectionId = entry.arguments?.getString("id").orEmpty(),
                    onBack = { navController.popBackStack() },
                    onAnimeClick = { id -> navController.navigate("anime/${Uri.encode(id)}") }
                )
            }
            composable("notifications") {
                NotificationsScreen(
                    onBack = { navController.popBackStack() },
                    onAnimeClick = { id -> navController.navigate("anime/${Uri.encode(id)}") }
                )
            }
            composable(AppDestination.Catalog.route) {
                CatalogScreen(onAnimeClick = { anime -> navController.navigate("anime/${Uri.encode(anime.id)}") }, onNotificationsClick = { navController.navigate("notifications") }, resetKey = catalogResetNonce)
            }
            composable(AppDestination.My.route) {
                MyScreen(onAnimeClick = { id -> navController.navigate("anime/${Uri.encode(id)}") }, onOpenSection = { section -> if(section.isBlank()) navController.popBackStack() else navController.navigate("my-list/${Uri.encode(section)}") }, onNotificationsClick = { navController.navigate("notifications") }, resetKey = myResetNonce)
            }
            composable("my-list/{section}", arguments = listOf(navArgument("section") { type = NavType.StringType })) { entry -> MyScreen(onAnimeClick = { id -> navController.navigate("anime/${Uri.encode(id)}") }, onOpenSection = { navController.popBackStack() }, section = entry.arguments?.getString("section")) }
            composable(AppDestination.News.route) { backStackEntry ->
                val newsViewModel: NewsViewModel = hiltViewModel(backStackEntry)
                NewsScreen(viewModel = newsViewModel, onArticleClick = { id -> navController.navigate("news/$id") }, onBookmarksClick = { navController.navigate("news-bookmarks") }, onNotificationsClick = { navController.navigate("notifications") })
            }
            composable("news-bookmarks") { backStackEntry ->
                val feedEntry = remember(backStackEntry) { navController.getBackStackEntry(AppDestination.News.route) }
                val newsViewModel: NewsViewModel = hiltViewModel(feedEntry)
                NewsBookmarksScreen(viewModel = newsViewModel, onBack = { navController.popBackStack() }, onArticleClick = { id -> navController.navigate("news/$id") })
            }
            composable(AppDestination.Profile.route) { entry ->
                val profileViewModel: SettingsViewModel = hiltViewModel(entry)
                ProfileScreen(
                    viewModel = profileViewModel,
                    resetKey = profileResetNonce,
                    onEditProfile = { navController.navigate("profile-edit") },
                    onNotifications = { navController.navigate("notifications") },
                    onFriends = { navController.navigate("profile-friends") },
                    onLegal = { navController.navigate("profile-legal") },
                    onAbout = { navController.navigate("profile-about") },
                    onAllCollections = { navController.navigate("profile-collections") },
                    onCollection = { id -> navController.navigate("profile-collection/${Uri.encode(id)}") }
                )
            }
            composable("profile-edit") { editEntry ->
                val profileEntry = remember(editEntry) { navController.getBackStackEntry(AppDestination.Profile.route) }
                val profileViewModel: SettingsViewModel = hiltViewModel(profileEntry)
                ProfileEditScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = {
                        profileViewModel.refreshAccountProfile()
                        navController.popBackStack()
                    }
                )
            }
            composable("profile-friends") {
                FriendsScreen(
                    onBack = { navController.popBackStack() },
                    onProfileClick = { userId -> navController.navigate("profile-public/${Uri.encode(userId)}") }
                )
            }
            composable("profile-public/{userId}", arguments = listOf(navArgument("userId") { type = NavType.StringType })) { entry ->
                PublicProfileScreen(
                    userId = entry.arguments?.getString("userId").orEmpty(),
                    onBack = { navController.popBackStack() },
                    onCollectionClick = { id -> navController.navigate("profile-public-collection/${Uri.encode(id)}") }
                )
            }
            composable("profile-public-collection/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                PublicCollectionDetailScreen(
                    collectionId = entry.arguments?.getString("id").orEmpty(),
                    onBack = { navController.popBackStack() },
                    onAnimeClick = { id -> navController.navigate("anime/${Uri.encode(id)}") }
                )
            }
            composable("profile-legal") { HomeSimpleDestination("Правовая информация", "Пользовательское соглашение и политика конфиденциальности проекта.", { navController.popBackStack() }) }
            composable("profile-about") { AboutScreen(onBack = { navController.popBackStack() }) }
            composable("profile-collections") {
                ProfileCollectionsScreen(
                    onBack = { navController.popBackStack() },
                    onCollectionClick = { id -> navController.navigate("profile-collection/${Uri.encode(id)}") },
                    onCreateCollection = { navController.navigate("profile-collection-create") },
                    onEditCollection = { id -> navController.navigate("profile-collection-edit/${Uri.encode(id)}") }
                )
            }
            composable("profile-collection-create") { CollectionFormScreen(collectionId = null, onBack = { navController.popBackStack() }) }
            composable("profile-collection-edit/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                CollectionFormScreen(collectionId = entry.arguments?.getString("id"), onBack = { navController.popBackStack() })
            }
            composable("profile-collection/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry -> ProfileCollectionDetailScreen(collectionId = entry.arguments?.getString("id").orEmpty(), onBack = { navController.popBackStack() }, onAnimeClick = { id -> navController.navigate("anime/${Uri.encode(id)}") }) }
            composable("support") { SupportScreen(onBack = { navController.popBackStack() }) }
            composable(
                route = "anime/{animeId}",
                arguments = listOf(navArgument("animeId") { type = NavType.StringType })
            ) { backStackEntry ->
                AnimeDetailScreen(
                    onBack = { navController.popBackStack() },
                    onAnimeClick = { id -> navController.navigate("anime/${Uri.encode(id)}") },
                    onWatchClick = {
                        val id = backStackEntry.arguments?.getString("animeId").orEmpty()
                        navController.navigate("player/${Uri.encode(id)}")
                    }
                )
            }
            composable(
                route = "news/{articleId}",
                arguments = listOf(navArgument("articleId") { type = NavType.StringType })
            ) {
                NewsDetailScreen(onBack = { navController.popBackStack() }, onAnimeClick = { id -> navController.navigate("anime/${Uri.encode(id)}") })
            }
            composable(
                route = "player/{animeId}?episode={episode}",
                arguments = listOf(
                    navArgument("animeId") { type = NavType.StringType },
                    navArgument("episode") { type = NavType.IntType; defaultValue = -1 }
                )
            ) { backStackEntry ->
                PlayerScreen(
                    onBack = { navController.popBackStack() },
                    requestedEpisode = backStackEntry.arguments?.getInt("episode")?.takeIf { it > 0 }
                )
            }
        }
    }
}
