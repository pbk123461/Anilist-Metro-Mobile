package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import android.os.SystemClock
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DragIndicator
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.data.SeasonInfo
import com.example.data.local.MetroUserPrefs
import com.example.data.model.AiringScheduleDto
import com.example.data.model.HomeDataResponse
import com.example.data.model.LibraryStatus
import com.example.data.model.LocalLibraryEntry
import com.example.data.model.MediaCoverImageDto
import com.example.data.model.MediaDto
import com.example.data.model.MediaTitleDto
import com.example.data.model.StartTileConfig
import com.example.data.model.StartTileDefaults
import com.example.data.model.StartTileSize
import com.example.data.model.StartTileType
import com.example.ui.LocalMetroFeedback
import com.example.ui.MetroGridScrollHaptics
import com.example.ui.MetroListScrollHaptics
import com.example.ui.MetroPagerScrollHaptics
import com.example.ui.UiState
import com.example.ui.components.MetroAiringCountdownTile
import com.example.ui.components.MetroErrorPanel
import com.example.ui.components.MetroFlipLiveTile
import com.example.ui.components.MetroLiveImageTile
import com.example.ui.components.MetroLoadingDots
import com.example.ui.components.MetroMediaPosterTile
import com.example.ui.components.MetroMosaicLiveTile
import com.example.ui.components.MetroPivotHeader
import com.example.ui.components.MetroSectionHeader
import com.example.ui.components.MetroTile
import com.example.ui.theme.MetroTheme
import kotlin.math.hypot
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun StartScreen(
  homeState: UiState<HomeDataResponse>,
  libraryEntries: List<LocalLibraryEntry>,
  nextAiringSlot: AiringScheduleDto?,
  scheduleSlots: List<AiringScheduleDto> = emptyList(),
  seasonInfo: SeasonInfo,
  prefs: MetroUserPrefs,
  editMode: Boolean,
  startResetSignal: Int = 0,
  onEditModeChange: (Boolean) -> Unit,
  onResizeTile: (StartTileType, StartTileSize) -> Unit,
  onMoveTile: (StartTileType, Int) -> Unit,
  onSwapTiles: (StartTileType, StartTileType) -> Unit,
  onSetTileVisible: (StartTileType, Boolean) -> Unit,
  onResetLayout: () -> Unit,
  onRestoreLayout: (String) -> Unit = {},
  onMediaClick: (Int) -> Unit,
  onNavigateSearch: () -> Unit,
  onNavigateSchedule: () -> Unit,
  onNavigateLibrary: () -> Unit,
  onNavigateActivity: () -> Unit,
  onNavigateSettings: () -> Unit = {},
  onSurprisePick: () -> Unit,
  onSyncLibrary: () -> Unit,
  onIncrementProgress: (LocalLibraryEntry) -> Unit,
  onDecrementProgress: (LocalLibraryEntry) -> Unit,
  onParallaxChanged: (Float) -> Unit,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val pivots = listOf("start", "continue", "trending", "season", "top", "manga")
  val pagerState = rememberPagerState(pageCount = { pivots.size })
  val scope = rememberCoroutineScope()
  val parallax = pagerState.currentPage + pagerState.currentPageOffsetFraction

  MetroPagerScrollHaptics(pagerState)

  LaunchedEffect(parallax) {
    onParallaxChanged(parallax)
  }

  LaunchedEffect(pagerState.currentPage) {
    if (pagerState.currentPage != 0 && editMode) {
      onEditModeChange(false)
    }
  }

  BackHandler(enabled = editMode || pagerState.currentPage > 0) {
    if (editMode) {
      onEditModeChange(false)
    } else if (pagerState.currentPage > 0) {
      scope.launch { pagerState.animateScrollToPage(0) }
    }
  }

  LaunchedEffect(startResetSignal) {
    if (startResetSignal > 0 && pagerState.currentPage != 0) {
      pagerState.scrollToPage(0)
    }
  }

  Column(modifier = modifier.fillMaxSize()) {
    MetroPivotHeader(
      kicker = if (prefs.anilistUsername.isNotBlank()) "ANILIST  ·  ${prefs.anilistUsername.uppercase()}" else "ANILIST",
      title = "anilist",
      pivots = pivots,
      selectedPivotIndex = pagerState.currentPage,
      onPivotSelected = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
      parallaxFraction = parallax,
      modifier = Modifier.fillMaxWidth(),
    )

    HorizontalPager(
      state = pagerState,
      userScrollEnabled = !editMode,
      modifier = Modifier.fillMaxSize(),
    ) { page ->
      when (page) {
        0 -> {
          val data = (homeState as? UiState.Success)?.data
          when (homeState) {
            is UiState.Loading -> MetroLoadingDots(label = "connecting to anilist...")
            is UiState.Error -> MetroErrorPanel(
              message = homeState.message,
              onRetry = onRetry,
            )
            is UiState.Success -> StartTilesHub(
              trendingAnime = data?.trendingAnime?.media.orEmpty(),
              seasonalAnime = data?.seasonalAnime?.media.orEmpty(),
              topAnime = data?.topAnime?.media.orEmpty(),
              trendingManga = data?.trendingManga?.media.orEmpty(),
              libraryEntries = libraryEntries,
              nextAiringSlot = nextAiringSlot,
              scheduleSlots = scheduleSlots,
              seasonInfo = seasonInfo,
              prefs = prefs,
              editMode = editMode,
              onEnterEditMode = { onEditModeChange(true) },
              onExitEditMode = { onEditModeChange(false) },
              onResizeTile = onResizeTile,
              onMoveTile = onMoveTile,
              onSwapTiles = onSwapTiles,
              onSetTileVisible = onSetTileVisible,
              onResetLayout = onResetLayout,
              onRestoreLayout = onRestoreLayout,
              onMediaClick = onMediaClick,
              onOpenPivot = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
              onNavigateSearch = onNavigateSearch,
              onNavigateSchedule = onNavigateSchedule,
              onNavigateLibrary = onNavigateLibrary,
              onNavigateActivity = onNavigateActivity,
              onNavigateSettings = onNavigateSettings,
              onSurprisePick = onSurprisePick,
              onSyncLibrary = onSyncLibrary,
            )
          }
        }
        1 -> ContinuePivotPage(
          libraryEntries = libraryEntries,
          prefs = prefs,
          onMediaClick = onMediaClick,
          onIncrementProgress = onIncrementProgress,
          onDecrementProgress = onDecrementProgress,
          onNavigateLibrary = onNavigateLibrary,
          onNavigateSearch = onNavigateSearch,
        )
        2 -> when (homeState) {
          is UiState.Loading -> MetroLoadingDots(label = "loading trending...")
          is UiState.Error -> MetroErrorPanel(message = homeState.message, onRetry = onRetry)
          is UiState.Success -> MediaPosterGrid(homeState.data.trendingAnime?.media.orEmpty(), prefs, showRanks = true, onMediaClick = onMediaClick)
        }
        3 -> when (homeState) {
          is UiState.Loading -> MetroLoadingDots(label = "loading season...")
          is UiState.Error -> MetroErrorPanel(message = homeState.message, onRetry = onRetry)
          is UiState.Success -> MediaPosterGrid(homeState.data.seasonalAnime?.media.orEmpty(), prefs, showRanks = false, onMediaClick = onMediaClick)
        }
        4 -> when (homeState) {
          is UiState.Loading -> MetroLoadingDots(label = "loading top rated...")
          is UiState.Error -> MetroErrorPanel(message = homeState.message, onRetry = onRetry)
          is UiState.Success -> MediaPosterGrid(homeState.data.topAnime?.media.orEmpty(), prefs, showRanks = true, onMediaClick = onMediaClick)
        }
        5 -> when (homeState) {
          is UiState.Loading -> MetroLoadingDots(label = "loading manga...")
          is UiState.Error -> MetroErrorPanel(message = homeState.message, onRetry = onRetry)
          is UiState.Success -> MediaPosterGrid(homeState.data.trendingManga?.media.orEmpty(), prefs, showRanks = true, onMediaClick = onMediaClick)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StartTilesHub(
  trendingAnime: List<MediaDto>,
  seasonalAnime: List<MediaDto>,
  topAnime: List<MediaDto>,
  trendingManga: List<MediaDto>,
  libraryEntries: List<LocalLibraryEntry>,
  nextAiringSlot: AiringScheduleDto?,
  scheduleSlots: List<AiringScheduleDto>,
  seasonInfo: SeasonInfo,
  prefs: MetroUserPrefs,
  editMode: Boolean,
  onEnterEditMode: () -> Unit,
  onExitEditMode: () -> Unit,
  onResizeTile: (StartTileType, StartTileSize) -> Unit,
  onMoveTile: (StartTileType, Int) -> Unit,
  onSwapTiles: (StartTileType, StartTileType) -> Unit,
  onSetTileVisible: (StartTileType, Boolean) -> Unit,
  onResetLayout: () -> Unit,
  onRestoreLayout: (String) -> Unit = {},
  onMediaClick: (Int) -> Unit,
  onOpenPivot: (Int) -> Unit,
  onNavigateSearch: () -> Unit,
  onNavigateSchedule: () -> Unit,
  onNavigateLibrary: () -> Unit,
  onNavigateActivity: () -> Unit,
  onNavigateSettings: () -> Unit,
  onSurprisePick: () -> Unit,
  onSyncLibrary: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val accent = tokens.accent
  val onAccent = tokens.onAccent
  val scope = rememberCoroutineScope()

  val tileConfigs = remember(prefs.startTilesLayout) {
    StartTileDefaults.deserialize(prefs.startTilesLayout)
  }
  // Local preview list gives 0ms 120Hz feedback while dragging without waiting for DataStore
  var activeDragConfigs by remember { mutableStateOf<List<StartTileConfig>?>(null) }
  val displayConfigs = activeDragConfigs ?: tileConfigs
  val visibleConfigs = remember(displayConfigs) { displayConfigs.filter { it.visible } }
  val hiddenConfigs = remember(displayConfigs) { displayConfigs.filterNot { it.visible } }
  val packedGrid = remember(displayConfigs) { StartTileDefaults.pack(displayConfigs, columns = 4) }

  var selectedTile by remember { mutableStateOf<StartTileType?>(null) }
  var optionsTile by remember { mutableStateOf<StartTileType?>(null) }
  var showAddPanel by remember(editMode) { mutableStateOf(false) }
  var editStartSnapshot by remember { mutableStateOf<String?>(null) }
  var wasInEditMode by remember { mutableStateOf(false) }

  LaunchedEffect(editMode) {
    if (editMode && !wasInEditMode) {
      editStartSnapshot = prefs.startTilesLayout
    } else if (!editMode) {
      editStartSnapshot = null
    }
    wasInEditMode = editMode
  }

  // Drag-to-reorder state in STATIONARY outer-grid coordinates (zero local-space feedback jitter)
  var draggingTile by remember { mutableStateOf<StartTileType?>(null) }
  var dragGrabOffsetX by remember { mutableFloatStateOf(0f) }
  var dragGrabOffsetY by remember { mutableFloatStateOf(0f) }
  var dragFingerGridX by remember { mutableFloatStateOf(0f) }
  var dragFingerGridY by remember { mutableFloatStateOf(0f) }
  var lockedSwapTile by remember { mutableStateOf<StartTileType?>(null) }
  var lastSwapTimeMs by remember { mutableLongStateOf(0L) }
  var lastSwapFingerX by remember { mutableFloatStateOf(0f) }
  var lastSwapFingerY by remember { mutableFloatStateOf(0f) }

  val startListState = rememberLazyListState()
  MetroListScrollHaptics(startListState)

  LaunchedEffect(tileConfigs, draggingTile) {
    if (draggingTile == null) {
      activeDragConfigs = null
    }
  }

  LaunchedEffect(visibleConfigs, editMode) {
    if (!editMode) {
      selectedTile = null
      draggingTile = null
      activeDragConfigs = null
      lockedSwapTile = null
    } else if (selectedTile == null || visibleConfigs.none { it.type == selectedTile }) {
      selectedTile = visibleConfigs.firstOrNull()?.type
    }
  }

  val activeEntries = remember(libraryEntries) {
    libraryEntries.filter { it.status == LibraryStatus.CURRENT.apiValue }
  }
  val hasListAnime = remember(libraryEntries) {
    libraryEntries.any {
      it.mediaType.equals("ANIME", true) &&
        (it.status == LibraryStatus.CURRENT.apiValue || it.status == LibraryStatus.PLANNING.apiValue)
    }
  }
  val topLocalBack = remember(activeEntries) {
    activeEntries.firstOrNull()?.let {
      MediaDto(
        id = it.mediaId,
        title = MediaTitleDto(it.titleRomaji, it.titleEnglish, it.titleNative),
        coverImage = MediaCoverImageDto(large = it.coverUrl, color = it.accentHex),
        bannerImage = it.bannerUrl,
      )
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Sleek flat Metro edit bar for selected tile size / move / hide
      AnimatedVisibility(
        visible = editMode,
        enter = expandVertically(tween(200)) + fadeIn(tween(160)),
        exit = shrinkVertically(tween(160)) + fadeOut(tween(120)),
      ) {
        val currentConfig = visibleConfigs.firstOrNull { it.type == selectedTile }
        val currentPos = visibleConfigs.indexOfFirst { it.type == selectedTile }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .background(tokens.surface, RectangleShape)
            .border(1.dp, tokens.divider, RectangleShape)
            .padding(horizontal = 16.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = currentConfig?.type?.label ?: "arrange tiles",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = tokens.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "hold tile or drag handle to move  ·  swipe to scroll",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.subtleText,
                maxLines = 1,
              )
            }
            Text(
              text = "reset",
              style = MaterialTheme.typography.labelLarge,
              color = tokens.subtleText,
              modifier = Modifier
                .clickable {
                  feedback.destructive()
                  onResetLayout()
                  showAddPanel = false
                }
                .padding(vertical = 8.dp, horizontal = 8.dp)
                .testTag("start_reset_layout_button"),
            )
          }

          // Hidden tiles picker
          if (showAddPanel && hiddenConfigs.isNotEmpty()) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              hiddenConfigs.forEach { hidden ->
                Row(
                  modifier = Modifier
                    .background(tokens.tileSurface, RectangleShape)
                    .clickable {
                      feedback.confirm()
                      onSetTileVisible(hidden.type, true)
                      selectedTile = hidden.type
                      if (hiddenConfigs.size == 1) showAddPanel = false
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("start_pin_${hidden.type.name.lowercase()}"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Pin ${hidden.type.label}",
                    tint = tokens.accent,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = hidden.type.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.primaryText,
                  )
                }
              }
            }
          }

          // Size + Move + Hide controls for selected tile
          if (currentConfig != null) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              StartTileSize.entries.forEach { size ->
                val isSelected = currentConfig.size == size
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .background(if (isSelected) accent else tokens.tileSurface, RectangleShape)
                    .clickable {
                      feedback.pivotSwitch()
                      onResizeTile(currentConfig.type, size)
                    }
                    .testTag("tile_size_${size.name.lowercase()}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = size.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = if (isSelected) onAccent else tokens.primaryText,
                    maxLines = 1,
                  )
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              val canMoveBack = currentPos > 0
              val canMoveForward = currentPos in 0 until (visibleConfigs.size - 1)
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .background(tokens.tileSurface, RectangleShape)
                  .alpha(if (canMoveBack) 1f else 0.38f)
                  .clickable(enabled = canMoveBack) {
                    feedback.tileTap()
                    onMoveTile(currentConfig.type, -1)
                  }
                  .testTag("tile_move_earlier"),
                contentAlignment = Alignment.Center,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Move tile earlier",
                    tint = tokens.primaryText,
                    modifier = Modifier.size(18.dp),
                  )
                  Text("earlier", style = MaterialTheme.typography.labelLarge, color = tokens.primaryText)
                }
              }

              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .background(tokens.tileSurface, RectangleShape)
                  .alpha(if (canMoveForward) 1f else 0.38f)
                  .clickable(enabled = canMoveForward) {
                    feedback.tileTap()
                    onMoveTile(currentConfig.type, 1)
                  }
                  .testTag("tile_move_later"),
                contentAlignment = Alignment.Center,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text("later", style = MaterialTheme.typography.labelLarge, color = tokens.primaryText)
                  Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = "Move tile later",
                    tint = tokens.primaryText,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }

              Box(
                modifier = Modifier
                  .size(width = 84.dp, height = 48.dp)
                  .background(tokens.tileSurface, RectangleShape)
                  .clickable {
                    feedback.destructive()
                    onSetTileVisible(currentConfig.type, false)
                  }
                  .testTag("tile_hide_selected"),
                contentAlignment = Alignment.Center,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.VisibilityOff,
                    contentDescription = "Hide tile",
                    tint = tokens.subtleText,
                    modifier = Modifier.size(16.dp),
                  )
                  Text("hide", style = MaterialTheme.typography.labelLarge, color = tokens.subtleText)
                }
              }
            }
          }
        }
      }

      LazyColumn(
        state = startListState,
        userScrollEnabled = draggingTile == null,
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .testTag("start_tiles_list"),
        contentPadding = PaddingValues(top = 6.dp, bottom = if (editMode) 88.dp else 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        // Uncluttered customizable 4-column Windows Phone Start grid
        item(key = "start_tile_grid") {
          BoxWithConstraints(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp),
          ) {
            val density = LocalDensity.current
            val gutter = 8.dp
            val cellSize = ((maxWidth - gutter * 3) / 4f).coerceAtLeast(56.dp)
            val rowUnit = if (prefs.compactTiles) cellSize * 0.86f else cellSize
            val totalHeight = if (packedGrid.totalRows > 0) {
              rowUnit * packedGrid.totalRows + gutter * (packedGrid.totalRows - 1)
            } else {
              0.dp
            }
            val animatedTotalHeight by animateDpAsState(
              targetValue = totalHeight,
              animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
              label = "start_grid_height",
            )

            val cellSizePx = with(density) { cellSize.toPx() }
            val rowUnitPx = with(density) { rowUnit.toPx() }
            val gutterPx = with(density) { gutter.toPx() }
            val stepXPx = cellSizePx + gutterPx
            val stepYPx = rowUnitPx + gutterPx
            val touchSlopPx = with(density) { 10.dp.toPx() }
            val handleHitPx = with(density) { 44.dp.toPx() }
            val edgeScrollBandPx = with(density) { 72.dp.toPx() }

            val currentPackedGrid by rememberUpdatedState(packedGrid)
            val currentDisplayConfigs by rememberUpdatedState(displayConfigs)
            val currentCellSizePx by rememberUpdatedState(cellSizePx)
            val currentRowUnitPx by rememberUpdatedState(rowUnitPx)
            val currentGutterPx by rememberUpdatedState(gutterPx)
            val currentStepXPx by rememberUpdatedState(stepXPx)
            val currentStepYPx by rememberUpdatedState(stepYPx)
            val currentOnSwapTiles by rememberUpdatedState(onSwapTiles)
            val currentEditMode by rememberUpdatedState(editMode)

            // Continuous smooth auto-scroll while holding a dragged tile near the top/bottom viewport edge
            LaunchedEffect(draggingTile, edgeScrollBandPx) {
              if (draggingTile == null) return@LaunchedEffect
              while (draggingTile != null) {
                val layoutInfo = startListState.layoutInfo
                val gridInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.key == "start_tile_grid" }
                val viewportTop = layoutInfo.viewportStartOffset.toFloat()
                val viewportBottom = layoutInfo.viewportEndOffset.toFloat()
                if (gridInfo != null && viewportBottom > viewportTop) {
                  val fingerViewportY = gridInfo.offset + dragFingerGridY
                  val scrollDelta = when {
                    fingerViewportY > viewportBottom - edgeScrollBandPx -> {
                      val ratio = ((fingerViewportY - (viewportBottom - edgeScrollBandPx)) / edgeScrollBandPx).coerceIn(0.2f, 1f)
                      ratio * 22f
                    }
                    fingerViewportY < viewportTop + edgeScrollBandPx -> {
                      val ratio = (((viewportTop + edgeScrollBandPx) - fingerViewportY) / edgeScrollBandPx).coerceIn(0.2f, 1f)
                      -ratio * 22f
                    }
                    else -> 0f
                  }
                  if (scrollDelta != 0f) {
                    val consumed = startListState.scrollBy(scrollDelta)
                    if (consumed != 0f) {
                      dragFingerGridY += consumed
                    }
                  }
                }
                delay(16L)
              }
            }

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(animatedTotalHeight)
                .pointerInput(editMode) {
                  if (!editMode) return@pointerInput
                  awaitEachGesture {
                    val down = awaitFirstDown(
                      requireUnconsumed = false,
                      pass = PointerEventPass.Initial,
                    )
                    if (!currentEditMode) return@awaitEachGesture

                    val downPos = down.position
                    val hit = currentPackedGrid.placed.firstOrNull { p ->
                      val ox = p.col * currentStepXPx
                      val oy = p.row * currentStepYPx
                      val ow = p.colSpan * currentCellSizePx + (p.colSpan - 1) * currentGutterPx
                      val oh = p.rowSpan * currentRowUnitPx + (p.rowSpan - 1) * currentGutterPx
                      downPos.x in ox..(ox + ow) && downPos.y in oy..(oy + oh)
                    } ?: return@awaitEachGesture

                    val ox = hit.col * currentStepXPx
                    val oy = hit.row * currentStepYPx
                    val ow = hit.colSpan * currentCellSizePx + (hit.colSpan - 1) * currentGutterPx
                    val isOnHandle = downPos.x >= ox + ow - handleHitPx && downPos.y <= oy + handleHitPx
                    if (isOnHandle) {
                      // Drag handle initiates dragging immediately without scrolling
                      down.consume()
                    }

                    val grabbedType = hit.config.type
                    val grabOffsetX = downPos.x - ox
                    val grabOffsetY = downPos.y - oy
                    var lastPos = downPos
                    var startedDrag = false
                    var yieldedToScroll = false
                    var liftedAsTap = false

                    fun activateDrag(atPos: androidx.compose.ui.geometry.Offset) {
                      startedDrag = true
                      activeDragConfigs = currentDisplayConfigs
                      dragGrabOffsetX = grabOffsetX
                      dragGrabOffsetY = grabOffsetY
                      dragFingerGridX = atPos.x
                      dragFingerGridY = atPos.y
                      lockedSwapTile = null
                      lastSwapFingerX = atPos.x
                      lastSwapFingerY = atPos.y
                      lastSwapTimeMs = SystemClock.elapsedRealtime()
                      draggingTile = grabbedType
                      selectedTile = grabbedType
                      feedback.tilePressDown()
                    }

                    try {
                      if (!isOnHandle) {
                        // Allow normal vertical swipes to scroll LazyColumn cleanly:
                        // hold stationary (~250ms) to pick up and drag, or tap briefly to select.
                        val outcome = withTimeoutOrNull(250L) {
                          while (true) {
                            val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: return@withTimeoutOrNull "cancelled"
                            if (!change.pressed) {
                              return@withTimeoutOrNull "tap"
                            }
                            lastPos = change.position
                            if (hypot(lastPos.x - downPos.x, lastPos.y - downPos.y) >= touchSlopPx) {
                              return@withTimeoutOrNull "scroll"
                            }
                          }
                        }
                        when (outcome) {
                          "scroll", "cancelled" -> {
                            yieldedToScroll = true
                            return@awaitEachGesture
                          }
                          "tap" -> {
                            liftedAsTap = true
                            return@awaitEachGesture
                          }
                          null -> {
                            // Long-press threshold reached — pick up tile to drag!
                            activateDrag(lastPos)
                          }
                        }
                      }

                      while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                          change.consume()
                          break
                        }

                        val pos = change.position
                        if (!startedDrag) {
                          val dist = hypot(pos.x - downPos.x, pos.y - downPos.y)
                          if (dist >= touchSlopPx) {
                            activateDrag(pos)
                            change.consume()
                          }
                        } else {
                          change.consume()
                          dragFingerGridX = pos.x
                          dragFingerGridY = pos.y

                          // Hit-test stationary grid coordinates for swap target
                          val target = currentPackedGrid.placed.firstOrNull { other ->
                            if (other.config.type == grabbedType) return@firstOrNull false
                            val ox = other.col * currentStepXPx
                            val oy = other.row * currentStepYPx
                            val ow = other.colSpan * currentCellSizePx + (other.colSpan - 1) * currentGutterPx
                            val oh = other.rowSpan * currentRowUnitPx + (other.rowSpan - 1) * currentGutterPx
                            pos.x in ox..(ox + ow) && pos.y in oy..(oy + oh)
                          }

                          val now = SystemClock.elapsedRealtime()
                          val movedSinceSwap = hypot(pos.x - lastSwapFingerX, pos.y - lastSwapFingerY)

                          if (target == null) {
                            if (movedSinceSwap > currentCellSizePx * 0.35f) {
                              lockedSwapTile = null
                            }
                          } else {
                            val tType = target.config.type
                            val isLocked = (tType == lockedSwapTile) &&
                              (now - lastSwapTimeMs < 550L || movedSinceSwap < currentCellSizePx * 0.45f)
                            val cooldownOk = now - lastSwapTimeMs >= 160L

                            if (!isLocked && cooldownOk) {
                              val working = (activeDragConfigs ?: currentDisplayConfigs).toMutableList()
                              val idxA = working.indexOfFirst { it.type == grabbedType }
                              val idxB = working.indexOfFirst { it.type == tType }
                              if (idxA != -1 && idxB != -1) {
                                val tmp = working[idxA]
                                working[idxA] = working[idxB]
                                working[idxB] = tmp
                                activeDragConfigs = working
                                currentOnSwapTiles(grabbedType, tType)
                                lockedSwapTile = tType
                                lastSwapTimeMs = now
                                lastSwapFingerX = pos.x
                                lastSwapFingerY = pos.y
                                feedback.pivotSwitch()
                              }
                            }
                          }
                        }
                      }
                    } finally {
                      if (startedDrag) {
                        draggingTile = null
                        activeDragConfigs = null
                        lockedSwapTile = null
                        feedback.confirm()
                      } else if (liftedAsTap || !yieldedToScroll) {
                        selectedTile = grabbedType
                        feedback.pivotSwitch()
                      }
                    }
                  }
                },
            ) {
              packedGrid.placed.forEach { placed ->
                // key() is critical so swapping tiles NEVER cancels an active drag coroutine!
                key(placed.config.type) {
                  val cfg = placed.config
                  val isDragging = editMode && draggingTile == cfg.type
                  val isSelected = editMode && selectedTile == cfg.type
                  val isHeld = !editMode && optionsTile == cfg.type
                  val anyHeld = !editMode && optionsTile != null
                  val tileAlpha by animateFloatAsState(
                    targetValue = when {
                      isDragging -> 0.96f
                      isHeld -> 1f
                      anyHeld -> 0.36f
                      editMode && !isSelected -> 0.65f
                      else -> 1f
                    },
                    animationSpec = tween(140),
                    label = "tile_alpha_${cfg.type.name}",
                  )
                  val tileScale by animateFloatAsState(
                    targetValue = when {
                      isDragging -> 1.045f
                      isHeld -> 1.035f
                      else -> 1f
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "tile_scale_${cfg.type.name}",
                  )
                  val targetX = (cellSize + gutter) * placed.col
                  val targetY = (rowUnit + gutter) * placed.row
                  val targetW = cellSize * placed.colSpan + gutter * (placed.colSpan - 1)
                  val targetH = rowUnit * placed.rowSpan + gutter * (placed.rowSpan - 1)
                  val targetXPx = stepXPx * placed.col
                  val targetYPx = stepYPx * placed.row

                  val animX by animateDpAsState(targetX, spring(stiffness = Spring.StiffnessMediumLow), label = "x_${cfg.type.name}")
                  val animY by animateDpAsState(targetY, spring(stiffness = Spring.StiffnessMediumLow), label = "y_${cfg.type.name}")
                  val animW by animateDpAsState(targetW, spring(stiffness = Spring.StiffnessMediumLow), label = "w_${cfg.type.name}")
                  val animH by animateDpAsState(targetH, spring(stiffness = Spring.StiffnessMediumLow), label = "h_${cfg.type.name}")

                  val handleTap: () -> Unit = {
                    if (editMode) {
                      selectedTile = cfg.type
                    } else {
                      when (cfg.type) {
                        StartTileType.CONTINUE -> onOpenPivot(1)
                        StartTileType.TRENDING -> onOpenPivot(2)
                        StartTileType.SEASON -> onOpenPivot(3)
                        StartTileType.TOP_RATED -> onOpenPivot(4)
                        StartTileType.MANGA -> onOpenPivot(5)
                        StartTileType.LIBRARY -> onNavigateLibrary()
                        StartTileType.SCHEDULE -> onNavigateSchedule()
                        StartTileType.SEARCH -> onNavigateSearch()
                        StartTileType.ACTIVITY -> onNavigateActivity()
                        StartTileType.AIRING -> onNavigateSchedule()
                        StartTileType.TODAY_AIRING -> onNavigateSchedule()
                        StartTileType.RANDOM -> onSurprisePick()
                        StartTileType.SYNC -> onSyncLibrary()
                        StartTileType.SPOTLIGHT -> (seasonalAnime.firstOrNull() ?: trendingAnime.firstOrNull())?.let { onMediaClick(it.id) } ?: onOpenPivot(2)
                        StartTileType.STATS,
                        StartTileType.COMPLETION,
                        StartTileType.FAVORITES,
                        StartTileType.PLANNING,
                        StartTileType.WATCHING,
                        StartTileType.READING,
                        StartTileType.COMPLETED -> onNavigateLibrary()
                        StartTileType.SETTINGS -> onNavigateSettings()
                      }
                    }
                  }

                  Box(
                    modifier = Modifier
                      .zIndex(if (isDragging) 10f else if (isHeld) 8f else if (isSelected) 2f else 0f)
                      .offset(
                        x = if (isDragging) targetX else animX,
                        y = if (isDragging) targetY else animY,
                      )
                      .size(width = animW, height = animH)
                      .graphicsLayer {
                        if (isDragging) {
                          translationX = (dragFingerGridX - dragGrabOffsetX) - targetXPx
                          translationY = (dragFingerGridY - dragGrabOffsetY) - targetYPx
                        }
                        scaleX = tileScale
                        scaleY = tileScale
                      }
                      .alpha(tileAlpha)
                      .then(
                        if (isSelected || isHeld) {
                          Modifier.border(
                            width = 2.dp,
                            color = if (isDragging || isHeld) tokens.accent else tokens.primaryText,
                            shape = RectangleShape,
                          )
                        } else {
                          Modifier
                        },
                      ),
                  ) {
                    StartTileContent(
                      config = cfg,
                      trendingAnime = trendingAnime,
                      seasonalAnime = seasonalAnime,
                      topAnime = topAnime,
                      trendingManga = trendingManga,
                      libraryEntries = libraryEntries,
                      hasListAnime = hasListAnime,
                      topLocalBack = topLocalBack,
                      nextAiringSlot = nextAiringSlot,
                      scheduleSlots = scheduleSlots,
                      seasonInfo = seasonInfo,
                      prefs = prefs,
                      accent = accent,
                      onAccent = onAccent,
                      onClick = handleTap,
                      onLongClick = {
                        if (!editMode) {
                          optionsTile = cfg.type
                        }
                      },
                    )

                    // Visual drag handle indicator only — gesture capture happens on the stationary outer grid
                    if (editMode) {
                      Box(
                        modifier = Modifier
                          .align(Alignment.TopEnd)
                          .background(Color.Black.copy(alpha = 0.62f), RectangleShape)
                          .padding(4.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Outlined.DragIndicator,
                          contentDescription = "Drag ${cfg.type.label}",
                          tint = Color.White.copy(alpha = 0.92f),
                          modifier = Modifier.size(16.dp),
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    // Prominent, impossible-to-miss sticky bottom Done bar while editing tiles
    AnimatedVisibility(
      visible = editMode,
      enter = fadeIn(tween(160)),
      exit = fadeOut(tween(120)),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(tokens.surface, RectangleShape)
          .border(1.dp, tokens.divider, RectangleShape)
          .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .background(tokens.tileSurface, RectangleShape)
            .border(1.dp, tokens.primaryText.copy(alpha = 0.25f), RectangleShape)
            .clickable {
              feedback.back()
              val snap = editStartSnapshot
              if (snap != null && snap != prefs.startTilesLayout) {
                onRestoreLayout(snap)
              }
              showAddPanel = false
              onExitEditMode()
            }
            .testTag("start_cancel_edit_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "cancel",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
            color = tokens.primaryText,
            maxLines = 1,
          )
        }
        if (hiddenConfigs.isNotEmpty()) {
          Box(
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .background(tokens.tileSurface, RectangleShape)
              .border(1.dp, tokens.primaryText.copy(alpha = 0.25f), RectangleShape)
              .clickable {
                feedback.pivotSwitch()
                showAddPanel = !showAddPanel
              }
              .testTag("start_add_tile_toggle"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = if (showAddPanel) "close" else "+ add (${hiddenConfigs.size})",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
              color = tokens.primaryText,
              maxLines = 1,
            )
          }
        }
        Box(
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .background(tokens.accent, RectangleShape)
            .clickable {
              feedback.confirm()
              onExitEditMode()
            }
            .testTag("start_done_edit_button"),
          contentAlignment = Alignment.Center,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Check,
              contentDescription = "Done editing tiles",
              tint = tokens.onAccent,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = "done",
              style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
              ),
              color = tokens.onAccent,
              maxLines = 1,
            )
          }
        }
      }
    }
  }

  // Tile-specific Force Touch peek & quick actions menu
  val heldTile = optionsTile
  if (heldTile != null) {
    StartTileForceTouchDialog(
      heldTile = heldTile,
      trendingAnime = trendingAnime,
      seasonalAnime = seasonalAnime,
      topAnime = topAnime,
      trendingManga = trendingManga,
      libraryEntries = libraryEntries,
      nextAiringSlot = nextAiringSlot,
      seasonInfo = seasonInfo,
      prefs = prefs,
      onDismiss = { optionsTile = null },
      onOpenPivot = onOpenPivot,
      onMediaClick = onMediaClick,
      onNavigateSearch = onNavigateSearch,
      onNavigateSchedule = onNavigateSchedule,
      onNavigateLibrary = onNavigateLibrary,
      onNavigateActivity = onNavigateActivity,
      onNavigateSettings = onNavigateSettings,
      onSurprisePick = onSurprisePick,
      onSyncLibrary = onSyncLibrary,
      onEnterEditMode = {
        optionsTile = null
        selectedTile = heldTile
        onEnterEditMode()
      },
      onHideTile = {
        optionsTile = null
        onSetTileVisible(heldTile, false)
      },
      onResetLayout = {
        optionsTile = null
        onResetLayout()
      },
    )
  }
}

@Composable
private fun StartTileContent(
  config: StartTileConfig,
  trendingAnime: List<MediaDto>,
  seasonalAnime: List<MediaDto>,
  topAnime: List<MediaDto>,
  trendingManga: List<MediaDto>,
  libraryEntries: List<LocalLibraryEntry>,
  hasListAnime: Boolean,
  topLocalBack: MediaDto?,
  nextAiringSlot: AiringScheduleDto?,
  scheduleSlots: List<AiringScheduleDto>,
  seasonInfo: SeasonInfo,
  prefs: MetroUserPrefs,
  accent: Color,
  onAccent: Color,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  val isCompact = config.size == StartTileSize.COMPACT
  val fillMod = Modifier
    .fillMaxSize()
    .testTag("tile_${config.type.name.lowercase()}")

  when (config.type) {
    StartTileType.TRENDING -> {
      if (isCompact) {
        SimpleIconTile(
          label = "trending",
          icon = Icons.Outlined.WorkspacePremium,
          isCompact = true,
          accent = accent,
          onAccent = onAccent,
          onClick = onClick,
          onLongClick = onLongClick,
          modifier = fillMod,
        )
      } else {
        MetroLiveImageTile(
          items = trendingAnime.take(6),
          title = "trending now",
          subtitle = if (config.size == StartTileSize.NORMAL) "" else "top airing anime",
          fallbackColor = accent,
          onFallback = onAccent,
          titleLanguage = prefs.titleLanguage,
          animateLive = prefs.liveTileAnimations,
          cycleDelayMs = 4800L,
          onClick = onClick,
          onLongClick = onLongClick,
          modifier = fillMod,
        )
      }
    }

    StartTileType.SEASON -> {
      if (isCompact) {
        SimpleIconTile(
          label = "season",
          icon = Icons.Outlined.CalendarToday,
          isCompact = true,
          accent = accent,
          onAccent = onAccent,
          onClick = onClick,
          onLongClick = onLongClick,
          modifier = fillMod,
        )
      } else {
        MetroMosaicLiveTile(
          items = seasonalAnime,
          title = seasonInfo.label,
          subtitle = "${seasonalAnime.size} shows",
          accentColor = accent,
          animateLive = prefs.liveTileAnimations,
          onClick = onClick,
          onLongClick = onLongClick,
          modifier = fillMod,
        )
      }
    }

    StartTileType.LIBRARY -> {
      if (isCompact) {
        SimpleIconTile(
          label = "library",
          icon = Icons.Outlined.Bookmarks,
          isCompact = true,
          accent = accent,
          onAccent = onAccent,
          onClick = onClick,
          onLongClick = onLongClick,
          modifier = fillMod,
        )
      } else {
        MetroFlipLiveTile(
          frontTitle = "library",
          frontCount = "${libraryEntries.size}",
          frontIcon = Icons.Outlined.Bookmarks,
          accentColor = accent,
          onAccent = onAccent,
          backItem = topLocalBack ?: trendingAnime.getOrNull(2),
          titleLanguage = prefs.titleLanguage,
          animateLive = prefs.liveTileAnimations,
          flipDelayMs = 5400L,
          onClick = onClick,
          onLongClick = onLongClick,
          modifier = fillMod,
        )
      }
    }

    StartTileType.AIRING -> {
      MetroAiringCountdownTile(
        nextSlot = nextAiringSlot,
        titleLanguage = prefs.titleLanguage,
        accentColor = accent,
        hasListAnime = hasListAnime,
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = fillMod,
      )
    }

    StartTileType.MANGA -> {
      if (isCompact) {
        SimpleIconTile(
          label = "manga",
          icon = Icons.Outlined.MenuBook,
          isCompact = true,
          accent = accent,
          onAccent = onAccent,
          onClick = onClick,
          onLongClick = onLongClick,
          modifier = fillMod,
        )
      } else {
        MetroLiveImageTile(
          items = trendingManga.take(5),
          title = "manga",
          subtitle = if (config.size == StartTileSize.NORMAL) "" else "popular reads",
          fallbackColor = accent,
          onFallback = onAccent,
          titleLanguage = prefs.titleLanguage,
          animateLive = prefs.liveTileAnimations,
          cycleDelayMs = 6200L,
          icon = Icons.Outlined.MenuBook,
          onClick = onClick,
          onLongClick = onLongClick,
          modifier = fillMod,
        )
      }
    }

    StartTileType.TOP_RATED -> {
      if (isCompact) {
        SimpleIconTile(
          label = "top",
          icon = Icons.Outlined.WorkspacePremium,
          isCompact = true,
          accent = accent,
          onAccent = onAccent,
          onClick = onClick,
          onLongClick = onLongClick,
          modifier = fillMod,
        )
      } else {
        MetroLiveImageTile(
          items = topAnime.take(5),
          title = "top rated",
          subtitle = if (config.size == StartTileSize.NORMAL) "" else "all-time highest",
          fallbackColor = accent,
          onFallback = onAccent,
          titleLanguage = prefs.titleLanguage,
          animateLive = prefs.liveTileAnimations,
          cycleDelayMs = 5800L,
          icon = Icons.Outlined.WorkspacePremium,
          onClick = onClick,
          onLongClick = onLongClick,
          modifier = fillMod,
        )
      }
    }

    StartTileType.SCHEDULE -> SimpleIconTile(
      label = "schedule",
      icon = Icons.Outlined.CalendarToday,
      isCompact = isCompact,
      accent = accent,
      onAccent = onAccent,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )

    StartTileType.SEARCH -> SimpleIconTile(
      label = "search",
      icon = Icons.Outlined.Search,
      isCompact = isCompact,
      accent = accent,
      onAccent = onAccent,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )

    StartTileType.ACTIVITY -> SimpleIconTile(
      label = "activity",
      icon = Icons.Outlined.DynamicFeed,
      isCompact = isCompact,
      accent = accent,
      onAccent = onAccent,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )

    StartTileType.RANDOM -> SimpleIconTile(
      label = "random",
      icon = Icons.Outlined.Casino,
      isCompact = isCompact,
      accent = accent,
      onAccent = onAccent,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )

    StartTileType.SYNC -> SimpleIconTile(
      label = "sync",
      icon = Icons.Outlined.Sync,
      isCompact = isCompact,
      accent = accent,
      onAccent = onAccent,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )

    StartTileType.CONTINUE -> ContinueSpotlightTile(
      entry = libraryEntries.firstOrNull { it.status == LibraryStatus.CURRENT.apiValue },
      titleLanguage = prefs.titleLanguage,
      accent = accent,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )

    StartTileType.STATS -> LibraryStatsTile(
      entries = libraryEntries,
      accent = accent,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )

    StartTileType.COMPLETION -> CompletionMeterTile(
      entries = libraryEntries,
      accent = accent,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )

    StartTileType.FAVORITES -> FavoritesMosaicTile(
      favorites = libraryEntries.filter { it.isFavorite },
      accent = accent,
      onAccent = onAccent,
      isCompact = isCompact,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )

    StartTileType.PLANNING -> {
      val planned = libraryEntries.filter { it.status == LibraryStatus.PLANNING.apiValue }
      if (isCompact) {
        NumericCounterTile(
          label = "plan",
          count = planned.size,
          isCompact = true,
          accent = accent,
          onAccent = onAccent,
          onClick = onClick,
          onLongClick = onLongClick,
          modifier = fillMod,
        )
      } else {
        val backItem = planned.firstOrNull()?.let {
          MediaDto(
            id = it.mediaId,
            title = MediaTitleDto(it.titleRomaji, it.titleEnglish, it.titleNative),
            coverImage = MediaCoverImageDto(large = it.coverUrl, color = it.accentHex),
            bannerImage = it.bannerUrl,
          )
        }
        MetroFlipLiveTile(
          frontTitle = "planning",
          frontCount = "${planned.size}",
          frontIcon = Icons.Outlined.BookmarkAdded,
          accentColor = accent,
          onAccent = onAccent,
          backItem = backItem,
          titleLanguage = prefs.titleLanguage,
          animateLive = prefs.liveTileAnimations,
          flipDelayMs = 6000L,
          onClick = onClick,
          onLongClick = onLongClick,
          modifier = fillMod,
        )
      }
    }

    StartTileType.SPOTLIGHT -> FeaturedSpotlightTile(
      media = seasonalAnime.firstOrNull() ?: trendingAnime.firstOrNull() ?: topAnime.firstOrNull(),
      titleLanguage = prefs.titleLanguage,
      accent = accent,
      onAccent = onAccent,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )

    StartTileType.TODAY_AIRING -> TodayAiringAgendaTile(
      slots = scheduleSlots,
      titleLanguage = prefs.titleLanguage,
      accent = accent,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )

    StartTileType.WATCHING -> NumericCounterTile(
      label = "watching",
      count = libraryEntries.count { it.status == LibraryStatus.CURRENT.apiValue && !it.mediaType.equals("MANGA", true) },
      isCompact = isCompact,
      accent = accent,
      onAccent = onAccent,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )

    StartTileType.READING -> NumericCounterTile(
      label = "reading",
      count = libraryEntries.count { it.status == LibraryStatus.CURRENT.apiValue && it.mediaType.equals("MANGA", true) },
      isCompact = isCompact,
      accent = accent,
      onAccent = onAccent,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )

    StartTileType.COMPLETED -> NumericCounterTile(
      label = "done",
      count = libraryEntries.count { it.status == LibraryStatus.COMPLETED.apiValue },
      isCompact = isCompact,
      accent = accent,
      onAccent = onAccent,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )

    StartTileType.SETTINGS -> SimpleIconTile(
      label = "settings",
      icon = Icons.Outlined.Settings,
      isCompact = isCompact,
      accent = accent,
      onAccent = onAccent,
      onClick = onClick,
      onLongClick = onLongClick,
      modifier = fillMod,
    )
  }
}

@Composable
private fun SimpleIconTile(
  label: String,
  icon: ImageVector,
  isCompact: Boolean,
  accent: Color,
  onAccent: Color,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  MetroTile(
    backgroundColor = accent,
    onClick = onClick,
    onLongClick = onLongClick,
    modifier = modifier,
  ) {
    if (isCompact) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = onAccent,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = label.lowercase(),
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal,
          ),
          color = onAccent,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    } else {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = onAccent,
        modifier = Modifier
          .size(34.dp)
          .align(Alignment.Center)
          .offset(y = (-6).dp),
      )
      Text(
        text = label.lowercase(),
        style = MaterialTheme.typography.bodyMedium.copy(
          fontWeight = FontWeight.Normal,
          fontSize = 14.sp,
        ),
        color = onAccent,
        maxLines = 1,
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(horizontal = 10.dp, vertical = 8.dp),
      )
    }
  }
}

@Composable
private fun FlatContinueRow(
  entry: LocalLibraryEntry,
  prefs: MetroUserPrefs,
  onOpen: () -> Unit,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val unit = if (entry.mediaType.equals("MANGA", true)) "ch" else "ep"
  val total = entry.totalCount?.toString() ?: "?"
  val canDecrement = entry.progress > 0
  val maxCount = entry.totalCount
  val canIncrement = maxCount == null || maxCount <= 0 || entry.progress < maxCount

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable {
        feedback.openHub()
        onOpen()
      }
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    AsyncImage(
      model = entry.coverUrl,
      contentDescription = entry.displayTitle(prefs.titleLanguage),
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .width(44.dp)
        .height(62.dp),
    )
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = entry.displayTitle(prefs.titleLanguage),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
        color = tokens.primaryText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "$unit ${entry.progress} of $total",
        style = MaterialTheme.typography.bodySmall,
        color = tokens.subtleText,
      )
    }
    if (prefs.isSignedIn) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clickable(enabled = canDecrement) {
              feedback.stepDown()
              onDecrement()
            },
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.Remove,
            contentDescription = "Previous $unit",
            tint = if (canDecrement) tokens.subtleText else tokens.mutedText.copy(alpha = 0.4f),
            modifier = Modifier.size(20.dp),
          )
        }
        Box(
          modifier = Modifier
            .size(48.dp)
            .clickable(enabled = canIncrement) {
              feedback.stepUp()
              onIncrement()
            },
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.Add,
            contentDescription = "Next $unit",
            tint = if (canIncrement) tokens.accent else tokens.mutedText.copy(alpha = 0.4f),
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun ContinuePivotPage(
  libraryEntries: List<LocalLibraryEntry>,
  prefs: MetroUserPrefs,
  onMediaClick: (Int) -> Unit,
  onIncrementProgress: (LocalLibraryEntry) -> Unit,
  onDecrementProgress: (LocalLibraryEntry) -> Unit,
  onNavigateLibrary: () -> Unit,
  onNavigateSearch: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  var continueTab by remember { mutableIntStateOf(0) } // 0 = Anime, 1 = Manga

  val activeEntries = remember(libraryEntries) {
    libraryEntries.filter { it.status == LibraryStatus.CURRENT.apiValue }
  }
  val watchingAnime = remember(activeEntries) {
    activeEntries.filter { !it.mediaType.equals("MANGA", true) }
  }
  val readingManga = remember(activeEntries) {
    activeEntries.filter { it.mediaType.equals("MANGA", true) }
  }
  val shownEntries = if (continueTab == 0) watchingAnime else readingManga
  val listState = rememberLazyListState()
  MetroListScrollHaptics(listState)

  Column(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        listOf(
          0 to if (watchingAnime.isNotEmpty()) "anime (${watchingAnime.size})" else "anime",
          1 to if (readingManga.isNotEmpty()) "manga (${readingManga.size})" else "manga",
        ).forEach { (idx, label) ->
          val selected = continueTab == idx
          Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Light,
            ),
            color = if (selected) tokens.accent else tokens.mutedText,
            modifier = Modifier
              .clickable {
                feedback.pivotSwitch()
                continueTab = idx
              }
              .padding(vertical = 8.dp, horizontal = 2.dp)
              .testTag(if (idx == 0) "continue_tab_anime" else "continue_tab_manga"),
          )
        }
      }
      Text(
        text = "full library",
        style = MaterialTheme.typography.labelLarge,
        color = tokens.accent,
        modifier = Modifier
          .clickable {
            feedback.openHub()
            onNavigateLibrary()
          }
          .padding(vertical = 8.dp, horizontal = 4.dp)
          .testTag("continue_open_library"),
      )
    }

    if (shownEntries.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = if (continueTab == 0) "nothing watching yet" else "nothing reading yet",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Light),
            color = tokens.primaryText,
          )
          Text(
            text = "add titles or connect AniList in settings",
            style = MaterialTheme.typography.bodyMedium,
            color = tokens.subtleText,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Box(
            modifier = Modifier
              .height(48.dp)
              .background(tokens.accent, RectangleShape)
              .clickable {
                feedback.openHub()
                onNavigateSearch()
              }
              .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "browse titles",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = tokens.onAccent,
            )
          }
        }
      }
    } else {
      LazyColumn(
        state = listState,
        modifier = Modifier
          .fillMaxSize()
          .testTag("continue_pivot_list"),
        contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
      ) {
        items(shownEntries, key = { it.mediaId }) { entry ->
          FlatContinueRow(
            entry = entry,
            prefs = prefs,
            onOpen = { onMediaClick(entry.mediaId) },
            onDecrement = { onDecrementProgress(entry) },
            onIncrement = { onIncrementProgress(entry) },
          )
        }
      }
    }
  }
}

@Composable
private fun MediaPosterGrid(
  items: List<MediaDto>,
  prefs: MetroUserPrefs,
  showRanks: Boolean,
  onMediaClick: (Int) -> Unit,
) {
  val gridState = rememberLazyGridState()
  MetroGridScrollHaptics(gridState)

  LazyVerticalGrid(
    state = gridState,
    columns = GridCells.Fixed(3),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    itemsIndexed(items, key = { _, m -> m.id }) { idx, media ->
      MetroMediaPosterTile(
        media = media,
        titleLanguage = prefs.titleLanguage,
        rankBadge = if (showRanks) idx + 1 else null,
        onClick = { onMediaClick(media.id) },
      )
    }
  }
}
