package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as listItems
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.local.MediaViewMode
import com.example.data.local.MetroUserPrefs
import com.example.ui.LocalMetroFeedback
import com.example.ui.MetroGridScrollHaptics
import com.example.ui.MetroListScrollHaptics
import com.example.ui.MetroPagerScrollHaptics
import com.example.ui.SearchUiState
import com.example.ui.components.MetroButton
import com.example.ui.components.MetroEmptyPanel
import com.example.ui.components.MetroErrorPanel
import com.example.ui.components.MetroFilterChip
import com.example.ui.components.MetroLoadingDots
import com.example.ui.components.MetroMediaCardItem
import com.example.ui.components.MetroMediaListRow
import com.example.ui.components.MetroMediaPosterTile
import com.example.ui.components.MetroPivotHeader
import com.example.ui.components.MetroViewModeMenuButton
import com.example.ui.theme.MetroTheme
import kotlinx.coroutines.launch

private val SEARCH_GENRES = listOf(
  "All", "Action", "Adventure", "Comedy", "Drama", "Fantasy",
  "Horror", "Mecha", "Mystery", "Psychological", "Romance",
  "Sci-Fi", "Slice of Life", "Sports", "Supernatural", "Thriller",
)

private val SEARCH_SORTS = listOf(
  "POPULARITY_DESC" to "popular",
  "TRENDING_DESC" to "trending",
  "SCORE_DESC" to "score",
  "START_DATE_DESC" to "newest",
  "FAVOURITES_DESC" to "favorites",
)

@Composable
fun SearchScreen(
  state: SearchUiState,
  prefs: MetroUserPrefs,
  onQueryChange: (String) -> Unit,
  onTypeChange: (String?) -> Unit,
  onGenreChange: (String) -> Unit,
  onTagClear: () -> Unit = {},
  onSortChange: (String) -> Unit,
  onLoadMore: () -> Unit,
  onRetry: () -> Unit,
  onMediaClick: (Int) -> Unit,
  onViewModeChange: (MediaViewMode) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val focusManager = LocalFocusManager.current
  val types = listOf("ANIME" to "anime", "MANGA" to "manga", null to "all")
  val activePivotIdx = types.indexOfFirst { it.first == state.mediaType }.coerceAtLeast(0)
  val pagerState = rememberPagerState(initialPage = activePivotIdx, pageCount = { types.size })
  val coroutineScope = rememberCoroutineScope()
  val parallax = pagerState.currentPage + pagerState.currentPageOffsetFraction

  MetroPagerScrollHaptics(pagerState)

  LaunchedEffect(activePivotIdx) {
    if (pagerState.settledPage != activePivotIdx && !pagerState.isScrollInProgress) {
      pagerState.scrollToPage(activePivotIdx)
    }
  }

  LaunchedEffect(pagerState.settledPage) {
    val targetType = types[pagerState.settledPage].first
    if (state.mediaType != targetType) {
      onTypeChange(targetType)
    }
  }

  Column(modifier = modifier.fillMaxSize()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top,
    ) {
      MetroPivotHeader(
        kicker = "SEARCH",
        title = "search",
        pivots = types.map { it.second },
        selectedPivotIndex = pagerState.currentPage,
        onPivotSelected = { idx ->
          coroutineScope.launch { pagerState.animateScrollToPage(idx) }
        },
        parallaxFraction = parallax,
        modifier = Modifier.weight(1f),
      )
      MetroViewModeMenuButton(
        selectedMode = prefs.searchViewMode,
        onSelectMode = onViewModeChange,
        testTag = "search_view_mode_button",
        modifier = Modifier.padding(top = 18.dp, end = 6.dp),
      )
    }

    // Results fill the screen above the thumb-friendly bottom search & tag dock
    HorizontalPager(
      state = pagerState,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .testTag("search_pager"),
    ) { page ->
      val isPageActive = state.mediaType == types[page].first
      Box(modifier = Modifier.fillMaxSize()) {
      when {
        !isPageActive || state.isLoading -> MetroLoadingDots(label = "searching...")
        state.error != null && state.results.isEmpty() -> MetroErrorPanel(
          message = state.error,
          onRetry = onRetry,
        )
        state.results.isEmpty() -> MetroEmptyPanel(
          title = "no results",
          message = "Try a different keyword or reset the genre filter.",
          icon = Icons.Outlined.Search,
          actionLabel = "reset filters",
          onAction = {
            onGenreChange("All")
            onTagClear()
            onQueryChange("")
          },
        )
        else -> {
          when (prefs.searchViewMode) {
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
                  .testTag("search_results_grid"),
              ) {
                items(state.results, key = { it.id }) { media ->
                  MetroMediaPosterTile(
                    media = media,
                    titleLanguage = prefs.titleLanguage,
                    onClick = { onMediaClick(media.id) },
                  )
                }

                if (state.hasNextPage) {
                  item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      if (state.isLoadingMore) {
                        MetroLoadingDots(label = "loading more...")
                      } else {
                        MetroButton(
                          text = "load more",
                          outlined = true,
                          onClick = onLoadMore,
                          modifier = Modifier.testTag("search_load_more_button"),
                        )
                      }
                    }
                  }
                }
              }
            }

            MediaViewMode.LIST -> {
              val listState = rememberLazyListState()
              MetroListScrollHaptics(listState)
              LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                  .fillMaxSize()
                  .testTag("search_results_list"),
              ) {
                listItems(state.results, key = { it.id }) { media ->
                  MetroMediaListRow(
                    media = media,
                    titleLanguage = prefs.titleLanguage,
                    onClick = { onMediaClick(media.id) },
                  )
                }

                if (state.hasNextPage) {
                  item {
                    Box(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      if (state.isLoadingMore) {
                        MetroLoadingDots(label = "loading more...")
                      } else {
                        MetroButton(
                          text = "load more",
                          outlined = true,
                          onClick = onLoadMore,
                          modifier = Modifier.testTag("search_load_more_button"),
                        )
                      }
                    }
                  }
                }
              }
            }

            MediaViewMode.CARDS -> {
              val listState = rememberLazyListState()
              MetroListScrollHaptics(listState)
              LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                  .fillMaxSize()
                  .testTag("search_results_cards"),
              ) {
                listItems(state.results, key = { it.id }) { media ->
                  MetroMediaCardItem(
                    media = media,
                    titleLanguage = prefs.titleLanguage,
                    onClick = { onMediaClick(media.id) },
                  )
                }

                if (state.hasNextPage) {
                  item {
                    Box(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      if (state.isLoadingMore) {
                        MetroLoadingDots(label = "loading more...")
                      } else {
                        MetroButton(
                          text = "load more",
                          outlined = true,
                          onClick = onLoadMore,
                          modifier = Modifier.testTag("search_load_more_button"),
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
    }

    // Thumb-friendly Windows Phone bottom dock: sort + genre tags + sharp search bar
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(tokens.surface, RectangleShape),
    ) {
      HorizontalDivider(
        color = tokens.primaryText.copy(alpha = 0.14f),
        thickness = 1.dp,
      )

      val hasActiveTag = !state.tag.isNullOrBlank()
      val hasActiveGenre = state.genre.isNotBlank() && state.genre != "All"
      if (hasActiveTag || hasActiveGenre) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (hasActiveGenre) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "genre:",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.subtleText,
              )
              Row(
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .background(tokens.accent, RectangleShape)
                  .clickable {
                    feedback.tileTap()
                    onGenreChange("All")
                  }
                  .padding(horizontal = 12.dp, vertical = 8.dp)
                  .testTag("search_active_genre_chip"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = state.genre.lowercase(),
                  style = MaterialTheme.typography.labelMedium,
                  color = tokens.onAccent,
                )
                Icon(
                  imageVector = Icons.Outlined.Close,
                  contentDescription = "Clear genre ${state.genre}",
                  tint = tokens.onAccent,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
          state.tag?.takeIf { it.isNotBlank() }?.let { activeTag ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "tag:",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.subtleText,
              )
              Row(
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .background(tokens.accent, RectangleShape)
                  .clickable {
                    feedback.tileTap()
                    onTagClear()
                  }
                  .padding(horizontal = 12.dp, vertical = 8.dp)
                  .testTag("search_active_tag_chip"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = activeTag.lowercase(),
                  style = MaterialTheme.typography.labelMedium,
                  color = tokens.onAccent,
                )
                Icon(
                  imageVector = Icons.Outlined.Close,
                  contentDescription = "Clear tag $activeTag",
                  tint = tokens.onAccent,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }
      }

      // Typographic Metro sort strip
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SEARCH_SORTS.forEach { (value, label) ->
          MetroFilterChip(
            label = label,
            selected = state.sort == value,
            onClick = { onSortChange(value) },
          )
        }
      }

      // Typographic Metro genre/tag strip
      val genreScrollState = rememberScrollState()
      val selectedGenreIndex = SEARCH_GENRES.indexOfFirst { it.equals(state.genre, ignoreCase = true) }
      LaunchedEffect(selectedGenreIndex) {
        if (selectedGenreIndex > 0) {
          genreScrollState.animateScrollTo((selectedGenreIndex * 110).coerceAtLeast(0))
        }
      }
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(genreScrollState)
          .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SEARCH_GENRES.forEach { genre ->
          MetroFilterChip(
            label = genre,
            selected = state.genre.equals(genre, ignoreCase = true),
            onClick = { onGenreChange(genre) },
          )
        }
      }

      // Authentic WP7 flat crisp bordered search input
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 10.dp)
          .height(48.dp)
          .border(2.dp, tokens.primaryText, RectangleShape)
          .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier.weight(1f),
          contentAlignment = Alignment.CenterStart,
        ) {
          if (state.query.isEmpty()) {
            Text(
              text = "type to search",
              style = MaterialTheme.typography.bodyLarge,
              color = tokens.subtleText,
            )
          }
          BasicTextField(
            value = state.query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = tokens.primaryText),
            cursorBrush = SolidColor(tokens.accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("search_input"),
          )
        }
        if (state.query.isNotEmpty()) {
          IconButton(
            onClick = {
              feedback.tileTap()
              onQueryChange("")
            },
            modifier = Modifier.testTag("search_clear_button"),
          ) {
            Icon(Icons.Outlined.Close, contentDescription = "Clear", tint = tokens.primaryText)
          }
        } else {
          Box(modifier = Modifier.padding(end = 10.dp)) {
            Icon(Icons.Outlined.Search, contentDescription = "Search", tint = tokens.primaryText)
          }
        }
      }
    }
  }
}
