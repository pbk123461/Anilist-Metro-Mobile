package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.AiringScheduleDto
import com.example.data.model.LibraryStatus
import com.example.data.model.LocalLibraryEntry
import com.example.data.model.MediaDto
import com.example.data.model.bestCoverUrl
import com.example.data.model.displayTitle
import com.example.data.model.formatEnumLabel
import com.example.ui.components.MetroTile
import com.example.ui.theme.MetroTheme
import com.example.ui.theme.MetroTitleLanguage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pure WP7/8 big light-numeral counter tile (watching, reading, done).
 */
@Composable
internal fun NumericCounterTile(
  label: String,
  count: Int,
  isCompact: Boolean,
  accent: Color,
  onAccent: Color,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  MetroTile(
    backgroundColor = accent,
    onClick = onClick,
    onLongClick = onLongClick,
    modifier = modifier,
  ) {
    if (isCompact) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = count.toString(),
          style = MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.Light,
            fontSize = 24.sp,
            lineHeight = 26.sp,
          ),
          color = onAccent,
          maxLines = 1,
        )
        Text(
          text = label.lowercase(),
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal,
          ),
          color = onAccent.copy(alpha = 0.85f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    } else {
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.displayMedium.copy(
          fontWeight = FontWeight.Light,
          fontSize = 48.sp,
        ),
        color = onAccent,
        modifier = Modifier
          .align(Alignment.Center)
          .padding(bottom = 12.dp),
      )
      Text(
        text = label.lowercase(),
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
        color = onAccent,
        maxLines = 1,
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(horizontal = 12.dp, vertical = 10.dp),
      )
    }
  }
}

/**
 * Split-layout Continue spotlight tile showing active cover art + progress bar.
 */
@Composable
internal fun ContinueSpotlightTile(
  entry: LocalLibraryEntry?,
  titleLanguage: MetroTitleLanguage,
  accent: Color,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  MetroTile(
    backgroundColor = tokens.tileSurface,
    borderColor = accent.copy(alpha = 0.55f),
    onClick = onClick,
    onLongClick = onLongClick,
    modifier = modifier,
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val tileW = maxWidth
      val tileH = maxHeight
      val isCompact = tileW < 130.dp
      val unit = if (entry?.mediaType.equals("MANGA", true)) "ch" else "ep"
      val ratio = entry?.totalCount?.takeIf { it > 0 }?.let {
        (entry.progress.toFloat() / it.toFloat()).coerceIn(0f, 1f)
      } ?: 0f

      when {
        entry == null -> {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.PlayArrow,
              contentDescription = "Continue",
              tint = accent,
              modifier = Modifier.size(24.dp),
            )
            if (!isCompact) {
              Column {
                Text(
                  text = "continue",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                  color = tokens.primaryText,
                  maxLines = 1,
                )
                Text(
                  text = "start watching or reading",
                  style = MaterialTheme.typography.labelSmall,
                  color = tokens.subtleText,
                  maxLines = 1,
                )
              }
            }
          }
        }

        isCompact -> {
          AsyncImage(
            model = entry.coverUrl,
            contentDescription = entry.displayTitle(titleLanguage),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)))),
          )
          Text(
            text = "$unit ${entry.progress}",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            maxLines = 1,
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(6.dp),
          )
        }

        else -> {
          Row(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
              model = entry.coverUrl,
              contentDescription = entry.displayTitle(titleLanguage),
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .width(if (tileW > 240.dp) 62.dp else 56.dp)
                .fillMaxHeight(),
            )
            Column(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "CONTINUE",
                  style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp, fontSize = 10.sp),
                  color = accent,
                  maxLines = 1,
                )
                Text(
                  text = entry.displayTitle(titleLanguage),
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = tokens.primaryText,
                  maxLines = if (tileH > 120.dp) 2 else 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = "$unit ${entry.progress} of ${entry.totalCount ?: "?"}",
                  style = MaterialTheme.typography.labelSmall,
                  color = tokens.subtleText,
                  maxLines = 1,
                )
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(tokens.divider, RectangleShape),
                ) {
                  Box(
                    modifier = Modifier
                      .fillMaxWidth(ratio.coerceAtLeast(0.06f))
                      .height(3.dp)
                      .background(accent, RectangleShape),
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

/**
 * 2x2 typographic KPI summary tile showing library counts at a glance.
 */
@Composable
internal fun LibraryStatsTile(
  entries: List<LocalLibraryEntry>,
  accent: Color,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val watching = entries.count { it.status == LibraryStatus.CURRENT.apiValue && !it.mediaType.equals("MANGA", true) }
  val reading = entries.count { it.status == LibraryStatus.CURRENT.apiValue && it.mediaType.equals("MANGA", true) }
  val planning = entries.count { it.status == LibraryStatus.PLANNING.apiValue }
  val done = entries.count { it.status == LibraryStatus.COMPLETED.apiValue }

  MetroTile(
    backgroundColor = tokens.tileSurface,
    onClick = onClick,
    onLongClick = onLongClick,
    modifier = modifier,
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val isCompact = maxWidth < 130.dp
      if (isCompact) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(6.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = "${entries.size}",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Light),
            color = accent,
          )
          Text(
            text = "stats",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = tokens.subtleText,
          )
        }
      } else {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            StatCell("watch", watching, accent, Modifier.weight(1f))
            StatCell("read", reading, tokens.primaryText, Modifier.weight(1f))
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            StatCell("plan", planning, tokens.primaryText, Modifier.weight(1f))
            StatCell("done", done, tokens.subtleText, Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
private fun StatCell(
  label: String,
  value: Int,
  color: Color,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  Column(modifier = modifier) {
    Text(
      text = value.toString(),
      style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Light, fontSize = 26.sp, lineHeight = 28.sp),
      color = color,
      maxLines = 1,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
      color = tokens.subtleText,
      maxLines = 1,
    )
  }
}

/**
 * Progress meter tile summing total watched episodes, read chapters, and completion %.
 */
@Composable
internal fun CompletionMeterTile(
  entries: List<LocalLibraryEntry>,
  accent: Color,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val eps = entries.filter { !it.mediaType.equals("MANGA", true) }.sumOf { it.progress }
  val chs = entries.filter { it.mediaType.equals("MANGA", true) }.sumOf { it.progress }
  val completed = entries.count { it.status == LibraryStatus.COMPLETED.apiValue }
  val pct = if (entries.isNotEmpty()) ((completed * 100f) / entries.size).toInt().coerceIn(0, 100) else 0

  MetroTile(
    backgroundColor = tokens.tileSurface,
    onClick = onClick,
    onLongClick = onLongClick,
    modifier = modifier,
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val isCompact = maxWidth < 130.dp
      if (isCompact) {
        Column(
          modifier = Modifier.fillMaxSize(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = "$pct%",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
            color = accent,
          )
          Text(
            text = "done",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = tokens.subtleText,
          )
        }
      } else {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
          ) {
            Text(
              text = "progress",
              style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
              color = accent,
            )
            Text(
              text = "$pct%",
              style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
              color = tokens.primaryText,
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "$eps ep  ·  $chs ch",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.subtleText,
              maxLines = 1,
            )
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(tokens.divider, RectangleShape),
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth((pct / 100f).coerceAtLeast(0.02f))
                  .height(4.dp)
                  .background(accent, RectangleShape),
              )
            }
          }
        }
      }
    }
  }
}

/**
 * 2x2 mosaic of the user's favorited covers, with a crisp empty fallback.
 */
@Composable
internal fun FavoritesMosaicTile(
  favorites: List<LocalLibraryEntry>,
  accent: Color,
  onAccent: Color,
  isCompact: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  MetroTile(
    backgroundColor = accent,
    onClick = onClick,
    onLongClick = onLongClick,
    modifier = modifier,
  ) {
    if (isCompact || favorites.isEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.FavoriteBorder,
          contentDescription = "Favorites",
          tint = onAccent,
          modifier = Modifier.size(if (isCompact) 22.dp else 32.dp),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = if (favorites.isEmpty()) "favorites" else "${favorites.size} fav",
          style = MaterialTheme.typography.labelSmall.copy(fontSize = if (isCompact) 10.sp else 12.sp),
          color = onAccent,
          maxLines = 1,
        )
      }
    } else {
      val shown = favorites.take(4)
      Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.weight(1f)) {
          FavCell(shown.getOrNull(0)?.coverUrl, Modifier.weight(1f).fillMaxHeight())
          Spacer(modifier = Modifier.width(2.dp).fillMaxHeight().background(Color.Black))
          FavCell(shown.getOrNull(1)?.coverUrl ?: shown.getOrNull(0)?.coverUrl, Modifier.weight(1f).fillMaxHeight())
        }
        Spacer(modifier = Modifier.height(2.dp).fillMaxWidth().background(Color.Black))
        Row(modifier = Modifier.weight(1f)) {
          FavCell(shown.getOrNull(2)?.coverUrl ?: shown.getOrNull(0)?.coverUrl, Modifier.weight(1f).fillMaxHeight())
          Spacer(modifier = Modifier.width(2.dp).fillMaxHeight().background(Color.Black))
          FavCell(shown.getOrNull(3)?.coverUrl ?: shown.getOrNull(1)?.coverUrl ?: shown.getOrNull(0)?.coverUrl, Modifier.weight(1f).fillMaxHeight())
        }
      }
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)))),
      )
      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(horizontal = 10.dp, vertical = 8.dp),
      ) {
        Text(
          text = "favorites",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal, fontSize = 16.sp),
          color = Color.White,
          maxLines = 1,
        )
        Text(
          text = "${favorites.size} saved",
          style = MaterialTheme.typography.labelSmall,
          color = Color.White.copy(alpha = 0.78f),
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun FavCell(url: String?, modifier: Modifier = Modifier) {
  if (!url.isNullOrBlank()) {
    AsyncImage(
      model = url,
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
  } else {
    Box(modifier = modifier.background(Color.Black.copy(alpha = 0.3f)))
  }
}

/**
 * Live daily airing agenda ticker showing up to 3 upcoming simulcast slots.
 */
@Composable
internal fun TodayAiringAgendaTile(
  slots: List<AiringScheduleDto>,
  titleLanguage: MetroTitleLanguage,
  accent: Color,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val fmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
  val nowSec = System.currentTimeMillis() / 1000L
  val upcoming = slots.filter { it.airingAt > nowSec && it.media != null }.take(3)

  MetroTile(
    backgroundColor = tokens.tileSurface,
    onClick = onClick,
    onLongClick = onLongClick,
    modifier = modifier,
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val tileH = maxHeight
      val isCompact = maxWidth < 130.dp
      if (isCompact) {
        Column(
          modifier = Modifier.fillMaxSize(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = "${upcoming.size}",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Light),
            color = accent,
          )
          Text(
            text = "today",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = tokens.subtleText,
          )
        }
      } else {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "TODAY'S AIRING",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp),
            color = accent,
            maxLines = 1,
          )
          if (upcoming.isEmpty()) {
            Text(
              text = "tap to view daily simulcast schedule",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.subtleText,
              maxLines = 2,
            )
          } else {
            val rowLimit = if (tileH < 130.dp) 2 else 3
            upcoming.take(rowLimit).forEach { slot ->
              val m = slot.media ?: return@forEach
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = m.displayTitle(titleLanguage),
                  style = MaterialTheme.typography.bodyMedium,
                  color = tokens.primaryText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "${fmt.format(Date(slot.airingAt * 1000L))}  ·  E${slot.episode}",
                  style = MaterialTheme.typography.labelSmall,
                  color = accent,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }
  }
}

/**
 * Editorial full-bleed spotlight hero card highlighting a single top title with score & format.
 */
@Composable
internal fun FeaturedSpotlightTile(
  media: MediaDto?,
  titleLanguage: MetroTitleLanguage,
  accent: Color,
  onAccent: Color,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  MetroTile(
    backgroundColor = accent,
    onClick = onClick,
    onLongClick = onLongClick,
    modifier = modifier,
  ) {
    if (media != null) {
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
              listOf(Color.Black.copy(alpha = 0.12f), Color.Black.copy(alpha = 0.88f)),
            ),
          ),
      )
      val meta = buildList {
        add("SPOTLIGHT")
        media.averageScore?.let { add("$it%") }
        formatEnumLabel(media.format).takeIf { it.isNotEmpty() }?.let { add(it) }
      }.joinToString("  ·  ")

      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = meta,
          style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontSize = 10.sp),
          color = accent,
          maxLines = 1,
        )
        Text(
          text = media.displayTitle(titleLanguage),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    } else {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(12.dp),
        contentAlignment = Alignment.BottomStart,
      ) {
        Text(
          text = "spotlight",
          style = MaterialTheme.typography.titleMedium,
          color = onAccent,
        )
      }
    }
  }
}
