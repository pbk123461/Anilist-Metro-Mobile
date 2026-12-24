package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.ui.LocalMetroFeedback
import com.example.ui.theme.MetroTheme
import kotlin.math.roundToInt

/**
 * Fullscreen Metro-styled image viewer with pinch-to-zoom, pan, and double-tap zoom.
 */
@Composable
fun FullscreenImageDialog(
  imageUrl: String,
  label: String,
  title: String,
  onDismiss: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  var scale by remember(imageUrl) { mutableFloatStateOf(1f) }
  var offset by remember(imageUrl) { mutableStateOf(Offset.Zero) }
  var containerSize by remember { mutableStateOf(IntSize.Zero) }
  var isLoading by remember(imageUrl) { mutableStateOf(true) }
  var isError by remember(imageUrl) { mutableStateOf(false) }

  fun clampOffset(candidate: Offset, currentScale: Float): Offset {
    if (currentScale <= 1f || containerSize == IntSize.Zero) return Offset.Zero
    val maxX = (containerSize.width * (currentScale - 1f)) / 2f
    val maxY = (containerSize.height * (currentScale - 1f)) / 2f
    return Offset(
      x = candidate.x.coerceIn(-maxX, maxX),
      y = candidate.y.coerceIn(-maxY, maxY),
    )
  }

  Dialog(
    onDismissRequest = {
      feedback.back()
      onDismiss()
    },
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      decorFitsSystemWindows = false,
    ),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.96f))
        .onSizeChanged { containerSize = it }
        .pointerInput(imageUrl) {
          detectTapGestures(
            onTap = {
              if (scale <= 1.02f) {
                feedback.back()
                onDismiss()
              }
            },
            onDoubleTap = {
              if (scale > 1.05f) {
                scale = 1f
                offset = Offset.Zero
              } else {
                scale = 2.5f
                offset = Offset.Zero
              }
            },
          )
        }
        .pointerInput(imageUrl) {
          detectTransformGestures { _, pan, zoom, _ ->
            val nextScale = (scale * zoom).coerceIn(1f, 4f)
            val nextOffset = if (nextScale > 1f) {
              clampOffset(offset + pan, nextScale)
            } else {
              Offset.Zero
            }
            scale = nextScale
            offset = nextOffset
          }
        }
        .testTag("fullscreen_image_dialog"),
    ) {
      AsyncImage(
        model = imageUrl,
        contentDescription = "$title — $label",
        contentScale = ContentScale.Fit,
        onLoading = {
          isLoading = true
          isError = false
        },
        onSuccess = {
          isLoading = false
          isError = false
        },
        onError = {
          isLoading = false
          isError = true
        },
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 8.dp, vertical = 16.dp)
          .graphicsLayer {
            scaleX = scale
            scaleY = scale
            translationX = offset.x
            translationY = offset.y
          },
      )

      if (isLoading && !isError) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center,
        ) {
          MetroLoadingDots(label = "loading image...")
        }
      }

      if (isError) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "unable to load image",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.72f),
          )
        }
      }

      // Top chrome bar with kicker, title, and close button
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.TopCenter)
          .background(
            Brush.verticalGradient(
              colors = listOf(
                Color.Black.copy(alpha = 0.85f),
                Color.Transparent,
              ),
            ),
          )
          .statusBarsPadding()
          .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier
            .weight(1f)
            .padding(end = 8.dp),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
              letterSpacing = 1.4.sp,
              fontWeight = FontWeight.SemiBold,
            ),
            color = tokens.accent,
            maxLines = 1,
          )
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Normal,
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        IconButton(
          onClick = {
            feedback.back()
            onDismiss()
          },
          modifier = Modifier.testTag("fullscreen_image_close"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Close,
            contentDescription = "Close image viewer",
            tint = Color.White,
            modifier = Modifier.size(24.dp),
          )
        }
      }

      // Bottom hint / zoom reset badge
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .align(Alignment.BottomCenter)
          .background(
            Brush.verticalGradient(
              colors = listOf(
                Color.Transparent,
                Color.Black.copy(alpha = 0.78f),
              ),
            ),
          )
          .navigationBarsPadding()
          .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
      ) {
        AnimatedVisibility(
          visible = scale <= 1.05f,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          Text(
            text = "pinch or double-tap to zoom  ·  tap to close",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.5.sp),
            color = Color.White.copy(alpha = 0.65f),
          )
        }
        AnimatedVisibility(
          visible = scale > 1.05f,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          val zoomLabel = "${(scale * 10f).roundToInt() / 10f}x  ·  reset"
          Box(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .background(Color.Black.copy(alpha = 0.7f), RectangleShape)
              .border(1.dp, tokens.accent.copy(alpha = 0.75f), RectangleShape)
              .clickable {
                scale = 1f
                offset = Offset.Zero
              }
              .padding(horizontal = 14.dp, vertical = 8.dp)
              .testTag("fullscreen_image_reset_zoom"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = zoomLabel,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
              ),
              color = tokens.accent,
            )
          }
        }
      }
    }
  }
}
