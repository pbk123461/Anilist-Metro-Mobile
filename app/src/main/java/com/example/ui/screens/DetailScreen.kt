package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.local.MetroUserPrefs
import com.example.data.model.CharacterDetailDto
import com.example.data.model.FriendMediaEntryDto
import com.example.data.model.LibraryStatus
import com.example.data.model.LocalLibraryEntry
import com.example.data.model.MediaDto
import com.example.data.model.StaffDetailDto
import com.example.data.model.StreamingService
import com.example.data.model.StudioDetailDto
import com.example.data.model.ThreadDto
import com.example.data.model.bestCoverUrl
import com.example.data.model.displayTitle
import com.example.data.model.formatCountdown
import com.example.data.model.formatEnumLabel
import com.example.data.model.stripHtml
import com.example.data.model.totalUnits
import com.example.ui.LocalMetroFeedback
import com.example.ui.MetroListScrollHaptics
import com.example.ui.UiState
import com.example.ui.components.FullscreenImageDialog
import com.example.ui.components.MetroBadge
import com.example.ui.components.MetroButton
import com.example.ui.components.MetroEmptyPanel
import com.example.ui.components.MetroErrorPanel
import com.example.ui.components.MetroFilterChip
import com.example.ui.components.MetroLoadingDots
import com.example.ui.components.MetroMediaPosterTile
import com.example.ui.components.MetroSectionHeader
import com.example.ui.theme.MetroTheme
import com.example.ui.theme.contrastContentColor
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
  state: UiState<MediaDto>,
  localEntry: LocalLibraryEntry?,
  prefs: MetroUserPrefs,
  onBack: () -> Unit,
  onRetry: () -> Unit,
  onSaveEntry: (MediaDto, LibraryStatus, Int, Float, String, Boolean, Boolean) -> Unit,
  onRemoveEntry: (LocalLibraryEntry) -> Unit,
  onOpenRelated: (Int) -> Unit,
  characterState: UiState<CharacterDetailDto>? = null,
  staffState: UiState<StaffDetailDto>? = null,
  studioState: UiState<StudioDetailDto>? = null,
  onCharacterClick: (Int) -> Unit = {},
  onStaffClick: (Int) -> Unit = {},
  onStudioClick: (Int) -> Unit = {},
  onDismissCharacter: () -> Unit = {},
  onDismissStaff: () -> Unit = {},
  onDismissStudio: () -> Unit = {},
  friendsState: UiState<List<FriendMediaEntryDto>> = UiState.Success(emptyList()),
  threadsState: UiState<List<ThreadDto>> = UiState.Success(emptyList()),
  onRetryFriends: () -> Unit = {},
  onRetryThreads: () -> Unit = {},
  onTabSelected: (Int) -> Unit = {},
  onOpenSettings: () -> Unit = {},
  onOpenStreamingSettings: () -> Unit = onOpenSettings,
  onGenreClick: (String?, String) -> Unit = { _, _ -> },
  onTagClick: (String?, String) -> Unit = { _, _ -> },
  onUserClick: (String) -> Unit = {},
  onToggleCustomList: (String) -> Unit = {},
  onlineCustomLists: List<String> = emptyList(),
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val context = LocalContext.current
  var showEditDialog by remember { mutableStateOf(false) }
  var showSpoilerTags by remember { mutableStateOf(false) }
  var expandedImage by remember { mutableStateOf<Pair<String, String>?>(null) }
  var selectedTab by remember { mutableIntStateOf(0) } // 0=overview, 1=friends, 2=threads
  var lastCharacterId by remember { mutableIntStateOf(0) }
  var lastStaffId by remember { mutableIntStateOf(0) }
  var lastStudioId by remember { mutableIntStateOf(0) }

  BackHandler(enabled = selectedTab > 0 && !showEditDialog && expandedImage == null && characterState == null && staffState == null && studioState == null) {
    feedback.back()
    selectedTab = 0
  }

  when (state) {
    is UiState.Loading -> Column(modifier = modifier.fillMaxSize()) {
      IconButton(
        onClick = onBack,
        modifier = Modifier
          .padding(8.dp)
          .testTag("detail_back_button"),
      ) {
        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = tokens.primaryText)
      }
      MetroLoadingDots(label = "loading title...")
    }

    is UiState.Error -> Column(modifier = modifier.fillMaxSize()) {
      IconButton(
        onClick = onBack,
        modifier = Modifier
          .padding(8.dp)
          .testTag("detail_back_button"),
      ) {
        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = tokens.primaryText)
      }
      MetroErrorPanel(message = state.message, onRetry = onRetry)
    }

    is UiState.Success -> {
      val media = state.data
      val unitLabel = if (media.type.equals("MANGA", true)) "ch" else "ep"
      val totalUnits = media.totalUnits()

      val detailListState = rememberLazyListState()
      MetroListScrollHaptics(detailListState)
      val swipeThresholdPx = with(LocalDensity.current) { 64.dp.toPx() }

      LazyColumn(
        state = detailListState,
        modifier = modifier
          .fillMaxSize()
          .pointerInput(media.id, selectedTab) {
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
              if (down.isConsumed) return@awaitEachGesture
              var totalDx = 0f
              var totalDy = 0f
              var cancelled = false
              while (true) {
                val event = awaitPointerEvent(pass = PointerEventPass.Final)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (change.isConsumed) {
                  // Yield when a horizontal carousel (cast/relations/recs) or vertical scroll consumed it
                  cancelled = true
                  break
                }
                if (!change.pressed) break
                totalDx += change.position.x - change.previousPosition.x
                totalDy += change.position.y - change.previousPosition.y
              }
              if (!cancelled && abs(totalDx) >= swipeThresholdPx && abs(totalDx) > abs(totalDy) * 1.4f) {
                val next = if (totalDx < 0f) (selectedTab + 1).coerceAtMost(2) else (selectedTab - 1).coerceAtLeast(0)
                if (next != selectedTab) {
                  feedback.pivotSwitch()
                  selectedTab = next
                  onTabSelected(next)
                }
              }
            }
          }
          .testTag("detail_scroll_view"),
        contentPadding = PaddingValues(bottom = 36.dp),
      ) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(210.dp),
          ) {
            val bannerUrl = media.bannerImage ?: media.bestCoverUrl()
            val bannerLabel = if (media.bannerImage != null) "banner" else "cover poster"
            AsyncImage(
              model = bannerUrl,
              contentDescription = media.displayTitle(prefs.titleLanguage),
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxSize()
                .then(
                  if (!bannerUrl.isNullOrBlank()) {
                    Modifier
                      .clickable(onClickLabel = "Expand $bannerLabel") {
                        feedback.openHub()
                        expandedImage = bannerUrl to bannerLabel
                      }
                      .testTag("detail_banner_image")
                  } else {
                    Modifier
                  },
                ),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(
                      Color.Black.copy(alpha = 0.45f),
                      Color.Transparent,
                      tokens.background,
                    ),
                  ),
                ),
            )
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(
                onClick = {
                  feedback.back()
                  onBack()
                },
                modifier = Modifier.testTag("detail_back_button"),
              ) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = Color.White)
              }
              media.siteUrl?.let { url ->
                IconButton(
                  onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                  },
                ) {
                  Icon(Icons.Outlined.OpenInNew, contentDescription = "Open on AniList", tint = Color.White)
                }
              }
            }
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp)
              .offset(y = (-48).dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Bottom,
          ) {
            val posterUrl = media.bestCoverUrl()
            Box(
              modifier = Modifier
                .width(104.dp)
                .height(150.dp)
                .then(
                  if (!posterUrl.isNullOrBlank()) {
                    Modifier
                      .clickable(onClickLabel = "Expand cover poster") {
                        feedback.openHub()
                        expandedImage = posterUrl to "cover poster"
                      }
                      .testTag("detail_poster_image")
                  } else {
                    Modifier
                  },
                ),
            ) {
              AsyncImage(
                model = posterUrl,
                contentDescription = media.displayTitle(prefs.titleLanguage),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              if (!posterUrl.isNullOrBlank()) {
                Box(
                  modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .size(22.dp)
                    .background(Color.Black.copy(alpha = 0.62f), RectangleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Outlined.OpenInFull,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(13.dp),
                  )
                }
              }
            }
            Column(
              modifier = Modifier
                .weight(1f)
                .padding(bottom = 2.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              val kicker = buildList {
                formatEnumLabel(media.format).takeIf { it.isNotEmpty() }?.let { add(it.lowercase()) }
                media.status?.let { add(formatEnumLabel(it).lowercase()) }
              }.joinToString("  ·  ")
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (kicker.isNotEmpty()) {
                  Text(kicker, style = MaterialTheme.typography.labelMedium, color = tokens.accent)
                }
                if (localEntry?.isPrivate == true) {
                  Row(
                    modifier = Modifier
                      .background(tokens.tileSurface, RectangleShape)
                      .border(1.dp, tokens.accent.copy(alpha = 0.65f), RectangleShape)
                      .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Lock,
                      contentDescription = "Private entry",
                      tint = tokens.accent,
                      modifier = Modifier.size(11.dp),
                    )
                    Text(
                      text = "PRIVATE",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp,
                      ),
                      color = tokens.accent,
                    )
                  }
                }
              }
              Text(
                text = media.displayTitle(prefs.titleLanguage),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
                color = tokens.primaryText,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
              )
              val secondary = media.title?.romaji?.takeIf { it != media.displayTitle(prefs.titleLanguage) }
                ?: media.title?.native
              if (!secondary.isNullOrBlank()) {
                Text(
                  text = secondary,
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.subtleText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }

        // Actions
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .offset(y = (-26).dp)
              .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            MetroButton(
              text = localEntry?.statusEnum()?.displayLabel(media.type ?: "ANIME") ?: "add to library",
              onClick = { showEditDialog = true },
              modifier = Modifier
                .weight(1f)
                .testTag("detail_track_button"),
            )

            IconButton(
              onClick = {
                val fav = !(localEntry?.isFavorite ?: false)
                feedback.toggle(fav)
                onSaveEntry(
                  media,
                  localEntry?.statusEnum() ?: LibraryStatus.PLANNING,
                  localEntry?.progress ?: 0,
                  localEntry?.score ?: 0f,
                  localEntry?.notes ?: "",
                  fav,
                  localEntry?.isPrivate ?: false,
                )
              },
              modifier = Modifier
                .size(48.dp)
                .border(2.dp, tokens.primaryText, RectangleShape)
                .testTag("detail_favorite_button"),
            ) {
              Icon(
                imageVector = if (localEntry?.isFavorite == true) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (localEntry?.isFavorite == true) tokens.accent else tokens.primaryText,
              )
            }

            if (localEntry != null && prefs.isSignedIn) {
              val canDec = localEntry.progress > 0
              val max = media.totalUnits()
              val canInc = max == null || max <= 0 || localEntry.progress < max
              IconButton(
                onClick = {
                  feedback.stepDown()
                  val next = (localEntry.progress - 1).coerceAtLeast(0)
                  val status = if (localEntry.statusEnum() == LibraryStatus.COMPLETED && (max == null || next < max)) {
                    LibraryStatus.CURRENT
                  } else {
                    localEntry.statusEnum()
                  }
                  onSaveEntry(media, status, next, localEntry.score, localEntry.notes, localEntry.isFavorite, localEntry.isPrivate)
                },
                enabled = canDec,
                modifier = Modifier
                  .size(48.dp)
                  .border(2.dp, if (canDec) tokens.subtleText else tokens.divider, RectangleShape)
                  .testTag("detail_decrement_button"),
              ) {
                Icon(
                  Icons.Outlined.Remove,
                  contentDescription = "Previous $unitLabel",
                  tint = if (canDec) tokens.primaryText else tokens.mutedText,
                )
              }
              IconButton(
                onClick = {
                  feedback.stepUp()
                  val next = localEntry.progress + 1
                  val clamped = if (max != null && max > 0) next.coerceAtMost(max) else next
                  val status = if (max != null && max > 0 && clamped >= max) LibraryStatus.COMPLETED else localEntry.statusEnum()
                  onSaveEntry(media, status, clamped, localEntry.score, localEntry.notes, localEntry.isFavorite, localEntry.isPrivate)
                },
                enabled = canInc,
                modifier = Modifier
                  .size(48.dp)
                  .border(2.dp, if (canInc) tokens.accent else tokens.divider, RectangleShape)
                  .testTag("detail_increment_button"),
              ) {
                Icon(
                  Icons.Outlined.Add,
                  contentDescription = "Next $unitLabel",
                  tint = if (canInc) tokens.accent else tokens.mutedText,
                )
              }
            }
          }
        }

        // Clean borderless typographic stats row
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .offset(y = (-8).dp)
              .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            DetailStat("score", media.averageScore?.let { "$it%" } ?: "—")
            DetailStat(if (media.type.equals("MANGA", true)) "chapters" else "episodes", totalUnits?.toString() ?: "?")
            DetailStat("popular", media.popularity?.let { if (it >= 1000) "${it / 1000}k" else "$it" } ?: "—")
            DetailStat("tracked", localEntry?.let { "${it.progress}/${totalUnits ?: "?"}" } ?: "—")
          }
          Spacer(modifier = Modifier.height(6.dp))
        }

        media.nextAiringEpisode?.let { next ->
          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .background(tokens.tileSurface, RectangleShape),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .width(4.dp)
                  .height(62.dp)
                  .background(tokens.accent),
              )
              Row(
                modifier = Modifier
                  .weight(1f)
                  .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = "NEXT EPISODE",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp),
                    color = tokens.accent,
                  )
                  Text(
                    text = "episode ${next.episode}",
                    style = MaterialTheme.typography.titleLarge.copy(
                      fontWeight = FontWeight.Normal,
                      fontSize = 20.sp,
                    ),
                    color = tokens.primaryText,
                  )
                }
                Text(
                  text = formatCountdown(next.timeUntilAiring ?: 0L),
                  style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Light,
                    fontSize = 26.sp,
                  ),
                  color = tokens.accent,
                )
              }
            }
          }
        }

        // Metro sub-pivot bar inside every anime/manga: overview · friends · threads
        item {
          val friendsCount = (friendsState as? UiState.Success)?.data?.size
          val threadsCount = (threadsState as? UiState.Success)?.data?.size
          val tabs = listOf(
            0 to "overview",
            1 to if (friendsCount != null && friendsCount > 0) "friends ($friendsCount)" else "friends",
            2 to if (threadsCount != null && threadsCount > 0) "threads ($threadsCount)" else "threads",
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(22.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            tabs.forEach { (idx, label) ->
              val isActive = selectedTab == idx
              Column(
                modifier = Modifier
                  .clickable {
                    if (selectedTab != idx) feedback.pivotSwitch()
                    selectedTab = idx
                    onTabSelected(idx)
                  }
                  .padding(vertical = 8.dp)
                  .testTag("detail_tab_${label.substringBefore(" ")}"),
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Light,
                    fontSize = 19.sp,
                  ),
                  color = if (isActive) tokens.accent else tokens.mutedText,
                )
              }
            }
          }
          HorizontalDivider(color = tokens.divider, thickness = 1.dp)
        }

        when (selectedTab) {
          0 -> {
            // 1. Watch Trailer
            if (media.trailer?.site.equals("youtube", true) && !media.trailer?.id.isNullOrBlank()) {
              item {
                Spacer(modifier = Modifier.height(14.dp))
                MetroButton(
                  text = "watch trailer",
                  icon = Icons.Outlined.PlayArrow,
                  outlined = true,
                  onClick = {
                    val url = "https://www.youtube.com/watch?v=${media.trailer?.id}"
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                  },
                  modifier = Modifier.padding(horizontal = 16.dp),
                )
              }
            }

            // 1b. Where to Watch (Official Streaming Links)
            val streamingLinks = media.externalLinks.orEmpty()
              .filter { it.type.equals("STREAMING", ignoreCase = true) && !it.url.isNullOrBlank() }
              .distinctBy { "${it.site.orEmpty().lowercase()}|${it.url.orEmpty()}" }
              .sortedByDescending { link ->
                val matched = StreamingService.matchSite(link.site)
                if (matched != null && matched in prefs.streamingServices) 1 else 0
              }
            if (streamingLinks.isNotEmpty()) {
              item {
                val userServices = prefs.streamingServices
                val matchingNames = streamingLinks
                  .mapNotNull { StreamingService.matchSite(it.site) }
                  .filter { it in userServices }
                  .distinct()
                  .map { it.displayName }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 16.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  MetroSectionHeader(title = "where to watch", modifier = Modifier.weight(1f))
                  Text(
                    text = if (userServices.isEmpty()) "set services" else "manage",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = tokens.accent,
                    modifier = Modifier
                      .clickable {
                        feedback.openHub()
                        onOpenStreamingSettings()
                      }
                      .padding(horizontal = 8.dp, vertical = 12.dp)
                      .testTag("detail_manage_streaming_services"),
                  )
                }
                if (matchingNames.isNotEmpty()) {
                  Text(
                    text = "on your services: ${matchingNames.joinToString(", ")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.accent,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                  modifier = Modifier.padding(horizontal = 16.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  streamingLinks.forEach { link ->
                    val matched = StreamingService.matchSite(link.site)
                    val isMine = matched != null && matched in userServices
                    val badgeColor = matched?.brandColor ?: tokens.tileSurfaceAlt
                    val badgeText = matched?.monogram ?: "GO"
                    Row(
                      modifier = Modifier
                        .heightIn(min = 48.dp)
                        .background(tokens.tileSurface, RectangleShape)
                        .border(
                          width = if (isMine) 1.5.dp else 1.dp,
                          color = if (isMine) tokens.accent else tokens.tileBorder,
                          shape = RectangleShape,
                        )
                        .clickable {
                          feedback.openHub()
                          link.url?.let { rawUrl ->
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl))) }
                          }
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("detail_stream_${(link.site ?: "link").lowercase().replace(" ", "_")}"),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Box(
                        modifier = Modifier
                          .size(26.dp)
                          .background(badgeColor, RectangleShape),
                        contentAlignment = Alignment.Center,
                      ) {
                        Text(
                          text = badgeText,
                          style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                          ),
                          color = if (matched != null) contrastContentColor(badgeColor) else tokens.primaryText,
                        )
                      }
                      Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                          text = link.site ?: "Stream",
                          style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isMine) FontWeight.SemiBold else FontWeight.Normal,
                          ),
                          color = if (isMine) tokens.accent else tokens.primaryText,
                          maxLines = 1,
                        )
                        if (isMine) {
                          Text(
                            text = "YOUR SERVICE",
                            style = MaterialTheme.typography.labelSmall.copy(
                              fontSize = 8.sp,
                              fontWeight = FontWeight.SemiBold,
                              letterSpacing = 0.6.sp,
                            ),
                            color = tokens.accent,
                          )
                        }
                      }
                    }
                  }
                }
              }
            }

            // 2. Synopsis
            item {
              Spacer(modifier = Modifier.height(14.dp))
              MetroSectionHeader(title = "synopsis")
              Text(
                text = stripHtml(media.description),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Light),
                color = tokens.primaryText.copy(alpha = 0.88f),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
              )
            }

            // 3. Characters
            val characterEdges = media.characters?.edges.orEmpty().filter { it.node != null }
            if (characterEdges.isNotEmpty()) {
              item {
                Spacer(modifier = Modifier.height(14.dp))
                MetroSectionHeader(title = "characters")
                LazyRow(
                  contentPadding = PaddingValues(horizontal = 16.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  items(
                    items = characterEdges,
                    key = { edge -> edge.node?.id ?: edge.node?.name?.full.hashCode() },
                  ) { edge ->
                    val charNode = edge.node ?: return@items
                    val charId = charNode.id
                    val primaryVa = edge.voiceActors?.firstOrNull { it.id != null && !it.name?.full.isNullOrBlank() }

                    Column(
                      modifier = Modifier
                        .width(102.dp)
                        .background(tokens.tileSurface, RectangleShape),
                    ) {
                      Column(
                        modifier = Modifier
                          .fillMaxWidth()
                          .clickable(enabled = charId != null) {
                            val cid = charId ?: return@clickable
                            feedback.openHub()
                            lastCharacterId = cid
                            onCharacterClick(cid)
                          }
                          .testTag("detail_character_${charId ?: 0}"),
                      ) {
                        AsyncImage(
                          model = charNode.image?.large ?: charNode.image?.medium,
                          contentDescription = charNode.name?.full,
                          contentScale = ContentScale.Crop,
                          modifier = Modifier
                            .fillMaxWidth()
                            .height(118.dp),
                        )
                        Column(
                          modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                          verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                          Text(
                            text = charNode.name?.full ?: "Unknown",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = tokens.primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                          edge.role?.let {
                            Text(
                              text = it.lowercase(),
                              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                              color = tokens.subtleText,
                              maxLines = 1,
                            )
                          }
                        }
                      }

                      if (primaryVa != null && primaryVa.id != null) {
                        HorizontalDivider(color = tokens.divider, thickness = 1.dp)
                        Column(
                          modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable {
                              val vaId = primaryVa.id
                              feedback.openHub()
                              lastStaffId = vaId
                              onStaffClick(vaId)
                            }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("detail_voice_actor_${primaryVa.id}"),
                          verticalArrangement = Arrangement.Center,
                        ) {
                          Text(
                            text = "cv",
                            style = MaterialTheme.typography.labelSmall.copy(
                              fontSize = 9.sp,
                              letterSpacing = 0.6.sp,
                            ),
                            color = tokens.subtleText,
                          )
                          Text(
                            text = primaryVa.name?.full.orEmpty(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = tokens.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                        }
                      }
                    }
                  }
                }
              }
            }

            // 4. Relations
            val relationOrder = listOf(
              "PREQUEL", "SEQUEL", "PARENT", "SIDE_STORY", "SPIN_OFF",
              "ADAPTATION", "SOURCE", "ALTERNATIVE", "SUMMARY",
              "COMPILATION", "CONTAINS", "CHARACTER", "OTHER",
            )
            val relationEdges = media.relations?.edges.orEmpty()
              .mapNotNull { edge -> edge.node?.let { node -> edge.relationType to node } }
              .sortedBy { (relType, _) ->
                val idx = relationOrder.indexOf(relType?.uppercase())
                if (idx == -1) relationOrder.size else idx
              }
            if (relationEdges.isNotEmpty()) {
              item {
                Spacer(modifier = Modifier.height(14.dp))
                MetroSectionHeader(title = "relations")
                LazyRow(
                  contentPadding = PaddingValues(horizontal = 16.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  items(
                    items = relationEdges,
                    key = { (relType, node) -> "${node.id}_${relType.orEmpty()}" },
                  ) { (relType, rel) ->
                    val label = formatEnumLabel(relType).uppercase().ifBlank { "RELATED" }
                    val isCoreRelation = relType.equals("SEQUEL", true) || relType.equals("PREQUEL", true)
                    Column(
                      modifier = Modifier.width(110.dp),
                      verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                          fontWeight = FontWeight.SemiBold,
                          fontSize = 10.sp,
                          letterSpacing = 0.6.sp,
                        ),
                        color = if (isCoreRelation) tokens.accent else tokens.subtleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      MetroMediaPosterTile(
                        media = rel,
                        titleLanguage = prefs.titleLanguage,
                        onClick = { onOpenRelated(rel.id) },
                        modifier = Modifier.width(110.dp),
                      )
                    }
                  }
                }
              }
            }

            // 5. Genres, Studios & Tags (below trailer, synopsis, characters & relations)
            val genres = media.genres.orEmpty().filterNot {
              it.equals("Ecchi", true) || it.equals("Hentai", true)
            }
            if (genres.isNotEmpty()) {
              item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                  text = "genres",
                  style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.0.sp,
                    fontWeight = FontWeight.SemiBold,
                  ),
                  color = tokens.subtleText,
                  modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  genres.forEach { genre ->
                    Box(
                      modifier = Modifier
                        .heightIn(min = 48.dp)
                        .background(tokens.tileSurface, RectangleShape)
                        .border(1.dp, tokens.accent.copy(alpha = 0.55f), RectangleShape)
                        .clickable {
                          feedback.pivotSwitch()
                          onGenreClick(media.type, genre)
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("detail_genre_chip_${genre.lowercase().replace(" ", "_")}"),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = genre.lowercase(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                        color = tokens.primaryText,
                        maxLines = 1,
                      )
                    }
                  }
                }
              }
            }

            val studios = media.studios?.nodes.orEmpty().filter { it.id != null && !it.name.isNullOrBlank() }
            if (studios.isNotEmpty()) {
              item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                  text = "studios",
                  style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.0.sp,
                    fontWeight = FontWeight.SemiBold,
                  ),
                  color = tokens.subtleText,
                  modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  studios.forEach { studio ->
                    val studioId = studio.id ?: return@forEach
                    Row(
                      modifier = Modifier
                        .heightIn(min = 48.dp)
                        .widthIn(max = 260.dp)
                        .background(tokens.tileSurface, RectangleShape)
                        .border(1.dp, tokens.accent.copy(alpha = 0.5f), RectangleShape)
                        .clickable {
                          feedback.openHub()
                          lastStudioId = studioId
                          onStudioClick(studioId)
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("detail_studio_chip_$studioId"),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Outlined.Apartment,
                        contentDescription = null,
                        tint = tokens.accent,
                        modifier = Modifier.size(18.dp),
                      )
                      Text(
                        text = studio.name.orEmpty().trim(),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = tokens.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
              }
            }

            val allTags = media.tags.orEmpty().filter {
              it.isAdult != true && !it.name.isNullOrBlank()
            }
            if (allTags.isNotEmpty()) {
              item {
                val regularTags = remember(allTags) {
                  allTags.filter { it.isGeneralSpoiler != true && it.isMediaSpoiler != true }
                }
                val spoilerTags = remember(allTags) {
                  allTags.filter { it.isGeneralSpoiler == true || it.isMediaSpoiler == true }
                }
                val visibleTags = if (showSpoilerTags) allTags else regularTags
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "tags",
                    style = MaterialTheme.typography.labelSmall.copy(
                      letterSpacing = 1.0.sp,
                      fontWeight = FontWeight.SemiBold,
                    ),
                    color = tokens.subtleText,
                  )
                  if (spoilerTags.isNotEmpty()) {
                    Text(
                      text = if (showSpoilerTags) "hide spoilers" else "show spoilers (${spoilerTags.size})",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                      color = tokens.accent,
                      modifier = Modifier
                        .clickable {
                          feedback.pivotSwitch()
                          showSpoilerTags = !showSpoilerTags
                        }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("detail_toggle_spoiler_tags"),
                    )
                  }
                }
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  visibleTags.forEach { tag ->
                    val tagName = tag.name.orEmpty()
                    val isSpoiler = tag.isGeneralSpoiler == true || tag.isMediaSpoiler == true
                    Row(
                      modifier = Modifier
                        .heightIn(min = 48.dp)
                        .background(tokens.tileSurface, RectangleShape)
                        .border(
                          width = 1.dp,
                          color = if (isSpoiler) tokens.accent.copy(alpha = 0.55f) else tokens.divider,
                          shape = RectangleShape,
                        )
                        .clickable {
                          feedback.pivotSwitch()
                          onTagClick(media.type, tagName)
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("detail_tag_chip_${tagName.lowercase().replace(" ", "_")}"),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Text(
                        text = tagName.lowercase(),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                        color = tokens.primaryText,
                        maxLines = 1,
                      )
                      tag.rank?.takeIf { it > 0 }?.let { rank ->
                        Text(
                          text = "$rank%",
                          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                          color = if (isSpoiler) tokens.accent else tokens.subtleText,
                          maxLines = 1,
                        )
                      }
                    }
                  }
                }
              }
            }

            // 6. Related Picks (at the very end)
            val recs = media.recommendations?.nodes.orEmpty().mapNotNull { it.mediaRecommendation }
            if (recs.isNotEmpty()) {
              item {
                Spacer(modifier = Modifier.height(16.dp))
                MetroSectionHeader(title = "related picks")
                LazyRow(
                  contentPadding = PaddingValues(horizontal = 16.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  items(recs, key = { it.id }) { rec ->
                    MetroMediaPosterTile(
                      media = rec,
                      titleLanguage = prefs.titleLanguage,
                      onClick = { onOpenRelated(rec.id) },
                      modifier = Modifier.width(110.dp),
                    )
                  }
                }
              }
            }
          }

          1 -> {
            if (!prefs.isSignedIn) {
              item {
                MetroEmptyPanel(
                  title = "connect anilist",
                  message = "Sign in with AniList in settings to see which friends you follow watched or rated this title.",
                  icon = Icons.Outlined.FavoriteBorder,
                  actionLabel = "open settings",
                  onAction = onOpenSettings,
                )
              }
            } else {
              when (friendsState) {
                is UiState.Loading -> item { MetroLoadingDots(label = "checking friends' lists...") }
                is UiState.Error -> item { MetroErrorPanel(message = friendsState.message, onRetry = onRetryFriends) }
                is UiState.Success -> {
                  val friends = friendsState.data
                  if (friends.isEmpty()) {
                    item {
                      MetroEmptyPanel(
                        title = "no friends here yet",
                        message = "None of the people you follow on AniList have this title on their list yet.",
                        icon = Icons.Outlined.FavoriteBorder,
                      )
                    }
                  } else {
                    items(friends, key = { it.id }) { friendEntry ->
                      val user = friendEntry.user
                      val statusLabel = LibraryStatus.fromApi(friendEntry.status).displayLabel(media.type ?: "ANIME")
                      Row(
                        modifier = Modifier
                          .fillMaxWidth()
                          .padding(horizontal = 16.dp, vertical = 10.dp)
                          .background(tokens.tileSurface, RectangleShape)
                          .clickable(enabled = !user?.name.isNullOrBlank()) {
                            val name = user?.name ?: return@clickable
                            feedback.openHub()
                            onUserClick(name)
                          }
                          .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                      ) {
                        AsyncImage(
                          model = user?.avatar?.large ?: user?.avatar?.medium,
                          contentDescription = user?.name,
                          contentScale = ContentScale.Crop,
                          modifier = Modifier
                            .size(44.dp)
                            .background(tokens.tileSurfaceAlt),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                          Text(
                            text = user?.name ?: "Friend",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = tokens.primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            MetroBadge(text = statusLabel.uppercase(), backgroundColor = tokens.accent)
                            Text(
                              text = "$unitLabel ${friendEntry.progress}/${totalUnits ?: "?"}",
                              style = MaterialTheme.typography.bodySmall,
                              color = tokens.subtleText,
                            )
                          }
                        }
                        if ((friendEntry.score ?: 0.0) > 0.0) {
                          Column(horizontalAlignment = Alignment.End) {
                            Text(
                              text = String.format("%.1f", friendEntry.score),
                              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
                              color = tokens.accent,
                            )
                            Text(
                              text = "score",
                              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                              color = tokens.subtleText,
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

          2 -> {
            when (threadsState) {
              is UiState.Loading -> item { MetroLoadingDots(label = "loading discussion threads...") }
              is UiState.Error -> item { MetroErrorPanel(message = threadsState.message, onRetry = onRetryThreads) }
              is UiState.Success -> {
                val threads = threadsState.data
                if (threads.isEmpty()) {
                  item {
                    MetroEmptyPanel(
                      title = "no threads yet",
                      message = "No AniList forum discussions are linked to this title yet.",
                      icon = Icons.Outlined.OpenInNew,
                    )
                  }
                } else {
                  items(threads, key = { it.id }) { thread ->
                    Column(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .background(tokens.tileSurface, RectangleShape)
                        .clickable {
                          val url = thread.siteUrl ?: return@clickable
                          feedback.openHub()
                          runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                        }
                        .padding(14.dp),
                      verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Text(
                          text = thread.categories?.firstOrNull()?.name?.uppercase() ?: "DISCUSSION",
                          style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                          color = tokens.accent,
                          maxLines = 1,
                        )
                        Icon(
                          imageVector = Icons.Outlined.OpenInNew,
                          contentDescription = "Open thread",
                          tint = tokens.subtleText,
                          modifier = Modifier.size(16.dp),
                        )
                      }
                      Text(
                        text = thread.title.orEmpty(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                        color = tokens.primaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        thread.user?.name?.takeIf { it.isNotBlank() }?.let { author ->
                          Text(
                            text = "by $author",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = tokens.accent,
                            maxLines = 1,
                            modifier = Modifier
                              .clickable {
                                feedback.openHub()
                                onUserClick(author)
                              }
                              .padding(vertical = 4.dp),
                          )
                          Text(text = "·", style = MaterialTheme.typography.bodySmall, color = tokens.subtleText)
                        }
                        Text(
                          text = buildList {
                            thread.replyCount?.let { add("$it replies") }
                            thread.viewCount?.let { add("$it views") }
                          }.joinToString("  ·  "),
                          style = MaterialTheme.typography.bodySmall,
                          color = tokens.subtleText,
                          maxLines = 1,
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

      if (showEditDialog) {
        LibraryEditorDialog(
          media = media,
          initialEntry = localEntry,
          prefs = prefs,
          onDismiss = { showEditDialog = false },
          onSave = { status, progress, score, notes, isFav, isPrivate ->
            showEditDialog = false
            onSaveEntry(media, status, progress, score, notes, isFav, isPrivate)
          },
          onDelete = localEntry?.let { entry ->
            {
              showEditDialog = false
              onRemoveEntry(entry)
            }
          },
          onToggleCustomList = onToggleCustomList,
          onlineCustomLists = onlineCustomLists,
        )
      }

      if (characterState != null) {
        CharacterDetailDialog(
          state = characterState,
          prefs = prefs,
          onDismiss = onDismissCharacter,
          onRetry = { if (lastCharacterId > 0) onCharacterClick(lastCharacterId) },
          onVoiceActorClick = { vaId ->
            lastStaffId = vaId
            onStaffClick(vaId)
          },
          onMediaClick = { targetId ->
            onDismissCharacter()
            onOpenRelated(targetId)
          },
        )
      }

      if (staffState != null) {
        VoiceActorDetailDialog(
          state = staffState,
          prefs = prefs,
          onDismiss = onDismissStaff,
          onRetry = { if (lastStaffId > 0) onStaffClick(lastStaffId) },
          onCharacterClick = { cid ->
            lastCharacterId = cid
            onCharacterClick(cid)
          },
          onMediaClick = { targetId ->
            onDismissStaff()
            onOpenRelated(targetId)
          },
        )
      }

      if (studioState != null) {
        StudioDetailDialog(
          state = studioState,
          prefs = prefs,
          onDismiss = onDismissStudio,
          onRetry = { if (lastStudioId > 0) onStudioClick(lastStudioId) },
          onMediaClick = { targetId ->
            onDismissStudio()
            onOpenRelated(targetId)
          },
        )
      }

      expandedImage?.let { (url, label) ->
        FullscreenImageDialog(
          imageUrl = url,
          label = label,
          title = media.displayTitle(prefs.titleLanguage),
          onDismiss = { expandedImage = null },
        )
      }
    }
  }
}

@Composable
private fun DetailStat(label: String, value: String) {
  val tokens = MetroTheme.tokens
  Column {
    Text(
      text = value,
      style = MaterialTheme.typography.headlineSmall.copy(
        fontWeight = FontWeight.Light,
        fontSize = 24.sp,
      ),
      color = tokens.primaryText,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
      color = tokens.subtleText,
    )
  }
}

@Composable
private fun LibraryEditorDialog(
  media: MediaDto,
  initialEntry: LocalLibraryEntry?,
  prefs: MetroUserPrefs,
  onDismiss: () -> Unit,
  onSave: (LibraryStatus, Int, Float, String, Boolean, Boolean) -> Unit,
  onDelete: (() -> Unit)?,
  onToggleCustomList: (String) -> Unit = {},
  onlineCustomLists: List<String> = emptyList(),
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val mediaType = media.type ?: "ANIME"
  val maxUnits = media.totalUnits()
  var status by remember { mutableStateOf(initialEntry?.statusEnum() ?: LibraryStatus.CURRENT) }
  var statusMenuExpanded by remember { mutableStateOf(false) }
  var progress by remember { mutableIntStateOf(initialEntry?.progress ?: 0) }
  var score by remember { mutableFloatStateOf(initialEntry?.score ?: 0f) }
  var notes by remember { mutableStateOf(initialEntry?.notes ?: "") }
  var isFav by remember { mutableStateOf(initialEntry?.isFavorite ?: false) }
  var isPrivate by remember { mutableStateOf(initialEntry?.isPrivate ?: false) }

  val unitName = if (media.type.equals("MANGA", true)) "chapters" else "episodes"
  val progressRatio = maxUnits?.takeIf { it > 0 }?.let {
    (progress.toFloat() / it.toFloat()).coerceIn(0f, 1f)
  } ?: 0f

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .imePadding()
        .background(tokens.surface, RectangleShape)
        .border(1.dp, tokens.primaryText.copy(alpha = 0.18f), RectangleShape)
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header with cover preview + title + optional remove button
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        AsyncImage(
          model = media.bestCoverUrl(),
          contentDescription = media.displayTitle(prefs.titleLanguage),
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .width(42.dp)
            .height(58.dp),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "update progress",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
            color = tokens.accent,
          )
          Text(
            text = media.displayTitle(prefs.titleLanguage),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = tokens.primaryText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (onDelete != null) {
          IconButton(
            onClick = {
              feedback.destructive()
              onDelete()
            },
            modifier = Modifier
              .size(48.dp)
              .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f), RectangleShape)
              .testTag("editor_delete_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = "Remove from library",
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      // Status Dropdown (replaces cramped horizontal chip row, exact matching width)
      val density = LocalDensity.current
      var dropdownTriggerWidthPx by remember { mutableIntStateOf(0) }
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "status",
          style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
          color = tokens.subtleText,
        )
        Box(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .onSizeChanged { dropdownTriggerWidthPx = it.width }
              .height(50.dp)
              .background(tokens.tileSurface, RectangleShape)
              .border(2.dp, if (statusMenuExpanded) tokens.accent else tokens.primaryText.copy(alpha = 0.7f), RectangleShape)
              .clickable {
                feedback.tileTap()
                statusMenuExpanded = true
              }
              .padding(horizontal = 14.dp)
              .testTag("editor_status_dropdown"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = status.displayLabel(mediaType),
              style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
              color = tokens.primaryText,
            )
            Icon(
              imageVector = Icons.Outlined.KeyboardArrowDown,
              contentDescription = "Choose status",
              tint = tokens.accent,
            )
          }

          DropdownMenu(
            expanded = statusMenuExpanded,
            onDismissRequest = { statusMenuExpanded = false },
            shape = RectangleShape,
            containerColor = tokens.surface,
            modifier = Modifier
              .then(
                if (dropdownTriggerWidthPx > 0) {
                  Modifier.width(with(density) { dropdownTriggerWidthPx.toDp() })
                } else {
                  Modifier.fillMaxWidth(0.82f)
                },
              )
              .border(1.dp, tokens.primaryText.copy(alpha = 0.2f), RectangleShape),
          ) {
            LibraryStatus.entries.forEach { st ->
              val isSelected = status == st
              DropdownMenuItem(
                text = {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = st.displayLabel(mediaType),
                      style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                      ),
                      color = if (isSelected) tokens.accent else tokens.primaryText,
                    )
                    if (isSelected) {
                      Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = tokens.accent,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                },
                onClick = {
                  feedback.pivotSwitch()
                  status = st
                  if (st == LibraryStatus.COMPLETED && maxUnits != null && maxUnits > 0) {
                    progress = maxUnits
                  }
                  statusMenuExpanded = false
                },
                modifier = Modifier.testTag("editor_status_${st.name.lowercase()}"),
              )
            }
          }
        }
      }

      // Clean progress stepper + bar
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = unitName,
              style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
              color = tokens.subtleText,
            )
            Text(
              text = "$progress / ${maxUnits ?: "?"}",
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Light),
              color = tokens.primaryText,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IconButton(
              onClick = {
                feedback.stepDown()
                progress = (progress - 1).coerceAtLeast(0)
              },
              enabled = progress > 0,
              modifier = Modifier
                .size(48.dp)
                .border(2.dp, if (progress > 0) tokens.primaryText else tokens.divider, RectangleShape)
                .testTag("editor_decrement_button"),
            ) {
              Icon(
                Icons.Outlined.Remove,
                contentDescription = "Decrease $unitName",
                tint = if (progress > 0) tokens.primaryText else tokens.mutedText,
              )
            }
            IconButton(
              onClick = {
                feedback.stepUp()
                progress = if (maxUnits != null && maxUnits > 0) {
                  (progress + 1).coerceAtMost(maxUnits)
                } else {
                  progress + 1
                }
                if (maxUnits != null && maxUnits > 0 && progress >= maxUnits) {
                  status = LibraryStatus.COMPLETED
                }
              },
              enabled = maxUnits == null || maxUnits <= 0 || progress < maxUnits,
              modifier = Modifier
                .size(48.dp)
                .background(tokens.accent, RectangleShape)
                .testTag("editor_increment_button"),
            ) {
              Icon(Icons.Outlined.Add, contentDescription = "Increase $unitName", tint = tokens.onAccent)
            }
          }
        }
        if (maxUnits != null && maxUnits > 0) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(3.dp)
              .background(tokens.divider, RectangleShape),
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth(progressRatio)
                .height(3.dp)
                .background(tokens.accent, RectangleShape),
            )
          }
        }
      }

      // Score slider with crisp aligned readout
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Text(
            text = "score",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
            color = tokens.subtleText,
          )
          Text(
            text = if (score <= 0f) "unrated" else String.format("%.1f / 10", score),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (score <= 0f) tokens.subtleText else tokens.accent,
          )
        }
        Slider(
          value = score,
          onValueChange = { score = it },
          valueRange = 0f..10f,
          steps = 19,
          colors = SliderDefaults.colors(
            thumbColor = tokens.accent,
            activeTrackColor = tokens.accent,
            inactiveTrackColor = tokens.divider,
          ),
        )
      }

      // Notes
      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text("notes") },
        maxLines = 3,
        shape = RectangleShape,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = tokens.accent,
          unfocusedBorderColor = tokens.primaryText.copy(alpha = 0.6f),
          focusedTextColor = tokens.primaryText,
          unfocusedTextColor = tokens.primaryText,
          focusedLabelColor = tokens.accent,
          unfocusedLabelColor = tokens.subtleText,
        ),
        modifier = Modifier.fillMaxWidth(),
      )

      // Private list toggle (syncs with AniList MediaList.private)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp)
          .background(tokens.tileSurface, RectangleShape)
          .border(
            width = 1.dp,
            color = if (isPrivate) tokens.accent.copy(alpha = 0.7f) else tokens.divider,
            shape = RectangleShape,
          )
          .clickable {
            val next = !isPrivate
            feedback.toggle(next)
            isPrivate = next
          }
          .padding(horizontal = 14.dp, vertical = 10.dp)
          .testTag("editor_private_row"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.Lock,
            contentDescription = null,
            tint = if (isPrivate) tokens.accent else tokens.subtleText,
            modifier = Modifier.size(18.dp),
          )
          Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
              text = "private entry",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
              color = if (isPrivate) tokens.accent else tokens.primaryText,
            )
            Text(
              text = "Only visible to you on AniList",
              style = MaterialTheme.typography.labelSmall,
              color = tokens.subtleText,
            )
          }
        }
        Switch(
          checked = isPrivate,
          onCheckedChange = {
            feedback.toggle(it)
            isPrivate = it
          },
          colors = SwitchDefaults.colors(
            checkedThumbColor = tokens.onAccent,
            checkedTrackColor = tokens.accent,
            uncheckedTrackColor = Color.Transparent,
            uncheckedThumbColor = tokens.primaryText,
            uncheckedBorderColor = tokens.primaryText,
          ),
          modifier = Modifier.testTag("editor_private_switch"),
        )
      }

      // Custom lists assignment (synced AniList online custom lists + local/offline lists)
      val allCustomLists = remember(prefs.offlineCustomLists, onlineCustomLists, initialEntry) {
        (onlineCustomLists + prefs.offlineCustomLists + initialEntry?.customLists().orEmpty())
          .map { it.trim() }
          .filter { it.isNotEmpty() }
          .distinctBy { it.lowercase() }
      }
      if (initialEntry != null && allCustomLists.isNotEmpty()) {
        val assigned = initialEntry.customLists().map { it.lowercase() }.toSet()
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "custom lists",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
            color = tokens.subtleText,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            allCustomLists.forEach { listName ->
              val selected = listName.lowercase() in assigned
              MetroFilterChip(
                label = listName,
                selected = selected,
                onClick = { onToggleCustomList(listName) },
              )
            }
          }
        }
      }

      // Balanced wide footer buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MetroButton(
          text = "cancel",
          onClick = {
            feedback.back()
            onDismiss()
          },
          outlined = true,
          modifier = Modifier.weight(1f),
        )
        MetroButton(
          text = "save",
          onClick = {
            feedback.confirm()
            onSave(status, progress, score, notes, isFav, isPrivate)
          },
          modifier = Modifier
            .weight(1f)
            .testTag("editor_save_button"),
        )
      }
    }
  }
}
