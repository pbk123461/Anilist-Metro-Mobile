package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.HapticsMode
import com.example.data.local.MetroUserPrefs
import com.example.data.model.SavedAccount
import com.example.data.model.StreamingService
import com.example.ui.AccountUiState
import com.example.ui.LocalMetroFeedback
import com.example.ui.MetroListScrollHaptics
import com.example.ui.components.MetroButton
import com.example.ui.components.MetroFilterChip
import com.example.ui.components.MetroOfflineWarningBanner
import com.example.ui.components.MetroPivotHeader
import com.example.ui.components.MetroSectionHeader
import com.example.ui.components.StreamingServiceToggleRow
import com.example.ui.theme.MetroAccent
import com.example.ui.theme.MetroTheme
import com.example.ui.theme.MetroTitleLanguage
import com.example.ui.theme.MetroWallpaper
import com.example.ui.theme.contrastContentColor
import kotlinx.coroutines.launch

private const val OAUTH_REDIRECT_URL = "anilistmetro://oauth/callback"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  prefs: MetroUserPrefs,
  accountState: AccountUiState,
  resolvedClientId: String,
  onDarkThemeChange: (Boolean) -> Unit,
  onUseMonetThemeChange: (Boolean) -> Unit = {},
  onMonetAmoledBlackChange: (Boolean) -> Unit = {},
  onAccentChange: (MetroAccent) -> Unit,
  onWallpaperChange: (MetroWallpaper) -> Unit,
  onTitleLanguageChange: (MetroTitleLanguage) -> Unit,
  onSoundChange: (Boolean) -> Unit,
  onHapticsModeChange: (HapticsMode) -> Unit,
  onLiveTilesChange: (Boolean) -> Unit,
  onCompactTilesChange: (Boolean) -> Unit,
  onToggleStreamingService: (StreamingService) -> Unit = {},
  onSelectAllStreamingServices: () -> Unit = {},
  onSelectFreeStreamingServices: () -> Unit = {},
  onClearStreamingServices: () -> Unit = {},
  onSaveClientId: (String) -> Unit,
  onLaunchOAuthSignIn: (String) -> Unit,
  onConnectUsername: (String) -> Unit,
  onConnectToken: (String) -> Unit,
  onUpdateAnilistSettings: (AnilistSettingsUpdate) -> Unit,
  onShowMessage: (String) -> Unit,
  onSyncNow: () -> Unit,
  onSignOut: () -> Unit,
  onSwitchAccount: (SavedAccount) -> Unit = {},
  onRemoveSavedAccount: (String) -> Unit = {},
  onClearLibrary: () -> Unit,
  onReplayOnboarding: () -> Unit = {},
  initialTab: Int = 0,
  onBack: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val tabs = remember { listOf("theme", "account", "anilist", "services", "app") }
  val pagerState = rememberPagerState(
    initialPage = initialTab.coerceIn(0, tabs.lastIndex),
    pageCount = { tabs.size },
  )

  var usernameInput by remember(prefs.anilistUsername) { mutableStateOf(prefs.anilistUsername) }
  var clientIdInput by remember(resolvedClientId) { mutableStateOf(resolvedClientId) }
  var tokenInput by remember { mutableStateOf("") }
  // 0 = OAuth, 1 = Username, 2 = Bearer Token
  var accountMode by remember { mutableIntStateOf(0) }
  var showUpgradeOAuth by remember { mutableStateOf(false) }
  var showAddAnotherAccount by remember { mutableStateOf(false) }
  var activeLegalDialog by remember { mutableStateOf<LegalDialogType?>(null) }

  BackHandler(enabled = pagerState.currentPage > 0) {
    coroutineScope.launch { pagerState.animateScrollToPage(0) }
  }

  Column(modifier = modifier.fillMaxSize()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top,
    ) {
      if (onBack != null) {
        IconButton(
          onClick = {
            feedback.back()
            onBack()
          },
          modifier = Modifier
            .padding(start = 6.dp, top = 22.dp)
            .testTag("settings_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = tokens.primaryText)
        }
      }
      MetroPivotHeader(
        kicker = "SETTINGS",
        title = "settings",
        pivots = tabs,
        selectedPivotIndex = pagerState.currentPage,
        onPivotSelected = { idx ->
          coroutineScope.launch { pagerState.animateScrollToPage(idx) }
        },
        modifier = Modifier.weight(1f),
      )
    }

    HorizontalPager(
      state = pagerState,
      modifier = Modifier
        .fillMaxSize()
        .weight(1f)
        .testTag("settings_pager"),
    ) { page ->
      val listState = rememberLazyListState()
      MetroListScrollHaptics(listState)

      LazyColumn(
        state = listState,
        modifier = Modifier
          .fillMaxSize()
          .testTag("settings_list_${tabs[page]}"),
        contentPadding = PaddingValues(top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        when (page) {
          0 -> {
            // THEME TAB: Background, Accent Color, Wallpaper
            item {
              Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = "background",
                  style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
                  color = tokens.primaryText,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                  Text(
                    text = "dark",
                    style = MaterialTheme.typography.headlineSmall.copy(
                      fontWeight = if (prefs.darkTheme) FontWeight.SemiBold else FontWeight.Light,
                    ),
                    color = if (prefs.darkTheme) tokens.accent else tokens.subtleText,
                    modifier = Modifier
                      .clickable {
                        feedback.pivotSwitch()
                        onDarkThemeChange(true)
                      }
                      .padding(vertical = 8.dp)
                      .testTag("theme_dark_tile"),
                  )
                  Text(
                    text = "light",
                    style = MaterialTheme.typography.headlineSmall.copy(
                      fontWeight = if (!prefs.darkTheme) FontWeight.SemiBold else FontWeight.Light,
                    ),
                    color = if (!prefs.darkTheme) tokens.accent else tokens.subtleText,
                    modifier = Modifier
                      .clickable {
                        feedback.pivotSwitch()
                        onDarkThemeChange(false)
                      }
                      .padding(vertical = 8.dp)
                      .testTag("theme_light_tile"),
                  )
                }
              }
            }

            item {
              val monetSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
              Column(modifier = Modifier.fillMaxWidth()) {
                MetroSectionHeader(title = "monet dynamic color")
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = monetSupported) {
                      val next = !prefs.useMonetTheme
                      feedback.toggle(next)
                      onUseMonetThemeChange(next)
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("settings_monet_toggle"),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(
                    modifier = Modifier
                      .weight(1f)
                      .padding(end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.AutoAwesome,
                      contentDescription = null,
                      tint = if (monetSupported) tokens.accent else tokens.mutedText,
                      modifier = Modifier.size(20.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                      Text(
                        text = "use wallpaper colors",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                        color = if (monetSupported) tokens.primaryText else tokens.mutedText,
                      )
                      Text(
                        text = if (monetSupported) {
                          "Material You palette adapted to your Android wallpaper"
                        } else {
                          "Requires Android 12 or newer"
                        },
                        style = MaterialTheme.typography.bodySmall,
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
                      uncheckedTrackColor = Color.Transparent,
                      uncheckedThumbColor = tokens.primaryText,
                      uncheckedBorderColor = tokens.primaryText,
                    ),
                  )
                }

                AnimatedVisibility(visible = monetSupported && prefs.useMonetTheme) {
                  val amoledEnabled = prefs.darkTheme
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable(enabled = amoledEnabled) {
                        val next = !prefs.monetAmoledBlack
                        feedback.toggle(next)
                        onMonetAmoledBlackChange(next)
                      }
                      .padding(horizontal = 16.dp, vertical = 10.dp)
                      .testTag("settings_monet_amoled_toggle"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Row(
                      modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Outlined.Contrast,
                        contentDescription = null,
                        tint = if (amoledEnabled) tokens.accent else tokens.mutedText,
                        modifier = Modifier.size(20.dp),
                      )
                      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                          text = "amoled black",
                          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                          color = if (amoledEnabled) tokens.primaryText else tokens.mutedText,
                        )
                        Text(
                          text = if (amoledEnabled) {
                            "True #000000 background with Monet wallpaper accents"
                          } else {
                            "Switch to dark background to use AMOLED black"
                          },
                          style = MaterialTheme.typography.bodySmall,
                          color = tokens.subtleText,
                        )
                      }
                    }
                    Switch(
                      checked = prefs.monetAmoledBlack && amoledEnabled,
                      enabled = amoledEnabled,
                      onCheckedChange = {
                        feedback.toggle(it)
                        onMonetAmoledBlackChange(it)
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
                }
              }
            }

            item {
              val monetActive = prefs.useMonetTheme && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
              Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = if (monetActive) {
                    "accent color  ·  monet active"
                  } else {
                    "accent color  ·  ${prefs.accent.label.lowercase()}"
                  },
                  style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
                  color = tokens.primaryText,
                )
                if (monetActive) {
                  Text(
                    text = "Tap any swatch below to switch back to a fixed Metro accent.",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.subtleText,
                  )
                }
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  MetroAccent.entries.forEach { accent ->
                    val selected = accent == prefs.accent
                    Box(
                      modifier = Modifier
                        .size(48.dp)
                        .background(accent.color, RectangleShape)
                        .then(
                          if (selected) Modifier.border(2.dp, tokens.primaryText, RectangleShape) else Modifier,
                        )
                        .clickable {
                          feedback.pivotSwitch()
                          onAccentChange(accent)
                        }
                        .testTag("accent_${accent.name.lowercase()}"),
                      contentAlignment = Alignment.Center,
                    ) {
                      if (selected) {
                        Icon(
                          imageVector = Icons.Outlined.Check,
                          contentDescription = "${accent.label} selected",
                          tint = contrastContentColor(accent.color),
                          modifier = Modifier.size(20.dp),
                        )
                      }
                    }
                  }
                }
              }
            }

            item {
              MetroSectionHeader(title = "wallpaper")
              Column(modifier = Modifier.fillMaxWidth()) {
                MetroWallpaper.entries.forEach { wp ->
                  val selected = wp == prefs.wallpaper
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable {
                        feedback.pivotSwitch()
                        onWallpaperChange(wp)
                      }
                      .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = wp.label.lowercase(),
                        style = MaterialTheme.typography.titleMedium.copy(
                          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Light,
                        ),
                        color = if (selected) tokens.accent else tokens.primaryText,
                      )
                      Text(
                        text = wp.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.subtleText,
                      )
                    }
                    if (selected) {
                      Icon(Icons.Outlined.Check, contentDescription = null, tint = tokens.accent)
                    }
                  }
                }
              }
            }
          }

          1 -> {
            // ACCOUNT TAB: AniList sign-in, sync, and synced AniList preferences
            item {
              MetroSectionHeader(title = "anilist account")
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                if (prefs.anilistUsername.isNotBlank()) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    val avatarUrl = accountState.profile?.avatar?.large ?: accountState.profile?.avatar?.medium
                    if (avatarUrl != null) {
                      AsyncImage(
                        model = avatarUrl,
                        contentDescription = prefs.anilistUsername,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(48.dp),
                      )
                    }
                    Column {
                      Text(
                        text = prefs.anilistUsername,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal),
                        color = tokens.primaryText,
                      )
                      Text(
                        text = if (prefs.isSignedIn) {
                          "signed in  ·  quick - / + enabled"
                        } else {
                          "public list sync  ·  sign in for - / +"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.accent,
                      )
                    }
                  }
                  Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetroButton(
                      text = if (accountState.isSyncing) "syncing..." else "sync",
                      onClick = onSyncNow,
                      modifier = Modifier
                        .weight(1f)
                        .testTag("settings_sync_button"),
                    )
                    MetroButton(
                      text = "sign out",
                      outlined = true,
                      onClick = onSignOut,
                      modifier = Modifier
                        .weight(1f)
                        .testTag("settings_signout_button"),
                    )
                  }
                  if (!prefs.isSignedIn) {
                    if (!showUpgradeOAuth) {
                      MetroButton(
                        text = "sign in with anilist",
                        outlined = true,
                        onClick = {
                          if (clientIdInput.isNotBlank()) {
                            onLaunchOAuthSignIn(clientIdInput)
                          } else {
                            showUpgradeOAuth = true
                          }
                        },
                        modifier = Modifier
                          .fillMaxWidth()
                          .testTag("settings_upgrade_oauth_button"),
                      )
                    } else {
                      OAuthSetupPanel(
                        clientIdInput = clientIdInput,
                        onClientIdChange = { clientIdInput = it },
                        onCopyRedirect = {
                          copyTextToClipboard(context, "AniList Redirect URL", OAUTH_REDIRECT_URL)
                          onShowMessage("Redirect URL copied")
                        },
                        onSignIn = {
                          onSaveClientId(clientIdInput)
                          onLaunchOAuthSignIn(clientIdInput)
                        },
                        isLoading = accountState.isLoading,
                      )
                    }
                  }
                } else {
                  Text(
                    text = "Browsing in guest mode. Sign in with AniList for two-way sync, private list entries, and quick - / + progress buttons.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.subtleText,
                  )
                  Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    MetroFilterChip("oauth", accountMode == 0, { accountMode = 0 })
                    MetroFilterChip("username", accountMode == 1, { accountMode = 1 })
                    MetroFilterChip("token", accountMode == 2, { accountMode = 2 })
                  }

                  when (accountMode) {
                    0 -> {
                      OAuthSetupPanel(
                        clientIdInput = clientIdInput,
                        onClientIdChange = { clientIdInput = it },
                        onCopyRedirect = {
                          copyTextToClipboard(context, "AniList Redirect URL", OAUTH_REDIRECT_URL)
                          onShowMessage("Redirect URL copied")
                        },
                        onSignIn = {
                          onSaveClientId(clientIdInput)
                          onLaunchOAuthSignIn(clientIdInput)
                        },
                        isLoading = accountState.isLoading,
                      )
                    }

                    1 -> {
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
                          .testTag("settings_username_input"),
                      )
                      MetroButton(
                        text = if (accountState.isLoading) "connecting..." else "import lists",
                        outlined = true,
                        onClick = { onConnectUsername(usernameInput) },
                        modifier = Modifier
                          .fillMaxWidth()
                          .testTag("settings_connect_button"),
                      )
                    }

                    else -> {
                      OutlinedTextField(
                        value = tokenInput,
                        onValueChange = { tokenInput = it },
                        label = { Text("Bearer access token") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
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
                          .testTag("settings_token_input"),
                      )
                      MetroButton(
                        text = if (accountState.isLoading) "verifying..." else "connect",
                        outlined = true,
                        onClick = { onConnectToken(tokenInput) },
                        modifier = Modifier
                          .fillMaxWidth()
                          .testTag("settings_token_connect_button"),
                      )
                    }
                  }
                }
                if (prefs.anilistUsername.isBlank()) {
                  MetroOfflineWarningBanner(
                    message = "offline mode — lists and follows aren't backed up. signing in auto-merges your offline list.",
                  )
                }
                accountState.error?.let { err ->
                  Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
              }
            }

            // Multi-user saved accounts switcher
            if (prefs.savedAccounts.isNotEmpty() || prefs.anilistUsername.isNotBlank()) {
              item {
                HorizontalDivider(color = tokens.divider, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))
              }
              item {
                MetroSectionHeader(
                  title = "accounts (${prefs.savedAccounts.size})",
                  actionLabel = if (showAddAnotherAccount) "hide" else "add user",
                  onAction = { showAddAnotherAccount = !showAddAnotherAccount },
                )
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  prefs.savedAccounts.forEach { acc ->
                    val isActive = acc.username.equals(prefs.anilistUsername, ignoreCase = true)
                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isActive) tokens.tileSurfaceAlt else tokens.tileSurface, RectangleShape)
                        .border(
                          width = 1.dp,
                          color = if (isActive) tokens.accent else tokens.primaryText.copy(alpha = 0.14f),
                          shape = RectangleShape,
                        )
                        .clickable {
                          if (!isActive) {
                            feedback.pivotSwitch()
                            onSwitchAccount(acc)
                          }
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("saved_account_${acc.username.lowercase()}"),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                      ) {
                        if (!acc.avatarUrl.isNullOrBlank()) {
                          AsyncImage(
                            model = acc.avatarUrl,
                            contentDescription = acc.username,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(36.dp),
                          )
                        } else {
                          Box(
                            modifier = Modifier
                              .size(36.dp)
                              .background(tokens.accent, RectangleShape),
                            contentAlignment = Alignment.Center,
                          ) {
                            Text(
                              text = acc.username.take(1).uppercase(),
                              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                              color = tokens.onAccent,
                            )
                          }
                        }
                        Column {
                          Text(
                            text = acc.username,
                            style = MaterialTheme.typography.titleSmall.copy(
                              fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                            color = if (isActive) tokens.accent else tokens.primaryText,
                          )
                          Text(
                            text = buildString {
                              if (isActive) append("active  ·  ")
                              append(if (acc.isSignedIn) "signed in" else "public import")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.subtleText,
                          )
                        }
                      }
                      IconButton(
                        onClick = {
                          feedback.destructive()
                          onRemoveSavedAccount(acc.username)
                        },
                      ) {
                        Icon(
                          imageVector = Icons.Outlined.DeleteOutline,
                          contentDescription = "Remove ${acc.username}",
                          tint = tokens.mutedText,
                          modifier = Modifier.size(18.dp),
                        )
                      }
                    }
                  }

                  if (showAddAnotherAccount && prefs.anilistUsername.isNotBlank()) {
                    Column(
                      modifier = Modifier
                        .fillMaxWidth()
                        .background(tokens.tileSurface, RectangleShape)
                        .padding(12.dp),
                      verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      var newUsername by remember { mutableStateOf("") }
                      Text(
                        text = "add another anilist user",
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.accent,
                      )
                      OutlinedTextField(
                        value = newUsername,
                        onValueChange = { newUsername = it },
                        label = { Text("Username") },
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
                        modifier = Modifier.fillMaxWidth(),
                      )
                      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetroButton(
                          text = "add username",
                          outlined = true,
                          onClick = {
                            if (newUsername.isNotBlank()) {
                              onConnectUsername(newUsername.trim())
                              newUsername = ""
                              showAddAnotherAccount = false
                            }
                          },
                          modifier = Modifier.weight(1f),
                        )
                        MetroButton(
                          text = "oauth",
                          onClick = {
                            if (clientIdInput.isNotBlank()) {
                              onLaunchOAuthSignIn(clientIdInput)
                            } else {
                              showAddAnotherAccount = false
                              showUpgradeOAuth = true
                            }
                          },
                          modifier = Modifier.weight(1f),
                        )
                      }
                    }
                  }
                }
              }
            }

          }

          2 -> {
            // DEDICATED ANILIST SETTINGS TAB
            if (!prefs.isSignedIn) {
              item {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  MetroSectionHeader(title = "anilist settings")
                  Text(
                    text = "Sign in with AniList on the account tab to edit every synced AniList setting (title & staff languages, scoring format, list order, merge time, profile color, notifications, privacy, timezone, and bio).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.subtleText,
                  )
                  MetroButton(
                    text = "go to account tab",
                    onClick = { coroutineScope.launch { pagerState.animateScrollToPage(1) } },
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }
            } else {
              item {
                AnilistAccountSettingsSection(
                  profile = accountState.profile,
                  isSyncing = accountState.isSyncing,
                  onUpdate = onUpdateAnilistSettings,
                )
              }
            }
          }

          3 -> {
            // STREAMING SERVICES TAB
            val selectedServices = prefs.streamingServices
            item {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = "your streaming services",
                  style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
                  color = tokens.primaryText,
                )
                Text(
                  text = if (selectedServices.isEmpty()) {
                    "Select the services you use to highlight where to watch each anime first."
                  } else {
                    "${selectedServices.size} selected  ·  Highlighted first in Where to Watch."
                  },
                  style = MaterialTheme.typography.bodyMedium,
                  color = tokens.subtleText,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  MetroButton(
                    text = "free",
                    outlined = true,
                    onClick = {
                      feedback.pivotSwitch()
                      onSelectFreeStreamingServices()
                    },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("settings_services_select_free"),
                  )
                  MetroButton(
                    text = "all",
                    outlined = true,
                    onClick = {
                      feedback.pivotSwitch()
                      onSelectAllStreamingServices()
                    },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("settings_services_select_all"),
                  )
                  MetroButton(
                    text = "clear",
                    outlined = true,
                    onClick = {
                      feedback.back()
                      onClearStreamingServices()
                    },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("settings_services_clear"),
                  )
                }
              }
            }

            item {
              Column(modifier = Modifier.fillMaxWidth()) {
                StreamingService.entries.forEach { service ->
                  StreamingServiceToggleRow(
                    service = service,
                    isSelected = service in selectedServices,
                    onToggle = onToggleStreamingService,
                    tagPrefix = "streaming_service",
                  )
                }
              }
            }
          }

          else -> {
            // APP TAB: Title language (guest), Audio/Haptics, Live Tiles, Content Safety, Storage
            if (!prefs.isSignedIn) {
              item {
                MetroSectionHeader(title = "title language")
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp),
                  horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                  MetroFilterChip("english", prefs.titleLanguage == MetroTitleLanguage.ENGLISH, { onTitleLanguageChange(MetroTitleLanguage.ENGLISH) })
                  MetroFilterChip("romaji", prefs.titleLanguage == MetroTitleLanguage.ROMAJI, { onTitleLanguageChange(MetroTitleLanguage.ROMAJI) })
                  MetroFilterChip("native", prefs.titleLanguage == MetroTitleLanguage.NATIVE, { onTitleLanguageChange(MetroTitleLanguage.NATIVE) })
                }
              }
            }

            item {
              MetroSectionHeader(title = "feel & tiles")
              Column(modifier = Modifier.fillMaxWidth()) {
                MetroSwitchRow("sound effects", prefs.soundEffectsEnabled, onSoundChange)
                MetroHapticsModeRow(
                  selectedMode = prefs.hapticsMode,
                  onModeSelected = onHapticsModeChange,
                )
                MetroSwitchRow("live tile motion", prefs.liveTileAnimations, onLiveTilesChange)
                MetroSwitchRow("compact tiles", prefs.compactTiles, onCompactTilesChange)
              }
            }

            item {
              MetroSectionHeader(title = "content safety")
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp)
                  .background(tokens.tileSurface, RectangleShape)
                  .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Shield,
                  contentDescription = null,
                  tint = tokens.accent,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "safe browsing active · 18+ filtered",
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                  color = tokens.primaryText,
                )
              }
            }

            item {
              MetroSectionHeader(title = "storage")
              Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  MetroButton(
                    text = "clear library",
                    icon = Icons.Outlined.DeleteOutline,
                    outlined = true,
                    onClick = onClearLibrary,
                    modifier = Modifier
                      .weight(1f)
                      .testTag("settings_clear_library_button"),
                  )
                  MetroButton(
                    text = "replay setup",
                    icon = Icons.Outlined.Replay,
                    outlined = true,
                    onClick = onReplayOnboarding,
                    modifier = Modifier
                      .weight(1f)
                      .testTag("settings_replay_onboarding_button"),
                  )
                }
              }
            }

            item {
              SettingsAboutAndLegalSection(
                onOpenDialog = { activeLegalDialog = it },
              )
            }
          }
        }
      }
    }
  }

  activeLegalDialog?.let { dialogType ->
    MetroLegalDialog(
      type = dialogType,
      onDismiss = { activeLegalDialog = null },
    )
  }
}

@Composable
private fun MetroSwitchRow(
  title: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable {
        val next = !checked
        feedback.toggle(next)
        onCheckedChange(next)
      }
      .padding(horizontal = 16.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
      color = tokens.primaryText,
    )
    Switch(
      checked = checked,
      onCheckedChange = {
        feedback.toggle(it)
        onCheckedChange(it)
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
}

@Composable
private fun MetroHapticsModeRow(
  selectedMode: HapticsMode,
  onModeSelected: (HapticsMode) -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = "haptics",
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
      color = tokens.primaryText,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      HapticsMode.entries.forEach { mode ->
        val selected = mode == selectedMode
        Box(
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .background(
              color = if (selected) tokens.accent else tokens.tileSurface,
              shape = RectangleShape,
            )
            .border(
              width = 1.dp,
              color = if (selected) tokens.accent else tokens.primaryText.copy(alpha = 0.2f),
              shape = RectangleShape,
            )
            .clickable {
              feedback.previewMode(mode)
              onModeSelected(mode)
            }
            .testTag("settings_haptics_${mode.name.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = mode.label,
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (selected) tokens.onAccent else tokens.primaryText,
          )
        }
      }
    }
    Text(
      text = selectedMode.description,
      style = MaterialTheme.typography.bodySmall,
      color = tokens.subtleText,
    )
  }
}

@Composable
private fun OAuthSetupPanel(
  clientIdInput: String,
  onClientIdChange: (String) -> Unit,
  onCopyRedirect: () -> Unit,
  onSignIn: () -> Unit,
  isLoading: Boolean,
) {
  val tokens = MetroTheme.tokens
  var showDevSetup by remember { mutableStateOf(false) }
  val hasClientId = clientIdInput.isNotBlank()

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    MetroButton(
      text = if (isLoading) "signing in..." else "sign in with anilist",
      onClick = {
        if (hasClientId) {
          onSignIn()
        } else {
          showDevSetup = true
        }
      },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("settings_oauth_signin_button"),
    )

    Text(
      text = when {
        showDevSetup -> "hide setup"
        hasClientId -> "connection configured  ·  options"
        else -> "configure app connection"
      },
      style = MaterialTheme.typography.labelSmall,
      color = tokens.subtleText,
      modifier = Modifier
        .clickable { showDevSetup = !showDevSetup }
        .padding(vertical = 6.dp)
        .testTag("settings_oauth_setup_toggle"),
    )

    if (showDevSetup) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(tokens.tileSurface, RectangleShape)
          .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
      ) {
        Text(
          text = "redirect url",
          style = MaterialTheme.typography.labelSmall,
          color = tokens.subtleText,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = OAUTH_REDIRECT_URL,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = tokens.primaryText,
            modifier = Modifier.weight(1f),
          )
          IconButton(
            onClick = onCopyRedirect,
            modifier = Modifier.testTag("settings_copy_redirect_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.ContentCopy,
              contentDescription = "Copy redirect URL",
              tint = tokens.accent,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      OutlinedTextField(
        value = clientIdInput,
        onValueChange = onClientIdChange,
        label = { Text("App Client ID") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
          .testTag("settings_client_id_input"),
      )
    }
  }
}

private fun copyTextToClipboard(context: Context, label: String, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}

