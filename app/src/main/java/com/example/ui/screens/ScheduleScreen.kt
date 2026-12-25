package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.MediaViewMode
import com.example.data.local.MetroUserPrefs
import com.example.data.model.AiringScheduleDto
import com.example.data.model.bestCoverUrl
import com.example.data.model.displayTitle
import com.example.data.model.formatCountdown
import com.example.ui.LocalMetroFeedback
import com.example.ui.MetroGridScrollHaptics
import com.example.ui.MetroListScrollHaptics
import com.example.ui.MetroPagerScrollHaptics
import com.example.ui.UiState
import com.example.ui.components.MetroBadge
import com.example.ui.components.MetroEmptyPanel
import com.example.ui.components.MetroErrorPanel
import com.example.ui.components.MetroLoadingDots
import com.example.ui.components.MetroMediaCardItem
import com.example.ui.components.MetroMediaPosterTile
import com.example.ui.components.MetroPivotHeader
import com.example.ui.components.MetroViewModeMenuButton
import com.example.ui.components.parseHexColor
import com.example.ui.theme.MetroTheme
import com.example.ui.theme.contrastContentColor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun ScheduleScreen(
  selectedDayOffset: Int,
  state: UiState<List<AiringScheduleDto>>,
  prefs: MetroUserPrefs,
  onSelectDay: (Int) -> Unit,
  onRefresh: () -> Unit,
  onMediaClick: (Int) -> Unit,
  onViewModeChange: (MediaViewMode) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val dayLabels = remember {
    val fmt = SimpleDateFormat("EEE", Locale.getDefault())
    (0..6).map { offset ->
      when (offset) {
        0 -> "today"
        1 -> "tomorrow"
        else -> {
          val c = Calendar.getInstance()
          c.add(Calendar.DAY_OF_YEAR, offset)
          fmt.format(c.time).lowercase()
        }
      }
    }
  }
  val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
  val pagerState = rememberPagerState(
    initialPage = selectedDayOffset.coerceIn(0, dayLabels.lastIndex),
    pageCount = { dayLabels.size },
  )
  val coroutineScope = rememberCoroutineScope()
  val parallax = pagerState.currentPage + pagerState.currentPageOffsetFraction

  MetroPagerScrollHaptics(pagerState)

  LaunchedEffect(selectedDayOffset) {
    val target = selectedDayOffset.coerceIn(0, dayLabels.lastIndex)
    if (pagerState.settledPage != target && !pagerState.isScrollInProgress) {
      pagerState.scrollToPage(target)
    }
  }

  LaunchedEffect(pagerState.settledPage) {
    if (selectedDayOffset != pagerState.settledPage) {
      onSelectDay(pagerState.settledPage)
    }
  }

  Column(modifier = modifier.fillMaxSize()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top,
    ) {
      MetroPivotHeader(
        kicker = "SIMULCAST TIMELINE",
        title = "schedule",
        pivots = dayLabels,
        selectedPivotIndex = pagerState.currentPage,
        onPivotSelected = { idx ->
          coroutineScope.launch { pagerState.animateScrollToPage(idx) }
        },
        parallaxFraction = parallax,
        modifier = Modifier.weight(1f),
      )
      Row(modifier = Modifier.padding(top = 18.dp, end = 6.dp)) {
        MetroViewModeMenuButton(
          selectedMode = prefs.scheduleViewMode,
          onSelectMode = onViewModeChange,
          testTag = "schedule_view_mode_button",
        )
        IconButton(
          onClick = {
            feedback.tileTap()
            onRefresh()
          },
          modifier = Modifier.testTag("schedule_refresh_button"),
        ) {
          Icon(Icons.Outlined.Refresh, contentDescription = "Refresh schedule", tint = tokens.primaryText)
        }
      }
    }

    HorizontalPager(
      state = pagerState,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .testTag("schedule_pager"),
    ) { page ->
      val isPageActive = page == selectedDayOffset
      when {
        !isPageActive || state is UiState.Loading -> MetroLoadingDots(label = "loading airing schedule...")
        state is UiState.Error -> MetroErrorPanel(message = state.message, onRetry = onRefresh)
        state is UiState.Success -> {
        val list = state.data
        val nowSec = remember { System.currentTimeMillis() / 1000L }
        val nextSlotId = if (selectedDayOffset == 0) list.firstOrNull { it.airingAt > nowSec }?.id else null
        if (list.isEmpty()) {
          MetroEmptyPanel(
            title = "quiet day",
            message = "No scheduled anime episodes found for ${dayLabels.getOrNull(selectedDayOffset) ?: "this day"}.",
            icon = Icons.Outlined.CalendarToday,
          )
        } else {
          when (prefs.scheduleViewMode) {
            MediaViewMode.GRID -> {
              val gridState = rememberLazyGridState()
              MetroGridScrollHaptics(gridState)
              LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                  .fillMaxSize()
                  .testTag("schedule_grid"),
              ) {
                gridItems(list, key = { it.id }) { slot ->
                  val media = slot.media ?: return@gridItems
                  val isUpNext = slot.id == nextSlotId
                  val accent = parseHexColor(media.coverImage?.color) ?: tokens.accent
                  val localTime = timeFormat.format(Date(slot.airingAt * 1000L))
                  Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    MetroMediaPosterTile(
                      media = media,
                      titleLanguage = prefs.titleLanguage,
                      onClick = { onMediaClick(media.id) },
                    )
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Text(
                        text = localTime,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isUpNext) tokens.accent else accent,
                      )
                      Text(
                        text = "EP ${slot.episode}",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.subtleText,
                      )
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
                modifier = Modifier
                  .fillMaxSize()
                  .testTag("schedule_cards"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                items(list, key = { it.id }) { slot ->
                  val media = slot.media ?: return@items
                  val isUpNext = slot.id == nextSlotId
                  val accent = parseHexColor(media.coverImage?.color) ?: tokens.accent
                  val localTime = timeFormat.format(Date(slot.airingAt * 1000L))
                  val countdown = formatCountdown(slot.timeUntilAiring)
                  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (isUpNext) {
                          MetroBadge(text = "UP NEXT", backgroundColor = tokens.accent)
                        }
                        Text(
                          text = "$localTime  ·  EP ${slot.episode}",
                          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                          color = accent,
                        )
                      }
                      Text(
                        text = countdown.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.subtleText,
                      )
                    }
                    MetroMediaCardItem(
                      media = media,
                      titleLanguage = prefs.titleLanguage,
                      onClick = { onMediaClick(media.id) },
                    )
                  }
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
                  .testTag("schedule_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                items(list, key = { it.id }) { slot ->
                  val media = slot.media ?: return@items
                  val isUpNext = slot.id == nextSlotId
                  val accent = parseHexColor(media.coverImage?.color) ?: tokens.accent
                  val localTime = timeFormat.format(Date(slot.airingAt * 1000L))
                  val countdown = formatCountdown(slot.timeUntilAiring)

                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(86.dp)
                      .background(if (isUpNext) accent.copy(alpha = 0.10f) else tokens.tileSurface, RectangleShape)
                      .border(if (isUpNext) 2.dp else 1.dp, if (isUpNext) accent else tokens.tileBorder, RectangleShape)
                      .clickable {
                        feedback.openHub()
                        onMediaClick(media.id)
                      },
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(
                      modifier = Modifier
                        .width(74.dp)
                        .height(86.dp)
                        .background(accent.copy(alpha = if (isUpNext) 0.28f else 0.16f)),
                      horizontalAlignment = Alignment.CenterHorizontally,
                      verticalArrangement = Arrangement.Center,
                    ) {
                      Text(
                        text = localTime,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                      )
                      Text(
                        text = countdown.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.subtleText,
                      )
                    }

                    AsyncImage(
                      model = media.bestCoverUrl(),
                      contentDescription = media.displayTitle(prefs.titleLanguage),
                      contentScale = ContentScale.Crop,
                      modifier = Modifier
                        .width(58.dp)
                        .height(86.dp),
                    )

                    Column(
                      modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                      verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (isUpNext) {
                          MetroBadge(
                            text = "UP NEXT",
                            backgroundColor = tokens.accent,
                          )
                        }
                        MetroBadge(
                          text = "EP ${slot.episode}",
                          backgroundColor = accent,
                          contentColor = contrastContentColor(accent),
                        )
                        media.averageScore?.let { sc ->
                          MetroBadge(
                            text = "$sc%",
                            backgroundColor = tokens.tileSurfaceAlt,
                            contentColor = tokens.primaryText,
                          )
                        }
                      }
                      Text(
                        text = media.displayTitle(prefs.titleLanguage),
                        style = MaterialTheme.typography.titleMedium,
                        color = tokens.primaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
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
}
