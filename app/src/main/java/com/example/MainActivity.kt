package com.example

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.LocalMetroFeedback
import com.example.ui.MetroViewModel
import com.example.ui.UiState
import com.example.ui.components.MetroBottomAppBar
import com.example.ui.components.MetroDrawerAction
import com.example.ui.components.MetroNavItem
import com.example.ui.components.MetroNavigationRail
import com.example.ui.components.MetroToastBanner
import com.example.ui.components.MetroWallpaperBackdrop
import com.example.ui.rememberMetroFeedback
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StartScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.screens.UserSearchDialog
import com.example.ui.theme.AnilistMetroTheme
import com.example.ui.theme.MetroWallpaper

object Routes {
  const val START = "start"
  const val SEARCH = "search"
  const val SCHEDULE = "schedule"
  const val LIBRARY = "library"
  const val YOU = "you"
  const val SETTINGS = "settings"
  const val ACTIVITY = "activity"
  const val DETAIL = "detail/{mediaId}"
  const val USER_PROFILE = "user/{username}"

  fun detail(mediaId: Int) = "detail/$mediaId"
  fun userProfile(username: String) = "user/${Uri.encode(username.trim())}"
}

class MainActivity : ComponentActivity() {
  private val metroViewModel: MetroViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    intent?.data?.let { metroViewModel.handleIncomingUri(it) }
    setContent {
      val prefsOrNull by metroViewModel.prefsLoaded.collectAsStateWithLifecycle()
      val prefs = prefsOrNull ?: return@setContent
      val accountState by metroViewModel.accountState.collectAsStateWithLifecycle()

      LaunchedEffect(prefs.darkTheme) {
        val barStyle = if (prefs.darkTheme) {
          SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        } else {
          SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
      }

      val feedback = rememberMetroFeedback(
        soundEnabled = prefs.soundEffectsEnabled,
        hapticsMode = prefs.hapticsMode,
      )

      val launchOAuth: (String) -> Unit = { clientId ->
        val trimmed = clientId.trim()
        if (trimmed.isNotBlank()) {
          metroViewModel.saveAnilistClientId(trimmed)
          val url = metroViewModel.buildOAuthUrl(trimmed)
          runCatching {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
          }.onFailure {
            metroViewModel.showToast("No browser available for AniList sign-in")
          }
        } else {
          metroViewModel.showToast("Enter your AniList Client ID first")
        }
      }

      AnilistMetroTheme(
        darkTheme = prefs.darkTheme,
        accent = prefs.accent,
        wallpaper = prefs.wallpaper,
        useMonet = prefs.useMonetTheme,
        monetAmoledBlack = prefs.monetAmoledBlack,
      ) {
        CompositionLocalProvider(LocalMetroFeedback provides feedback) {
          if (!prefs.onboardingCompleted) {
            OnboardingScreen(
              prefs = prefs,
              accountState = accountState,
              resolvedClientId = metroViewModel.resolvedClientId(prefs.anilistClientId),
              onDarkThemeChange = metroViewModel::setDarkTheme,
              onUseMonetThemeChange = metroViewModel::setUseMonetTheme,
              onMonetAmoledBlackChange = metroViewModel::setMonetAmoledBlack,
              onAccentChange = metroViewModel::setAccent,
              onToggleStreamingService = metroViewModel::toggleStreamingService,
              onSelectAllStreamingServices = metroViewModel::selectAllStreamingServices,
              onSelectFreeStreamingServices = metroViewModel::selectFreeStreamingServices,
              onClearStreamingServices = metroViewModel::clearStreamingServices,
              onConnectUsername = metroViewModel::connectAccountByUsername,
              onLaunchOAuthSignIn = launchOAuth,
              onFinish = metroViewModel::completeOnboarding,
            )
          } else {
            AnilistMetroApp(
              viewModel = metroViewModel,
              onLaunchOAuthSignIn = launchOAuth,
            )
          }
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    intent.data?.let { metroViewModel.handleIncomingUri(it) }
  }
}

@Composable
private fun AnilistMetroApp(
  viewModel: MetroViewModel,
  onLaunchOAuthSignIn: (String) -> Unit,
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: Routes.START

  val prefs by viewModel.prefs.collectAsStateWithLifecycle()
  val library by viewModel.library.collectAsStateWithLifecycle()
  val homeState by viewModel.homeState.collectAsStateWithLifecycle()
  val searchState by viewModel.searchState.collectAsStateWithLifecycle()
  val selectedDayOffset by viewModel.selectedDayOffset.collectAsStateWithLifecycle()
  val scheduleState by viewModel.scheduleState.collectAsStateWithLifecycle()
  val activityState by viewModel.activityState.collectAsStateWithLifecycle()
  val friendsActivityState by viewModel.friendsActivityState.collectAsStateWithLifecycle()
  val threadsState by viewModel.threadsState.collectAsStateWithLifecycle()
  val pendingMediaRoute by viewModel.pendingMediaRoute.collectAsStateWithLifecycle()
  val pendingCommunityTab by viewModel.pendingCommunityTab.collectAsStateWithLifecycle()
  val pendingUserRoute by viewModel.pendingUserRoute.collectAsStateWithLifecycle()
  val myProfileState by viewModel.myProfileState.collectAsStateWithLifecycle()
  val viewedProfileState by viewModel.viewedProfileState.collectAsStateWithLifecycle()
  val userSearchState by viewModel.userSearchState.collectAsStateWithLifecycle()
  val detailState by viewModel.detailState.collectAsStateWithLifecycle()
  val mediaFriendsState by viewModel.mediaFriendsState.collectAsStateWithLifecycle()
  val mediaThreadsState by viewModel.mediaThreadsState.collectAsStateWithLifecycle()
  val characterState by viewModel.characterState.collectAsStateWithLifecycle()
  val staffState by viewModel.staffState.collectAsStateWithLifecycle()
  val studioState by viewModel.studioState.collectAsStateWithLifecycle()
  val accountState by viewModel.accountState.collectAsStateWithLifecycle()
  val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

  var communityInitialTab by remember { mutableIntStateOf(0) }
  var settingsInitialTab by remember { mutableIntStateOf(0) }
  var showFindUsersDialog by remember { mutableStateOf(false) }

  LaunchedEffect(pendingMediaRoute) {
    val id = pendingMediaRoute ?: return@LaunchedEffect
    viewModel.consumePendingMediaRoute()
    navController.navigate(Routes.detail(id))
  }

  LaunchedEffect(pendingCommunityTab) {
    val tab = pendingCommunityTab ?: return@LaunchedEffect
    viewModel.consumePendingCommunityTab()
    communityInitialTab = tab
    navController.navigate(Routes.ACTIVITY)
  }

  LaunchedEffect(pendingUserRoute) {
    val name = pendingUserRoute ?: return@LaunchedEffect
    viewModel.consumePendingUserRoute()
    navController.navigate(Routes.userProfile(name))
  }

  val youAvatarUrl = prefs.anilistAvatarUrl
    .ifBlank { accountState.profile?.avatar?.large ?: accountState.profile?.avatar?.medium.orEmpty() }
    .takeIf { it.isNotBlank() && prefs.anilistUsername.isNotBlank() }

  val navItems = listOf(
    MetroNavItem(Routes.START, "start", Icons.Outlined.GridView),
    MetroNavItem(Routes.SEARCH, "search", Icons.Outlined.Search),
    MetroNavItem(Routes.SCHEDULE, "schedule", Icons.Outlined.CalendarToday),
    MetroNavItem(Routes.LIBRARY, "library", Icons.Outlined.Bookmarks),
    MetroNavItem(Routes.YOU, "you", Icons.Outlined.Person, avatarUrl = youAvatarUrl),
  )

  val showChrome = currentRoute in navItems.map { it.route }

  var startResetSignal by remember { mutableIntStateOf(0) }

  fun navigateTopLevel(route: String) {
    if (route == Routes.START) {
      startResetSignal++
    }
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  fun openSearchWithFilter(
    mediaType: String?,
    genre: String,
    tag: String? = null,
  ) {
    viewModel.clearEntityDialogs()
    viewModel.applyQuickSearch(type = mediaType, genre = genre, sort = "TRENDING_DESC", tag = tag)
    navController.navigate(Routes.SEARCH) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = false
        inclusive = false
      }
      launchSingleTop = true
      restoreState = false
    }
  }

  val nextAiringSlot by viewModel.nextListAiring.collectAsStateWithLifecycle()

  var rawParallax by remember { mutableFloatStateOf(0f) }
  var startEditMode by remember { mutableStateOf(false) }
  val smoothParallax by animateFloatAsState(
    targetValue = if (currentRoute == Routes.START && prefs.wallpaper != MetroWallpaper.SOLID) rawParallax else 0f,
    animationSpec = tween(durationMillis = 120),
    label = "wallpaper_parallax",
  )

  fun pickSurpriseAnime() {
    val home = (homeState as? UiState.Success)?.data
    val pool = home?.trendingAnime?.media.orEmpty() + home?.seasonalAnime?.media.orEmpty()
    val pick = pool.randomOrNull()
    if (pick != null) {
      navController.navigate(Routes.detail(pick.id))
    } else {
      viewModel.showToast("Loading trending titles...")
    }
  }

  val drawerActions = listOf(
    MetroDrawerAction(
      label = if (startEditMode) "finish editing" else "edit start tiles",
      subtitle = "Resize, move, hide, or add tiles",
      icon = Icons.Outlined.Edit,
      onClick = {
        navigateTopLevel(Routes.START)
        startEditMode = !startEditMode
      },
    ),
    MetroDrawerAction(
      label = "community",
      subtitle = "Friends, threads & global feed",
      icon = Icons.Outlined.DynamicFeed,
      onClick = {
        communityInitialTab = 0
        navController.navigate(Routes.ACTIVITY)
      },
    ),
    MetroDrawerAction(
      label = "surprise pick",
      subtitle = "Jump to a random trending show",
      icon = Icons.Outlined.Casino,
      onClick = ::pickSurpriseAnime,
    ),
    MetroDrawerAction(
      label = "refresh hubs",
      subtitle = "Reload discovery, schedule, and feed",
      icon = Icons.Outlined.Refresh,
      onClick = {
        viewModel.loadHome(forceRefresh = true)
        viewModel.loadSchedule(selectedDayOffset, forceRefresh = true)
        viewModel.loadActivity(forceRefresh = true)
        viewModel.showToast("Refreshing live tiles...")
      },
    ),
    MetroDrawerAction(
      label = "find users",
      subtitle = "Look up any AniList profile",
      icon = Icons.Outlined.PersonSearch,
      onClick = { showFindUsersDialog = true },
    ),
    MetroDrawerAction(
      label = "settings",
      subtitle = "Theme, accent, haptics & AniList account",
      icon = Icons.Outlined.Settings,
      onClick = { navController.navigate(Routes.SETTINGS) },
    ),
    MetroDrawerAction(
      label = "sync library",
      subtitle = if (prefs.anilistUsername.isNotBlank()) "Sync ${prefs.anilistUsername}" else "Connect account in Settings",
      icon = Icons.Outlined.Sync,
      onClick = {
        if (prefs.anilistUsername.isNotBlank()) {
          viewModel.syncAccountLibrary()
        } else {
          navController.navigate(Routes.SETTINGS)
        }
      },
    ),
  )

  MetroWallpaperBackdrop(parallaxFraction = smoothParallax) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useRail = maxWidth >= 700.dp
      val density = LocalDensity.current
      val isKeyboardOpen = WindowInsets.ime.getBottom(density) > WindowInsets.navigationBars.getBottom(density)

      Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
          if (showChrome && !useRail && !isKeyboardOpen) {
            MetroBottomAppBar(
              items = navItems,
              currentRoute = currentRoute,
              onSelect = ::navigateTopLevel,
              drawerActions = drawerActions,
            )
          }
        },
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding),
        ) {
          if (showChrome && useRail) {
            MetroNavigationRail(
              items = navItems,
              currentRoute = currentRoute,
              onSelect = ::navigateTopLevel,
            )
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxSize()
              .windowInsetsPadding(WindowInsets.statusBars)
              .imePadding(),
          ) {
            NavHost(
              navController = navController,
              startDestination = Routes.START,
              modifier = Modifier.fillMaxSize(),
            ) {
              composable(Routes.START) {
                StartScreen(
                  homeState = homeState,
                  libraryEntries = library,
                  nextAiringSlot = nextAiringSlot,
                  scheduleSlots = (scheduleState as? UiState.Success)?.data.orEmpty(),
                  seasonInfo = viewModel.currentSeason,
                  prefs = prefs,
                  editMode = startEditMode,
                  startResetSignal = startResetSignal,
                  onEditModeChange = { startEditMode = it },
                  onResizeTile = viewModel::setStartTileSize,
                  onMoveTile = viewModel::moveStartTile,
                  onSwapTiles = viewModel::swapStartTiles,
                  onSetTileVisible = viewModel::setStartTileVisible,
                  onResetLayout = viewModel::resetStartTiles,
                  onRestoreLayout = viewModel::restoreStartTiles,
                  onMediaClick = { id -> navController.navigate(Routes.detail(id)) },
                  onNavigateSearch = { navigateTopLevel(Routes.SEARCH) },
                  onNavigateSchedule = { navigateTopLevel(Routes.SCHEDULE) },
                  onNavigateLibrary = { navigateTopLevel(Routes.LIBRARY) },
                  onNavigateActivity = { navController.navigate(Routes.ACTIVITY) },
                  onNavigateSettings = { navigateTopLevel(Routes.SETTINGS) },
                  onSurprisePick = ::pickSurpriseAnime,
                  onSyncLibrary = {
                    if (prefs.anilistUsername.isNotBlank()) {
                      viewModel.syncAccountLibrary()
                    } else {
                      navigateTopLevel(Routes.SETTINGS)
                    }
                  },
                  onIncrementProgress = viewModel::incrementProgress,
                  onDecrementProgress = viewModel::decrementProgress,
                  onParallaxChanged = { rawParallax = it },
                  onRetry = { viewModel.loadHome(forceRefresh = true) },
                )
              }

              composable(Routes.SEARCH) {
                LaunchedEffect(Unit) {
                  viewModel.ensureSearchLoaded()
                }
                SearchScreen(
                  state = searchState,
                  prefs = prefs,
                  onQueryChange = viewModel::updateSearchQuery,
                  onTypeChange = viewModel::updateSearchType,
                  onGenreChange = viewModel::updateSearchGenre,
                  onTagClear = { viewModel.updateSearchTag(null) },
                  onSortChange = viewModel::updateSearchSort,
                  onLoadMore = { viewModel.loadSearch(reset = false) },
                  onRetry = { viewModel.loadSearch(reset = true, forceRefresh = true) },
                  onMediaClick = { id -> navController.navigate(Routes.detail(id)) },
                  onViewModeChange = viewModel::setSearchViewMode,
                )
              }

              composable(Routes.SCHEDULE) {
                LaunchedEffect(Unit) {
                  if (scheduleState is UiState.Loading) {
                    viewModel.loadSchedule(selectedDayOffset)
                  }
                }
                ScheduleScreen(
                  selectedDayOffset = selectedDayOffset,
                  state = scheduleState,
                  prefs = prefs,
                  onSelectDay = { viewModel.loadSchedule(it) },
                  onRefresh = { viewModel.loadSchedule(selectedDayOffset, forceRefresh = true) },
                  onMediaClick = { id -> navController.navigate(Routes.detail(id)) },
                  onViewModeChange = viewModel::setScheduleViewMode,
                )
              }

              composable(Routes.LIBRARY) {
                LibraryScreen(
                  entries = library,
                  prefs = prefs,
                  accountState = accountState,
                  onMediaClick = { id -> navController.navigate(Routes.detail(id)) },
                  onIncrementProgress = viewModel::incrementProgress,
                  onDecrementProgress = viewModel::decrementProgress,
                  onToggleFavorite = viewModel::toggleFavorite,
                  onSync = { viewModel.syncAccountLibrary() },
                  onOpenSettings = { navigateTopLevel(Routes.SETTINGS) },
                  onExplore = { navigateTopLevel(Routes.START) },
                  onViewModeChange = viewModel::setLibraryViewMode,
                  onCreateOfflineList = viewModel::createOfflineCustomList,
                  onDeleteOfflineList = viewModel::deleteOfflineCustomList,
                  onCreateOnlineList = viewModel::createOnlineCustomList,
                  onDeleteOnlineList = viewModel::deleteOnlineCustomList,
                )
              }

              composable(Routes.YOU) {
                LaunchedEffect(prefs.anilistUsername) {
                  if (prefs.anilistUsername.isNotBlank()) {
                    viewModel.loadMyProfile(forceRefresh = false)
                  }
                }
                UserProfileScreen(
                  isMe = true,
                  profileUiState = myProfileState,
                  prefs = prefs,
                  libraryEntries = library,
                  onRefreshTab = { tab -> viewModel.refreshProfileTab(isMe = true, tabIndex = tab) },
                  onEnsureTabLoaded = { tab -> viewModel.ensureProfileTabLoaded(isMe = true, tabIndex = tab) },
                  onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                  onOpenFindUsers = { showFindUsersDialog = true },
                  onUserClick = { name -> navController.navigate(Routes.userProfile(name)) },
                  onMediaClick = { id -> navController.navigate(Routes.detail(id)) },
                  onGenreClick = { mediaType, genre ->
                    openSearchWithFilter(mediaType = mediaType, genre = genre)
                  },
                  characterState = characterState,
                  staffState = staffState,
                  studioState = studioState,
                  onCharacterClick = viewModel::loadCharacter,
                  onStaffClick = viewModel::loadStaff,
                  onStudioClick = viewModel::loadStudio,
                  onDismissCharacter = viewModel::clearCharacter,
                  onDismissStaff = viewModel::clearStaff,
                  onDismissStudio = viewModel::clearStudio,
                )
              }

              composable(
                route = Routes.USER_PROFILE,
                arguments = listOf(navArgument("username") { type = NavType.StringType }),
              ) { entry ->
                val rawUsername = entry.arguments?.getString("username").orEmpty()
                val username = Uri.decode(rawUsername)
                LaunchedEffect(username) {
                  viewModel.clearEntityDialogs()
                  viewModel.loadViewedProfile(username)
                }
                UserProfileScreen(
                  isMe = false,
                  profileUiState = viewedProfileState,
                  prefs = prefs,
                  onBack = {
                    viewModel.clearEntityDialogs()
                    navController.popBackStack()
                  },
                  onRefreshTab = { tab -> viewModel.refreshProfileTab(isMe = false, tabIndex = tab) },
                  onEnsureTabLoaded = { tab -> viewModel.ensureProfileTabLoaded(isMe = false, tabIndex = tab) },
                  onToggleFollow = viewModel::toggleFollowViewedUser,
                  onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                  onOpenFindUsers = { showFindUsersDialog = true },
                  onUserClick = { name ->
                    if (!name.equals(username, ignoreCase = true)) {
                      viewModel.clearEntityDialogs()
                      navController.navigate(Routes.userProfile(name))
                    }
                  },
                  onMediaClick = { id ->
                    viewModel.clearEntityDialogs()
                    navController.navigate(Routes.detail(id))
                  },
                  onGenreClick = { mediaType, genre ->
                    openSearchWithFilter(mediaType = mediaType, genre = genre)
                  },
                  characterState = characterState,
                  staffState = staffState,
                  studioState = studioState,
                  onCharacterClick = viewModel::loadCharacter,
                  onStaffClick = viewModel::loadStaff,
                  onStudioClick = viewModel::loadStudio,
                  onDismissCharacter = viewModel::clearCharacter,
                  onDismissStaff = viewModel::clearStaff,
                  onDismissStudio = viewModel::clearStudio,
                )
              }

              composable(Routes.SETTINGS) {
                LaunchedEffect(prefs.anilistAccessToken) {
                  viewModel.ensureViewerProfileLoaded()
                }
                SettingsScreen(
                  prefs = prefs,
                  accountState = accountState,
                  resolvedClientId = viewModel.resolvedClientId(prefs.anilistClientId),
                  onDarkThemeChange = viewModel::setDarkTheme,
                  onUseMonetThemeChange = viewModel::setUseMonetTheme,
                  onMonetAmoledBlackChange = viewModel::setMonetAmoledBlack,
                  onAccentChange = viewModel::setAccent,
                  onWallpaperChange = viewModel::setWallpaper,
                  onTitleLanguageChange = viewModel::setTitleLanguage,
                  onSoundChange = viewModel::setSoundEffects,
                  onHapticsModeChange = viewModel::setHapticsMode,
                  onLiveTilesChange = viewModel::setLiveTileAnimations,
                  onCompactTilesChange = viewModel::setCompactTiles,
                  onToggleStreamingService = viewModel::toggleStreamingService,
                  onSelectAllStreamingServices = viewModel::selectAllStreamingServices,
                  onSelectFreeStreamingServices = viewModel::selectFreeStreamingServices,
                  onClearStreamingServices = viewModel::clearStreamingServices,
                  initialTab = settingsInitialTab,
                  onSaveClientId = viewModel::saveAnilistClientId,
                  onLaunchOAuthSignIn = onLaunchOAuthSignIn,
                  onConnectUsername = viewModel::connectAccountByUsername,
                  onConnectToken = viewModel::connectAccountByToken,
                  onUpdateAnilistSettings = { u ->
                    viewModel.updateAnilistSettings(
                      about = u.about,
                      titleLanguage = u.titleLanguage,
                      airingNotifications = u.airingNotifications,
                      profileColor = u.profileColor,
                      activityMergeTime = u.activityMergeTime,
                      staffNameLanguage = u.staffNameLanguage,
                      restrictMessagesToFollowing = u.restrictMessagesToFollowing,
                      timezone = u.timezone,
                      scoreFormat = u.scoreFormat,
                      rowOrder = u.rowOrder,
                      animeCustomLists = u.animeCustomLists,
                      mangaCustomLists = u.mangaCustomLists,
                      animeSplitCompletedByFormat = u.animeSplitCompletedByFormat,
                      mangaSplitCompletedByFormat = u.mangaSplitCompletedByFormat,
                    )
                  },
                  onShowMessage = viewModel::showToast,
                  onSyncNow = { viewModel.syncAccountLibrary() },
                  onSignOut = viewModel::signOutAccount,
                  onSwitchAccount = viewModel::switchAccount,
                  onRemoveSavedAccount = viewModel::removeSavedAccount,
                  onClearLibrary = viewModel::clearLocalLibrary,
                  onReplayOnboarding = viewModel::resetOnboarding,
                  onBack = {
                    settingsInitialTab = 0
                    navController.popBackStack()
                  },
                )
              }

              composable(Routes.ACTIVITY) {
                LaunchedEffect(Unit) {
                  viewModel.loadActivity(forceRefresh = false)
                }
                ActivityScreen(
                  state = activityState,
                  friendsState = friendsActivityState,
                  threadsState = threadsState,
                  prefs = prefs,
                  initialTab = communityInitialTab,
                  onBack = { navController.popBackStack() },
                  onRefreshFeed = { viewModel.loadActivity(forceRefresh = true) },
                  onRefreshFriends = { viewModel.loadFriendsActivity(forceRefresh = true) },
                  onRefreshThreads = { viewModel.loadThreads(forceRefresh = true) },
                  onEnsureFriends = { viewModel.loadFriendsActivity(forceRefresh = false) },
                  onEnsureThreads = { viewModel.loadThreads(forceRefresh = false) },
                  onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                  onMediaClick = { id -> navController.navigate(Routes.detail(id)) },
                  onUserClick = { name -> navController.navigate(Routes.userProfile(name)) },
                  onOpenFindUsers = { showFindUsersDialog = true },
                  onAddOfflineFollow = viewModel::addOfflineFollowByUsername,
                  onRemoveOfflineFollow = viewModel::removeOfflineFollow,
                )
              }

              composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("mediaId") { type = NavType.IntType }),
              ) { entry ->
                val mediaId = entry.arguments?.getInt("mediaId") ?: return@composable
                LaunchedEffect(mediaId) {
                  viewModel.clearEntityDialogs()
                  viewModel.loadMediaDetail(mediaId)
                }
                val localEntry = library.firstOrNull { it.mediaId == mediaId }
                DetailScreen(
                  state = detailState,
                  localEntry = localEntry,
                  prefs = prefs,
                  onBack = {
                    viewModel.clearEntityDialogs()
                    navController.popBackStack()
                  },
                  onRetry = { viewModel.loadMediaDetail(mediaId, forceRefresh = true) },
                  onSaveEntry = viewModel::saveToLibrary,
                  onRemoveEntry = viewModel::removeFromLibrary,
                  onOpenRelated = { id ->
                    viewModel.clearEntityDialogs()
                    navController.navigate(Routes.detail(id))
                  },
                  characterState = characterState,
                  staffState = staffState,
                  studioState = studioState,
                  onCharacterClick = viewModel::loadCharacter,
                  onStaffClick = viewModel::loadStaff,
                  onStudioClick = viewModel::loadStudio,
                  onDismissCharacter = viewModel::clearCharacter,
                  onDismissStaff = viewModel::clearStaff,
                  onDismissStudio = viewModel::clearStudio,
                  friendsState = mediaFriendsState,
                  threadsState = mediaThreadsState,
                  onRetryFriends = { viewModel.loadMediaFriends(mediaId, forceRefresh = true) },
                  onRetryThreads = { viewModel.loadMediaThreads(mediaId, forceRefresh = true) },
                  onTabSelected = { tab ->
                    when (tab) {
                      1 -> viewModel.loadMediaFriends(mediaId, forceRefresh = false)
                      2 -> viewModel.loadMediaThreads(mediaId, forceRefresh = false)
                    }
                  },
                  onOpenSettings = {
                    viewModel.clearEntityDialogs()
                    settingsInitialTab = 0
                    navigateTopLevel(Routes.SETTINGS)
                  },
                  onOpenStreamingSettings = {
                    viewModel.clearEntityDialogs()
                    settingsInitialTab = 3
                    navigateTopLevel(Routes.SETTINGS)
                  },
                  onGenreClick = { mediaType, genre ->
                    openSearchWithFilter(mediaType = mediaType, genre = genre)
                  },
                  onTagClick = { mediaType, tag ->
                    openSearchWithFilter(mediaType = mediaType, genre = "All", tag = tag)
                  },
                  onUserClick = { name ->
                    viewModel.clearEntityDialogs()
                    navController.navigate(Routes.userProfile(name))
                  },
                  onToggleCustomList = { listName ->
                    viewModel.toggleEntryCustomList(mediaId, listName)
                  },
                  onlineCustomLists = (
                    if (localEntry?.mediaType.equals("MANGA", true)) {
                      accountState.profile?.mediaListOptions?.mangaList?.customLists.orEmpty()
                    } else {
                      accountState.profile?.mediaListOptions?.animeList?.customLists.orEmpty()
                    }
                  ),
                )
              }
            }

            if (showFindUsersDialog) {
              UserSearchDialog(
                state = userSearchState,
                onQueryChange = viewModel::updateUserSearchQuery,
                onSearchSubmit = { viewModel.runUserSearch() },
                onUserClick = { name ->
                  showFindUsersDialog = false
                  viewModel.clearUserSearch()
                  navController.navigate(Routes.userProfile(name))
                },
                onDismiss = {
                  showFindUsersDialog = false
                  viewModel.clearUserSearch()
                },
              )
            }

            MetroToastBanner(
              message = toastMessage,
              onDismiss = viewModel::dismissToast,
              modifier = Modifier.align(Alignment.TopCenter),
            )
          }
        }
      }
    }
  }
}
