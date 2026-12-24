package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.SeasonInfo
import com.example.data.local.MetroUserPrefs
import com.example.data.model.AiringScheduleDto
import com.example.data.model.LibraryStatus
import com.example.data.model.LocalLibraryEntry
import com.example.data.model.MediaDto
import com.example.data.model.StartTileType
import com.example.data.model.bestCoverUrl
import com.example.data.model.displayTitle
import com.example.data.model.formatCountdown
import com.example.ui.LocalMetroFeedback
import com.example.ui.theme.MetroTheme

private data class ForceTouchAction(
  val label: String,
  val subtitle: String? = null,
  val icon: ImageVector,
  val testTag: String,
  val onTrigger: () -> Unit,
)

private data class ForceTouchPeek(
  val title: String,
  val subtitle: String,
  val coverUrl: String? = null,
  val onHeaderClick: (() -> Unit)? = null,
  val actions: List<ForceTouchAction>,
)

@Composable
internal fun StartTileForceTouchDialog(
  heldTile: StartTileType,
  trendingAnime: List<MediaDto>,
  seasonalAnime: List<MediaDto>,
  topAnime: List<MediaDto>,
  trendingManga: List<MediaDto>,
  libraryEntries: List<LocalLibraryEntry>,
  nextAiringSlot: AiringScheduleDto?,
  seasonInfo: SeasonInfo,
  prefs: MetroUserPrefs,
  onDismiss: () -> Unit,
  onOpenPivot: (Int) -> Unit,
  onMediaClick: (Int) -> Unit,
  onNavigateSearch: () -> Unit,
  onNavigateSchedule: () -> Unit,
  onNavigateLibrary: () -> Unit,
  onNavigateActivity: () -> Unit,
  onNavigateSettings: () -> Unit,
  onSurprisePick: () -> Unit,
  onSyncLibrary: () -> Unit,
  onEnterEditMode: () -> Unit,
  onHideTile: () -> Unit,
  onResetLayout: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current

  var entered by remember(heldTile) { mutableStateOf(false) }
  LaunchedEffect(heldTile) { entered = true }
  val popScale by animateFloatAsState(
    targetValue = if (entered) 1f else 0.93f,
    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
    label = "force_touch_pop",
  )
  val popAlpha by animateFloatAsState(
    targetValue = if (entered) 1f else 0f,
    animationSpec = spring(stiffness = Spring.StiffnessMedium),
    label = "force_touch_alpha",
  )

  val watchingCount = libraryEntries.count {
    it.status == LibraryStatus.CURRENT.apiValue && !it.mediaType.equals("MANGA", true)
  }
  val readingCount = libraryEntries.count {
    it.status == LibraryStatus.CURRENT.apiValue && it.mediaType.equals("MANGA", true)
  }
  val activeEntry = libraryEntries.firstOrNull { it.status == LibraryStatus.CURRENT.apiValue }
  val nowSec = System.currentTimeMillis() / 1000L
  val validAiring = nextAiringSlot?.takeIf { it.airingAt > nowSec && it.media != null }

  val peek = buildForceTouchPeek(
    tile = heldTile,
    trendingTop = trendingAnime.firstOrNull(),
    trendingCount = trendingAnime.size,
    seasonTop = seasonalAnime.firstOrNull(),
    seasonCount = seasonalAnime.size,
    topAllTime = topAnime.firstOrNull(),
    mangaTop = trendingManga.firstOrNull(),
    mangaCount = trendingManga.size,
    watchingCount = watchingCount,
    readingCount = readingCount,
    totalLibraryCount = libraryEntries.size,
    activeEntry = activeEntry,
    validAiring = validAiring,
    nowSec = nowSec,
    seasonInfo = seasonInfo,
    prefs = prefs,
    onDismiss = onDismiss,
    onOpenPivot = onOpenPivot,
    onMediaClick = onMediaClick,
    onNavigateSearch = onNavigateSearch,
    onNavigateSchedule = onNavigateSchedule,
    onNavigateLibrary = onNavigateLibrary,
    onNavigateActivity = onNavigateActivity,
    onNavigateSettings = onNavigateSettings,
    onSurprisePick = onSurprisePick,
    onSyncLibrary = onSyncLibrary,
  )

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = true),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .graphicsLayer {
          scaleX = popScale
          scaleY = popScale
          alpha = popAlpha
        }
        .background(tokens.surface, RectangleShape)
        .border(1.dp, tokens.accent.copy(alpha = 0.55f), RectangleShape)
        .testTag("tile_options_dialog"),
    ) {
      // Top Force Touch peek banner tailored to the held tile
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(tokens.tileSurface, RectangleShape)
          .then(
            if (peek.onHeaderClick != null) {
              Modifier.clickable {
                feedback.openHub()
                peek.onHeaderClick.invoke()
              }
            } else {
              Modifier
            },
          )
          .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (!peek.coverUrl.isNullOrBlank()) {
          AsyncImage(
            model = peek.coverUrl,
            contentDescription = peek.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .width(42.dp)
              .height(58.dp),
          )
        }
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = peek.title.lowercase(),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
            color = tokens.accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = peek.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = tokens.subtleText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      // Context-specific quick actions
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp),
      ) {
        peek.actions.forEach { action ->
          ForceTouchActionRow(
            action = action,
            onClick = action.onTrigger,
          )
        }
      }

      HorizontalDivider(
        color = tokens.primaryText.copy(alpha = 0.12f),
        thickness = 1.dp,
      )

      // Compact layout controls strip so editing stays effortless on every tile
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ForceTouchFooterButton(
          label = "edit tiles",
          icon = Icons.Outlined.Edit,
          tint = tokens.accent,
          onClick = {
            feedback.confirm()
            onEnterEditMode()
          },
          testTag = "tile_option_edit",
          modifier = Modifier.weight(1.15f),
        )
        Box(
          modifier = Modifier
            .width(1.dp)
            .height(22.dp)
            .background(tokens.primaryText.copy(alpha = 0.12f)),
        )
        ForceTouchFooterButton(
          label = "hide",
          icon = Icons.Outlined.VisibilityOff,
          tint = tokens.subtleText,
          onClick = {
            feedback.destructive()
            onHideTile()
          },
          testTag = "tile_option_hide",
          modifier = Modifier.weight(0.9f),
        )
        Box(
          modifier = Modifier
            .width(1.dp)
            .height(22.dp)
            .background(tokens.primaryText.copy(alpha = 0.12f)),
        )
        ForceTouchFooterButton(
          label = "reset",
          icon = Icons.Outlined.RestartAlt,
          tint = tokens.subtleText,
          onClick = {
            feedback.destructive()
            onResetLayout()
          },
          testTag = "tile_option_reset",
          modifier = Modifier.weight(0.9f),
        )
      }
    }
  }
}

private fun buildForceTouchPeek(
  tile: StartTileType,
  trendingTop: MediaDto?,
  trendingCount: Int,
  seasonTop: MediaDto?,
  seasonCount: Int,
  topAllTime: MediaDto?,
  mangaTop: MediaDto?,
  mangaCount: Int,
  watchingCount: Int,
  readingCount: Int,
  totalLibraryCount: Int,
  activeEntry: LocalLibraryEntry?,
  validAiring: AiringScheduleDto?,
  nowSec: Long,
  seasonInfo: SeasonInfo,
  prefs: MetroUserPrefs,
  onDismiss: () -> Unit,
  onOpenPivot: (Int) -> Unit,
  onMediaClick: (Int) -> Unit,
  onNavigateSearch: () -> Unit,
  onNavigateSchedule: () -> Unit,
  onNavigateLibrary: () -> Unit,
  onNavigateActivity: () -> Unit,
  onNavigateSettings: () -> Unit,
  onSurprisePick: () -> Unit,
  onSyncLibrary: () -> Unit,
): ForceTouchPeek {
  val lang = prefs.titleLanguage

  return when (tile) {
    StartTileType.TRENDING -> {
      val topTitle = trendingTop?.displayTitle(lang)
      ForceTouchPeek(
        title = "trending",
        subtitle = if (topTitle != null) "#1 now · $topTitle" else "$trendingCount trending anime",
        coverUrl = trendingTop?.bestCoverUrl(),
        onHeaderClick = {
          onDismiss()
          onOpenPivot(2)
        },
        actions = buildList {
          add(
            ForceTouchAction("open trending", "$trendingCount popular right now", Icons.Outlined.PlayArrow, "tile_option_open") {
              onDismiss()
              onOpenPivot(2)
            },
          )
          if (trendingTop != null) {
            add(
              ForceTouchAction("peek #1 show", topTitle, Icons.Outlined.WorkspacePremium, "tile_option_peek_top") {
                onDismiss()
                onMediaClick(trendingTop.id)
              },
            )
          }
          add(
            ForceTouchAction("surprise pick", "jump to a random trending title", Icons.Outlined.Casino, "tile_option_random") {
              onDismiss()
              onSurprisePick()
            },
          )
        },
      )
    }

    StartTileType.SEASON -> {
      val topTitle = seasonTop?.displayTitle(lang)
      ForceTouchPeek(
        title = seasonInfo.label,
        subtitle = if (topTitle != null) "$seasonCount shows · $topTitle" else "$seasonCount seasonal shows",
        coverUrl = seasonTop?.bestCoverUrl(),
        onHeaderClick = {
          onDismiss()
          onOpenPivot(3)
        },
        actions = buildList {
          add(
            ForceTouchAction("browse ${seasonInfo.label}", "$seasonCount seasonal titles", Icons.Outlined.CalendarToday, "tile_option_open") {
              onDismiss()
              onOpenPivot(3)
            },
          )
          if (seasonTop != null) {
            add(
              ForceTouchAction("peek top seasonal", topTitle, Icons.Outlined.PlayArrow, "tile_option_peek_top") {
                onDismiss()
                onMediaClick(seasonTop.id)
              },
            )
          }
          add(
            ForceTouchAction("simulcast schedule", "see airing times this week", Icons.Outlined.Schedule, "tile_option_schedule") {
              onDismiss()
              onNavigateSchedule()
            },
          )
        },
      )
    }

    StartTileType.LIBRARY -> {
      val unit = if (activeEntry?.mediaType.equals("MANGA", true)) "ch" else "ep"
      val sub = when {
        totalLibraryCount == 0 -> "no saved titles yet"
        else -> "$watchingCount watching · $readingCount reading · $totalLibraryCount total"
      }
      ForceTouchPeek(
        title = "library",
        subtitle = sub,
        coverUrl = activeEntry?.coverUrl,
        onHeaderClick = {
          onDismiss()
          onNavigateLibrary()
        },
        actions = buildList {
          add(
            ForceTouchAction("open library", "$totalLibraryCount saved titles", Icons.Outlined.Bookmarks, "tile_option_open") {
              onDismiss()
              onNavigateLibrary()
            },
          )
          if (activeEntry != null) {
            add(
              ForceTouchAction(
                label = "continue ${activeEntry.displayTitle(lang)}",
                subtitle = "$unit ${activeEntry.progress} of ${activeEntry.totalCount ?: "?"}",
                icon = Icons.Outlined.PlayArrow,
                testTag = "tile_option_continue",
              ) {
                onDismiss()
                onMediaClick(activeEntry.mediaId)
              },
            )
          }
          add(
            ForceTouchAction(
              label = "sync library",
              subtitle = if (prefs.anilistUsername.isNotBlank()) "refresh ${prefs.anilistUsername}" else "connect AniList account",
              icon = Icons.Outlined.Sync,
              testTag = "tile_option_sync",
            ) {
              onDismiss()
              onSyncLibrary()
            },
          )
        },
      )
    }

    StartTileType.AIRING -> {
      val media = validAiring?.media
      val remaining = validAiring?.let { (it.airingAt - nowSec).coerceAtLeast(0L) } ?: 0L
      val sub = if (validAiring != null && media != null) {
        "EP ${validAiring.episode} in ${formatCountdown(remaining)} · ${media.displayTitle(lang)}"
      } else {
        "no upcoming episodes from your list"
      }
      ForceTouchPeek(
        title = "next airing",
        subtitle = sub,
        coverUrl = media?.bestCoverUrl(),
        onHeaderClick = {
          onDismiss()
          if (media != null) onMediaClick(media.id) else onNavigateSchedule()
        },
        actions = buildList {
          if (validAiring != null && media != null) {
            add(
              ForceTouchAction(
                label = "open ep ${validAiring.episode}",
                subtitle = media.displayTitle(lang),
                icon = Icons.Outlined.PlayArrow,
                testTag = "tile_option_open_airing",
              ) {
                onDismiss()
                onMediaClick(media.id)
              },
            )
          }
          add(
            ForceTouchAction("full schedule", "daily airing timeline", Icons.Outlined.CalendarToday, "tile_option_open") {
              onDismiss()
              onNavigateSchedule()
            },
          )
          add(
            ForceTouchAction("open library", "manage tracked anime", Icons.Outlined.Bookmarks, "tile_option_library") {
              onDismiss()
              onNavigateLibrary()
            },
          )
        },
      )
    }

    StartTileType.MANGA -> {
      val topTitle = mangaTop?.displayTitle(lang)
      ForceTouchPeek(
        title = "manga",
        subtitle = if (topTitle != null) "#1 manga · $topTitle" else "$mangaCount popular reads",
        coverUrl = mangaTop?.bestCoverUrl(),
        onHeaderClick = {
          onDismiss()
          onOpenPivot(5)
        },
        actions = buildList {
          add(
            ForceTouchAction("open manga", "$mangaCount trending reads", Icons.Outlined.MenuBook, "tile_option_open") {
              onDismiss()
              onOpenPivot(5)
            },
          )
          if (mangaTop != null) {
            add(
              ForceTouchAction("peek #1 manga", topTitle, Icons.Outlined.PlayArrow, "tile_option_peek_top") {
                onDismiss()
                onMediaClick(mangaTop.id)
              },
            )
          }
          add(
            ForceTouchAction("search catalog", "find manga by genre or title", Icons.Outlined.Search, "tile_option_search") {
              onDismiss()
              onNavigateSearch()
            },
          )
        },
      )
    }

    StartTileType.TOP_RATED -> {
      val topTitle = topAllTime?.displayTitle(lang)
      ForceTouchPeek(
        title = "top rated",
        subtitle = if (topTitle != null) "#1 all-time · $topTitle" else "highest rated anime",
        coverUrl = topAllTime?.bestCoverUrl(),
        onHeaderClick = {
          onDismiss()
          onOpenPivot(4)
        },
        actions = buildList {
          add(
            ForceTouchAction("browse top rated", "all-time highest scores", Icons.Outlined.WorkspacePremium, "tile_option_open") {
              onDismiss()
              onOpenPivot(4)
            },
          )
          if (topAllTime != null) {
            add(
              ForceTouchAction("peek #1 all-time", topTitle, Icons.Outlined.PlayArrow, "tile_option_peek_top") {
                onDismiss()
                onMediaClick(topAllTime.id)
              },
            )
          }
          add(
            ForceTouchAction("surprise pick", "roll a random show", Icons.Outlined.Casino, "tile_option_random") {
              onDismiss()
              onSurprisePick()
            },
          )
        },
      )
    }

    StartTileType.RANDOM -> ForceTouchPeek(
      title = "random",
      subtitle = "jump straight into a surprise title",
      coverUrl = null,
      onHeaderClick = {
        onDismiss()
        onSurprisePick()
      },
      actions = listOf(
        ForceTouchAction("roll random pick", "from trending & seasonal", Icons.Outlined.Casino, "tile_option_open") {
          onDismiss()
          onSurprisePick()
        },
        ForceTouchAction("browse trending", "pick from what's hot", Icons.Outlined.PlayArrow, "tile_option_trending") {
          onDismiss()
          onOpenPivot(2)
        },
        ForceTouchAction("browse top rated", "pick from all-time greats", Icons.Outlined.WorkspacePremium, "tile_option_top") {
          onDismiss()
          onOpenPivot(4)
        },
      ),
    )

    StartTileType.ACTIVITY -> ForceTouchPeek(
      title = "activity",
      subtitle = "live community updates from AniList",
      coverUrl = null,
      onHeaderClick = {
        onDismiss()
        onNavigateActivity()
      },
      actions = listOf(
        ForceTouchAction("open activity feed", "recent episode & manga logs", Icons.Outlined.DynamicFeed, "tile_option_open") {
          onDismiss()
          onNavigateActivity()
        },
        ForceTouchAction("open library", "$totalLibraryCount saved titles", Icons.Outlined.Bookmarks, "tile_option_library") {
          onDismiss()
          onNavigateLibrary()
        },
        ForceTouchAction("sync now", "pull latest AniList changes", Icons.Outlined.Sync, "tile_option_sync") {
          onDismiss()
          onSyncLibrary()
        },
      ),
    )

    StartTileType.SYNC -> ForceTouchPeek(
      title = "sync",
      subtitle = if (prefs.anilistUsername.isNotBlank()) "connected as ${prefs.anilistUsername}" else "connect your AniList account",
      coverUrl = null,
      onHeaderClick = {
        onDismiss()
        onSyncLibrary()
      },
      actions = listOf(
        ForceTouchAction("sync library now", "update progress & lists", Icons.Outlined.Sync, "tile_option_open") {
          onDismiss()
          onSyncLibrary()
        },
        ForceTouchAction("open library", "$totalLibraryCount saved titles", Icons.Outlined.Bookmarks, "tile_option_library") {
          onDismiss()
          onNavigateLibrary()
        },
        ForceTouchAction("simulcast schedule", "check upcoming episodes", Icons.Outlined.CalendarToday, "tile_option_schedule") {
          onDismiss()
          onNavigateSchedule()
        },
      ),
    )

    StartTileType.SCHEDULE -> {
      val media = validAiring?.media
      val sub = if (validAiring != null && media != null) {
        "next: EP ${validAiring.episode} · ${media.displayTitle(lang)}"
      } else {
        "weekly anime broadcast timeline"
      }
      ForceTouchPeek(
        title = "schedule",
        subtitle = sub,
        coverUrl = media?.bestCoverUrl(),
        onHeaderClick = {
          onDismiss()
          onNavigateSchedule()
        },
        actions = buildList {
          add(
            ForceTouchAction("open schedule", "daily airing lineup", Icons.Outlined.CalendarToday, "tile_option_open") {
              onDismiss()
              onNavigateSchedule()
            },
          )
          if (media != null && validAiring != null) {
            add(
              ForceTouchAction("open next airing", media.displayTitle(lang), Icons.Outlined.PlayArrow, "tile_option_peek_top") {
                onDismiss()
                onMediaClick(media.id)
              },
            )
          }
          add(
            ForceTouchAction("open library", "manage tracked anime", Icons.Outlined.Bookmarks, "tile_option_library") {
              onDismiss()
              onNavigateLibrary()
            },
          )
        },
      )
    }

    StartTileType.SEARCH -> ForceTouchPeek(
      title = "search",
      subtitle = "find anime & manga by keyword or genre",
      coverUrl = null,
      onHeaderClick = {
        onDismiss()
        onNavigateSearch()
      },
      actions = listOf(
        ForceTouchAction("search titles", "anime, manga, genres & sort", Icons.Outlined.Search, "tile_option_open") {
          onDismiss()
          onNavigateSearch()
        },
        ForceTouchAction("browse trending", "explore what's popular", Icons.Outlined.PlayArrow, "tile_option_trending") {
          onDismiss()
          onOpenPivot(2)
        },
        ForceTouchAction("browse manga", "discover popular reads", Icons.Outlined.MenuBook, "tile_option_manga") {
          onDismiss()
          onOpenPivot(5)
        },
      ),
    )

    StartTileType.CONTINUE -> {
      val unit = if (activeEntry?.mediaType.equals("MANGA", true)) "ch" else "ep"
      ForceTouchPeek(
        title = "continue",
        subtitle = activeEntry?.let { "${it.displayTitle(lang)} · $unit ${it.progress} of ${it.totalCount ?: "?"}" }
          ?: "no active anime or manga yet",
        coverUrl = activeEntry?.coverUrl,
        onHeaderClick = {
          onDismiss()
          if (activeEntry != null) onMediaClick(activeEntry.mediaId) else onNavigateLibrary()
        },
        actions = buildList {
          if (activeEntry != null) {
            add(
              ForceTouchAction("open ${activeEntry.displayTitle(lang)}", "$unit ${activeEntry.progress} of ${activeEntry.totalCount ?: "?"}", Icons.Outlined.PlayArrow, "tile_option_open") {
                onDismiss()
                onMediaClick(activeEntry.mediaId)
              },
            )
          }
          add(
            ForceTouchAction("open continue", "$watchingCount watching · $readingCount reading", Icons.Outlined.PlayArrow, "tile_option_continue_tab") {
              onDismiss()
              onOpenPivot(1)
            },
          )
          add(
            ForceTouchAction("open library", "$watchingCount watching · $readingCount reading", Icons.Outlined.Bookmarks, "tile_option_library") {
              onDismiss()
              onNavigateLibrary()
            },
          )
          add(
            ForceTouchAction("sync progress", "pull latest AniList list", Icons.Outlined.Sync, "tile_option_sync") {
              onDismiss()
              onSyncLibrary()
            },
          )
        },
      )
    }

    StartTileType.STATS -> ForceTouchPeek(
      title = "stats",
      subtitle = "$watchingCount watching · $readingCount reading · $totalLibraryCount total",
      coverUrl = activeEntry?.coverUrl,
      onHeaderClick = {
        onDismiss()
        onNavigateLibrary()
      },
      actions = listOf(
        ForceTouchAction("open library", "see full breakdown", Icons.Outlined.BarChart, "tile_option_open") {
          onDismiss()
          onNavigateLibrary()
        },
        ForceTouchAction("sync stats", "refresh from AniList", Icons.Outlined.Sync, "tile_option_sync") {
          onDismiss()
          onSyncLibrary()
        },
        ForceTouchAction("browse top rated", "find something new", Icons.Outlined.WorkspacePremium, "tile_option_top") {
          onDismiss()
          onOpenPivot(4)
        },
      ),
    )

    StartTileType.COMPLETION -> ForceTouchPeek(
      title = "progress",
      subtitle = "$totalLibraryCount tracked titles in your library",
      coverUrl = null,
      onHeaderClick = {
        onDismiss()
        onNavigateLibrary()
      },
      actions = listOf(
        ForceTouchAction("open library", "update episodes & chapters", Icons.Outlined.CheckCircle, "tile_option_open") {
          onDismiss()
          onNavigateLibrary()
        },
        ForceTouchAction("sync progress", "update from AniList", Icons.Outlined.Sync, "tile_option_sync") {
          onDismiss()
          onSyncLibrary()
        },
        ForceTouchAction("browse seasonal", "pick a new show", Icons.Outlined.CalendarToday, "tile_option_season") {
          onDismiss()
          onOpenPivot(3)
        },
      ),
    )

    StartTileType.FAVORITES -> ForceTouchPeek(
      title = "favorites",
      subtitle = "your starred anime & manga",
      coverUrl = null,
      onHeaderClick = {
        onDismiss()
        onNavigateLibrary()
      },
      actions = listOf(
        ForceTouchAction("open favorites", "jump to your library", Icons.Outlined.FavoriteBorder, "tile_option_open") {
          onDismiss()
          onNavigateLibrary()
        },
        ForceTouchAction("browse top rated", "discover classics", Icons.Outlined.WorkspacePremium, "tile_option_top") {
          onDismiss()
          onOpenPivot(4)
        },
        ForceTouchAction("surprise pick", "roll a random title", Icons.Outlined.Casino, "tile_option_random") {
          onDismiss()
          onSurprisePick()
        },
      ),
    )

    StartTileType.PLANNING -> ForceTouchPeek(
      title = "planning",
      subtitle = "titles saved for later",
      coverUrl = null,
      onHeaderClick = {
        onDismiss()
        onNavigateLibrary()
      },
      actions = listOf(
        ForceTouchAction("open planning list", "view saved watchlist", Icons.Outlined.Bookmarks, "tile_option_open") {
          onDismiss()
          onNavigateLibrary()
        },
        ForceTouchAction("surprise pick", "start a random show", Icons.Outlined.Casino, "tile_option_random") {
          onDismiss()
          onSurprisePick()
        },
        ForceTouchAction("search catalog", "add more to plan to watch", Icons.Outlined.Search, "tile_option_search") {
          onDismiss()
          onNavigateSearch()
        },
      ),
    )

    StartTileType.SPOTLIGHT -> {
      val featured = seasonTop ?: trendingTop ?: topAllTime
      ForceTouchPeek(
        title = "spotlight",
        subtitle = featured?.displayTitle(lang) ?: "editorial pick",
        coverUrl = featured?.bestCoverUrl(),
        onHeaderClick = {
          onDismiss()
          if (featured != null) onMediaClick(featured.id) else onOpenPivot(2)
        },
        actions = buildList {
          if (featured != null) {
            add(
              ForceTouchAction("open spotlight", featured.displayTitle(lang), Icons.Outlined.PlayArrow, "tile_option_open") {
                onDismiss()
                onMediaClick(featured.id)
              },
            )
          }
          add(
            ForceTouchAction("browse ${seasonInfo.label}", "$seasonCount seasonal shows", Icons.Outlined.CalendarToday, "tile_option_season") {
              onDismiss()
              onOpenPivot(3)
            },
          )
          add(
            ForceTouchAction("surprise pick", "try another title", Icons.Outlined.Casino, "tile_option_random") {
              onDismiss()
              onSurprisePick()
            },
          )
        },
      )
    }

    StartTileType.TODAY_AIRING -> ForceTouchPeek(
      title = "today's agenda",
      subtitle = validAiring?.media?.let { "next: EP ${validAiring.episode} · ${it.displayTitle(lang)}" }
        ?: "daily simulcast schedule",
      coverUrl = validAiring?.media?.bestCoverUrl(),
      onHeaderClick = {
        onDismiss()
        onNavigateSchedule()
      },
      actions = buildList {
        add(
          ForceTouchAction("open schedule", "view full day lineup", Icons.Outlined.Schedule, "tile_option_open") {
            onDismiss()
            onNavigateSchedule()
          },
        )
        validAiring?.media?.let { media ->
          add(
            ForceTouchAction("open next airing", media.displayTitle(lang), Icons.Outlined.PlayArrow, "tile_option_peek_top") {
              onDismiss()
              onMediaClick(media.id)
            },
          )
        }
        add(
          ForceTouchAction("open library", "$watchingCount watching", Icons.Outlined.Bookmarks, "tile_option_library") {
            onDismiss()
            onNavigateLibrary()
          },
        )
      },
    )

    StartTileType.WATCHING -> ForceTouchPeek(
      title = "watching",
      subtitle = "$watchingCount anime currently in progress",
      coverUrl = activeEntry?.takeIf { !it.mediaType.equals("MANGA", true) }?.coverUrl,
      onHeaderClick = {
        onDismiss()
        onNavigateLibrary()
      },
      actions = listOf(
        ForceTouchAction("open library", "manage watching list", Icons.Outlined.Bookmarks, "tile_option_open") {
          onDismiss()
          onNavigateLibrary()
        },
        ForceTouchAction("airing schedule", "check next episodes", Icons.Outlined.CalendarToday, "tile_option_schedule") {
          onDismiss()
          onNavigateSchedule()
        },
        ForceTouchAction("sync now", "refresh progress", Icons.Outlined.Sync, "tile_option_sync") {
          onDismiss()
          onSyncLibrary()
        },
      ),
    )

    StartTileType.READING -> ForceTouchPeek(
      title = "reading",
      subtitle = "$readingCount manga currently in progress",
      coverUrl = activeEntry?.takeIf { it.mediaType.equals("MANGA", true) }?.coverUrl,
      onHeaderClick = {
        onDismiss()
        onNavigateLibrary()
      },
      actions = listOf(
        ForceTouchAction("open library", "manage reading list", Icons.Outlined.Bookmarks, "tile_option_open") {
          onDismiss()
          onNavigateLibrary()
        },
        ForceTouchAction("browse manga", "$mangaCount popular reads", Icons.Outlined.MenuBook, "tile_option_manga") {
          onDismiss()
          onOpenPivot(5)
        },
        ForceTouchAction("sync now", "refresh chapters", Icons.Outlined.Sync, "tile_option_sync") {
          onDismiss()
          onSyncLibrary()
        },
      ),
    )

    StartTileType.COMPLETED -> ForceTouchPeek(
      title = "completed",
      subtitle = "finished anime & manga in your library",
      coverUrl = null,
      onHeaderClick = {
        onDismiss()
        onNavigateLibrary()
      },
      actions = listOf(
        ForceTouchAction("open library", "browse completed titles", Icons.Outlined.CheckCircle, "tile_option_open") {
          onDismiss()
          onNavigateLibrary()
        },
        ForceTouchAction("browse top rated", "pick your next favorite", Icons.Outlined.WorkspacePremium, "tile_option_top") {
          onDismiss()
          onOpenPivot(4)
        },
        ForceTouchAction("surprise pick", "start something new", Icons.Outlined.Casino, "tile_option_random") {
          onDismiss()
          onSurprisePick()
        },
      ),
    )

    StartTileType.SETTINGS -> ForceTouchPeek(
      title = "settings",
      subtitle = "theme, accent, account & haptics",
      coverUrl = null,
      onHeaderClick = {
        onDismiss()
        onNavigateSettings()
      },
      actions = listOf(
        ForceTouchAction("open settings", "personalize anilist metro", Icons.Outlined.Settings, "tile_option_open") {
          onDismiss()
          onNavigateSettings()
        },
        ForceTouchAction("sync library", if (prefs.anilistUsername.isNotBlank()) "refresh ${prefs.anilistUsername}" else "connect account", Icons.Outlined.Sync, "tile_option_sync") {
          onDismiss()
          onSyncLibrary()
        },
        ForceTouchAction("open library", "$totalLibraryCount saved titles", Icons.Outlined.Bookmarks, "tile_option_library") {
          onDismiss()
          onNavigateLibrary()
        },
      ),
    )
  }
}

@Composable
private fun ForceTouchActionRow(
  action: ForceTouchAction,
  onClick: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(if (action.subtitle != null) 56.dp else 48.dp)
      .clickable {
        feedback.openHub()
        onClick()
      }
      .padding(horizontal = 18.dp)
      .testTag(action.testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Icon(
      imageVector = action.icon,
      contentDescription = action.label,
      tint = tokens.accent,
      modifier = Modifier.size(20.dp),
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = action.label.lowercase(),
        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Normal),
        color = tokens.primaryText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (!action.subtitle.isNullOrBlank()) {
        Text(
          text = action.subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = tokens.subtleText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun ForceTouchFooterButton(
  label: String,
  icon: ImageVector,
  tint: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .height(50.dp)
      .clickable(onClick = onClick)
      .padding(horizontal = 6.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = tint,
      modifier = Modifier.size(16.dp),
    )
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = tint,
      maxLines = 1,
    )
  }
}
