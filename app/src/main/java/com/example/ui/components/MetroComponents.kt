package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AiringScheduleDto
import com.example.data.model.MediaDto
import com.example.data.model.bestCoverUrl
import com.example.data.model.displayTitle
import com.example.data.model.formatEnumLabel
import com.example.ui.LocalMetroFeedback
import com.example.ui.theme.MetroTheme
import com.example.ui.theme.MetroTitleLanguage
import com.example.ui.theme.MetroWallpaper
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun MetroWallpaperBackdrop(
  parallaxFraction: Float = 0f,
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val tokens = MetroTheme.tokens
  val density = LocalDensity.current
  val maxShiftPx = with(density) { 36.dp.toPx() }
  val shiftX = (-parallaxFraction.coerceIn(0f, 4f) * maxShiftPx)

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(tokens.background)
      .clipToBounds(),
  ) {
    val parallaxMod = Modifier
      .fillMaxSize()
      .graphicsLayer {
        scaleX = 1.15f
        scaleY = 1.15f
        translationX = shiftX * 0.4f
      }

    when (tokens.wallpaper) {
      MetroWallpaper.SOLID -> Unit
      MetroWallpaper.ZUNE_DARK -> {
        Image(
          painter = painterResource(id = R.drawable.img_wallpaper_zune_1797996266235),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = parallaxMod.alpha(if (tokens.isDark) 0.42f else 0.10f),
        )
      }
      MetroWallpaper.PRISM_TEAL -> {
        Image(
          painter = painterResource(id = R.drawable.img_wallpaper_prism_1797996266265),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = parallaxMod.alpha(if (tokens.isDark) 0.38f else 0.10f),
        )
      }
      MetroWallpaper.SUNSET_WARM -> {
        Image(
          painter = painterResource(id = R.drawable.img_wallpaper_sunset_1797996267306),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = parallaxMod.alpha(if (tokens.isDark) 0.40f else 0.10f),
        )
      }
      MetroWallpaper.RIBBED -> {
        val lineColor = if (tokens.isDark) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.04f)
        Canvas(modifier = parallaxMod) {
          val step = 16.dp.toPx()
          val total = size.width + size.height
          var x = -size.height
          while (x < total) {
            drawLine(
              color = lineColor,
              start = Offset(x, 0f),
              end = Offset(x + size.height, size.height),
              strokeWidth = 2.dp.toPx(),
            )
            x += step
          }
        }
      }
    }

    content()
  }
}

/**
 * Quiet Windows Phone turnstile entrance for page sections.
 */
@Composable
fun MetroTurnstileItem(
  index: Int,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    delay((index * 35L).coerceAtMost(180L))
    visible = true
  }
  val progress by animateFloatAsState(
    targetValue = if (visible) 1f else 0f,
    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
    label = "turnstile_in",
  )

  Box(
    modifier = modifier.graphicsLayer {
      alpha = progress
      translationX = (1f - progress) * 20.dp.toPx()
      rotationY = (1f - progress) * -8f
      transformOrigin = TransformOrigin(0f, 0.5f)
      cameraDistance = 16f * density
    },
  ) {
    content()
  }
}

/**
 * Pure Windows Phone / Metro UI v4 flat tile.
 * Zero borders, zero bevel highlights, zero shadows — only authentic
 * 3D perspective tilt toward the touch coordinate and crisp flat fill.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MetroTile(
  backgroundColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  borderColor: Color = Color.Transparent,
  onLongClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val feedback = LocalMetroFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  var tileSize by remember { mutableStateOf(IntSize.Zero) }
  var isPressed by remember { mutableStateOf(false) }
  var targetTiltX by remember { mutableFloatStateOf(0f) }
  var targetTiltY by remember { mutableFloatStateOf(0f) }

  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.968f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "metro_tile_scale",
  )
  val tiltX by animateFloatAsState(
    targetValue = if (isPressed) targetTiltX else 0f,
    animationSpec = spring(stiffness = Spring.StiffnessMedium),
    label = "metro_tilt_x",
  )
  val tiltY by animateFloatAsState(
    targetValue = if (isPressed) targetTiltY else 0f,
    animationSpec = spring(stiffness = Spring.StiffnessMedium),
    label = "metro_tilt_y",
  )

  Box(
    modifier = modifier
      .onSizeChanged { tileSize = it }
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
        rotationX = tiltX
        rotationY = tiltY
        cameraDistance = 14f * density
      }
      .pointerInput(Unit) {
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false)
          if (tileSize.width > 0 && tileSize.height > 0) {
            val nx = ((down.position.x / tileSize.width) - 0.5f) * 2f
            val ny = ((down.position.y / tileSize.height) - 0.5f) * 2f
            targetTiltY = (nx * 8.5f).coerceIn(-9f, 9f)
            targetTiltX = (-ny * 8.5f).coerceIn(-9f, 9f)
          }
          isPressed = true
          feedback.tilePressDown()
          waitForUpOrCancellation()
          isPressed = false
        }
      }
      .background(backgroundColor, RectangleShape)
      .then(
        if (borderColor != Color.Transparent) {
          Modifier.border(1.dp, borderColor, RectangleShape)
        } else {
          Modifier
        },
      )
      .clipToBounds()
      .then(
        if (onLongClick != null) {
          Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
              feedback.tileTap()
              onClick()
            },
            onLongClick = {
              feedback.confirm()
              onLongClick()
            },
          )
        } else {
          Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
              feedback.tileTap()
              onClick()
            },
          )
        },
      ),
    content = content,
  )
}

@Composable
fun MetroBadge(
  text: String,
  backgroundColor: Color = MetroTheme.tokens.accent,
  contentColor: Color = MetroTheme.tokens.onAccent,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .background(backgroundColor, RectangleShape)
      .padding(horizontal = 6.dp, vertical = 2.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = contentColor,
      maxLines = 1,
    )
  }
}

/**
 * Clean Windows Phone / Metro UI v4 2x2 Mosaic tile (`data-effect="image-set"`).
 * Uses thin black 2.dp dividers between real posters, zero border, zero pills.
 */
@Composable
fun MetroMosaicLiveTile(
  items: List<MediaDto>,
  title: String,
  subtitle: String,
  accentColor: Color,
  animateLive: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  onLongClick: (() -> Unit)? = null,
) {
  var tick by remember(items.size) { mutableIntStateOf(0) }
  LaunchedEffect(items.size, animateLive) {
    if (animateLive && items.size > 4) {
      while (true) {
        delay(3800L)
        tick = (tick + 1) % items.size
      }
    }
  }

  MetroTile(
    backgroundColor = accentColor,
    onClick = onClick,
    onLongClick = onLongClick,
    modifier = modifier,
  ) {
    if (items.size >= 4) {
      Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.weight(1f)) {
          MosaicCell(items[tick % items.size], Modifier.weight(1f).fillMaxHeight())
          Spacer(modifier = Modifier.width(2.dp).fillMaxHeight().background(Color.Black))
          MosaicCell(items[(tick + 1) % items.size], Modifier.weight(1f).fillMaxHeight())
        }
        Spacer(modifier = Modifier.height(2.dp).fillMaxWidth().background(Color.Black))
        Row(modifier = Modifier.weight(1f)) {
          MosaicCell(items[(tick + 2) % items.size], Modifier.weight(1f).fillMaxHeight())
          Spacer(modifier = Modifier.width(2.dp).fillMaxHeight().background(Color.Black))
          MosaicCell(items[(tick + 3) % items.size], Modifier.weight(1f).fillMaxHeight())
        }
      }
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.85f)),
            ),
          ),
      )
    }

    Column(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
      Text(
        text = title.lowercase(),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal, fontSize = 16.sp),
        color = Color.White,
        maxLines = 1,
      )
      if (subtitle.isNotBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal, letterSpacing = 0.2.sp),
          color = Color.White.copy(alpha = 0.78f),
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun MosaicCell(item: MediaDto, modifier: Modifier = Modifier) {
  AnimatedContent(
    targetState = item.bestCoverUrl(),
    transitionSpec = { fadeIn(tween(700)) togetherWith fadeOut(tween(700)) },
    modifier = modifier,
    label = "mosaic_cell",
  ) { url ->
    AsyncImage(
      model = url,
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
  }
}

/**
 * Pure Windows Phone 8 flipping live tile: flat accent front with crisp thin icon
 * and large light numeral, cleanly flipping to full-bleed cover art on the back.
 */
@Composable
fun MetroFlipLiveTile(
  frontTitle: String,
  frontCount: String?,
  frontIcon: ImageVector,
  accentColor: Color,
  onAccent: Color,
  backItem: MediaDto?,
  titleLanguage: MetroTitleLanguage,
  animateLive: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  flipDelayMs: Long = 5200L,
  onLongClick: (() -> Unit)? = null,
) {
  var showBack by remember { mutableStateOf(false) }
  LaunchedEffect(backItem?.id, animateLive) {
    if (animateLive && backItem != null) {
      while (true) {
        delay(flipDelayMs)
        showBack = !showBack
      }
    } else {
      showBack = false
    }
  }

  val rotation by animateFloatAsState(
    targetValue = if (showBack) 180f else 0f,
    animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
    label = "metro_flip_deg",
  )

  MetroTile(
    backgroundColor = accentColor,
    onClick = onClick,
    onLongClick = onLongClick,
    modifier = modifier.graphicsLayer {
      rotationX = rotation
      cameraDistance = 15f * density
    },
  ) {
    if (rotation <= 90f) {
      Box(modifier = Modifier.fillMaxSize()) {
        if (!frontCount.isNullOrBlank()) {
          Text(
            text = frontCount,
            style = MaterialTheme.typography.displaySmall.copy(
              fontWeight = FontWeight.Light,
              fontSize = 36.sp,
            ),
            color = onAccent,
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
        Icon(
          imageVector = frontIcon,
          contentDescription = frontTitle,
          tint = onAccent,
          modifier = Modifier
            .size(34.dp)
            .align(Alignment.Center)
            .offset(y = (-6).dp),
        )
        Text(
          text = frontTitle.lowercase(),
          style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
          ),
          color = onAccent,
          maxLines = 1,
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        )
      }
    } else {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .graphicsLayer { rotationX = 180f },
      ) {
        AsyncImage(
          model = backItem?.bannerImage ?: backItem?.bestCoverUrl(),
          contentDescription = backItem?.displayTitle(titleLanguage),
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
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
          Text(
            text = backItem?.displayTitle(titleLanguage).orEmpty(),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = frontTitle.lowercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
            color = Color.White.copy(alpha = 0.72f),
          )
        }
      }
    }
  }
}

/**
 * Restrained flat WP7 wide notification strip for the next airing episode.
 */
@Composable
fun MetroAiringCountdownTile(
  nextSlot: AiringScheduleDto?,
  titleLanguage: MetroTitleLanguage,
  accentColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  hasListAnime: Boolean = false,
  onLongClick: (() -> Unit)? = null,
) {
  val tokens = MetroTheme.tokens
  var nowEpochSec by remember { mutableLongStateOf(System.currentTimeMillis() / 1000L) }
  LaunchedEffect(nextSlot?.id) {
    while (true) {
      nowEpochSec = System.currentTimeMillis() / 1000L
      delay(1000L)
    }
  }

  val remaining = nextSlot?.let { (it.airingAt - nowEpochSec).coerceAtLeast(0L) } ?: 0L
  val days = remaining / 86400L
  val hrs = (remaining % 86400L) / 3600L
  val mins = (remaining % 3600L) / 60L
  val secs = remaining % 60L
  val clockStr = when {
    nextSlot == null -> ""
    days > 0L -> "${days}d ${hrs}h ${mins}m"
    else -> String.format("%02d:%02d:%02d", hrs, mins, secs)
  }
  val shortClockStr = when {
    nextSlot == null -> "list"
    days > 0L -> "${days}d ${hrs}h"
    hrs > 0L -> "${hrs}h ${mins}m"
    else -> "${mins}m"
  }
  val emptySubtitle = if (hasListAnime) {
    "No upcoming episodes in your list"
  } else {
    "Add anime to your list to track airing"
  }

  MetroTile(
    backgroundColor = tokens.tileSurface,
    borderColor = accentColor.copy(alpha = 0.8f),
    onClick = onClick,
    onLongClick = onLongClick,
    modifier = modifier,
  ) {
    androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val isCompact = maxWidth < 130.dp
      val isSquare = maxWidth < 240.dp && !isCompact
      val isShortStrip = !isCompact && !isSquare && maxHeight < 120.dp

      nextSlot?.media?.let { m ->
        AsyncImage(
          model = m.bannerImage ?: m.bestCoverUrl(),
          contentDescription = m.displayTitle(titleLanguage),
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxSize()
            .alpha(if (isCompact) 0.4f else 0.34f),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.horizontalGradient(
                colors = listOf(Color.Black.copy(alpha = 0.86f), Color.Black.copy(alpha = 0.56f)),
              ),
            ),
        )
      }

      if (!isCompact) {
        Box(
          modifier = Modifier
            .width(4.dp)
            .fillMaxHeight()
            .background(accentColor)
            .align(Alignment.CenterStart),
        )
      }

      when {
        isCompact -> {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = if (nextSlot != null) "EP ${nextSlot.episode}" else "AIRING",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp,
                fontSize = 10.sp,
              ),
              color = accentColor,
              maxLines = 1,
            )
            Text(
              text = shortClockStr,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = if (nextSlot != null) Color.White else tokens.subtleText,
              maxLines = 1,
            )
          }
        }

        isSquare -> {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = if (nextSlot != null) "UP NEXT · EP ${nextSlot.episode}" else "MY LIST AIRING",
              style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
              color = accentColor,
              maxLines = 1,
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              if (clockStr.isNotEmpty()) {
                Text(
                  text = clockStr,
                  style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Light,
                    letterSpacing = 0.6.sp,
                  ),
                  color = Color.White,
                  maxLines = 1,
                )
              }
              Text(
                text = nextSlot?.media?.displayTitle(titleLanguage) ?: emptySubtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                  fontWeight = if (nextSlot != null) FontWeight.SemiBold else FontWeight.Normal,
                ),
                color = if (nextSlot != null) Color.White.copy(alpha = 0.92f) else tokens.subtleText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        isShortStrip -> {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = if (nextSlot != null) "UP NEXT  ·  EP ${nextSlot.episode}" else "MY LIST AIRING",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp),
                color = accentColor,
                maxLines = 1,
              )
              Text(
                text = nextSlot?.media?.displayTitle(titleLanguage) ?: emptySubtitle,
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = if (nextSlot != null) FontWeight.SemiBold else FontWeight.Normal,
                ),
                color = if (nextSlot != null) Color.White else tokens.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            if (clockStr.isNotEmpty()) {
              Spacer(modifier = Modifier.width(12.dp))
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = clockStr,
                  style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Light,
                    letterSpacing = 0.8.sp,
                  ),
                  color = Color.White,
                  maxLines = 1,
                )
                Text(
                  text = "AIRING IN",
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                  color = Color.White.copy(alpha = 0.65f),
                )
              }
            }
          }
        }

        else -> {
          val isLarge = maxHeight >= 210.dp
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = if (isLarge) Arrangement.SpaceBetween else Arrangement.Center,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = if (nextSlot != null) "UP NEXT  ·  EP ${nextSlot.episode}" else "MY LIST AIRING",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                color = accentColor,
                maxLines = 1,
              )
              if (nextSlot != null) {
                Text(
                  text = "AIRING IN",
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.0.sp),
                  color = Color.White.copy(alpha = 0.65f),
                )
              }
            }
            if (!isLarge) Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.Bottom,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = nextSlot?.media?.displayTitle(titleLanguage) ?: emptySubtitle,
                style = (if (isLarge) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge)
                  .copy(fontWeight = if (nextSlot != null) FontWeight.SemiBold else FontWeight.Normal),
                color = if (nextSlot != null) Color.White else tokens.primaryText,
                maxLines = if (isLarge) 2 else 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              if (clockStr.isNotEmpty()) {
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                  text = clockStr,
                  style = (if (isLarge) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineMedium)
                    .copy(
                      fontWeight = FontWeight.Light,
                      letterSpacing = 1.0.sp,
                    ),
                  color = Color.White,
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
fun MetroLiveImageTile(
  items: List<MediaDto>,
  title: String,
  subtitle: String,
  fallbackColor: Color,
  onFallback: Color,
  titleLanguage: MetroTitleLanguage,
  animateLive: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  cycleDelayMs: Long = 4600L,
  icon: ImageVector? = null,
  onLongClick: (() -> Unit)? = null,
) {
  var index by remember(items.size) { mutableIntStateOf(0) }
  LaunchedEffect(items.size, animateLive) {
    if (animateLive && items.size > 1) {
      while (true) {
        delay(cycleDelayMs)
        index = (index + 1) % items.size
      }
    }
  }
  val activeItem = items.getOrNull(index)

  MetroTile(
    backgroundColor = fallbackColor,
    onClick = onClick,
    onLongClick = onLongClick,
    modifier = modifier,
  ) {
    if (activeItem != null) {
      AnimatedContent(
        targetState = activeItem,
        transitionSpec = {
          (fadeIn(tween(520)) + slideInVertically(tween(520)) { it / 4 }) togetherWith
            (fadeOut(tween(520)) + slideOutVertically(tween(520)) { -it / 4 })
        },
        label = "live_tile_cycle",
      ) { item ->
        Box(modifier = Modifier.fillMaxSize()) {
          AsyncImage(
            model = item.bannerImage ?: item.bestCoverUrl(),
            contentDescription = item.displayTitle(titleLanguage),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.86f)),
                ),
              ),
          )
        }
      }
    } else if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = onFallback,
        modifier = Modifier
          .size(34.dp)
          .align(Alignment.Center),
      )
    }

    Column(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
      Text(
        text = activeItem?.displayTitle(titleLanguage) ?: title.lowercase(),
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.Normal,
          fontSize = 18.sp,
        ),
        color = if (activeItem != null) Color.White else onFallback,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = if (activeItem != null) title.lowercase() else subtitle.lowercase(),
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = FontWeight.Normal,
          letterSpacing = 0.3.sp,
        ),
        color = if (activeItem != null) Color.White.copy(alpha = 0.78f) else onFallback.copy(alpha = 0.8f),
        maxLines = 1,
      )
    }
  }
}

/**
 * Clean, sharp, zero-border anime/manga poster tile.
 * No floating badges, no clutter — just edge-to-edge photography + crisp caption.
 */
@Composable
fun MetroMediaPosterTile(
  media: MediaDto,
  titleLanguage: MetroTitleLanguage,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  aspectRatio: Float = 0.68f,
  rankBadge: Int? = null,
) {
  val tokens = MetroTheme.tokens
  val metaLine = buildList {
    media.averageScore?.let { add("$it%") }
    formatEnumLabel(media.format).takeIf { it.isNotEmpty() }?.let { add(it) }
    if (rankBadge != null) add("#$rankBadge")
  }.joinToString("  ·  ")

  MetroTile(
    backgroundColor = tokens.tileSurface,
    onClick = onClick,
    modifier = modifier.aspectRatio(aspectRatio),
  ) {
    AsyncImage(
      model = media.bestCoverUrl(),
      contentDescription = media.displayTitle(titleLanguage),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight(0.42f)
        .align(Alignment.BottomCenter)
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
        .padding(horizontal = 8.dp, vertical = 7.dp),
    ) {
      Text(
        text = media.displayTitle(titleLanguage),
        style = MaterialTheme.typography.bodySmall.copy(
          fontWeight = FontWeight.Medium,
          fontSize = 12.sp,
          lineHeight = 14.sp,
        ),
        color = Color.White,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      if (metaLine.isNotEmpty()) {
        Text(
          text = metaLine,
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Normal,
            fontSize = 10.sp,
            letterSpacing = 0.1.sp,
          ),
          color = Color.White.copy(alpha = 0.70f),
          maxLines = 1,
        )
      }
    }
  }
}

/**
 * Pure Windows Phone 7 / Zune Pivot header:
 * Small tracked ALL-CAPS app title on top, huge thin lowercase pivot row below.
 * Pure typographic contrast (active = primaryText, inactive = mutedText).
 * No dots, no underline bars, no ghost watermarks.
 */
@Composable
fun MetroPivotHeader(
  kicker: String,
  title: String,
  pivots: List<String>,
  selectedPivotIndex: Int,
  onPivotSelected: (Int) -> Unit,
  modifier: Modifier = Modifier,
  parallaxFraction: Float = 0f,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(top = 12.dp),
  ) {
    Text(
      text = kicker.uppercase(),
      style = MaterialTheme.typography.labelMedium.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 1.4.sp,
      ),
      color = tokens.primaryText,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier
        .padding(horizontal = 16.dp),
    )

    if (pivots.isEmpty()) {
      Text(
        text = title.lowercase(),
        style = MaterialTheme.typography.displayLarge.copy(
          fontSize = 48.sp,
          lineHeight = 54.sp,
          fontWeight = FontWeight.Light,
        ),
        color = tokens.primaryText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
          .padding(horizontal = 16.dp, vertical = 2.dp),
      )
    } else {
      val listState = rememberLazyListState()
      LaunchedEffect(selectedPivotIndex) {
        if (selectedPivotIndex in pivots.indices) {
          listState.animateScrollToItem(selectedPivotIndex)
        }
      }
      LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(22.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        itemsIndexed(pivots) { index, label ->
          val active = index == selectedPivotIndex
          Text(
            text = label.lowercase(),
            style = MaterialTheme.typography.displayMedium.copy(
              fontSize = 42.sp,
              lineHeight = 50.sp,
              fontWeight = FontWeight.Light,
              letterSpacing = (-1.0).sp,
            ),
            color = if (active) tokens.primaryText else tokens.mutedText,
            modifier = Modifier
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
              ) {
                if (index != selectedPivotIndex) feedback.pivotSwitch()
                onPivotSelected(index)
              }
              .padding(top = 0.dp, bottom = 8.dp),
          )
        }
      }
    }
  }
}

@Composable
fun MetroSectionHeader(
  title: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title.lowercase(),
      style = MaterialTheme.typography.headlineMedium.copy(
        fontSize = 21.sp,
        fontWeight = FontWeight.Light,
      ),
      color = tokens.primaryText,
    )
    if (actionLabel != null && onAction != null) {
      val feedback = LocalMetroFeedback.current
      Text(
        text = actionLabel.lowercase(),
        style = MaterialTheme.typography.bodyMedium,
        color = tokens.accent,
        modifier = Modifier
          .clickable {
            feedback.pivotSwitch()
            onAction()
          }
          .padding(horizontal = 4.dp, vertical = 8.dp),
      )
    }
  }
}

/**
 * Iconic Windows Phone horizontal 5-dot chasing progress indicator.
 */
@Composable
fun MetroLoadingDots(
  modifier: Modifier = Modifier,
  label: String = "loading...",
) {
  val tokens = MetroTheme.tokens
  val infinite = rememberInfiniteTransition(label = "metro_dots")
  val progress by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1550, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "dots_progress",
  )

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(vertical = 44.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      repeat(5) { idx ->
        val phase = (progress - idx * 0.09f + 1f) % 1f
        val alpha = when {
          phase < 0.25f -> phase / 0.25f
          phase < 0.55f -> 1f
          phase < 0.8f -> 1f - (phase - 0.55f) / 0.25f
          else -> 0.16f
        }
        Box(
          modifier = Modifier
            .size(6.dp)
            .alpha(alpha.coerceIn(0.14f, 1f))
            .background(tokens.accent, RectangleShape),
        )
      }
    }
    Text(
      text = label.lowercase(),
      style = MaterialTheme.typography.bodySmall,
      color = tokens.subtleText,
    )
  }
}

@Composable
fun MetroErrorPanel(
  message: String,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 20.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      text = "couldn't load",
      style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
      color = tokens.primaryText,
    )
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = tokens.subtleText,
    )
    MetroButton(
      text = "try again",
      icon = Icons.Outlined.Refresh,
      outlined = true,
      onClick = onRetry,
    )
  }
}

@Composable
fun MetroEmptyPanel(
  title: String,
  message: String,
  icon: ImageVector,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 24.dp),
    horizontalAlignment = Alignment.Start,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = title,
      tint = tokens.mutedText,
      modifier = Modifier.size(32.dp),
    )
    Text(
      text = title.lowercase(),
      style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
      color = tokens.primaryText,
    )
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = tokens.subtleText,
    )
    if (actionLabel != null && onAction != null) {
      Spacer(modifier = Modifier.height(6.dp))
      MetroButton(text = actionLabel, outlined = true, onClick = onAction)
    }
  }
}

/**
 * Authentic Windows Phone flat button: 2.dp crisp outline or solid accent fill.
 */
@Composable
fun MetroButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  outlined: Boolean = false,
  backgroundColor: Color? = null,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val bg = backgroundColor ?: if (outlined) Color.Transparent else tokens.accent
  val fg = if (outlined) tokens.primaryText else tokens.onAccent
  val border = if (outlined) tokens.primaryText else Color.Transparent

  Row(
    modifier = modifier
      .height(48.dp)
      .background(bg, RectangleShape)
      .border(if (outlined) 2.dp else 0.dp, border, RectangleShape)
      .clickable {
        feedback.tileTap()
        onClick()
      }
      .padding(horizontal = 20.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
    }
    Text(
      text = text.lowercase(),
      style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
      color = fg,
      maxLines = 1,
    )
  }
}

@Composable
fun MetroFilterChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  Box(
    modifier = modifier
      .height(48.dp)
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
      ) {
        feedback.tileTap()
        onClick()
      }
      .padding(horizontal = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label.lowercase(),
      style = MaterialTheme.typography.bodyLarge.copy(
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Light,
      ),
      color = if (selected) tokens.accent else tokens.subtleText,
      maxLines = 1,
    )
  }
}

data class MetroNavItem(
  val route: String,
  val label: String,
  val icon: ImageVector,
  val avatarUrl: String? = null,
)

data class MetroDrawerAction(
  val label: String,
  val subtitle: String,
  val icon: ImageVector,
  val onClick: () -> Unit,
)

/**
 * Authentic Windows Phone 7/8 monochrome `#1F1F1F` Application Bar.
 * Thin white circle-outlined icons, zero filled colored pills,
 * labels slide smoothly into view when `...` is tapped!
 */
@Composable
fun MetroBottomAppBar(
  items: List<MetroNavItem>,
  currentRoute: String,
  onSelect: (String) -> Unit,
  drawerActions: List<MetroDrawerAction> = emptyList(),
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  var expanded by remember { mutableStateOf(false) }

  BackHandler(enabled = expanded) {
    feedback.back()
    expanded = false
  }

  Surface(
    color = tokens.appBarBackground,
    tonalElevation = 0.dp,
    shape = RectangleShape,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(if (expanded) 70.dp else 60.dp)
          .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        items.forEach { item ->
          val selected = currentRoute == item.route
          val fg = if (selected) tokens.accent else tokens.primaryText
          val interactionSource = remember { MutableInteractionSource() }
          val pressed by interactionSource.collectIsPressedAsState()
          var bounceTrigger by remember { mutableIntStateOf(0) }
          val bounceScale = remember { Animatable(1f) }
          LaunchedEffect(bounceTrigger) {
            if (bounceTrigger > 0) {
              bounceScale.snapTo(0.76f)
              bounceScale.animateTo(
                targetValue = 1.12f,
                animationSpec = tween(durationMillis = 105, easing = FastOutSlowInEasing),
              )
              bounceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                  dampingRatio = Spring.DampingRatioMediumBouncy,
                  stiffness = Spring.StiffnessMedium,
                ),
              )
            }
          }
          val pressScale by animateFloatAsState(
            targetValue = if (pressed) 0.80f else 1f,
            animationSpec = spring(
              dampingRatio = Spring.DampingRatioMediumBouncy,
              stiffness = Spring.StiffnessHigh,
            ),
            label = "nav_icon_press_scale",
          )
          val liftY by animateFloatAsState(
            targetValue = if (pressed) 2.5f else if (selected) -1.5f else 0f,
            animationSpec = spring(
              dampingRatio = Spring.DampingRatioMediumBouncy,
              stiffness = Spring.StiffnessMedium,
            ),
            label = "nav_icon_lift",
          )

          Column(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight()
              .clickable(
                interactionSource = interactionSource,
                indication = null,
              ) {
                expanded = false
                bounceTrigger++
                if (!selected) feedback.pivotSwitch()
                onSelect(item.route)
              },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .graphicsLayer {
                  val s = pressScale * bounceScale.value
                  scaleX = s
                  scaleY = s
                  translationY = liftY * density
                }
                .border(width = if (selected) 2.dp else 1.5.dp, color = fg, shape = CircleShape)
                .padding(if (!item.avatarUrl.isNullOrBlank()) 2.dp else 0.dp),
              contentAlignment = Alignment.Center,
            ) {
              if (!item.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                  model = item.avatarUrl,
                  contentDescription = item.label,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                )
              } else {
                Icon(
                  imageVector = item.icon,
                  contentDescription = item.label,
                  tint = fg,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
            AnimatedVisibility(visible = expanded) {
              Text(
                text = item.label.lowercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Normal,
                  fontSize = 10.sp,
                  letterSpacing = 0.2.sp,
                ),
                color = fg,
                maxLines = 1,
                modifier = Modifier.padding(top = 3.dp),
              )
            }
          }
        }

        if (drawerActions.isNotEmpty()) {
          val moreInteraction = remember { MutableInteractionSource() }
          val morePressed by moreInteraction.collectIsPressedAsState()
          var moreBounceTrigger by remember { mutableIntStateOf(0) }
          val moreBounceScale = remember { Animatable(1f) }
          LaunchedEffect(moreBounceTrigger) {
            if (moreBounceTrigger > 0) {
              moreBounceScale.snapTo(0.75f)
              moreBounceScale.animateTo(
                targetValue = 1.15f,
                animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
              )
              moreBounceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                  dampingRatio = Spring.DampingRatioMediumBouncy,
                  stiffness = Spring.StiffnessMedium,
                ),
              )
            }
          }
          val morePressScale by animateFloatAsState(
            targetValue = if (morePressed) 0.78f else 1f,
            animationSpec = spring(
              dampingRatio = Spring.DampingRatioMediumBouncy,
              stiffness = Spring.StiffnessHigh,
            ),
            label = "nav_more_press_scale",
          )
          Column(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight()
              .clickable(
                interactionSource = moreInteraction,
                indication = null,
              ) {
                moreBounceTrigger++
                feedback.tileTap()
                expanded = !expanded
              },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.MoreHoriz,
              contentDescription = "Expand app bar",
              tint = if (expanded) tokens.accent else tokens.primaryText,
              modifier = Modifier
                .size(22.dp)
                .graphicsLayer {
                  val s = morePressScale * moreBounceScale.value
                  scaleX = s
                  scaleY = s
                },
            )
            AnimatedVisibility(visible = expanded) {
              Text(
                text = "more",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Normal,
                  fontSize = 10.sp,
                  letterSpacing = 0.2.sp,
                ),
                color = if (expanded) tokens.accent else tokens.primaryText,
                maxLines = 1,
                modifier = Modifier.padding(top = 3.dp),
              )
            }
          }
        }
      }

      AnimatedVisibility(
        visible = expanded && drawerActions.isNotEmpty(),
        enter = expandVertically(tween(220)) + fadeIn(tween(180)),
        exit = shrinkVertically(tween(180)) + fadeOut(tween(140)),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .background(tokens.appBarBackground)
            .padding(start = 24.dp, end = 24.dp, bottom = 14.dp),
        ) {
          drawerActions.forEach { action ->
            Text(
              text = action.label.lowercase(),
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Normal),
              color = tokens.primaryText,
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  feedback.openHub()
                  expanded = false
                  action.onClick()
                }
                .padding(vertical = 11.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun MetroNavigationRail(
  items: List<MetroNavItem>,
  currentRoute: String,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current

  Column(
    modifier = modifier
      .width(80.dp)
      .fillMaxHeight()
      .background(tokens.appBarBackground)
      .padding(vertical = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    items.forEach { item ->
      val selected = currentRoute == item.route
      val fg = if (selected) tokens.accent else tokens.primaryText
      val interactionSource = remember { MutableInteractionSource() }
      val pressed by interactionSource.collectIsPressedAsState()
      var bounceTrigger by remember { mutableIntStateOf(0) }
      val bounceScale = remember { Animatable(1f) }
      LaunchedEffect(bounceTrigger) {
        if (bounceTrigger > 0) {
          bounceScale.snapTo(0.76f)
          bounceScale.animateTo(
            targetValue = 1.12f,
            animationSpec = tween(durationMillis = 105, easing = FastOutSlowInEasing),
          )
          bounceScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
              dampingRatio = Spring.DampingRatioMediumBouncy,
              stiffness = Spring.StiffnessMedium,
            ),
          )
        }
      }
      val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.80f else 1f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessHigh,
        ),
        label = "rail_icon_press_scale",
      )

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clickable(
            interactionSource = interactionSource,
            indication = null,
          ) {
            bounceTrigger++
            if (!selected) feedback.pivotSwitch()
            onSelect(item.route)
          }
          .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .graphicsLayer {
              val s = pressScale * bounceScale.value
              scaleX = s
              scaleY = s
            }
            .border(width = if (selected) 2.dp else 1.5.dp, color = fg, shape = CircleShape)
            .padding(if (!item.avatarUrl.isNullOrBlank()) 2.dp else 0.dp),
          contentAlignment = Alignment.Center,
        ) {
          if (!item.avatarUrl.isNullOrBlank()) {
            AsyncImage(
              model = item.avatarUrl,
              contentDescription = item.label,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape),
            )
          } else {
            Icon(
              imageVector = item.icon,
              contentDescription = item.label,
              tint = fg,
              modifier = Modifier.size(19.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = item.label.lowercase(),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
          color = fg,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun MetroToastBanner(
  message: String?,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  AnimatedVisibility(
    visible = message != null,
    enter = slideInVertically { -it } + fadeIn(),
    exit = slideOutVertically { -it } + fadeOut(),
    modifier = modifier,
  ) {
    if (message != null) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(tokens.accent, RectangleShape)
          .clickable(onClick = onDismiss)
          .padding(horizontal = 20.dp, vertical = 14.dp),
      ) {
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
          color = tokens.onAccent,
        )
      }
    }
  }
}

fun parseHexColor(hex: String?): Color? {
  if (hex.isNullOrBlank()) return null
  return runCatching {
    Color(android.graphics.Color.parseColor(hex))
  }.getOrNull()
}
