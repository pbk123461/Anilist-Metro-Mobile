package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.StreamingService
import com.example.ui.LocalMetroFeedback
import com.example.ui.theme.MetroTheme
import com.example.ui.theme.contrastContentColor

/**
 * Exact AniList Metro brand mark matching the GitHub assets/metro-icon.svg artwork.
 */
@Composable
fun AnilistMetroBrandMark(
  size: Dp = 56.dp,
  modifier: Modifier = Modifier,
) {
  Image(
    painter = painterResource(id = R.drawable.ic_anilist_metro_logo),
    contentDescription = "AniList Metro logo",
    modifier = modifier.size(size),
  )
}

fun StreamingService.platformIcon(): ImageVector = when (this) {
  StreamingService.YOUTUBE -> Icons.Outlined.SmartDisplay
  StreamingService.PLUTO_TV, StreamingService.TUBI -> Icons.Outlined.LiveTv
  StreamingService.APPLE_TV, StreamingService.PRIME_VIDEO, StreamingService.MAX -> Icons.Outlined.Movie
  StreamingService.CRUNCHYROLL, StreamingService.HIDIVE, StreamingService.BILIBILI -> Icons.Outlined.PlayArrow
  StreamingService.NETFLIX, StreamingService.HULU, StreamingService.DISNEY_PLUS -> Icons.Outlined.Tv
}

@Composable
fun StreamingServiceBadge(
  service: StreamingService,
  highlighted: Boolean = false,
  size: Dp = 36.dp,
) {
  val tokens = MetroTheme.tokens
  val contentColor = contrastContentColor(service.brandColor)
  Box(
    modifier = Modifier
      .size(size)
      .background(service.brandColor, RectangleShape)
      .then(
        if (highlighted) {
          Modifier.border(2.dp, tokens.primaryText, RectangleShape)
        } else {
          Modifier
        },
      ),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = service.monogram,
      style = MaterialTheme.typography.labelSmall.copy(
        fontSize = if (size >= 34.dp) 11.sp else 9.sp,
        fontWeight = FontWeight.Bold,
      ),
      color = contentColor,
    )
  }
}

@Composable
fun StreamingServiceToggleRow(
  service: StreamingService,
  isSelected: Boolean,
  onToggle: (StreamingService) -> Unit,
  tagPrefix: String = "streaming_service",
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current

  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clickable {
          feedback.toggle(!isSelected)
          onToggle(service)
        }
        .padding(horizontal = 16.dp, vertical = 10.dp)
        .testTag("${tagPrefix}_${service.name.lowercase()}"),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        StreamingServiceBadge(service = service, highlighted = isSelected, size = 36.dp)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = service.displayName,
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
              ),
              color = if (isSelected) tokens.accent else tokens.primaryText,
            )
            if (service.isFree) {
              Box(
                modifier = Modifier
                  .background(tokens.tileSurfaceAlt, RectangleShape)
                  .border(1.dp, tokens.accent.copy(alpha = 0.55f), RectangleShape)
                  .padding(horizontal = 5.dp, vertical = 1.dp),
              ) {
                Text(
                  text = "FREE",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                  ),
                  color = tokens.accent,
                )
              }
            }
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = service.platformIcon(),
              contentDescription = null,
              tint = tokens.subtleText,
              modifier = Modifier.size(12.dp),
            )
            Text(
              text = when {
                isSelected && service.isFree -> "free tier  ·  in your services"
                isSelected -> "in your services"
                service.isFree -> "free ad-supported streaming"
                else -> "subscription streaming"
              },
              style = MaterialTheme.typography.labelSmall,
              color = tokens.subtleText,
            )
          }
        }
      }
      Switch(
        checked = isSelected,
        onCheckedChange = {
          feedback.toggle(it)
          onToggle(service)
        },
        colors = SwitchDefaults.colors(
          checkedThumbColor = tokens.onAccent,
          checkedTrackColor = tokens.accent,
          uncheckedTrackColor = Color.Transparent,
          uncheckedThumbColor = tokens.primaryText,
          uncheckedBorderColor = tokens.primaryText,
        ),
      )
    }
    HorizontalDivider(
      color = tokens.divider,
      thickness = 1.dp,
      modifier = Modifier.padding(horizontal = 16.dp),
    )
  }
}
