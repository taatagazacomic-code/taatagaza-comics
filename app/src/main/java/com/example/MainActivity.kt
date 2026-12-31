package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.AppPreferences
import com.example.ui.MainViewModel
import com.example.ui.screens.BackendScreen
import com.example.ui.screens.ComicDetailScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LiveScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.theme.TaatagazaTheme
import kotlinx.coroutines.launch

private object NavRoutes {
    const val LIVE = "live"
    const val EXPLORE = "explore"
    const val LIBRARY = "library"
    const val BACKEND = "backend"
    const val DETAIL = "detail/{seriesId}"
    const val READER = "reader/{seriesId}/{chapterNumber}"

    fun detail(seriesId: String) = "detail/$seriesId"
    fun reader(seriesId: String, chapterNumber: Int) = "reader/$seriesId/$chapterNumber"
}

private enum class TopTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    LIVE(NavRoutes.LIVE, R.string.nav_live, Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    EXPLORE(NavRoutes.EXPLORE, R.string.nav_explore, Icons.Rounded.Explore, Icons.Outlined.Explore),
    LIBRARY(NavRoutes.LIBRARY, R.string.nav_library, Icons.Rounded.Bookmarks, Icons.Outlined.Bookmarks),
    BACKEND(NavRoutes.BACKEND, R.string.nav_backend, Icons.Rounded.Dns, Icons.Outlined.Dns),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            TaatagazaTheme(darkTheme = uiState.prefs.darkTheme) {
                TaatagazaApp(
                    viewModel = viewModel,
                    uiState = uiState,
                )
            }
        }
    }
}

@Composable
private fun TaatagazaApp(
    viewModel: MainViewModel,
    uiState: com.example.ui.MainUiState,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelChrome = currentRoute in TopTab.entries.map { it.route }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showTopLevelChrome && !isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 0.dp,
                    ) {
                        TopTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val label = stringResource(tab.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (showTopLevelChrome) innerPadding else androidx.compose.foundation.layout.PaddingValues()),
            ) {
                if (showTopLevelChrome && isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        TopTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            val label = stringResource(tab.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("rail_tab_${tab.route}"),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.LIVE,
                    modifier = Modifier.weight(1f),
                ) {
                    composable(NavRoutes.LIVE) {
                        LiveScreen(
                            uiState = uiState,
                            isExpanded = isExpanded,
                            onSelectGenre = viewModel::selectGenre,
                            onOpenSeries = { id -> navController.navigate(NavRoutes.detail(id)) },
                            onContinueReading = { id, ch -> navController.navigate(NavRoutes.reader(id, ch)) },
                            onToggleBookmark = viewModel::toggleBookmark,
                            onOpenBackendHub = { navigateToTab(NavRoutes.BACKEND) },
                        )
                    }

                    composable(NavRoutes.EXPLORE) {
                        ExploreScreen(
                            uiState = uiState,
                            isExpanded = isExpanded,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSelectStatus = viewModel::selectStatusFilter,
                            onSelectSort = viewModel::selectSort,
                            onOpenSeries = { id -> navController.navigate(NavRoutes.detail(id)) },
                            onToggleBookmark = viewModel::toggleBookmark,
                        )
                    }

                    composable(NavRoutes.LIBRARY) {
                        LibraryScreen(
                            uiState = uiState,
                            isExpanded = isExpanded,
                            onOpenSeries = { id -> navController.navigate(NavRoutes.detail(id)) },
                            onContinueReading = { id, ch -> navController.navigate(NavRoutes.reader(id, ch)) },
                            onToggleBookmark = viewModel::toggleBookmark,
                            onClearHistory = viewModel::clearHistory,
                            onBrowseCatalog = { navigateToTab(NavRoutes.EXPLORE) },
                        )
                    }

                    composable(NavRoutes.BACKEND) {
                        BackendScreen(
                            uiState = uiState,
                            onTestAndSync = viewModel::testAndSyncBackend,
                            onResetUrl = { viewModel.updateApiBaseUrl(AppPreferences.DEFAULT_API_BASE_URL) },
                            onToggleDarkTheme = viewModel::toggleDarkTheme,
                            onShowMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                        )
                    }

                    composable(
                        route = NavRoutes.DETAIL,
                        arguments = listOf(navArgument("seriesId") { type = NavType.StringType }),
                    ) { entry ->
                        val seriesId = entry.arguments?.getString("seriesId").orEmpty()
                        val series = uiState.findSeries(seriesId)
                        if (series != null) {
                            ComicDetailScreen(
                                series = series,
                                isBookmarked = uiState.bookmarkIds.contains(series.id),
                                progress = uiState.progressFor(series.id),
                                onBack = { navController.popBackStack() },
                                onToggleBookmark = { viewModel.toggleBookmark(series.id) },
                                onOpenChapter = { chapter ->
                                    navController.navigate(NavRoutes.reader(series.id, chapter))
                                },
                            )
                        }
                    }

                    composable(
                        route = NavRoutes.READER,
                        arguments = listOf(
                            navArgument("seriesId") { type = NavType.StringType },
                            navArgument("chapterNumber") { type = NavType.IntType },
                        ),
                    ) { entry ->
                        val seriesId = entry.arguments?.getString("seriesId").orEmpty()
                        val chapterNumber = entry.arguments?.getInt("chapterNumber") ?: 1
                        val series = uiState.findSeries(seriesId)
                        if (series != null) {
                            ReaderScreen(
                                series = series,
                                chapterNumber = chapterNumber,
                                readerMode = uiState.prefs.readerMode,
                                onToggleReaderMode = viewModel::setReaderMode,
                                onSelectChapter = { nextChapter ->
                                    navController.navigate(NavRoutes.reader(series.id, nextChapter)) {
                                        popUpTo(NavRoutes.reader(series.id, chapterNumber)) {
                                            inclusive = true
                                        }
                                    }
                                },
                                onPageChanged = { page, total ->
                                    viewModel.saveReadingProgress(series.id, chapterNumber, page, total)
                                },
                                onClose = { navController.popBackStack() },
                            )
                        }
                    }
                }
            }
        }
    }
}
