package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.MediaViewMode
import com.example.data.local.MetroUserPrefs
import com.example.data.model.LibraryStatus
import com.example.data.model.LocalLibraryEntry
import com.example.data.model.formatEnumLabel
import com.example.ui.AccountUiState
import com.example.ui.LocalMetroFeedback
import com.example.ui.MetroGridScrollHaptics
import com.example.ui.MetroListScrollHaptics
import com.example.ui.MetroPagerScrollHaptics
import com.example.ui.components.CreateOfflineListDialog
import com.example.ui.components.MetroEmptyPanel
import com.example.ui.components.MetroLibraryCardItem
import com.example.ui.components.MetroLibraryGridTile
import com.example.ui.components.MetroOfflineWarningBanner
import com.example.ui.components.MetroPivotHeader
import com.example.ui.components.MetroViewModeMenuButton
import com.example.ui.theme.MetroTheme
import kotlinx.coroutines.launch

@Composable
fun LibraryScreen(
  entries: List<LocalLibraryEntry>,
  prefs: MetroUserPrefs,
  accountState: AccountUiState,
  onMediaClick: (Int) -> Unit,
  onIncrementProgress: (LocalLibraryEntry) -> Unit,
  onDecrementProgress: (LocalLibraryEntry) -> Unit,
  onToggleFavorite: (LocalLibraryEntry) -> Unit,
  onSync: () -> Unit,
  onOpenSettings: () -> Unit,
  onExplore: () -> Unit,
  onViewModeChange: (MediaViewMode) -> Unit = {},
  onCreateOfflineList: (String) -> Unit = {},
  onDeleteOfflineList: (String) -> Unit = {},
  onCreateOnlineList: (name: String, forAnime: Boolean, forManga: Boolean) -> Unit = { name, _, _ -> onCreateOfflineList(name) },
  onDeleteOnlineList: (name: String, forAnime: Boolean, forManga: Boolean) -> Unit = { name, _, _ -> onDeleteOfflineList(name) },
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val focusManager = LocalFocusManager.current

  val typeOptions = listOf("ANIME" to "anime", "MANGA" to "manga", null to "all")
  val pagerState = rememberPagerState(initialPage = 0, pageCount = { typeOptions.size })
  val coroutineScope = rememberCoroutineScope()
  val typeIndex = pagerState.currentPage
  val parallax = pagerState.currentPage + pagerState.currentPageOffsetFraction
  val selectedType = typeOptions[typeIndex].first
  val unitWord = when (selectedType) {
    "MANGA" -> "manga"
    "ANIME" -> "anime"
    else -> "titles"
  }

  MetroPagerScrollHaptics(pagerState)

  var selectedListKey by remember { mutableStateOf<LibraryListKey>(LibraryListKey.All) }
  var filterState by remember { mutableStateOf(LibraryFilterState()) }
  var sortOption by remember { mutableStateOf(LibrarySortOption.DATE_UPDATED) }
  var sortDescending by remember { mutableStateOf(true) }
  var searchQuery by remember { mutableStateOf("") }

  var showListsSheet by remember { mutableStateOf(false) }
  var showFilterSheet by remember { mutableStateOf(false) }
  var showSortSheet by remember { mutableStateOf(false) }
  var showCreateListDialog by remember { mutableStateOf(false) }

  BackHandler(enabled = showListsSheet || showFilterSheet || showSortSheet || showCreateListDialog || typeIndex != 0) {
    when {
      showCreateListDialog -> showCreateListDialog = false
      showListsSheet -> showListsSheet = false
      showFilterSheet -> showFilterSheet = false
      showSortSheet -> showSortSheet = false
      typeIndex != 0 -> coroutineScope.launch { pagerState.animateScrollToPage(0) }
    }
  }

  // Filter by selected media type (anime / manga / all)
  val typeEntries = remember(entries, selectedType) {
    if (selectedType == null) entries else entries.filter { it.mediaType.equals(selectedType, true) }
  }

  val onlineAnimeLists = accountState.profile?.mediaListOptions?.animeList?.customLists.orEmpty()
  val onlineMangaLists = accountState.profile?.mediaListOptions?.mangaList?.customLists.orEmpty()

  // Build Lists menu with exact counts + synced AniList & offline custom lists
  val listOptions = remember(typeEntries, selectedType, prefs.offlineCustomLists, onlineAnimeLists, onlineMangaLists) {
    val labelType = selectedType ?: "ANIME"
    val core = listOf(
      LibraryListOption(LibraryListKey.All, "All", typeEntries.size),
      LibraryListOption(
        LibraryListKey.Status(LibraryStatus.CURRENT),
        LibraryStatus.CURRENT.displayLabel(labelType),
        typeEntries.count { it.status == LibraryStatus.CURRENT.apiValue },
      ),
      LibraryListOption(
        LibraryListKey.Status(LibraryStatus.REPEATING),
        LibraryStatus.REPEATING.displayLabel(labelType),
        typeEntries.count { it.status == LibraryStatus.REPEATING.apiValue },
      ),
      LibraryListOption(
        LibraryListKey.Status(LibraryStatus.COMPLETED),
        "Completed",
        typeEntries.count { it.status == LibraryStatus.COMPLETED.apiValue },
      ),
      LibraryListOption(
        LibraryListKey.Status(LibraryStatus.PAUSED),
        "Paused",
        typeEntries.count { it.status == LibraryStatus.PAUSED.apiValue },
      ),
      LibraryListOption(
        LibraryListKey.Status(LibraryStatus.PLANNING),
        "Planning",
        typeEntries.count { it.status == LibraryStatus.PLANNING.apiValue },
      ),
      LibraryListOption(
        LibraryListKey.Status(LibraryStatus.DROPPED),
        "Dropped",
        typeEntries.count { it.status == LibraryStatus.DROPPED.apiValue },
      ),
      LibraryListOption(
        LibraryListKey.Favorites,
        "Favorites",
        typeEntries.count { it.isFavorite },
      ),
    )
    val remoteNames = when (selectedType) {
      "MANGA" -> onlineMangaLists
      "ANIME" -> onlineAnimeLists
      else -> onlineAnimeLists + onlineMangaLists
    }
    val customNames = (remoteNames + prefs.offlineCustomLists + typeEntries.flatMap { it.customLists() })
      .map { it.trim() }
      .filter { it.isNotEmpty() }
      .distinct()
      .sorted()
    val custom = customNames.map { name ->
      LibraryListOption(
        LibraryListKey.Custom(name),
        name,
        typeEntries.count { name in it.customLists() },
      )
    }
    core + custom
  }

  val activeListOption = listOptions.firstOrNull { it.key == selectedListKey } ?: listOptions.first()

  val availableYears = remember(typeEntries) {
    typeEntries.mapNotNull { it.seasonYear }.filter { it > 1900 }.distinct().sortedDescending()
  }

  val filteredEntries = remember(typeEntries, selectedListKey, filterState, sortOption, sortDescending, searchQuery, prefs.titleLanguage) {
    val byList = when (val key = selectedListKey) {
      LibraryListKey.All -> typeEntries
      is LibraryListKey.Status -> typeEntries.filter { it.status == key.status.apiValue }
      LibraryListKey.Favorites -> typeEntries.filter { it.isFavorite }
      is LibraryListKey.Custom -> typeEntries.filter { key.name in it.customLists() }
    }

    val byFilters = byList.filter { item ->
      (filterState.formats.isEmpty() || item.format.uppercase() in filterState.formats) &&
        (filterState.statuses.isEmpty() || item.mediaStatus.uppercase() in filterState.statuses) &&
        (filterState.countries.isEmpty() || item.countryOfOrigin.uppercase() in filterState.countries) &&
        (filterState.genres.isEmpty() || filterState.genres.all { g -> item.genresList().any { it.equals(g, true) } }) &&
        (filterState.year == null || item.seasonYear == filterState.year)
    }

    val q = searchQuery.trim().lowercase()
    val bySearch = if (q.isEmpty()) {
      byFilters
    } else {
      byFilters.filter { item ->
        item.titleEnglish.orEmpty().lowercase().contains(q) ||
          item.titleRomaji.orEmpty().lowercase().contains(q) ||
          item.titleNative.orEmpty().lowercase().contains(q)
      }
    }

    val comparator = when (sortOption) {
      LibrarySortOption.TITLE -> compareBy<LocalLibraryEntry> { it.displayTitle(prefs.titleLanguage).lowercase() }
      LibrarySortOption.SCORE -> compareBy<LocalLibraryEntry> { it.score }
      LibrarySortOption.PROGRESS -> compareBy<LocalLibraryEntry> { it.progress }
      LibrarySortOption.UNIT_COUNT -> compareBy<LocalLibraryEntry> { it.totalCount ?: 0 }
      LibrarySortOption.DATE_UPDATED -> compareBy<LocalLibraryEntry> { it.updatedAt }
      LibrarySortOption.DATE_ADDED -> compareBy<LocalLibraryEntry> { if (it.createdAt > 0L) it.createdAt else it.updatedAt }
      LibrarySortOption.START_DATE -> compareBy<LocalLibraryEntry> { it.startedAtDate }
      LibrarySortOption.COMPLETED_DATE -> compareBy<LocalLibraryEntry> { it.completedAtDate }
      LibrarySortOption.RELEASE_DATE -> compareBy<LocalLibraryEntry> { it.releaseDateInt }
      LibrarySortOption.POPULARITY -> compareBy<LocalLibraryEntry> { it.popularity ?: 0 }
    }
    if (sortDescending) bySearch.sortedWith(comparator.reversed()) else bySearch.sortedWith(comparator)
  }

  Column(modifier = modifier.fillMaxSize()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top,
    ) {
      MetroPivotHeader(
        kicker = if (prefs.anilistUsername.isNotBlank()) "LIBRARY  ·  ${prefs.anilistUsername.uppercase()}" else "LIBRARY",
        title = "library",
        pivots = typeOptions.map { it.second },
        selectedPivotIndex = typeIndex,
        onPivotSelected = { idx ->
          coroutineScope.launch { pagerState.animateScrollToPage(idx) }
        },
        parallaxFraction = parallax,
        modifier = Modifier.weight(1f),
      )

      Row(modifier = Modifier.padding(top = 18.dp, end = 4.dp)) {
        MetroViewModeMenuButton(
          selectedMode = prefs.libraryViewMode,
          onSelectMode = onViewModeChange,
          testTag = "library_view_mode_button",
        )
        IconButton(
          onClick = {
            val pick = filteredEntries.randomOrNull()
            if (pick != null) {
              feedback.confirm()
              onMediaClick(pick.mediaId)
            } else {
              feedback.destructive()
            }
          },
          modifier = Modifier.testTag("library_random_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Casino,
            contentDescription = "Random pick from list",
            tint = tokens.primaryText,
          )
        }
        IconButton(
          onClick = { if (prefs.anilistUsername.isNotBlank()) onSync() else onOpenSettings() },
          modifier = Modifier.testTag("library_sync_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Sync,
            contentDescription = "Sync library",
            tint = if (accountState.isSyncing) tokens.accent else tokens.primaryText,
          )
        }
      }
    }

    // Prominent no-backup warning banner when not signed in
    if (!prefs.isSignedIn) {
      MetroOfflineWarningBanner(
        message = "offline list — stored on this device and won't be backed up. sign in to auto-merge.",
        actionLabel = "sign in",
        onAction = onOpenSettings,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
      )
    }

    // Compact action strip: Lists selector + New List + Filter + Sort
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .background(tokens.tileSurface, RectangleShape)
          .border(1.dp, tokens.primaryText.copy(alpha = 0.22f), RectangleShape)
          .clickable {
            feedback.tileTap()
            showListsSheet = true
          }
          .padding(horizontal = 12.dp)
          .testTag("library_lists_button"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = activeListOption.label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = tokens.primaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${filteredEntries.size} $unitWord",
            style = MaterialTheme.typography.labelSmall,
            color = tokens.subtleText,
            maxLines = 1,
          )
        }
        Icon(
          imageVector = Icons.Outlined.KeyboardArrowDown,
          contentDescription = "Choose list",
          tint = tokens.accent,
        )
      }

      Box(
        modifier = Modifier
          .size(48.dp)
          .background(tokens.tileSurface, RectangleShape)
          .border(1.dp, tokens.primaryText.copy(alpha = 0.22f), RectangleShape)
          .clickable {
            feedback.tileTap()
            showCreateListDialog = true
          }
          .testTag("library_new_list_button"),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.Add,
          contentDescription = "New offline list",
          tint = tokens.accent,
          modifier = Modifier.size(22.dp),
        )
      }

      Box(
        modifier = Modifier
          .size(48.dp)
          .background(if (filterState.activeCount > 0) tokens.accent else tokens.tileSurface, RectangleShape)
          .border(
            1.dp,
            if (filterState.activeCount > 0) tokens.accent else tokens.primaryText.copy(alpha = 0.22f),
            RectangleShape,
          )
          .clickable {
            feedback.tileTap()
            showFilterSheet = true
          }
          .testTag("library_filter_button"),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.FilterList,
          contentDescription = "Filter library",
          tint = if (filterState.activeCount > 0) tokens.onAccent else tokens.primaryText,
          modifier = Modifier.size(20.dp),
        )
      }

      Box(
        modifier = Modifier
          .size(48.dp)
          .background(tokens.tileSurface, RectangleShape)
          .border(1.dp, tokens.primaryText.copy(alpha = 0.22f), RectangleShape)
          .clickable {
            feedback.tileTap()
            showSortSheet = true
          }
          .testTag("library_sort_button"),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.Sort,
          contentDescription = "Sort library",
          tint = tokens.primaryText,
          modifier = Modifier.size(20.dp),
        )
      }
    }

    // Subtle sort / active filter summary line
    if (filterState.activeCount > 0 || sortOption != LibrarySortOption.DATE_UPDATED || !sortDescending) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = buildString {
            append("${sortOption.displayLabel(selectedType).lowercase()} (${if (sortDescending) "desc" else "asc"})")
            if (filterState.activeCount > 0) append("  ·  ${filterState.activeCount} filters")
          },
          style = MaterialTheme.typography.labelSmall,
          color = tokens.accent,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (filterState.activeCount > 0) {
          Text(
            text = "clear",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = tokens.subtleText,
            modifier = Modifier
              .clickable {
                feedback.destructive()
                filterState = LibraryFilterState()
              }
              .padding(horizontal = 6.dp, vertical = 4.dp),
          )
        }
      }
    }

    // Results area — swipe left/right between anime, manga, and all
    HorizontalPager(
      state = pagerState,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .testTag("library_pager"),
    ) { page ->
      val pageType = typeOptions[page].first
      val pageFilteredEntries = remember(entries, pageType, selectedListKey, filterState, sortOption, sortDescending, searchQuery, prefs.titleLanguage) {
        val base = if (pageType == null) entries else entries.filter { it.mediaType.equals(pageType, true) }
        val byList = when (val key = selectedListKey) {
          LibraryListKey.All -> base
          is LibraryListKey.Status -> base.filter { it.status == key.status.apiValue }
          LibraryListKey.Favorites -> base.filter { it.isFavorite }
          is LibraryListKey.Custom -> base.filter { key.name in it.customLists() }
        }
        val byFilters = byList.filter { item ->
          (filterState.formats.isEmpty() || item.format.uppercase() in filterState.formats) &&
            (filterState.statuses.isEmpty() || item.mediaStatus.uppercase() in filterState.statuses) &&
            (filterState.countries.isEmpty() || item.countryOfOrigin.uppercase() in filterState.countries) &&
            (filterState.genres.isEmpty() || filterState.genres.all { g -> item.genresList().any { it.equals(g, true) } }) &&
            (filterState.year == null || item.seasonYear == filterState.year)
        }
        val q = searchQuery.trim().lowercase()
        val bySearch = if (q.isEmpty()) {
          byFilters
        } else {
          byFilters.filter { item ->
            item.titleEnglish.orEmpty().lowercase().contains(q) ||
              item.titleRomaji.orEmpty().lowercase().contains(q) ||
              item.titleNative.orEmpty().lowercase().contains(q)
          }
        }
        val comparator = when (sortOption) {
          LibrarySortOption.TITLE -> compareBy<LocalLibraryEntry> { it.displayTitle(prefs.titleLanguage).lowercase() }
          LibrarySortOption.SCORE -> compareBy<LocalLibraryEntry> { it.score }
          LibrarySortOption.PROGRESS -> compareBy<LocalLibraryEntry> { it.progress }
          LibrarySortOption.UNIT_COUNT -> compareBy<LocalLibraryEntry> { it.totalCount ?: 0 }
          LibrarySortOption.DATE_UPDATED -> compareBy<LocalLibraryEntry> { it.updatedAt }
          LibrarySortOption.DATE_ADDED -> compareBy<LocalLibraryEntry> { if (it.createdAt > 0L) it.createdAt else it.updatedAt }
          LibrarySortOption.START_DATE -> compareBy<LocalLibraryEntry> { it.startedAtDate }
          LibrarySortOption.COMPLETED_DATE -> compareBy<LocalLibraryEntry> { it.completedAtDate }
          LibrarySortOption.RELEASE_DATE -> compareBy<LocalLibraryEntry> { it.releaseDateInt }
          LibrarySortOption.POPULARITY -> compareBy<LocalLibraryEntry> { it.popularity ?: 0 }
        }
        if (sortDescending) bySearch.sortedWith(comparator.reversed()) else bySearch.sortedWith(comparator)
      }

      Box(modifier = Modifier.fillMaxSize()) {
      if (pageFilteredEntries.isEmpty()) {
        MetroEmptyPanel(
          title = "nothing here",
          message = when {
            entries.isEmpty() -> "Add anime or manga to start tracking, or connect your AniList account in settings."
            searchQuery.isNotBlank() -> "No entries match \"$searchQuery\"."
            filterState.activeCount > 0 -> "No titles match the active filters."
            else -> "No titles currently in ${activeListOption.label}."
          },
          icon = Icons.Outlined.Bookmarks,
          actionLabel = when {
            entries.isEmpty() -> "browse start"
            searchQuery.isNotBlank() || filterState.activeCount > 0 -> "clear filters"
            else -> "discover"
          },
          onAction = {
            when {
              entries.isEmpty() -> onExplore()
              searchQuery.isNotBlank() || filterState.activeCount > 0 -> {
                searchQuery = ""
                filterState = LibraryFilterState()
              }
              else -> onExplore()
            }
          },
        )
      } else {
        when (prefs.libraryViewMode) {
          MediaViewMode.GRID -> {
            val gridState = rememberLazyGridState()
            MetroGridScrollHaptics(gridState)
            LazyVerticalGrid(
              state = gridState,
              columns = GridCells.Fixed(3),
              contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier
                .fillMaxSize()
                .testTag("library_grid"),
            ) {
              gridItems(pageFilteredEntries, key = { it.mediaId }) { entry ->
                MetroLibraryGridTile(
                  entry = entry,
                  prefs = prefs,
                  onClick = { onMediaClick(entry.mediaId) },
                )
              }
            }
          }

          MediaViewMode.LIST -> {
            val listState = rememberLazyListState()
            MetroListScrollHaptics(listState)
            LazyColumn(
              state = listState,
              modifier = Modifier
                .fillMaxSize()
                .testTag("library_list"),
              contentPadding = PaddingValues(top = 4.dp, bottom = 12.dp),
            ) {
              items(pageFilteredEntries, key = { it.mediaId }) { entry ->
                FlatLibraryRow(
                  entry = entry,
                  prefs = prefs,
                  onClick = { onMediaClick(entry.mediaId) },
                  onDecrement = { onDecrementProgress(entry) },
                  onIncrement = { onIncrementProgress(entry) },
                  onToggleFavorite = { onToggleFavorite(entry) },
                )
              }
            }
          }

          MediaViewMode.CARDS -> {
            val listState = rememberLazyListState()
            MetroListScrollHaptics(listState)
            LazyColumn(
              state = listState,
              modifier = Modifier
                .fillMaxSize()
                .testTag("library_cards"),
              contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(pageFilteredEntries, key = { it.mediaId }) { entry ->
                MetroLibraryCardItem(
                  entry = entry,
                  prefs = prefs,
                  onClick = { onMediaClick(entry.mediaId) },
                  onDecrement = { onDecrementProgress(entry) },
                  onIncrement = { onIncrementProgress(entry) },
                  onToggleFavorite = { onToggleFavorite(entry) },
                )
              }
            }
          }
        }
      }
      }
    }

    // Thumb-friendly bottom Search by title bar (matches attached screenshot)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(tokens.surface, RectangleShape),
    ) {
      HorizontalDivider(color = tokens.primaryText.copy(alpha = 0.14f), thickness = 1.dp)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp)
          .height(48.dp)
          .border(2.dp, tokens.primaryText, RectangleShape)
          .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Outlined.Search,
          contentDescription = null,
          tint = tokens.subtleText,
          modifier = Modifier
            .padding(end = 8.dp)
            .size(20.dp),
        )
        Box(
          modifier = Modifier.weight(1f),
          contentAlignment = Alignment.CenterStart,
        ) {
          if (searchQuery.isEmpty()) {
            Text(
              text = "Search by title",
              style = MaterialTheme.typography.bodyLarge,
              color = tokens.subtleText,
            )
          }
          BasicTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = tokens.primaryText),
            cursorBrush = SolidColor(tokens.accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("library_search_input"),
          )
        }
        if (searchQuery.isNotEmpty()) {
          IconButton(
            onClick = {
              feedback.tileTap()
              searchQuery = ""
            },
            modifier = Modifier.testTag("library_search_clear_button"),
          ) {
            Icon(Icons.Outlined.Close, contentDescription = "Clear search", tint = tokens.primaryText)
          }
        }
      }
    }
  }

  if (showListsSheet) {
    LibraryListsSheetDialog(
      options = listOptions,
      selectedKey = selectedListKey,
      unitWord = unitWord,
      onSelect = { selectedListKey = it },
      onCreateCustomList = {
        showListsSheet = false
        showCreateListDialog = true
      },
      onDeleteCustomList = { name ->
        val inOnlineAnime = onlineAnimeLists.any { it.equals(name, true) }
        val inOnlineManga = onlineMangaLists.any { it.equals(name, true) }
        if ((inOnlineAnime || inOnlineManga) && prefs.anilistAccessToken.isNotBlank()) {
          onDeleteOnlineList(name, inOnlineAnime, inOnlineManga)
        } else {
          onDeleteOfflineList(name)
        }
        if ((selectedListKey as? LibraryListKey.Custom)?.name == name) {
          selectedListKey = LibraryListKey.All
        }
      },
      newListLabel = if (prefs.anilistAccessToken.isNotBlank()) "new list (online / offline)" else "new offline list",
      onDismiss = { showListsSheet = false },
    )
  }

  if (showCreateListDialog) {
    CreateOfflineListDialog(
      hasOnlineToken = prefs.anilistAccessToken.isNotBlank(),
      onCreateOnline = { name, forAnime, forManga ->
        onCreateOnlineList(name, forAnime, forManga)
        selectedListKey = LibraryListKey.Custom(name)
      },
      onCreate = { name ->
        onCreateOfflineList(name)
        selectedListKey = LibraryListKey.Custom(name)
      },
      onDismiss = { showCreateListDialog = false },
    )
  }

  if (showFilterSheet) {
    LibraryFilterSheetDialog(
      mediaType = selectedType,
      filter = filterState,
      availableYears = availableYears,
      matchingCount = filteredEntries.size,
      onChange = { filterState = it },
      onClear = { filterState = LibraryFilterState() },
      onDismiss = { showFilterSheet = false },
    )
  }

  if (showSortSheet) {
    LibrarySortSheetDialog(
      mediaType = selectedType,
      selectedSort = sortOption,
      descending = sortDescending,
      onSelect = { opt ->
        if (opt == sortOption) {
          sortDescending = !sortDescending
        } else {
          sortOption = opt
          sortDescending = opt != LibrarySortOption.TITLE
        }
      },
      onDismiss = { showSortSheet = false },
    )
  }
}

@Composable
private fun FlatLibraryRow(
  entry: LocalLibraryEntry,
  prefs: MetroUserPrefs,
  onClick: () -> Unit,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  onToggleFavorite: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val unit = if (entry.mediaType.equals("MANGA", true)) "ch" else "ep"
  val totalText = entry.totalCount?.toString() ?: "?"
  val ratio = entry.totalCount?.takeIf { it > 0 }?.let {
    (entry.progress.toFloat() / it.toFloat()).coerceIn(0f, 1f)
  } ?: 0f
  val canDecrement = entry.progress > 0
  val maxCount = entry.totalCount
  val canIncrement = maxCount == null || maxCount <= 0 || entry.progress < maxCount

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable {
        feedback.openHub()
        onClick()
      }
      .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    AsyncImage(
      model = entry.coverUrl,
      contentDescription = entry.displayTitle(prefs.titleLanguage),
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .width(56.dp)
        .height(78.dp),
    )

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = entry.displayTitle(prefs.titleLanguage),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
        color = tokens.primaryText,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      val meta = buildList {
        formatEnumLabel(entry.format).takeIf { it.isNotEmpty() }?.let { add(it) }
        add("$unit ${entry.progress}/$totalText")
        if (entry.score > 0f) add(String.format("%.1f", entry.score))
      }.joinToString("  ·  ")
      Text(
        text = meta,
        style = MaterialTheme.typography.bodySmall,
        color = tokens.subtleText,
        maxLines = 1,
      )
      if (ratio > 0f) {
        Spacer(modifier = Modifier.height(2.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(tokens.divider),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth(ratio)
              .height(2.dp)
              .background(tokens.accent),
          )
        }
      }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      if (prefs.isSignedIn) {
        IconButton(
          onClick = {
            feedback.stepDown()
            onDecrement()
          },
          enabled = canDecrement,
          modifier = Modifier
            .size(48.dp)
            .testTag("library_minus_${entry.mediaId}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Remove,
            contentDescription = "Previous $unit",
            tint = if (canDecrement) tokens.subtleText else tokens.mutedText.copy(alpha = 0.4f),
            modifier = Modifier.size(20.dp),
          )
        }
        IconButton(
          onClick = {
            feedback.stepUp()
            onIncrement()
          },
          enabled = canIncrement,
          modifier = Modifier
            .size(48.dp)
            .testTag("library_plus_${entry.mediaId}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Add,
            contentDescription = "Next $unit",
            tint = if (canIncrement) tokens.accent else tokens.mutedText.copy(alpha = 0.4f),
            modifier = Modifier.size(22.dp),
          )
        }
      } else {
        IconButton(
          onClick = {
            feedback.toggle(!entry.isFavorite)
            onToggleFavorite()
          },
          modifier = Modifier.size(48.dp),
        ) {
          Icon(
            imageVector = if (entry.isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = "Toggle favorite",
            tint = if (entry.isFavorite) tokens.accent else tokens.mutedText,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
