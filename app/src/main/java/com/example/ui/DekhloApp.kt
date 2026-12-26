package com.example.ui

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.components.DekhloBrandLogo
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CreateScreen
import com.example.ui.screens.FollowingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.ShortsScreen
import com.example.ui.theme.DekhloRed
import com.example.ui.theme.DekhloTheme
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.viewmodel.DekhloViewModel

object DekhloRoutes {
    const val HOME = "home"
    const val SHORTS = "shorts?videoId={videoId}"
    const val CREATE = "create"
    const val FOLLOWING = "following"
    const val PROFILE = "profile"
    const val SEARCH = "search"
    const val CATEGORIES = "categories"
    const val CREATOR = "creator/{creatorId}"

    fun shortsRoute(videoId: String? = null): String =
        if (videoId == null) "shorts" else "shorts?videoId=$videoId"

    fun creatorRoute(creatorId: String): String = "creator/$creatorId"
}

private enum class TopLevelTab(
    val route: String,
    val baseRoute: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val isCreateAction: Boolean = false,
) {
    HOME(
        route = DekhloRoutes.HOME,
        baseRoute = "home",
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home",
    ),
    SHORTS(
        route = "shorts",
        baseRoute = "shorts",
        labelRes = R.string.nav_shorts,
        selectedIcon = Icons.Filled.SmartDisplay,
        unselectedIcon = Icons.Outlined.SmartDisplay,
        testTag = "nav_shorts",
    ),
    CREATE(
        route = DekhloRoutes.CREATE,
        baseRoute = "create",
        labelRes = R.string.nav_create,
        selectedIcon = Icons.Filled.Add,
        unselectedIcon = Icons.Filled.Add,
        testTag = "nav_create",
        isCreateAction = true,
    ),
    FOLLOWING(
        route = DekhloRoutes.FOLLOWING,
        baseRoute = "following",
        labelRes = R.string.nav_following,
        selectedIcon = Icons.Filled.Group,
        unselectedIcon = Icons.Outlined.Group,
        testTag = "nav_following",
    ),
    PROFILE(
        route = DekhloRoutes.PROFILE,
        baseRoute = "profile",
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile",
    ),
}

@Composable
fun DekhloApp(
    viewModel: DekhloViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: DekhloRoutes.HOME

    val isShortsActive = currentRoute.startsWith("shorts")
    val showTopLevelNav = TopLevelTab.entries.any { currentRoute.startsWith(it.baseRoute) }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            val useDarkIcons = !uiState.isDarkTheme && !isShortsActive
            controller.isAppearanceLightStatusBars = useDarkIcons
            controller.isAppearanceLightNavigationBars = useDarkIcons
        }
    }

    fun navigateToTab(tab: TopLevelTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = tab != TopLevelTab.SHORTS
        }
    }

    DekhloTheme(darkTheme = uiState.isDarkTheme) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            val useRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && showTopLevelNav) {
                    NavigationRail(
                        containerColor = if (isShortsActive) ObsidianBlack else MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding(),
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))
                        DekhloBrandLogo(showWordmark = false)
                        Spacer(modifier = Modifier.height(18.dp))
                        TopLevelTab.entries.forEach { tab ->
                            val selected = currentRoute.startsWith(tab.baseRoute)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    if (tab.isCreateAction) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = DekhloRed,
                                            modifier = Modifier.size(38.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = tab.selectedIcon,
                                                    contentDescription = stringResource(tab.labelRes),
                                                    tint = PureWhite,
                                                )
                                            }
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = if (isShortsActive) PureWhite else DekhloRed,
                                    selectedTextColor = if (isShortsActive) PureWhite else DekhloRed,
                                    unselectedIconColor = if (isShortsActive) PureWhite.copy(alpha = 0.65f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = if (isShortsActive) PureWhite.copy(alpha = 0.65f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = DekhloRed.copy(alpha = 0.16f),
                                ),
                                modifier = Modifier.testTag("rail_${tab.testTag}"),
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        NavHost(
                            navController = navController,
                            startDestination = DekhloRoutes.HOME,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            composable(DekhloRoutes.HOME) {
                                HomeScreen(
                                    uiState = uiState,
                                    onSelectCategory = viewModel::selectHomeCategory,
                                    onOpenSearch = { navController.navigate(DekhloRoutes.SEARCH) },
                                    onOpenCategories = { navController.navigate(DekhloRoutes.CATEGORIES) },
                                    onOpenShortVideo = { videoId ->
                                        navController.navigate(DekhloRoutes.shortsRoute(videoId))
                                    },
                                    onOpenCreator = { creatorId ->
                                        navController.navigate(DekhloRoutes.creatorRoute(creatorId))
                                    },
                                    onToggleLike = viewModel::toggleLike,
                                    onToggleSave = viewModel::toggleSave,
                                    onAddComment = viewModel::addLocalComment,
                                    onMarkNotificationsRead = viewModel::clearNotificationsRead,
                                )
                            }

                            composable(
                                route = DekhloRoutes.SHORTS,
                                arguments = listOf(
                                    navArgument("videoId") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    },
                                ),
                            ) { entry ->
                                val startVideoId = entry.arguments?.getString("videoId")
                                ShortsScreen(
                                    uiState = uiState,
                                    initialVideoId = startVideoId,
                                    onFeedModeChange = viewModel::setShortsFeedMode,
                                    onToggleLike = viewModel::toggleLike,
                                    onSetLiked = viewModel::setLiked,
                                    onToggleSave = viewModel::toggleSave,
                                    onToggleFollow = viewModel::toggleFollow,
                                    onAddComment = viewModel::addLocalComment,
                                    onOpenCreator = { creatorId ->
                                        navController.navigate(DekhloRoutes.creatorRoute(creatorId))
                                    },
                                    onOpenSearch = { navController.navigate(DekhloRoutes.SEARCH) },
                                )
                            }

                            composable(DekhloRoutes.CREATE) {
                                CreateScreen(
                                    draft = uiState.uploadDraft,
                                    onMediaPicked = viewModel::updateUploadMedia,
                                    onCaptionChange = viewModel::updateUploadCaption,
                                    onCategorySelect = viewModel::updateUploadCategory,
                                    onAspectChange = viewModel::updateUploadAspect,
                                    onVisibilityChange = viewModel::updateUploadVisibility,
                                    onAudioSelect = viewModel::updateUploadAudio,
                                    onToggleComments = viewModel::toggleUploadComments,
                                    onToggleDuets = viewModel::toggleUploadDuets,
                                    onReset = viewModel::resetUploadDraft,
                                )
                            }

                            composable(DekhloRoutes.FOLLOWING) {
                                FollowingScreen(
                                    uiState = uiState,
                                    onSetFilter = viewModel::setFollowingFilter,
                                    onOpenSearch = { navController.navigate(DekhloRoutes.SEARCH) },
                                    onOpenCreator = { creatorId ->
                                        navController.navigate(DekhloRoutes.creatorRoute(creatorId))
                                    },
                                    onOpenVideo = { videoId ->
                                        navController.navigate(DekhloRoutes.shortsRoute(videoId))
                                    },
                                    onToggleLike = viewModel::toggleLike,
                                    onToggleSave = viewModel::toggleSave,
                                    onAddComment = viewModel::addLocalComment,
                                )
                            }

                            composable(DekhloRoutes.PROFILE) {
                                ProfileScreen(
                                    uiState = uiState,
                                    creatorId = null,
                                    onBack = null,
                                    onToggleFollow = viewModel::toggleFollow,
                                    onOpenVideo = { videoId ->
                                        navController.navigate(DekhloRoutes.shortsRoute(videoId))
                                    },
                                    onToggleTheme = viewModel::toggleTheme,
                                )
                            }

                            composable(DekhloRoutes.SEARCH) {
                                SearchScreen(
                                    uiState = uiState,
                                    onQueryChange = viewModel::updateSearchQuery,
                                    onCommitSearch = viewModel::commitRecentSearch,
                                    onRemoveRecent = viewModel::removeRecentSearch,
                                    onBack = { navController.popBackStack() },
                                    onOpenVideo = { videoId ->
                                        navController.navigate(DekhloRoutes.shortsRoute(videoId))
                                    },
                                    onOpenCreator = { creatorId ->
                                        navController.navigate(DekhloRoutes.creatorRoute(creatorId))
                                    },
                                    onToggleFollow = viewModel::toggleFollow,
                                    onOpenCategories = { navController.navigate(DekhloRoutes.CATEGORIES) },
                                )
                            }

                            composable(DekhloRoutes.CATEGORIES) {
                                CategoriesScreen(
                                    categories = uiState.categories,
                                    onBack = { navController.popBackStack() },
                                    onSelectCategory = { categoryName ->
                                        viewModel.selectHomeCategory(categoryName)
                                        navigateToTab(TopLevelTab.HOME)
                                    },
                                )
                            }

                            composable(
                                route = DekhloRoutes.CREATOR,
                                arguments = listOf(
                                    navArgument("creatorId") { type = NavType.StringType },
                                ),
                            ) { entry ->
                                val creatorId = entry.arguments?.getString("creatorId")
                                ProfileScreen(
                                    uiState = uiState,
                                    creatorId = creatorId,
                                    onBack = { navController.popBackStack() },
                                    onToggleFollow = viewModel::toggleFollow,
                                    onOpenVideo = { videoId ->
                                        navController.navigate(DekhloRoutes.shortsRoute(videoId))
                                    },
                                    onToggleTheme = viewModel::toggleTheme,
                                )
                            }
                        }
                    }

                    if (!useRail && showTopLevelNav) {
                        DekhloBottomBar(
                            currentRoute = currentRoute,
                            forceDarkBar = isShortsActive,
                            onSelectTab = ::navigateToTab,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DekhloBottomBar(
    currentRoute: String,
    forceDarkBar: Boolean,
    onSelectTab: (TopLevelTab) -> Unit,
) {
    val barBg = if (forceDarkBar) ObsidianBlack else MaterialTheme.colorScheme.surface
    val borderColor = if (forceDarkBar) PureWhite.copy(alpha = 0.12f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
    val inactiveColor = if (forceDarkBar) PureWhite.copy(alpha = 0.62f) else MaterialTheme.colorScheme.onSurfaceVariant
    val activeColor = if (forceDarkBar) PureWhite else DekhloRed

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(barBg),
    ) {
        HorizontalDivider(color = borderColor, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(64.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            TopLevelTab.entries.forEach { tab ->
                val selected = currentRoute.startsWith(tab.baseRoute)
                if (tab.isCreateAction) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = false, radius = 28.dp),
                                onClick = { onSelectTab(tab) },
                            )
                            .testTag(tab.testTag),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DekhloRed,
                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .width(52.dp)
                                .height(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(tab.labelRes),
                                    tint = PureWhite,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = { onSelectTab(tab) },
                            )
                            .testTag(tab.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = stringResource(tab.labelRes),
                            tint = if (selected) activeColor else inactiveColor,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) activeColor else inactiveColor,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (selected) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(DekhloRed),
                            )
                        }
                    }
                }
            }
        }
    }
}
