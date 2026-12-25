package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MetroUserPrefs
import com.example.data.model.StreamingService
import com.example.ui.AccountUiState
import com.example.ui.LocalMetroFeedback
import com.example.ui.components.AnilistMetroBrandMark
import com.example.ui.components.MetroButton
import com.example.ui.components.MetroTile
import com.example.ui.components.MetroTurnstileItem
import com.example.ui.components.StreamingServiceToggleRow
import com.example.ui.theme.MetroAccent
import com.example.ui.theme.MetroTheme
import com.example.ui.theme.contrastContentColor
import kotlinx.coroutines.launch

/**
 * Authentic Windows Phone 7 / 8 OOBE-style Metro onboarding:
 * Pure #000000 / #FFFFFF canvas, single accent color or Monet dynamic color, razor-sharp typography.
 * Step 1: welcome -> Step 2: theme & accent -> Step 3: streaming services -> Step 4: guest or AniList username.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
  prefs: MetroUserPrefs,
  accountState: AccountUiState,
  onDarkThemeChange: (Boolean) -> Unit,
  onUseMonetThemeChange: (Boolean) -> Unit = {},
  onMonetAmoledBlackChange: (Boolean) -> Unit = {},
  onAccentChange: (MetroAccent) -> Unit,
  onToggleStreamingService: (StreamingService) -> Unit = {},
  onSelectAllStreamingServices: () -> Unit = {},
  onSelectFreeStreamingServices: () -> Unit = {},
  onClearStreamingServices: () -> Unit = {},
  onConnectUsername: (String) -> Unit,
  resolvedClientId: String = "",
  onLaunchOAuthSignIn: (String) -> Unit = {},
  onFinish: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val pagerState = rememberPagerState(pageCount = { 4 })
  val scope = rememberCoroutineScope()
  var usernameInput by remember { mutableStateOf(prefs.anilistUsername) }
  val monetSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(tokens.background)
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars)
      .testTag("onboarding_screen"),
  ) {
    // Minimal WP7 top app header + flat 4-step indicator
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        AnilistMetroBrandMark(size = 24.dp)
        Text(
          text = "ANILIST METRO",
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.6.sp,
          ),
          color = tokens.primaryText,
        )
      }
      Text(
        text = "${pagerState.currentPage + 1} / 4",
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
        color = tokens.subtleText,
      )
    }

    HorizontalPager(
      state = pagerState,
      modifier = Modifier.weight(1f),
    ) { page ->
      when (page) {
        0 -> {
          // Step 1: Welcome
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            MetroTurnstileItem(index = 0) {
              Column(modifier = Modifier.padding(top = 20.dp)) {
                AnilistMetroBrandMark(size = 76.dp)
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                  text = "welcome",
                  style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 58.sp,
                    lineHeight = 62.sp,
                    fontWeight = FontWeight.Light,
                  ),
                  color = tokens.primaryText,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text = "anime and manga, stripped down to what matters.",
                  style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Light),
                  color = tokens.subtleText,
                )
              }
            }

            // Signature crisp 4-tile Windows Phone emblem using the live accent color
            MetroTurnstileItem(index = 1) {
              Column(
                modifier = Modifier.padding(vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  MetroTile(
                    backgroundColor = tokens.accent,
                    onClick = {},
                    modifier = Modifier.size(92.dp),
                  ) {
                    Text(
                      text = "start",
                      style = MaterialTheme.typography.bodyMedium,
                      color = tokens.onAccent,
                      modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    )
                  }
                  MetroTile(
                    backgroundColor = tokens.tileSurface,
                    onClick = {},
                    modifier = Modifier.size(92.dp),
                  ) {
                    Text(
                      text = "season",
                      style = MaterialTheme.typography.bodyMedium,
                      color = tokens.primaryText,
                      modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    )
                  }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  MetroTile(
                    backgroundColor = tokens.tileSurface,
                    onClick = {},
                    modifier = Modifier.size(92.dp),
                  ) {
                    Text(
                      text = "library",
                      style = MaterialTheme.typography.bodyMedium,
                      color = tokens.primaryText,
                      modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    )
                  }
                  MetroTile(
                    backgroundColor = tokens.accent,
                    onClick = {},
                    modifier = Modifier.size(92.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.PlayArrow,
                      contentDescription = null,
                      tint = tokens.onAccent,
                      modifier = Modifier
                        .size(34.dp)
                        .align(Alignment.Center),
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))
          }
        }

        1 -> {
          // Step 2: Live Theme, Monet dynamic color & Accent picker (repaints entire screen instantly!)
          Column(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
          ) {
            Column {
              Text(
                text = "theme",
                style = MaterialTheme.typography.displayLarge.copy(
                  fontSize = 54.sp,
                  lineHeight = 58.sp,
                  fontWeight = FontWeight.Light,
                ),
                color = tokens.primaryText,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "pick a background, wallpaper-matched Monet colors, or your single accent.",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Light),
                color = tokens.subtleText,
              )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
              Text(
                text = "dark",
                style = MaterialTheme.typography.headlineMedium.copy(
                  fontWeight = if (prefs.darkTheme) FontWeight.SemiBold else FontWeight.Light,
                ),
                color = if (prefs.darkTheme) tokens.accent else tokens.mutedText,
                modifier = Modifier
                  .clickable {
                    feedback.tileTap()
                    onDarkThemeChange(true)
                  }
                  .padding(vertical = 4.dp)
                  .testTag("onboarding_dark"),
              )
              Text(
                text = "light",
                style = MaterialTheme.typography.headlineMedium.copy(
                  fontWeight = if (!prefs.darkTheme) FontWeight.SemiBold else FontWeight.Light,
                ),
                color = if (!prefs.darkTheme) tokens.accent else tokens.mutedText,
                modifier = Modifier
                  .clickable {
                    feedback.tileTap()
                    onDarkThemeChange(false)
                  }
                  .padding(vertical = 4.dp)
                  .testTag("onboarding_light"),
              )
            }

            // Monet dynamic color toggle (Android 12+)
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .background(tokens.tileSurface, RectangleShape)
                .clickable(enabled = monetSupported) {
                  val next = !prefs.useMonetTheme
                  feedback.toggle(next)
                  onUseMonetThemeChange(next)
                }
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("onboarding_monet_row"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = if (prefs.useMonetTheme && monetSupported) tokens.accent else tokens.primaryText,
                    modifier = Modifier.size(20.dp),
                  )
                  Column {
                    Text(
                      text = "Monet dynamic color",
                      style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (prefs.useMonetTheme && monetSupported) FontWeight.SemiBold else FontWeight.Normal,
                      ),
                      color = if (prefs.useMonetTheme && monetSupported) tokens.accent else tokens.primaryText,
                    )
                    Text(
                      text = if (monetSupported) {
                        "match accent and surfaces to your wallpaper"
                      } else {
                        "requires Android 12 or newer"
                      },
                      style = MaterialTheme.typography.labelSmall,
                      color = tokens.subtleText,
                    )
                  }
                }
                Switch(
                  checked = prefs.useMonetTheme && monetSupported,
                  enabled = monetSupported,
                  onCheckedChange = {
                    feedback.toggle(it)
                    onUseMonetThemeChange(it)
                  },
                  colors = SwitchDefaults.colors(
                    checkedThumbColor = tokens.onAccent,
                    checkedTrackColor = tokens.accent,
                    uncheckedTrackColor = tokens.background,
                    uncheckedThumbColor = tokens.primaryText,
                    uncheckedBorderColor = tokens.primaryText,
                  ),
                )
              }

              AnimatedVisibility(visible = monetSupported && prefs.useMonetTheme && prefs.darkTheme) {
                Column {
                  HorizontalDivider(
                    color = tokens.divider,
                    modifier = Modifier.padding(vertical = 8.dp),
                  )
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable {
                        val next = !prefs.monetAmoledBlack
                        feedback.toggle(next)
                        onMonetAmoledBlackChange(next)
                      }
                      .testTag("onboarding_monet_amoled_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                      modifier = Modifier.weight(1f),
                    ) {
                      Icon(
                        imageVector = Icons.Outlined.Contrast,
                        contentDescription = null,
                        tint = if (prefs.monetAmoledBlack) tokens.accent else tokens.primaryText,
                        modifier = Modifier.size(20.dp),
                      )
                      Column {
                        Text(
                          text = "AMOLED black",
                          style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (prefs.monetAmoledBlack) FontWeight.SemiBold else FontWeight.Normal,
                          ),
                          color = if (prefs.monetAmoledBlack) tokens.accent else tokens.primaryText,
                        )
                        Text(
                          text = "true #000000 background with Monet accents",
                          style = MaterialTheme.typography.labelSmall,
                          color = tokens.subtleText,
                        )
                      }
                    }
                    Switch(
                      checked = prefs.monetAmoledBlack,
                      onCheckedChange = {
                        feedback.toggle(it)
                        onMonetAmoledBlackChange(it)
                      },
                      colors = SwitchDefaults.colors(
                        checkedThumbColor = tokens.onAccent,
                        checkedTrackColor = tokens.accent,
                        uncheckedTrackColor = tokens.background,
                        uncheckedThumbColor = tokens.primaryText,
                        uncheckedBorderColor = tokens.primaryText,
                      ),
                    )
                  }
                }
              }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = if (prefs.useMonetTheme && monetSupported) {
                  "monet active (tap a swatch to override)"
                } else {
                  prefs.accent.label.lowercase()
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                color = tokens.accent,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                MetroAccent.entries.forEach { accent ->
                  val selected = accent == prefs.accent && !(prefs.useMonetTheme && monetSupported)
                  Box(
                    modifier = Modifier
                      .size(48.dp)
                      .background(accent.color, RectangleShape)
                      .then(
                        if (selected) Modifier.border(2.dp, tokens.primaryText, RectangleShape) else Modifier,
                      )
                      .clickable {
                        feedback.tileTap()
                        onAccentChange(accent)
                      },
                    contentAlignment = Alignment.Center,
                  ) {
                    if (selected) {
                      Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = accent.label,
                        tint = contrastContentColor(accent.color),
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                }
              }
            }
          }
        }

        2 -> {
          // Step 3: Your Streaming Services (free services enabled by default)
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(top = 12.dp),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "services",
                style = MaterialTheme.typography.displayLarge.copy(
                  fontSize = 54.sp,
                  lineHeight = 58.sp,
                  fontWeight = FontWeight.Light,
                ),
                color = tokens.primaryText,
              )
              Text(
                text = "pick your streaming services. free ad-supported services start on so anime pages highlight where you can watch right away.",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Light),
                color = tokens.subtleText,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${prefs.streamingServices.size} selected",
                  style = MaterialTheme.typography.labelLarge,
                  color = tokens.accent,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                  Text(
                    text = "free",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = tokens.accent,
                    modifier = Modifier
                      .clickable {
                        feedback.tileTap()
                        onSelectFreeStreamingServices()
                      }
                      .padding(horizontal = 6.dp, vertical = 12.dp)
                      .testTag("onboarding_services_free"),
                  )
                  Text(
                    text = "all",
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.primaryText,
                    modifier = Modifier
                      .clickable {
                        feedback.tileTap()
                        onSelectAllStreamingServices()
                      }
                      .padding(horizontal = 6.dp, vertical = 12.dp)
                      .testTag("onboarding_services_all"),
                  )
                  Text(
                    text = "clear",
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.subtleText,
                    modifier = Modifier
                      .clickable {
                        feedback.tileTap()
                        onClearStreamingServices()
                      }
                      .padding(horizontal = 6.dp, vertical = 12.dp)
                      .testTag("onboarding_services_clear"),
                  )
                }
              }
            }

            HorizontalDivider(
              color = tokens.divider,
              thickness = 1.dp,
              modifier = Modifier.padding(horizontal = 16.dp),
            )

            LazyColumn(
              modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("onboarding_services_list"),
              contentPadding = PaddingValues(bottom = 8.dp),
            ) {
              items(StreamingService.entries, key = { it.name }) { service ->
                StreamingServiceToggleRow(
                  service = service,
                  isSelected = service in prefs.streamingServices,
                  onToggle = onToggleStreamingService,
                  tagPrefix = "onboarding_service",
                )
              }
            }
          }
        }

        else -> {
          // Step 4: Account or Guest
          Column(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
          ) {
            Column {
              Text(
                text = "account",
                style = MaterialTheme.typography.displayLarge.copy(
                  fontSize = 54.sp,
                  lineHeight = 58.sp,
                  fontWeight = FontWeight.Light,
                ),
                color = tokens.primaryText,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = if (resolvedClientId.isNotBlank()) {
                  "optional. sign in with AniList for quick - / + episode and chapter tracking, import by username, or start as guest."
                } else {
                  "optional. enter your AniList username to import your lists, or start right away in guest mode."
                },
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Light),
                color = tokens.subtleText,
              )
            }

            if (resolvedClientId.isNotBlank()) {
              MetroButton(
                text = "sign in with anilist",
                onClick = { onLaunchOAuthSignIn(resolvedClientId) },
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("onboarding_oauth_button"),
              )
            }

            OutlinedTextField(
              value = usernameInput,
              onValueChange = { usernameInput = it },
              label = { Text("AniList username") },
              singleLine = true,
              shape = RectangleShape,
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = tokens.accent,
                unfocusedBorderColor = tokens.primaryText.copy(alpha = 0.6f),
                focusedTextColor = tokens.primaryText,
                unfocusedTextColor = tokens.primaryText,
                focusedLabelColor = tokens.accent,
                unfocusedLabelColor = tokens.subtleText,
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_username_input"),
            )

            accountState.error?.let { err ->
              Text(
                text = err,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
              )
            }

            if (usernameInput.isNotBlank()) {
              MetroButton(
                text = if (accountState.isLoading) "importing..." else "import & start",
                onClick = {
                  onConnectUsername(usernameInput)
                  onFinish()
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("onboarding_import_button"),
              )
            }
          }
        }
      }
    }

    // Minimal WP7 bottom command bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 18.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (pagerState.currentPage > 0) {
        Text(
          text = "back",
          style = MaterialTheme.typography.bodyLarge,
          color = tokens.subtleText,
          modifier = Modifier
            .clickable {
              feedback.back()
              scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
            }
            .padding(vertical = 12.dp, horizontal = 4.dp)
            .testTag("onboarding_back_button"),
        )
      } else {
        Text(
          text = "skip",
          style = MaterialTheme.typography.bodyLarge,
          color = tokens.subtleText,
          modifier = Modifier
            .clickable {
              feedback.tileTap()
              onFinish()
            }
            .padding(vertical = 12.dp, horizontal = 4.dp)
            .testTag("onboarding_skip_button"),
        )
      }

      if (pagerState.currentPage < 3) {
        MetroButton(
          text = "next",
          outlined = true,
          onClick = {
            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
          },
          modifier = Modifier
            .width(124.dp)
            .testTag("onboarding_next_button"),
        )
      } else {
        MetroButton(
          text = if (usernameInput.isNotBlank()) "skip import" else "start",
          onClick = {
            feedback.confirm()
            onFinish()
          },
          modifier = Modifier
            .width(136.dp)
            .testTag("onboarding_finish_button"),
        )
      }
    }
  }
}
