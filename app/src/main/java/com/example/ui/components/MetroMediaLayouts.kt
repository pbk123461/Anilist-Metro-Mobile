package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.MediaViewMode
import com.example.data.local.MetroUserPrefs
import com.example.data.model.LocalLibraryEntry
import com.example.data.model.MediaDto
import com.example.data.model.bestCoverUrl
import com.example.data.model.displayTitle
import com.example.data.model.formatEnumLabel
import com.example.data.model.stripHtml
import com.example.data.model.totalUnits
import com.example.ui.LocalMetroFeedback
import com.example.ui.theme.MetroTheme
import com.example.ui.theme.contrastContentColor
import com.example.ui.theme.MetroTitleLanguage

fun MediaViewMode.icon(): ImageVector = when (this) {
  MediaViewMode.GRID -> Icons.Outlined.GridView
  MediaViewMode.LIST -> Icons.AutoMirrored.Outlined.FormatListBulleted
  MediaViewMode.CARDS -> Icons.Outlined.ViewAgenda
}

/**
 * Pure flat Metro dropdown menu switcher for Grid / List / Cards layouts.
 */
@Composable
fun MetroViewModeMenuButton(
  selectedMode: MediaViewMode,
  onSelectMode: (MediaViewMode) -> Unit,
  modifier: Modifier = Modifier,
  testTag: String = "view_mode_menu_button",
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  var expanded by remember { mutableStateOf(false) }

  Box(modifier = modifier) {
    IconButton(
      onClick = {
        feedback.tileTap()
        expanded = true
      },
      modifier = Modifier.testTag(testTag),
    ) {
      Icon(
        imageVector = selectedMode.icon(),
        contentDescription = "Layout view: ${selectedMode.label}",
        tint = tokens.primaryText,
      )
    }

    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      shape = RectangleShape,
      containerColor = tokens.surface,
      modifier = Modifier
        .width(172.dp)
        .border(1.dp, tokens.primaryText.copy(alpha = 0.22f), RectangleShape),
    ) {
      MediaViewMode.entries.forEach { mode ->
        val isSelected = mode == selectedMode
        DropdownMenuItem(
          text = {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = mode.icon(),
                  contentDescription = null,
                  tint = if (isSelected) tokens.accent else tokens.primaryText,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = mode.label,
                  style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                  ),
                  color = if (isSelected) tokens.accent else tokens.primaryText,
                )
              }
              if (isSelected) {
                Icon(
                  imageVector = Icons.Outlined.Check,
                  contentDescription = null,
                  tint = tokens.accent,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          },
          onClick = {
            feedback.pivotSwitch()
            onSelectMode(mode)
            expanded = false
          },
          modifier = Modifier.testTag("${testTag}_${mode.name.lowercase()}"),
        )
      }
    }
  }
}

/**
 * Compact flat Metro list row for search results and studio catalogs.
 */
@Composable
fun MetroMediaListRow(
  media: MediaDto,
  titleLanguage: MetroTitleLanguage,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  subtitleOverride: String? = null,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val accent = parseHexColor(media.coverImage?.color) ?: tokens.accent
  val kicker = buildList {
    formatEnumLabel(media.format).takeIf { it.isNotEmpty() }?.let { add(it.lowercase()) }
    media.status?.let { add(formatEnumLabel(it).lowercase()) }
    media.seasonYear?.let { add(it.toString()) }
  }.joinToString("  ·  ")
  val meta = subtitleOverride ?: buildList {
    media.totalUnits()?.let { count ->
      add("$count ${if (media.type.equals("MANGA", true)) "ch" else "ep"}")
    }
    media.genres?.take(2)?.takeIf { it.isNotEmpty() }?.let { add(it.joinToString(", ").lowercase()) }
  }.joinToString("  ·  ")

  Row(
    modifier = modifier
      .fillMaxWidth()
      .background(tokens.tileSurface, RectangleShape)
      .clickable {
        feedback.openHub()
        onClick()
      }
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    AsyncImage(
      model = media.bestCoverUrl(),
      contentDescription = media.displayTitle(titleLanguage),
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .width(52.dp)
        .height(74.dp),
    )

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      if (kicker.isNotEmpty()) {
        Text(
          text = kicker,
          style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp),
          color = accent,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = media.displayTitle(titleLanguage),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
        color = tokens.primaryText,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      if (meta.isNotEmpty()) {
        Text(
          text = meta,
          style = MaterialTheme.typography.bodySmall,
          color = tokens.subtleText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    media.averageScore?.let { sc ->
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "$sc%",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
          color = tokens.primaryText,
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

/**
 * Bold flat Metro media card with banner header, accent bar, score, and description snippet.
 */
@Composable
fun MetroMediaCardItem(
  media: MediaDto,
  titleLanguage: MetroTitleLanguage,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val accent = parseHexColor(media.coverImage?.color) ?: tokens.accent
  val meta = buildList {
    formatEnumLabel(media.format).takeIf { it.isNotEmpty() }?.let { add(it.lowercase()) }
    media.status?.let { add(formatEnumLabel(it).lowercase()) }
    media.totalUnits()?.let { count ->
      add("$count ${if (media.type.equals("MANGA", true)) "ch" else "ep"}")
    }
  }.joinToString("  ·  ")
  val desc = media.description?.takeIf { it.isNotBlank() }?.let { stripHtml(it) }

  MetroTile(
    backgroundColor = tokens.tileSurface,
    onClick = onClick,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(140.dp),
      ) {
        AsyncImage(
          model = media.bannerImage ?: media.bestCoverUrl(),
          contentDescription = media.displayTitle(titleLanguage),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
              ),
            ),
        )
        Row(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Text(
            text = media.displayTitle(titleLanguage),
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.Light,
              fontSize = 21.sp,
            ),
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          media.averageScore?.let { sc ->
            Spacer(modifier = Modifier.width(10.dp))
            MetroBadge(
              text = "$sc%",
              backgroundColor = accent,
              contentColor = contrastContentColor(accent),
            )
          }
        }
      }

      Row(modifier = Modifier.fillMaxWidth()) {
        Box(
          modifier = Modifier
            .width(4.dp)
            .height(if (!desc.isNullOrBlank()) 76.dp else 40.dp)
            .background(accent),
        )
        Column(
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          if (meta.isNotEmpty()) {
            Text(
              text = meta,
              style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.5.sp),
              color = accent,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          if (!desc.isNullOrBlank()) {
            Text(
              text = desc,
              style = MaterialTheme.typography.bodySmall,
              color = tokens.subtleText,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

/**
 * 3-column poster tile for Library Grid view with bottom progress bar and count caption.
 */
@Composable
fun MetroLibraryGridTile(
  entry: LocalLibraryEntry,
  prefs: MetroUserPrefs,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val unit = if (entry.mediaType.equals("MANGA", true)) "ch" else "ep"
  val totalText = entry.totalCount?.toString() ?: "?"
  val ratio = entry.totalCount?.takeIf { it > 0 }?.let {
    (entry.progress.toFloat() / it.toFloat()).coerceIn(0f, 1f)
  } ?: 0f

  MetroTile(
    backgroundColor = tokens.tileSurface,
    onClick = onClick,
    modifier = modifier.aspectRatio(0.68f),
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
        .fillMaxHeight(0.48f)
        .align(Alignment.BottomCenter)
        .background(
          Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.90f)),
          ),
        ),
    )
    Column(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .fillMaxWidth()
        .padding(start = 8.dp, end = 8.dp, top = 6.dp, bottom = if (ratio > 0f) 9.dp else 7.dp),
      verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
      Text(
        text = entry.displayTitle(prefs.titleLanguage),
        style = MaterialTheme.typography.bodySmall.copy(
          fontWeight = FontWeight.Medium,
          fontSize = 12.sp,
          lineHeight = 14.sp,
        ),
        color = Color.White,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      val meta = buildString {
        append("$unit ${entry.progress}/$totalText")
        if (entry.score > 0f) append(" · ${String.format("%.1f", entry.score)}")
      }
      Text(
        text = meta,
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Normal,
          fontSize = 10.sp,
        ),
        color = Color.White.copy(alpha = 0.78f),
        maxLines = 1,
      )
    }
    if (ratio > 0f) {
      Box(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .fillMaxWidth()
          .height(3.dp)
          .background(Color.White.copy(alpha = 0.22f)),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(ratio)
            .height(3.dp)
            .background(tokens.accent),
        )
      }
    }
  }
}

/**
 * Bold flat Metro card for Library Cards view with banner, progress bar, and quick steppers.
 */
@Composable
fun MetroLibraryCardItem(
  entry: LocalLibraryEntry,
  prefs: MetroUserPrefs,
  onClick: () -> Unit,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  onToggleFavorite: () -> Unit,
  modifier: Modifier = Modifier,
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

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(tokens.tileSurface, RectangleShape)
      .clickable {
        feedback.openHub()
        onClick()
      },
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(126.dp),
    ) {
      AsyncImage(
        model = entry.bannerUrl ?: entry.coverUrl,
        contentDescription = entry.displayTitle(prefs.titleLanguage),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f)),
            ),
          ),
      )
      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = entry.statusEnum().displayLabel(entry.mediaType).lowercase(),
          style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
          color = tokens.accent,
        )
        Text(
          text = entry.displayTitle(prefs.titleLanguage),
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
          color = Color.White,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    if (ratio > 0f) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(3.dp)
          .background(tokens.divider),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(ratio)
            .height(3.dp)
            .background(tokens.accent),
        )
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      val meta = buildString {
        append("$unit ${entry.progress} of $totalText")
        if (entry.score > 0f) append("  ·  ${String.format("%.1f", entry.score)}/10")
      }
      Text(
        text = meta,
        style = MaterialTheme.typography.bodyMedium,
        color = tokens.subtleText,
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = {
            feedback.toggle(!entry.isFavorite)
            onToggleFavorite()
          },
        ) {
          Icon(
            imageVector = if (entry.isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = "Toggle favorite",
            tint = if (entry.isFavorite) tokens.accent else tokens.mutedText,
            modifier = Modifier.size(19.dp),
          )
        }
        if (prefs.isSignedIn) {
          IconButton(
            onClick = {
              feedback.stepDown()
              onDecrement()
            },
            enabled = canDecrement,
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
}
