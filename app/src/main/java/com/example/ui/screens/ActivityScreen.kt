package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.data.model.ActivityDto
import com.example.data.model.ThreadDto
import com.example.data.model.bestCoverUrl
import com.example.data.model.displayTitle
import com.example.data.model.formatCountdown
import com.example.data.model.stripHtml
import com.example.ui.LocalMetroFeedback
import com.example.ui.MetroListScrollHaptics
import com.example.ui.MetroPagerScrollHaptics
import com.example.ui.UiState
import com.example.ui.components.MetroButton
import com.example.ui.components.MetroEmptyPanel
import com.example.ui.components.MetroErrorPanel
import com.example.ui.components.MetroLoadingDots
import com.example.ui.components.MetroOfflineWarningBanner
import com.example.ui.components.MetroPivotHeader
import com.example.ui.theme.MetroTheme
import kotlinx.coroutines.launch

@Composable
fun ActivityScreen(
  state: UiState<List<ActivityDto>>,
  friendsState: UiState<List<ActivityDto>>,
  threadsState: UiState<List<ThreadDto>>,
  prefs: MetroUserPrefs,
  initialTab: Int = 0,
  onBack: () -> Unit,
  onRefreshFeed: () -> Unit,
  onRefreshFriends: () -> Unit,
  onRefreshThreads: () -> Unit,
  onEnsureFriends: () -> Unit = onRefreshFriends,
  onEnsureThreads: () -> Unit = onRefreshThreads,
  onOpenSettings: () -> Unit,
  onMediaClick: (Int) -> Unit,
  onUserClick: (String) -> Unit = {},
  onOpenFindUsers: () -> Unit = {},
  onAddOfflineFollow: (String, (Boolean) -> Unit) -> Unit = { _, _ -> },
  onRemoveOfflineFollow: (Int) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val context = LocalContext.current
  val pivots = listOf("feed", "friends", "threads")
  val pagerState = rememberPagerState(
    initialPage = initialTab.coerceIn(0, pivots.lastIndex),
    pageCount = { pivots.size },
  )
  val scope = rememberCoroutineScope()
  val parallax = pagerState.currentPage + pagerState.currentPageOffsetFraction
  var followInput by remember { mutableStateOf("") }

  MetroPagerScrollHaptics(pagerState)

  BackHandler(enabled = pagerState.currentPage > 0) {
    scope.launch { pagerState.animateScrollToPage(0) }
  }

  LaunchedEffect(pagerState.currentPage, prefs.isSignedIn, prefs.offlineFollows.size) {
    when (pagerState.currentPage) {
      1 -> onEnsureFriends()
      2 -> onEnsureThreads()
    }
  }

  Column(modifier = modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 4.dp),
      verticalAlignment = Alignment.Top,
    ) {
      IconButton(
        onClick = {
          feedback.back()
          onBack()
        },
        modifier = Modifier
          .padding(start = 6.dp, top = 16.dp)
          .testTag("activity_back_button"),
      ) {
        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = tokens.primaryText)
      }
      MetroPivotHeader(
        kicker = "COMMUNITY",
        title = "community",
        pivots = pivots,
        selectedPivotIndex = pagerState.currentPage,
        onPivotSelected = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
        parallaxFraction = parallax,
        modifier = Modifier.weight(1f),
      )
      IconButton(
        onClick = {
          feedback.tileTap()
          onOpenFindUsers()
        },
        modifier = Modifier
          .padding(top = 18.dp)
          .testTag("activity_find_users_button"),
      ) {
        Icon(Icons.Outlined.PersonSearch, contentDescription = "Find users", tint = tokens.primaryText)
      }
      IconButton(
        onClick = {
          feedback.tileTap()
          when (pagerState.currentPage) {
            0 -> onRefreshFeed()
            1 -> onRefreshFriends()
            else -> onRefreshThreads()
          }
        },
        modifier = Modifier
          .padding(top = 18.dp, end = 6.dp)
          .testTag("activity_refresh_button"),
      ) {
        Icon(Icons.Outlined.Refresh, contentDescription = "Refresh", tint = tokens.primaryText)
      }
    }

    HorizontalPager(
      state = pagerState,
      modifier = Modifier.fillMaxSize(),
    ) { page ->
      when (page) {
        0 -> ActivityFeedList(
          state = state,
          prefs = prefs,
          emptyTitle = "no activity",
          emptyMessage = "The global feed is quiet right now.",
          onRetry = onRefreshFeed,
          onMediaClick = onMediaClick,
          onUserClick = onUserClick,
        )

        1 -> {
          if (!prefs.isSignedIn) {
            Column(modifier = Modifier.fillMaxSize()) {
              MetroOfflineWarningBanner(
                message = "offline follow feed — stored only on this device and won't be backed up.",
                actionLabel = "sign in",
                onAction = onOpenSettings,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
              )
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedTextField(
                  value = followInput,
                  onValueChange = { followInput = it },
                  label = { Text("AniList username") },
                  singleLine = true,
                  shape = RectangleShape,
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.accent,
                    unfocusedBorderColor = tokens.primaryText.copy(alpha = 0.5f),
                    focusedTextColor = tokens.primaryText,
                    unfocusedTextColor = tokens.primaryText,
                    focusedLabelColor = tokens.accent,
                    unfocusedLabelColor = tokens.subtleText,
                  ),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("offline_follow_input"),
                )
                MetroButton(
                  text = "follow",
                  icon = Icons.Outlined.PersonAdd,
                  onClick = {
                    val trimmed = followInput.trim()
                    if (trimmed.isNotEmpty()) {
                      onAddOfflineFollow(trimmed) { ok ->
                        if (ok) followInput = ""
                      }
                    }
                  },
                  modifier = Modifier.testTag("offline_follow_add_button"),
                )
              }

              if (prefs.offlineFollows.isNotEmpty()) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  prefs.offlineFollows.forEach { followed ->
                    Row(
                      modifier = Modifier
                        .background(tokens.tileSurface, RectangleShape)
                        .border(1.dp, tokens.accent.copy(alpha = 0.45f), RectangleShape)
                        .clickable { onUserClick(followed.username) }
                        .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Text(
                        text = followed.username,
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.primaryText,
                      )
                      Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Remove ${followed.username}",
                        tint = tokens.mutedText,
                        modifier = Modifier
                          .size(20.dp)
                          .clickable {
                            feedback.destructive()
                            onRemoveOfflineFollow(followed.userId)
                          }
                          .padding(2.dp),
                      )
                    }
                  }
                }
              }

              if (prefs.offlineFollows.isEmpty()) {
                MetroEmptyPanel(
                  title = "follow anyone offline",
                  message = "Add AniList usernames above to build a local follow feed without creating an account.",
                  icon = Icons.Outlined.Group,
                  actionLabel = "find users",
                  onAction = onOpenFindUsers,
                )
              } else {
                ActivityFeedList(
                  state = friendsState,
                  prefs = prefs,
                  emptyTitle = "no recent updates",
                  emptyMessage = "The users you follow locally haven't posted activity recently.",
                  onRetry = onRefreshFriends,
                  onMediaClick = onMediaClick,
                  onUserClick = onUserClick,
                )
              }
            }
          } else {
            ActivityFeedList(
              state = friendsState,
              prefs = prefs,
              emptyTitle = "no friend updates",
              emptyMessage = "Follow users on AniList to see their latest episodes, chapters, and posts here.",
              onRetry = onRefreshFriends,
              onMediaClick = onMediaClick,
              onUserClick = onUserClick,
            )
          }
        }

        else -> ForumThreadsList(
          state = threadsState,
          onRetry = onRefreshThreads,
          onOpenThread = { url ->
            feedback.openHub()
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
          },
          onUserClick = onUserClick,
        )
      }
    }
  }
}

@Composable
private fun ActivityFeedList(
  state: UiState<List<ActivityDto>>,
  prefs: MetroUserPrefs,
  emptyTitle: String,
  emptyMessage: String,
  onRetry: () -> Unit,
  onMediaClick: (Int) -> Unit,
  onUserClick: (String) -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current

  when (state) {
    is UiState.Loading -> MetroLoadingDots(label = "loading feed...")
    is UiState.Error -> MetroErrorPanel(message = state.message, onRetry = onRetry)
    is UiState.Success -> {
      val items = state.data
      if (items.isEmpty()) {
        MetroEmptyPanel(
          title = emptyTitle,
          message = emptyMessage,
          icon = Icons.Outlined.DynamicFeed,
        )
      } else {
        val listState = rememberLazyListState()
        MetroListScrollHaptics(listState)
        LazyColumn(
          state = listState,
          modifier = Modifier
            .fillMaxSize()
            .testTag("activity_list"),
          contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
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
              AsyncImage(
                model = act.user?.avatar?.large ?: act.user?.avatar?.medium,
                contentDescription = act.user?.name ?: "User",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(48.dp)
                  .clickable(enabled = !act.user?.name.isNullOrBlank()) {
                    val name = act.user?.name ?: return@clickable
                    feedback.openHub()
                    onUserClick(name)
                  },
              )

              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Text(
                  text = act.user?.name ?: "user",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                  color = tokens.accent,
                  maxLines = 1,
                  modifier = Modifier
                    .clickable(enabled = !act.user?.name.isNullOrBlank()) {
                      val name = act.user?.name ?: return@clickable
                      feedback.openHub()
                      onUserClick(name)
                    }
                    .padding(vertical = 2.dp),
                )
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
                    maxLines = 4,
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
                    .height(60.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ForumThreadsList(
  state: UiState<List<ThreadDto>>,
  onRetry: () -> Unit,
  onOpenThread: (String) -> Unit,
  onUserClick: (String) -> Unit,
) {
  val tokens = MetroTheme.tokens

  when (state) {
    is UiState.Loading -> MetroLoadingDots(label = "loading threads...")
    is UiState.Error -> MetroErrorPanel(message = state.message, onRetry = onRetry)
    is UiState.Success -> {
      val threads = state.data
      if (threads.isEmpty()) {
        MetroEmptyPanel(
          title = "no threads",
          message = "No recent forum discussions returned from AniList.",
          icon = Icons.Outlined.Forum,
        )
      } else {
        val listState = rememberLazyListState()
        MetroListScrollHaptics(listState)
        LazyColumn(
          state = listState,
          modifier = Modifier
            .fillMaxSize()
            .testTag("threads_list"),
          contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
        ) {
          items(threads, key = { it.id }) { thread ->
            val refSec = thread.repliedAt ?: thread.createdAt ?: 0L
            val ageSec = (System.currentTimeMillis() / 1000L - refSec).coerceAtLeast(1L)
            val ageText = if (ageSec < 60) "${ageSec}s ago" else "${formatCountdown(ageSec)} ago"
            val url = thread.siteUrl ?: "https://anilist.co/forum/thread/${thread.id}"

            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenThread(url) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                    Text(
                      text = thread.user?.name ?: "user",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                      color = tokens.accent,
                      maxLines = 1,
                      modifier = Modifier
                        .clickable(enabled = !thread.user?.name.isNullOrBlank()) {
                          val name = thread.user?.name ?: return@clickable
                          onUserClick(name)
                        }
                        .padding(vertical = 4.dp),
                    )
                    Text(
                      text = "·  ${thread.replyCount ?: 0} replies  ·  ${thread.viewCount ?: 0} views  ·  $ageText",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                      color = tokens.subtleText,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
                Icon(
                  imageVector = Icons.Outlined.OpenInNew,
                  contentDescription = "Open thread on AniList",
                  tint = tokens.mutedText,
                  modifier = Modifier
                    .padding(top = 2.dp)
                    .size(16.dp),
                )
              }

              val cats = thread.categories.orEmpty().mapNotNull { it.name?.takeIf { n -> n.isNotBlank() } }.take(3)
              if (cats.isNotEmpty()) {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  cats.forEach { cat ->
                    Text(
                      text = cat.lowercase(),
                      style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                      color = tokens.accent,
                      modifier = Modifier
                        .background(tokens.tileSurface, RectangleShape)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                  }
                }
              }
            }
            HorizontalDivider(
              color = tokens.divider.copy(alpha = 0.45f),
              thickness = 1.dp,
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }
        }
      }
    }
  }
}
