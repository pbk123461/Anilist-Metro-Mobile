package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.local.MediaViewMode
import com.example.data.local.MetroUserPrefs
import com.example.data.model.CharacterDetailDto
import com.example.data.model.StaffDetailDto
import com.example.data.model.StudioDetailDto
import com.example.data.model.VoiceActorDto
import com.example.data.model.bestCoverUrl
import com.example.data.model.displayTitle
import com.example.data.model.splitAniListBio
import com.example.ui.LocalMetroFeedback
import com.example.ui.UiState
import com.example.ui.components.MetroErrorPanel
import com.example.ui.components.MetroLoadingDots
import com.example.ui.components.MetroMediaCardItem
import com.example.ui.components.MetroMediaListRow
import com.example.ui.components.MetroMediaPosterTile
import com.example.ui.components.MetroViewModeMenuButton
import com.example.ui.theme.MetroTheme

@Composable
fun CharacterDetailDialog(
  state: UiState<CharacterDetailDto>,
  prefs: MetroUserPrefs,
  onDismiss: () -> Unit,
  onRetry: () -> Unit,
  onVoiceActorClick: (Int) -> Unit,
  onMediaClick: (Int) -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val context = LocalContext.current

  EntityDialogShell(onDismiss = onDismiss, testTag = "character_detail_dialog") {
    when (state) {
      is UiState.Loading -> {
        EntityDialogTopBar(
          kicker = "CHARACTER",
          title = "loading...",
          siteUrl = null,
          onDismiss = onDismiss,
        )
        MetroLoadingDots(label = "loading character...")
      }

      is UiState.Error -> {
        EntityDialogTopBar(
          kicker = "CHARACTER",
          title = "couldn't load",
          siteUrl = null,
          onDismiss = onDismiss,
        )
        MetroErrorPanel(message = state.message, onRetry = onRetry)
      }

      is UiState.Success -> {
        val character = state.data
        val edges = character.media?.edges.orEmpty()
        val voiceActors = remember(edges) {
          edges.flatMap { it.voiceActors.orEmpty() }
            .filter { it.id != null && !it.name?.full.isNullOrBlank() }
            .distinctBy { it.id }
        }
        val appearances = remember(edges) {
          edges.mapNotNull { edge ->
            edge.node?.let { m -> edge.characterRole to m }
          }.distinctBy { it.second.id }
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          EntityDialogTopBar(
            kicker = "CHARACTER",
            title = character.name?.full ?: "Unknown",
            subtitle = character.name?.native,
            siteUrl = character.siteUrl,
            onDismiss = onDismiss,
            onOpenLink = { url ->
              runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            },
          )

          EntityBioSection(
            imageUrl = character.image?.large ?: character.image?.medium,
            imageDescription = character.name?.full,
            rawDescription = character.description,
          )

          if (voiceActors.isNotEmpty()) {
            DialogSectionTitle("voice actors")
            LazyRow(
              contentPadding = PaddingValues(horizontal = 18.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(voiceActors, key = { it.id ?: it.hashCode() }) { va ->
                VoiceActorMiniCard(
                  actor = va,
                  onClick = {
                    val id = va.id ?: return@VoiceActorMiniCard
                    feedback.openHub()
                    onVoiceActorClick(id)
                  },
                )
              }
            }
          }

          if (appearances.isNotEmpty()) {
            DialogSectionTitle("appearances")
            LazyRow(
              contentPadding = PaddingValues(horizontal = 18.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(appearances, key = { (_, m) -> m.id }) { (role, media) ->
                Column(modifier = Modifier.width(104.dp)) {
                  MetroMediaPosterTile(
                    media = media,
                    titleLanguage = prefs.titleLanguage,
                    onClick = { onMediaClick(media.id) },
                    modifier = Modifier.fillMaxWidth(),
                  )
                  role?.let {
                    Text(
                      text = it.lowercase(),
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                      color = tokens.subtleText,
                      maxLines = 1,
                      modifier = Modifier.padding(top = 3.dp),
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

@Composable
fun VoiceActorDetailDialog(
  state: UiState<StaffDetailDto>,
  prefs: MetroUserPrefs,
  onDismiss: () -> Unit,
  onRetry: () -> Unit,
  onCharacterClick: (Int) -> Unit,
  onMediaClick: (Int) -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val context = LocalContext.current

  EntityDialogShell(onDismiss = onDismiss, testTag = "voice_actor_detail_dialog") {
    when (state) {
      is UiState.Loading -> {
        EntityDialogTopBar(
          kicker = "VOICE ACTOR",
          title = "loading...",
          siteUrl = null,
          onDismiss = onDismiss,
        )
        MetroLoadingDots(label = "loading voice actor...")
      }

      is UiState.Error -> {
        EntityDialogTopBar(
          kicker = "VOICE ACTOR",
          title = "couldn't load",
          siteUrl = null,
          onDismiss = onDismiss,
        )
        MetroErrorPanel(message = state.message, onRetry = onRetry)
      }

      is UiState.Success -> {
        val staff = state.data
        val roles = remember(staff.characterMedia?.edges) {
          staff.characterMedia?.edges.orEmpty().mapNotNull { edge ->
            val media = edge.node ?: return@mapNotNull null
            val charNode = edge.characters?.firstOrNull()
            media to charNode
          }
        }
        val subtitle = buildList {
          staff.name?.native?.takeIf { it.isNotBlank() }?.let { add(it) }
          staff.languageV2?.takeIf { it.isNotBlank() }?.let { add(it.lowercase()) }
        }.joinToString("  ·  ").ifBlank { null }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          EntityDialogTopBar(
            kicker = "VOICE ACTOR",
            title = staff.name?.full ?: "Unknown",
            subtitle = subtitle,
            siteUrl = staff.siteUrl,
            onDismiss = onDismiss,
            onOpenLink = { url ->
              runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            },
          )

          EntityBioSection(
            imageUrl = staff.image?.large ?: staff.image?.medium,
            imageDescription = staff.name?.full,
            rawDescription = staff.description,
          )

          if (roles.isNotEmpty()) {
            DialogSectionTitle("voiced roles")
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              roles.forEach { (media, charNode) ->
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(tokens.tileSurface, RectangleShape)
                    .padding(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  // Left: Character (tap to open character)
                  Row(
                    modifier = Modifier
                      .weight(1f)
                      .clickable(enabled = charNode?.id != null) {
                        val cid = charNode?.id ?: return@clickable
                        feedback.openHub()
                        onCharacterClick(cid)
                      },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    if (charNode != null) {
                      AsyncImage(
                        model = charNode.image?.large ?: charNode.image?.medium,
                        contentDescription = charNode.name?.full,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                          .width(42.dp)
                          .height(58.dp)
                          .background(tokens.tileSurfaceAlt),
                      )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                      Text(
                        text = charNode?.name?.full ?: "Role",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = tokens.accent,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = media.displayTitle(prefs.titleLanguage),
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.subtleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }

                  // Right: Show poster (tap to open show)
                  AsyncImage(
                    model = media.bestCoverUrl(),
                    contentDescription = media.displayTitle(prefs.titleLanguage),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                      .width(42.dp)
                      .height(58.dp)
                      .clickable {
                        feedback.openHub()
                        onMediaClick(media.id)
                      },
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

@Composable
fun StudioDetailDialog(
  state: UiState<StudioDetailDto>,
  prefs: MetroUserPrefs,
  onDismiss: () -> Unit,
  onRetry: () -> Unit,
  onMediaClick: (Int) -> Unit,
) {
  val tokens = MetroTheme.tokens
  val context = LocalContext.current
  var viewMode by remember { mutableStateOf(MediaViewMode.GRID) }

  EntityDialogShell(onDismiss = onDismiss, testTag = "studio_detail_dialog") {
    when (state) {
      is UiState.Loading -> {
        EntityDialogTopBar(
          kicker = "STUDIO",
          title = "loading...",
          siteUrl = null,
          onDismiss = onDismiss,
        )
        MetroLoadingDots(label = "loading studio catalog...")
      }

      is UiState.Error -> {
        EntityDialogTopBar(
          kicker = "STUDIO",
          title = "couldn't load",
          siteUrl = null,
          onDismiss = onDismiss,
        )
        MetroErrorPanel(message = state.message, onRetry = onRetry)
      }

      is UiState.Success -> {
        val studio = state.data
        val shows = studio.media?.nodes.orEmpty()
        val kicker = if (studio.isAnimationStudio == true) "ANIMATION STUDIO" else "PRODUCER"

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          EntityDialogTopBar(
            kicker = "$kicker  ·  ${shows.size} TITLES",
            title = studio.name,
            siteUrl = studio.siteUrl,
            onDismiss = onDismiss,
            onOpenLink = { url ->
              runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            },
            trailingContent = {
              MetroViewModeMenuButton(
                selectedMode = viewMode,
                onSelectMode = { viewMode = it },
                testTag = "studio_view_mode_button",
              )
            },
          )

          if (shows.isEmpty()) {
            Text(
              text = "No catalog entries found for this studio.",
              style = MaterialTheme.typography.bodyMedium,
              color = tokens.subtleText,
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            )
          } else {
            when (viewMode) {
              MediaViewMode.GRID -> {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  shows.chunked(3).forEach { rowItems ->
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      rowItems.forEach { media ->
                        MetroMediaPosterTile(
                          media = media,
                          titleLanguage = prefs.titleLanguage,
                          onClick = { onMediaClick(media.id) },
                          modifier = Modifier.weight(1f),
                        )
                      }
                      repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                      }
                    }
                  }
                }
              }

              MediaViewMode.LIST -> {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  shows.forEach { media ->
                    MetroMediaListRow(
                      media = media,
                      titleLanguage = prefs.titleLanguage,
                      onClick = { onMediaClick(media.id) },
                    )
                  }
                }
              }

              MediaViewMode.CARDS -> {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  shows.forEach { media ->
                    MetroMediaCardItem(
                      media = media,
                      titleLanguage = prefs.titleLanguage,
                      onClick = { onMediaClick(media.id) },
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

@Composable
private fun EntityDialogShell(
  onDismiss: () -> Unit,
  testTag: String,
  content: @Composable () -> Unit,
) {
  val tokens = MetroTheme.tokens
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 28.dp)
        .heightIn(max = 680.dp)
        .background(tokens.surface, RectangleShape)
        .border(1.dp, tokens.primaryText.copy(alpha = 0.2f), RectangleShape)
        .testTag(testTag),
    ) {
      content()
    }
  }
}

@Composable
private fun EntityDialogTopBar(
  kicker: String,
  title: String,
  subtitle: String? = null,
  siteUrl: String?,
  onDismiss: () -> Unit,
  onOpenLink: (String) -> Unit = {},
  trailingContent: @Composable (() -> Unit)? = null,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 18.dp, end = 6.dp, top = 14.dp, bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier
          .weight(1f)
          .padding(end = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = kicker,
          style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp),
          color = tokens.accent,
        )
        Text(
          text = title.trim(),
          style = MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.Light,
            lineHeight = 29.sp,
          ),
          color = tokens.primaryText,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = tokens.subtleText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      trailingContent?.invoke()
      siteUrl?.let { url ->
        IconButton(
          onClick = {
            feedback.tileTap()
            onOpenLink(url)
          },
        ) {
          Icon(
            imageVector = Icons.Outlined.OpenInNew,
            contentDescription = "Open on AniList",
            tint = tokens.primaryText,
            modifier = Modifier.size(20.dp),
          )
        }
      }
      IconButton(
        onClick = {
          feedback.back()
          onDismiss()
        },
        modifier = Modifier.testTag("entity_dialog_close_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Close,
          contentDescription = "Close",
          tint = tokens.primaryText,
        )
      }
    }
    HorizontalDivider(color = tokens.divider, thickness = 1.dp)
  }
}

@Composable
private fun EntityBioSection(
  imageUrl: String?,
  imageDescription: String?,
  rawDescription: String?,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val (cleanBio, spoilers) = remember(rawDescription) { splitAniListBio(rawDescription) }
  var showSpoilers by remember(rawDescription) { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 18.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    val lines = remember(cleanBio) {
      cleanBio.lines().map { it.trim() }.filter { it.isNotEmpty() }
    }
    val metaLines = remember(lines) {
      lines.takeWhile { line ->
        line.length <= 64 && Regex("^[A-Za-z][A-Za-z\\s/()-]{1,22}:\\s+.+").matches(line)
      }
    }
    val bodyText = remember(lines, metaLines) {
      if (metaLines.isNotEmpty()) {
        lines.drop(metaLines.size).joinToString("\n\n").trim()
      } else {
        cleanBio
      }
    }

    if (metaLines.isNotEmpty()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top,
      ) {
        AsyncImage(
          model = imageUrl,
          contentDescription = imageDescription,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .width(92.dp)
            .height(126.dp)
            .background(tokens.tileSurface),
        )
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          metaLines.take(6).forEach { line ->
            val parts = line.split(":", limit = 2)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "${parts[0].trim().lowercase()}:",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = tokens.accent,
              )
              Text(
                text = parts.getOrNull(1)?.trim().orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = tokens.primaryText,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
      if (bodyText.isNotBlank()) {
        Text(
          text = bodyText,
          style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = FontWeight.Light,
            lineHeight = 21.sp,
          ),
          color = tokens.primaryText.copy(alpha = 0.88f),
          modifier = Modifier.fillMaxWidth(),
        )
      }
    } else {
      AsyncImage(
        model = imageUrl,
        contentDescription = imageDescription,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .width(96.dp)
          .height(132.dp)
          .background(tokens.tileSurface),
      )
      Text(
        text = bodyText.ifBlank { "No biography available." },
        style = MaterialTheme.typography.bodyMedium.copy(
          fontWeight = FontWeight.Light,
          lineHeight = 21.sp,
        ),
        color = tokens.primaryText.copy(alpha = 0.88f),
        modifier = Modifier.fillMaxWidth(),
      )
    }

    if (spoilers.isNotEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(tokens.tileSurface, RectangleShape)
          .border(1.dp, tokens.accent.copy(alpha = 0.45f), RectangleShape),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable {
              feedback.pivotSwitch()
              showSpoilers = !showSpoilers
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (showSpoilers) "hide spoilers & notes" else "show more (${spoilers.size})",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = tokens.accent,
          )
          Text(
            text = if (showSpoilers) "−" else "+",
            style = MaterialTheme.typography.titleMedium,
            color = tokens.accent,
          )
        }
        if (showSpoilers) {
          HorizontalDivider(color = tokens.divider, thickness = 1.dp)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            spoilers.forEach { block ->
              Text(
                text = block,
                style = MaterialTheme.typography.bodySmall.copy(
                  fontWeight = FontWeight.Light,
                  lineHeight = 19.sp,
                ),
                color = tokens.primaryText.copy(alpha = 0.86f),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DialogSectionTitle(title: String) {
  val tokens = MetroTheme.tokens
  Text(
    text = title.lowercase(),
    style = MaterialTheme.typography.titleMedium.copy(
      fontWeight = FontWeight.Light,
      fontSize = 19.sp,
    ),
    color = tokens.primaryText,
    modifier = Modifier.padding(horizontal = 18.dp),
  )
}

@Composable
private fun VoiceActorMiniCard(
  actor: VoiceActorDto,
  onClick: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  Column(
    modifier = Modifier
      .width(78.dp)
      .clickable(onClick = onClick),
  ) {
    AsyncImage(
      model = actor.image?.large ?: actor.image?.medium,
      contentDescription = actor.name?.full,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .fillMaxWidth()
        .height(98.dp)
        .background(tokens.tileSurface),
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = actor.name?.full ?: "Unknown",
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
      color = tokens.primaryText,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    actor.languageV2?.let {
      Text(
        text = it.lowercase(),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
        color = tokens.accent,
        maxLines = 1,
      )
    }
  }
}
