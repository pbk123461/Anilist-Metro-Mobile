package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.MetroUserPrefs
import com.example.data.model.ActivityDto
import com.example.data.model.AniListUserDto
import com.example.data.model.LibraryStatus
import com.example.data.model.MediaListEntryDto
import com.example.data.model.SocialUserDto
import com.example.data.model.UserGenreStatDto
import com.example.data.model.UserStatusStatDto
import com.example.data.model.bestCoverUrl
import com.example.data.model.displayTitle
import com.example.data.model.formatCountdown
import com.example.data.model.formatEnumLabel
import com.example.data.model.stripHtml
import com.example.data.model.totalUnits
import com.example.ui.LocalMetroFeedback
import com.example.ui.MetroListScrollHaptics
import com.example.ui.UiState
import com.example.ui.components.MetroBadge
import com.example.ui.components.MetroButton
import com.example.ui.components.MetroEmptyPanel
import com.example.ui.components.MetroErrorPanel
import com.example.ui.components.MetroLoadingDots
import com.example.ui.components.MetroMediaPosterTile
import com.example.ui.components.MetroSectionHeader
import com.example.ui.theme.MetroTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfileOverviewTab(
  user: AniListUserDto,
  prefs: MetroUserPrefs,
  onMediaClick: (Int) -> Unit,
  onGenreClick: (String?, String) -> Unit,
  onCharacterClick: (Int) -> Unit,
  onStaffClick: (Int) -> Unit,
  onStudioClick: (Int) -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val animeStats = user.statistics?.anime
  val mangaStats = user.statistics?.manga
  val favs = user.favourites
  val listState = rememberLazyListState()
  MetroListScrollHaptics(listState)

  LazyColumn(
    state = listState,
    modifier = Modifier
      .fillMaxSize()
      .testTag("profile_overview_list"),
    contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    // Bio
    val about = user.about?.takeIf { it.isNotBlank() }?.let { stripHtml(it) }
    if (!about.isNullOrBlank()) {
      item {
        Text(
          text = about,
          style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = FontWeight.Light,
            lineHeight = 20.sp,
          ),
          color = tokens.primaryText.copy(alpha = 0.88f),
          maxLines = 8,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(horizontal = 16.dp),
        )
      }
    }

    // Anime Stats Block
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MetroSectionHeader(title = "anime stats")
        val animeDays = ((animeStats?.minutesWatched ?: 0) / 1440.0)
        val animeMean = animeStats?.meanScore ?: 0.0
        ProfileStatGrid(
          stats = listOf(
            "titles" to "${animeStats?.count ?: 0}",
            "episodes" to formatCompactNumber(animeStats?.episodesWatched ?: 0),
            "days" to if (animeDays >= 10) "${animeDays.roundToInt()}" else String.format("%.1f", animeDays),
            "mean score" to if (animeMean > 0.0) String.format("%.1f", animeMean) else "—",
          ),
        )
        animeStats?.statuses?.takeIf { it.isNotEmpty() }?.let { statuses ->
          ProfileStatusBreakdownBar(
            statuses = statuses,
            mediaType = "ANIME",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
          )
        }
        animeStats?.genres?.takeIf { it.isNotEmpty() }?.let { genres ->
          ProfileGenreChips(
            genres = genres,
            mediaType = "ANIME",
            onGenreClick = onGenreClick,
          )
        }
      }
    }

    // Manga Stats Block
    if ((mangaStats?.count ?: 0) > 0) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          MetroSectionHeader(title = "manga stats")
          val mangaMean = mangaStats?.meanScore ?: 0.0
          ProfileStatGrid(
            stats = listOf(
              "titles" to "${mangaStats?.count ?: 0}",
              "chapters" to formatCompactNumber(mangaStats?.chaptersRead ?: 0),
              "volumes" to "${mangaStats?.volumesRead ?: 0}",
              "mean score" to if (mangaMean > 0.0) String.format("%.1f", mangaMean) else "—",
            ),
          )
          mangaStats?.genres?.takeIf { it.isNotEmpty() }?.let { genres ->
            ProfileGenreChips(
              genres = genres,
              mediaType = "MANGA",
              onGenreClick = onGenreClick,
            )
          }
        }
      }
    }

    // Favourite Anime
    val favAnime = favs?.anime?.nodes.orEmpty().filter { it.id > 0 }
    if (favAnime.isNotEmpty()) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          MetroSectionHeader(title = "favorite anime")
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(favAnime, key = { it.id }) { m ->
              MetroMediaPosterTile(
                media = m,
                titleLanguage = prefs.titleLanguage,
                onClick = { onMediaClick(m.id) },
                modifier = Modifier.width(110.dp),
              )
            }
          }
        }
      }
    }

    // Favourite Manga
    val favManga = favs?.manga?.nodes.orEmpty().filter { it.id > 0 }
    if (favManga.isNotEmpty()) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          MetroSectionHeader(title = "favorite manga")
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(favManga, key = { it.id }) { m ->
              MetroMediaPosterTile(
                media = m,
                titleLanguage = prefs.titleLanguage,
                onClick = { onMediaClick(m.id) },
                modifier = Modifier.width(110.dp),
              )
            }
          }
        }
      }
    }

    // Favourite Characters
    val favChars = favs?.characters?.nodes.orEmpty().filter { it.id != null && !it.name?.full.isNullOrBlank() }
    if (favChars.isNotEmpty()) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          MetroSectionHeader(title = "favorite characters")
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(favChars, key = { it.id ?: 0 }) { ch ->
              Column(
                modifier = Modifier
                  .width(96.dp)
                  .background(tokens.tileSurface, RectangleShape)
                  .clickable {
                    val cid = ch.id ?: return@clickable
                    feedback.openHub()
                    onCharacterClick(cid)
                  },
              ) {
                AsyncImage(
                  model = ch.image?.large ?: ch.image?.medium,
                  contentDescription = ch.name?.full,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .background(tokens.tileSurfaceAlt),
                )
                Text(
                  text = ch.name?.full.orEmpty(),
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                  color = tokens.primaryText,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                )
              }
            }
          }
        }
      }
    }

    // Favourite Staff / Voice Actors
    val favStaff = favs?.staff?.nodes.orEmpty().filter { it.id != null && !it.name?.full.isNullOrBlank() }
    if (favStaff.isNotEmpty()) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          MetroSectionHeader(title = "favorite people")
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(favStaff, key = { it.id ?: 0 }) { st ->
              Column(
                modifier = Modifier
                  .width(96.dp)
                  .background(tokens.tileSurface, RectangleShape)
                  .clickable {
                    val sid = st.id ?: return@clickable
                    feedback.openHub()
                    onStaffClick(sid)
                  },
              ) {
                AsyncImage(
                  model = st.image?.large ?: st.image?.medium,
                  contentDescription = st.name?.full,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .background(tokens.tileSurfaceAlt),
                )
                Text(
                  text = st.name?.full.orEmpty(),
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                  color = tokens.primaryText,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                )
              }
            }
          }
        }
      }
    }

    // Favourite Studios
    val favStudios = favs?.studios?.nodes.orEmpty().filter { it.id != null && !it.name.isNullOrBlank() }
    if (favStudios.isNotEmpty()) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          MetroSectionHeader(title = "favorite studios")
          FlowRow(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            favStudios.forEach { studio ->
              Row(
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .widthIn(max = 260.dp)
                  .background(tokens.tileSurface, RectangleShape)
                  .border(1.dp, tokens.divider, RectangleShape)
                  .clickable {
                    val sid = studio.id ?: return@clickable
                    feedback.openHub()
                    onStudioClick(sid)
                  }
                  .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Apartment,
                  contentDescription = null,
                  tint = tokens.accent,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = studio.name.orEmpty(),
                  style = MaterialTheme.typography.bodyMedium,
                  color = tokens.primaryText,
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

@Composable
internal fun ProfileStatGrid(
  stats: List<Pair<String, String>>,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    stats.forEach { (label, value) ->
      Column(
        modifier = Modifier
          .weight(1f)
          .background(tokens.tileSurface, RectangleShape)
          .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = value,
          style = MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.Light,
            fontSize = 22.sp,
          ),
          color = tokens.accent,
          maxLines = 1,
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.4.sp,
          ),
          color = tokens.subtleText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
internal fun ProfileStatusBreakdownBar(
  statuses: List<UserStatusStatDto>,
  mediaType: String,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val nonZero = statuses.filter { (it.count ?: 0) > 0 }
  val total = nonZero.sumOf { it.count ?: 0 }.coerceAtLeast(1)
  if (nonZero.isEmpty()) return

  val statusOrder = listOf("CURRENT", "COMPLETED", "PAUSED", "PLANNING", "DROPPED", "REPEATING")
  val ordered = nonZero.sortedBy { s ->
    val idx = statusOrder.indexOf(s.status?.uppercase())
    if (idx == -1) 99 else idx
  }

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(8.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      ordered.forEach { st ->
        val count = st.count ?: 0
        val color = statusSegmentColor(st.status, tokens.accent, tokens.subtleText)
        Box(
          modifier = Modifier
            .weight(count.toFloat() / total.toFloat())
            .height(8.dp)
            .background(color, RectangleShape),
        )
      }
    }
    FlowRowLikeLabels(ordered = ordered, mediaType = mediaType, accent = tokens.accent, subtle = tokens.subtleText, text = tokens.primaryText)
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowLikeLabels(
  ordered: List<UserStatusStatDto>,
  mediaType: String,
  accent: Color,
  subtle: Color,
  text: Color,
) {
  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    ordered.forEach { st ->
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Box(
          modifier = Modifier
            .size(8.dp)
            .background(statusSegmentColor(st.status, accent, subtle), RectangleShape),
        )
        Text(
          text = "${LibraryStatus.fromApi(st.status).displayLabel(mediaType).lowercase()} ${st.count ?: 0}",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
          color = text.copy(alpha = 0.8f),
          maxLines = 1,
        )
      }
    }
  }
}

private fun statusSegmentColor(status: String?, accent: Color, subtle: Color): Color = when (status?.uppercase()) {
  "CURRENT" -> Color(0xFF3DB4F2)
  "COMPLETED" -> Color(0xFF4CCA51)
  "PAUSED" -> Color(0xFFF0A30A)
  "DROPPED" -> Color(0xFFE13333)
  "REPEATING" -> accent
  else -> subtle.copy(alpha = 0.5f)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileGenreChips(
  genres: List<UserGenreStatDto>,
  mediaType: String,
  onGenreClick: (String?, String) -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  FlowRow(
    modifier = Modifier.padding(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    genres.forEach { g ->
      val name = g.genre ?: return@forEach
      Row(
        modifier = Modifier
          .heightIn(min = 48.dp)
          .background(tokens.tileSurface, RectangleShape)
          .border(1.dp, tokens.divider, RectangleShape)
          .clickable {
            feedback.pivotSwitch()
            onGenreClick(mediaType, name)
          }
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = name.lowercase(),
          style = MaterialTheme.typography.bodySmall,
          color = tokens.primaryText,
          maxLines = 1,
        )
        Text(
          text = "${g.count ?: 0}",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = tokens.accent,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
internal fun ProfileActivityTab(
  state: UiState<List<ActivityDto>>,
  prefs: MetroUserPrefs,
  onRetry: () -> Unit,
  onMediaClick: (Int) -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current

  when (state) {
    is UiState.Loading -> MetroLoadingDots(label = "loading activity...")
    is UiState.Error -> MetroErrorPanel(message = state.message, onRetry = onRetry)
    is UiState.Success -> {
      val items = state.data
      if (items.isEmpty()) {
        MetroEmptyPanel(
          title = "no recent activity",
          message = "This user hasn't posted any recent public updates on AniList.",
          icon = Icons.Outlined.DynamicFeed,
        )
      } else {
        val listState = rememberLazyListState()
        MetroListScrollHaptics(listState)
        LazyColumn(
          state = listState,
          modifier = Modifier
            .fillMaxSize()
            .testTag("profile_activity_list"),
          contentPadding = PaddingValues(top = 6.dp, bottom = 32.dp),
        ) {
          items(items, key = { it.id }) { act ->
            val ageSec = (System.currentTimeMillis() / 1000L - act.createdAt).coerceAtLeast(1L)
            val ageText = if (ageSec < 60) "${ageSec}s ago" else "${formatCountdown(ageSec)} ago"
            val media = act.media

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = media != null) {
                  media?.let {
                    feedback.openHub()
                    onMediaClick(it.id)
                  }
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                if (media != null) {
                  val action = buildString {
                    append(act.status ?: "updated")
                    if (!act.progress.isNullOrBlank()) append(" ${act.progress} of")
                  }
                  Text(
                    text = "$action ${media.displayTitle(prefs.titleLanguage)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.primaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                } else if (!act.text.isNullOrBlank()) {
                  Text(
                    text = stripHtml(act.text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.primaryText,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Text(
                  text = ageText,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                  color = tokens.subtleText,
                )
              }
              if (media != null) {
                AsyncImage(
                  model = media.bestCoverUrl(),
                  contentDescription = media.displayTitle(prefs.titleLanguage),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .width(42.dp)
                    .height(60.dp)
                    .background(tokens.tileSurface),
                )
              }
            }
            HorizontalDivider(
              color = tokens.divider.copy(alpha = 0.45f),
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun ProfileMediaListTab(
  state: UiState<List<MediaListEntryDto>>,
  mediaType: String,
  prefs: MetroUserPrefs,
  onRetry: () -> Unit,
  onMediaClick: (Int) -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  var selectedStatus by remember(mediaType) { mutableStateOf("ALL") }
  var menuExpanded by remember { mutableStateOf(false) }

  when (state) {
    is UiState.Loading -> MetroLoadingDots(label = "loading ${mediaType.lowercase()} list...")
    is UiState.Error -> MetroErrorPanel(message = state.message, onRetry = onRetry)
    is UiState.Success -> {
      val allEntries = state.data
      if (allEntries.isEmpty()) {
        MetroEmptyPanel(
          title = "list is empty",
          message = "No public ${mediaType.lowercase()} entries found for this user.",
          icon = Icons.Outlined.Bookmarks,
        )
      } else {
        val statuses = remember(allEntries) {
          listOf("ALL") + listOf("CURRENT", "REPEATING", "COMPLETED", "PAUSED", "PLANNING", "DROPPED")
            .filter { key -> allEntries.any { it.status.equals(key, true) } }
        }
        val filtered = remember(allEntries, selectedStatus) {
          if (selectedStatus == "ALL") allEntries
          else allEntries.filter { it.status.equals(selectedStatus, true) }
        }
        val activeLabel = if (selectedStatus == "ALL") {
          "all (${allEntries.size})"
        } else {
          val count = filtered.size
          "${LibraryStatus.fromApi(selectedStatus).displayLabel(mediaType).lowercase()} ($count)"
        }

        val listState = rememberLazyListState()
        MetroListScrollHaptics(listState)
        Column(modifier = Modifier.fillMaxSize()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box {
              Row(
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .background(tokens.tileSurface, RectangleShape)
                  .border(1.dp, tokens.divider, RectangleShape)
                  .clickable {
                    feedback.tileTap()
                    menuExpanded = true
                  }
                  .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = activeLabel,
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                  color = tokens.primaryText,
                )
                Icon(
                  imageVector = Icons.Outlined.KeyboardArrowDown,
                  contentDescription = "Filter status",
                  tint = tokens.accent,
                  modifier = Modifier.size(18.dp),
                )
              }
              DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = tokens.tileSurface,
                shape = RectangleShape,
              ) {
                statuses.forEach { key ->
                  val count = if (key == "ALL") allEntries.size else allEntries.count { it.status.equals(key, true) }
                  val label = if (key == "ALL") "all" else LibraryStatus.fromApi(key).displayLabel(mediaType).lowercase()
                  DropdownMenuItem(
                    text = {
                      Text(
                        text = "$label ($count)",
                        color = if (selectedStatus == key) tokens.accent else tokens.primaryText,
                        fontWeight = if (selectedStatus == key) FontWeight.SemiBold else FontWeight.Normal,
                      )
                    },
                    onClick = {
                      feedback.pivotSwitch()
                      selectedStatus = key
                      menuExpanded = false
                    },
                  )
                }
              }
            }
            Text(
              text = "${filtered.size} titles",
              style = MaterialTheme.typography.labelSmall,
              color = tokens.subtleText,
            )
          }

          LazyColumn(
            state = listState,
            modifier = Modifier
              .fillMaxSize()
              .testTag("profile_media_list_${mediaType.lowercase()}"),
            contentPadding = PaddingValues(top = 4.dp, bottom = 32.dp),
          ) {
            items(filtered, key = { it.mediaId }) { entry ->
              val m = entry.media ?: return@items
              val unit = if (mediaType.equals("MANGA", true)) "ch" else "ep"
              val max = m.totalUnits()
              val statusLabel = LibraryStatus.fromApi(entry.status).displayLabel(mediaType)

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable {
                    feedback.openHub()
                    onMediaClick(m.id)
                  }
                  .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                AsyncImage(
                  model = m.bestCoverUrl(),
                  contentDescription = m.displayTitle(prefs.titleLanguage),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .width(48.dp)
                    .height(68.dp)
                    .background(tokens.tileSurface),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = m.displayTitle(prefs.titleLanguage),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Normal),
                    color = tokens.primaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    MetroBadge(text = statusLabel.uppercase(), backgroundColor = tokens.tileSurfaceAlt, contentColor = tokens.accent)
                    Text(
                      text = "$unit ${entry.progress}/${max ?: "?"}",
                      style = MaterialTheme.typography.labelSmall,
                      color = tokens.subtleText,
                    )
                    formatEnumLabel(m.format).takeIf { it.isNotEmpty() }?.let { fmt ->
                      Text(
                        text = fmt,
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.mutedText,
                      )
                    }
                  }
                }
                if ((entry.score ?: 0.0) > 0.0) {
                  Text(
                    text = String.format("%.1f", entry.score),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
                    color = tokens.accent,
                  )
                }
              }
              HorizontalDivider(
                color = tokens.divider.copy(alpha = 0.38f),
                modifier = Modifier.padding(horizontal = 16.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun ProfileSocialTab(
  followingState: UiState<List<SocialUserDto>>,
  followersState: UiState<List<SocialUserDto>>,
  isMe: Boolean,
  onRetry: () -> Unit,
  onUserClick: (String) -> Unit,
  onOpenFindUsers: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  var subTab by remember { mutableIntStateOf(0) } // 0 = following, 1 = followers

  val followingCount = (followingState as? UiState.Success)?.data?.size
  val followersCount = (followersState as? UiState.Success)?.data?.size

  Column(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(18.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SocialToggleLabel(
        label = "following${followingCount?.let { " ($it)" }.orEmpty()}",
        selected = subTab == 0,
        onClick = {
          feedback.pivotSwitch()
          subTab = 0
        },
      )
      SocialToggleLabel(
        label = "followers${followersCount?.let { " ($it)" }.orEmpty()}",
        selected = subTab == 1,
        onClick = {
          feedback.pivotSwitch()
          subTab = 1
        },
      )
    }

    if (isMe) {
      Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        MetroButton(
          text = "find users",
          icon = Icons.Outlined.PersonSearch,
          outlined = true,
          onClick = onOpenFindUsers,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_find_users_button"),
        )
      }
    }

    val activeState = if (subTab == 0) followingState else followersState
    when (activeState) {
      is UiState.Loading -> MetroLoadingDots(label = if (subTab == 0) "loading following..." else "loading followers...")
      is UiState.Error -> MetroErrorPanel(message = activeState.message, onRetry = onRetry)
      is UiState.Success -> {
        val users = activeState.data
        if (users.isEmpty()) {
          MetroEmptyPanel(
            title = if (subTab == 0) "not following anyone" else "no followers yet",
            message = if (subTab == 0) "Use Find Users to discover people on AniList." else "No followers to display here yet.",
            icon = Icons.Outlined.Group,
          )
        } else {
          val listState = rememberLazyListState()
          MetroListScrollHaptics(listState)
          LazyColumn(
            state = listState,
            modifier = Modifier
              .fillMaxSize()
              .testTag("profile_social_list"),
            contentPadding = PaddingValues(top = 6.dp, bottom = 32.dp),
          ) {
            items(users, key = { "${it.id}_${it.name}" }) { u ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 60.dp)
                  .clickable {
                    feedback.openHub()
                    onUserClick(u.name)
                  }
                  .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                AsyncImage(
                  model = u.avatar?.large ?: u.avatar?.medium,
                  contentDescription = u.name,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(44.dp)
                    .background(tokens.tileSurface),
                )
                Text(
                  text = u.name,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                  color = tokens.primaryText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
                Text(
                  text = "view",
                  style = MaterialTheme.typography.labelSmall,
                  color = tokens.accent,
                )
              }
              HorizontalDivider(
                color = tokens.divider.copy(alpha = 0.38f),
                modifier = Modifier.padding(horizontal = 16.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SocialToggleLabel(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  Box(
    modifier = Modifier
      .heightIn(min = 48.dp)
      .clickable(onClick = onClick)
      .padding(horizontal = 2.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.titleMedium.copy(
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Light,
      ),
      color = if (selected) tokens.accent else tokens.subtleText,
      maxLines = 1,
    )
  }
}

internal fun formatCompactNumber(value: Int): String = when {
  value >= 10000 -> "${value / 1000}k"
  value >= 1000 -> String.format("%.1fk", value / 1000f)
  else -> value.toString()
}
