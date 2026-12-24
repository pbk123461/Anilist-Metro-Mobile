package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.MetroUserPrefs
import com.example.data.model.AniListUserDto
import com.example.data.model.CharacterDetailDto
import com.example.data.model.LibraryStatus
import com.example.data.model.LocalLibraryEntry
import com.example.data.model.StaffDetailDto
import com.example.data.model.StudioDetailDto
import com.example.data.model.UserStatusStatDto
import com.example.ui.LocalMetroFeedback
import com.example.ui.MetroListScrollHaptics
import com.example.ui.MetroPagerScrollHaptics
import com.example.ui.UiState
import com.example.ui.UserProfileUiState
import com.example.ui.components.MetroBadge
import com.example.ui.components.MetroButton
import com.example.ui.components.MetroErrorPanel
import com.example.ui.components.MetroLoadingDots
import com.example.ui.components.MetroPivotHeader
import com.example.ui.components.MetroSectionHeader
import com.example.ui.components.MetroTile
import com.example.ui.theme.MetroTheme
import kotlinx.coroutines.launch

@Composable
fun UserProfileScreen(
  isMe: Boolean,
  profileUiState: UserProfileUiState,
  prefs: MetroUserPrefs,
  libraryEntries: List<LocalLibraryEntry> = emptyList(),
  onBack: () -> Unit = {},
  onRefreshTab: (Int) -> Unit = {},
  onEnsureTabLoaded: (Int) -> Unit = {},
  onToggleFollow: () -> Unit = {},
  onOpenSettings: () -> Unit = {},
  onOpenFindUsers: () -> Unit = {},
  onUserClick: (String) -> Unit = {},
  onMediaClick: (Int) -> Unit = {},
  onGenreClick: (String?, String) -> Unit = { _, _ -> },
  characterState: UiState<CharacterDetailDto>? = null,
  staffState: UiState<StaffDetailDto>? = null,
  studioState: UiState<StudioDetailDto>? = null,
  onCharacterClick: (Int) -> Unit = {},
  onStaffClick: (Int) -> Unit = {},
  onStudioClick: (Int) -> Unit = {},
  onDismissCharacter: () -> Unit = {},
  onDismissStaff: () -> Unit = {},
  onDismissStudio: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val context = LocalContext.current

  // Guest Mode "You" page backed by local library stats
  if (isMe && prefs.anilistUsername.isBlank()) {
    GuestYouScreen(
      libraryEntries = libraryEntries,
      prefs = prefs,
      onOpenSettings = onOpenSettings,
      onOpenFindUsers = onOpenFindUsers,
      onMediaClick = onMediaClick,
      onGenreClick = onGenreClick,
      modifier = modifier,
    )
    return
  }

  val pivots = remember { listOf("overview", "activity", "anime", "manga", "social") }
  val pagerState = rememberPagerState(pageCount = { pivots.size })
  val scope = rememberCoroutineScope()
  val parallax = pagerState.currentPage + pagerState.currentPageOffsetFraction

  MetroPagerScrollHaptics(pagerState)

  BackHandler(enabled = pagerState.currentPage > 0) {
    scope.launch { pagerState.animateScrollToPage(0) }
  }

  val loadedUser = (profileUiState.profileState as? UiState.Success)?.data
  LaunchedEffect(pagerState.currentPage, loadedUser?.id) {
    if (loadedUser != null && pagerState.currentPage > 0) {
      onEnsureTabLoaded(pagerState.currentPage)
    }
  }
  val isViewingSelf = isMe || (
    prefs.anilistUsername.isNotBlank() &&
      loadedUser?.name?.equals(prefs.anilistUsername, ignoreCase = true) == true
    )
  val isOfflineFollowed = loadedUser != null && !prefs.isSignedIn &&
    prefs.offlineFollows.any { it.userId == loadedUser.id || it.username.equals(loadedUser.name, ignoreCase = true) }

  Column(modifier = modifier.fillMaxSize()) {
    when (val pState = profileUiState.profileState) {
      is UiState.Loading -> {
        ProfileTopActionBar(
          title = if (isMe) "you" else profileUiState.username.lowercase().ifBlank { "profile" },
          isMe = isMe,
          siteUrl = null,
          onBack = onBack,
          onOpenFindUsers = onOpenFindUsers,
          onRefresh = { onRefreshTab(0) },
          onOpenSettings = onOpenSettings,
          onOpenExternal = {},
        )
        MetroLoadingDots(label = "loading profile...")
      }

      is UiState.Error -> {
        ProfileTopActionBar(
          title = if (isMe) "you" else profileUiState.username.lowercase().ifBlank { "profile" },
          isMe = isMe,
          siteUrl = null,
          onBack = onBack,
          onOpenFindUsers = onOpenFindUsers,
          onRefresh = { onRefreshTab(0) },
          onOpenSettings = onOpenSettings,
          onOpenExternal = {},
        )
        MetroErrorPanel(
          message = pState.message,
          onRetry = { onRefreshTab(0) },
        )
      }

      is UiState.Success -> {
        val user = pState.data
        val effectiveUser = if (isOfflineFollowed) user.copy(isFollowing = true) else user
        ProfileHeroHeader(
          user = effectiveUser,
          isMe = isMe,
          showFollowButton = !isViewingSelf,
          isTogglingFollow = profileUiState.isTogglingFollow,
          onBack = onBack,
          onToggleFollow = onToggleFollow,
          onOpenFindUsers = onOpenFindUsers,
          onOpenSettings = onOpenSettings,
          onRefresh = { onRefreshTab(pagerState.currentPage) },
          onOpenExternal = { url ->
            feedback.openHub()
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
          },
        )

        MetroPivotHeader(
          kicker = if (isMe) "YOU  ·  ANILIST" else "ANILIST PROFILE",
          title = user.name.lowercase(),
          pivots = pivots,
          selectedPivotIndex = pagerState.currentPage,
          onPivotSelected = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
          parallaxFraction = parallax,
          modifier = Modifier.fillMaxWidth(),
        )

        HorizontalPager(
          state = pagerState,
          modifier = Modifier.fillMaxSize(),
        ) { page ->
          when (page) {
            0 -> ProfileOverviewTab(
              user = user,
              prefs = prefs,
              onMediaClick = onMediaClick,
              onGenreClick = onGenreClick,
              onCharacterClick = onCharacterClick,
              onStaffClick = onStaffClick,
              onStudioClick = onStudioClick,
            )

            1 -> ProfileActivityTab(
              state = profileUiState.activityState,
              prefs = prefs,
              onRetry = { onRefreshTab(1) },
              onMediaClick = onMediaClick,
            )

            2 -> ProfileMediaListTab(
              state = profileUiState.animeListState,
              mediaType = "ANIME",
              prefs = prefs,
              onRetry = { onRefreshTab(2) },
              onMediaClick = onMediaClick,
            )

            3 -> ProfileMediaListTab(
              state = profileUiState.mangaListState,
              mediaType = "MANGA",
              prefs = prefs,
              onRetry = { onRefreshTab(3) },
              onMediaClick = onMediaClick,
            )

            else -> ProfileSocialTab(
              followingState = profileUiState.followingState,
              followersState = profileUiState.followersState,
              isMe = isMe,
              onRetry = { onRefreshTab(4) },
              onUserClick = onUserClick,
              onOpenFindUsers = onOpenFindUsers,
            )
          }
        }
      }
    }
  }

  if (characterState != null) {
    CharacterDetailDialog(
      state = characterState,
      prefs = prefs,
      onDismiss = onDismissCharacter,
      onRetry = { onDismissCharacter() },
      onVoiceActorClick = onStaffClick,
      onMediaClick = { id ->
        onDismissCharacter()
        onMediaClick(id)
      },
    )
  }

  if (staffState != null) {
    VoiceActorDetailDialog(
      state = staffState,
      prefs = prefs,
      onDismiss = onDismissStaff,
      onRetry = { onDismissStaff() },
      onCharacterClick = onCharacterClick,
      onMediaClick = { id ->
        onDismissStaff()
        onMediaClick(id)
      },
    )
  }

  if (studioState != null) {
    StudioDetailDialog(
      state = studioState,
      prefs = prefs,
      onDismiss = onDismissStudio,
      onRetry = { onDismissStudio() },
      onMediaClick = { id ->
        onDismissStudio()
        onMediaClick(id)
      },
    )
  }
}

@Composable
private fun ProfileTopActionBar(
  title: String,
  isMe: Boolean,
  siteUrl: String?,
  onBack: () -> Unit,
  onOpenFindUsers: () -> Unit,
  onRefresh: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenExternal: (String) -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 6.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (!isMe) {
      IconButton(
        onClick = {
          feedback.back()
          onBack()
        },
        modifier = Modifier.testTag("profile_back_button"),
      ) {
        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = tokens.primaryText)
      }
    } else {
      Spacer(modifier = Modifier.width(10.dp))
    }
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
      color = tokens.primaryText,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    IconButton(
      onClick = {
        feedback.tileTap()
        onOpenFindUsers()
      },
      modifier = Modifier.testTag("profile_search_users_icon"),
    ) {
      Icon(Icons.Outlined.PersonSearch, contentDescription = "Find users", tint = tokens.primaryText)
    }
    if (!siteUrl.isNullOrBlank()) {
      IconButton(onClick = { onOpenExternal(siteUrl) }) {
        Icon(Icons.Outlined.OpenInNew, contentDescription = "Open on AniList", tint = tokens.primaryText)
      }
    }
    IconButton(
      onClick = {
        feedback.tileTap()
        onRefresh()
      },
    ) {
      Icon(Icons.Outlined.Refresh, contentDescription = "Refresh", tint = tokens.primaryText)
    }
    if (isMe) {
      IconButton(
        onClick = {
          feedback.openHub()
          onOpenSettings()
        },
        modifier = Modifier.testTag("you_settings_button"),
      ) {
        Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = tokens.primaryText)
      }
    }
  }
}

@Composable
private fun ProfileHeroHeader(
  user: AniListUserDto,
  isMe: Boolean,
  showFollowButton: Boolean,
  isTogglingFollow: Boolean,
  onBack: () -> Unit,
  onToggleFollow: () -> Unit,
  onOpenFindUsers: () -> Unit,
  onOpenSettings: () -> Unit,
  onRefresh: () -> Unit,
  onOpenExternal: (String) -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val profileUrl = user.siteUrl ?: "https://anilist.co/user/${Uri.encode(user.name)}"

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(142.dp)
      .background(tokens.tileSurface),
  ) {
    if (!user.bannerImage.isNullOrBlank()) {
      AsyncImage(
        model = user.bannerImage,
        contentDescription = "${user.name} banner",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    }
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color.Black.copy(alpha = 0.55f),
              Color.Black.copy(alpha = 0.35f),
              tokens.background,
            ),
          ),
        ),
    )

    // Top row actions
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter)
        .padding(horizontal = 4.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (!isMe) {
        IconButton(
          onClick = {
            feedback.back()
            onBack()
          },
          modifier = Modifier.testTag("profile_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
      }
      Spacer(modifier = Modifier.weight(1f))
      IconButton(
        onClick = {
          feedback.tileTap()
          onOpenFindUsers()
        },
        modifier = Modifier.testTag("profile_search_users_icon"),
      ) {
        Icon(Icons.Outlined.PersonSearch, contentDescription = "Find users", tint = Color.White)
      }
      IconButton(onClick = { onOpenExternal(profileUrl) }) {
        Icon(Icons.Outlined.OpenInNew, contentDescription = "Open profile on AniList", tint = Color.White)
      }
      IconButton(
        onClick = {
          feedback.tileTap()
          onRefresh()
        },
      ) {
        Icon(Icons.Outlined.Refresh, contentDescription = "Refresh profile", tint = Color.White)
      }
      if (isMe) {
        IconButton(
          onClick = {
            feedback.openHub()
            onOpenSettings()
          },
          modifier = Modifier.testTag("you_settings_button"),
        ) {
          Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = Color.White)
        }
      }
    }

    // Avatar + Name + Follow button
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.BottomStart)
        .padding(horizontal = 16.dp, vertical = 6.dp),
      verticalAlignment = Alignment.Bottom,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AsyncImage(
        model = user.avatar?.large ?: user.avatar?.medium,
        contentDescription = user.name,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .size(68.dp)
          .background(tokens.tileSurface)
          .border(2.dp, tokens.background, RectangleShape),
      )

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = user.name,
          style = MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.Normal,
            letterSpacing = (-0.4).sp,
          ),
          color = tokens.primaryText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (user.isFollower == true && !isMe) {
          MetroBadge(
            text = "FOLLOWS YOU",
            backgroundColor = tokens.tileSurfaceAlt,
            contentColor = tokens.accent,
          )
        }
      }

      if (showFollowButton) {
        val following = user.isFollowing == true
        Row(
          modifier = Modifier
            .heightIn(min = 48.dp)
            .background(if (following) Color.Transparent else tokens.accent, RectangleShape)
            .border(
              width = if (following) 2.dp else 0.dp,
              color = if (following) tokens.primaryText else Color.Transparent,
              shape = RectangleShape,
            )
            .clickable(enabled = !isTogglingFollow) {
              feedback.toggle(!following)
              onToggleFollow()
            }
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("profile_follow_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = if (following) Icons.Outlined.Check else Icons.Outlined.PersonAdd,
            contentDescription = if (following) "Following" else "Follow",
            tint = if (following) tokens.primaryText else tokens.onAccent,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = when {
              isTogglingFollow -> "..."
              following -> "following"
              else -> "follow"
            },
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (following) tokens.primaryText else tokens.onAccent,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuestYouScreen(
  libraryEntries: List<LocalLibraryEntry>,
  prefs: MetroUserPrefs,
  onOpenSettings: () -> Unit,
  onOpenFindUsers: () -> Unit,
  onMediaClick: (Int) -> Unit,
  onGenreClick: (String?, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current

  val animeEntries = remember(libraryEntries) { libraryEntries.filter { it.mediaType.equals("ANIME", true) } }
  val mangaEntries = remember(libraryEntries) { libraryEntries.filter { it.mediaType.equals("MANGA", true) } }
  val episodesWatched = remember(animeEntries) { animeEntries.sumOf { it.progress } }
  val chaptersRead = remember(mangaEntries) { mangaEntries.sumOf { it.progress } }
  val scoredEntries = remember(libraryEntries) { libraryEntries.filter { it.score > 0f } }
  val meanScore = remember(scoredEntries) {
    if (scoredEntries.isEmpty()) 0f else scoredEntries.map { it.score }.average().toFloat()
  }
  val favorites = remember(libraryEntries) { libraryEntries.filter { it.isFavorite } }
  val animeStatuses = remember(animeEntries) {
    LibraryStatus.entries.mapNotNull { st ->
      val count = animeEntries.count { it.status == st.apiValue }
      if (count > 0) UserStatusStatDto(status = st.apiValue, count = count) else null
    }
  }
  val topGenres = remember(libraryEntries) {
    libraryEntries.flatMap { it.genresList() }
      .filter { g -> !g.equals("Ecchi", true) && !g.equals("Hentai", true) }
      .groupingBy { it }
      .eachCount()
      .entries
      .sortedByDescending { it.value }
      .take(6)
  }

  val listState = rememberLazyListState()
  MetroListScrollHaptics(listState)

  Column(modifier = modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 4.dp),
      verticalAlignment = Alignment.Top,
    ) {
      MetroPivotHeader(
        kicker = "YOU  ·  LOCAL",
        title = "you",
        pivots = emptyList(),
        selectedPivotIndex = 0,
        onPivotSelected = {},
        modifier = Modifier.weight(1f),
      )
      IconButton(
        onClick = {
          feedback.tileTap()
          onOpenFindUsers()
        },
        modifier = Modifier
          .padding(top = 18.dp)
          .testTag("you_find_users_icon"),
      ) {
        Icon(Icons.Outlined.PersonSearch, contentDescription = "Find users", tint = tokens.primaryText)
      }
      IconButton(
        onClick = {
          feedback.openHub()
          onOpenSettings()
        },
        modifier = Modifier
          .padding(top = 18.dp, end = 6.dp)
          .testTag("you_settings_button"),
      ) {
        Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = tokens.primaryText)
      }
    }

    LazyColumn(
      state = listState,
      modifier = Modifier
        .fillMaxSize()
        .testTag("you_guest_list"),
      contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(tokens.tileSurface, RectangleShape)
            .padding(14.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(56.dp)
              .background(tokens.accent, RectangleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.Person,
              contentDescription = "Local profile",
              tint = tokens.onAccent,
              modifier = Modifier.size(30.dp),
            )
          }
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = "guest mode",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
              color = tokens.primaryText,
            )
            Text(
              text = "Connect AniList to load your synced profile, followers, and activity feed.",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.subtleText,
            )
          }
        }
      }

      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          MetroButton(
            text = "connect anilist",
            onClick = onOpenSettings,
            modifier = Modifier
              .weight(1f)
              .testTag("you_connect_anilist_button"),
          )
          MetroButton(
            text = "find users",
            icon = Icons.Outlined.PersonSearch,
            outlined = true,
            onClick = onOpenFindUsers,
            modifier = Modifier
              .weight(1f)
              .testTag("you_find_users_button"),
          )
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          MetroSectionHeader(title = "local stats")
          ProfileStatGrid(
            stats = listOf(
              "anime" to "${animeEntries.size}",
              "episodes" to formatCompactNumber(episodesWatched),
              "manga" to "${mangaEntries.size}",
              "score" to if (meanScore > 0f) String.format("%.1f", meanScore) else "—",
            ),
          )
          if (chaptersRead > 0) {
            Text(
              text = "$chaptersRead chapters read locally",
              style = MaterialTheme.typography.labelSmall,
              color = tokens.subtleText,
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }
          if (animeStatuses.isNotEmpty()) {
            ProfileStatusBreakdownBar(
              statuses = animeStatuses,
              mediaType = "ANIME",
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }
        }
      }

      if (topGenres.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MetroSectionHeader(title = "top genres")
            FlowRow(
              modifier = Modifier.padding(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              topGenres.forEach { (genre, count) ->
                Row(
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .background(tokens.tileSurface, RectangleShape)
                    .border(1.dp, tokens.divider, RectangleShape)
                    .clickable {
                      feedback.pivotSwitch()
                      onGenreClick("ANIME", genre)
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(text = genre.lowercase(), style = MaterialTheme.typography.bodySmall, color = tokens.primaryText)
                  Text(text = "$count", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = tokens.accent)
                }
              }
            }
          }
        }
      }

      if (favorites.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MetroSectionHeader(title = "pinned favorites")
            LazyRow(
              contentPadding = PaddingValues(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(favorites, key = { it.mediaId }) { entry ->
                MetroTile(
                  backgroundColor = tokens.tileSurface,
                  onClick = { onMediaClick(entry.mediaId) },
                  modifier = Modifier
                    .width(110.dp)
                    .height(160.dp),
                ) {
                  AsyncImage(
                    model = entry.coverUrl,
                    contentDescription = entry.displayTitle(prefs.titleLanguage),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                  Box(
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(54.dp)
                      .align(Alignment.BottomCenter)
                      .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))),
                      ),
                  )
                  Text(
                    text = entry.displayTitle(prefs.titleLanguage),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, fontSize = 12.sp),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                      .align(Alignment.BottomStart)
                      .padding(8.dp),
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
