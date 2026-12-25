package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.ui.LocalMetroFeedback
import com.example.ui.components.AnilistMetroBrandMark
import com.example.ui.components.MetroButton
import com.example.ui.components.MetroSectionHeader
import com.example.ui.theme.MetroTheme

enum class LegalDialogType {
  ABOUT,
  TOS,
  PRIVACY,
}

@Composable
fun SettingsAboutAndLegalSection(
  onOpenDialog: (LegalDialogType) -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val context = LocalContext.current

  Column(modifier = Modifier.fillMaxWidth()) {
    MetroSectionHeader(title = "about")

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 6.dp)
        .background(tokens.tileSurface, RectangleShape)
        .border(1.dp, tokens.tileBorder, RectangleShape)
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      AnilistMetroBrandMark(size = 52.dp)
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = "AniList Metro",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
          color = tokens.primaryText,
        )
        Text(
          text = "version ${BuildConfig.VERSION_NAME}  ·  native android client",
          style = MaterialTheme.typography.labelSmall,
          color = tokens.accent,
        )
        Text(
          text = "Windows Phone & Zune-inspired anime and manga tracker powered by the AniList GraphQL API.",
          style = MaterialTheme.typography.bodySmall,
          color = tokens.subtleText,
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    LegalMenuRow(
      icon = Icons.Outlined.Info,
      title = "about anilist metro",
      subtitle = "Credits, artwork rights, data source & project info",
      onClick = {
        feedback.openHub()
        onOpenDialog(LegalDialogType.ABOUT)
      },
      testTag = "settings_about_row",
    )
    LegalMenuRow(
      icon = Icons.Outlined.Gavel,
      title = "terms of service",
      subtitle = "Usage guidelines, third-party links, and disclaimers",
      onClick = {
        feedback.openHub()
        onOpenDialog(LegalDialogType.TOS)
      },
      testTag = "settings_tos_row",
    )
    LegalMenuRow(
      icon = Icons.Outlined.PrivacyTip,
      title = "privacy notice",
      subtitle = "What is stored on your device and synced with AniList",
      onClick = {
        feedback.openHub()
        onOpenDialog(LegalDialogType.PRIVACY)
      },
      testTag = "settings_privacy_row",
    )
    LegalMenuRow(
      icon = Icons.Outlined.OpenInNew,
      title = "anilist.co",
      subtitle = "Visit AniList for account management and terms",
      onClick = {
        feedback.openHub()
        runCatching {
          context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://anilist.co/terms")))
        }
      },
      testTag = "settings_anilist_link_row",
    )
  }
}

@Composable
private fun LegalMenuRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  val tokens = MetroTheme.tokens
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 56.dp)
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 10.dp)
        .testTag(testTag),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tokens.accent,
        modifier = Modifier.size(22.dp),
      )
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
          color = tokens.primaryText,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = tokens.subtleText,
        )
      }
    }
    HorizontalDivider(
      color = tokens.divider,
      thickness = 1.dp,
      modifier = Modifier.padding(horizontal = 16.dp),
    )
  }
}

@Composable
fun MetroLegalDialog(
  type: LegalDialogType,
  onDismiss: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val context = LocalContext.current

  val kicker = when (type) {
    LegalDialogType.ABOUT -> "ABOUT"
    LegalDialogType.TOS -> "TERMS OF SERVICE"
    LegalDialogType.PRIVACY -> "PRIVACY NOTICE"
  }
  val title = when (type) {
    LegalDialogType.ABOUT -> "anilist metro"
    LegalDialogType.TOS -> "terms of service"
    LegalDialogType.PRIVACY -> "privacy notice"
  }

  Dialog(
    onDismissRequest = {
      feedback.back()
      onDismiss()
    },
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 32.dp)
        .background(tokens.background, RectangleShape)
        .border(1.dp, tokens.tileBorder, RectangleShape),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = kicker,
            style = MaterialTheme.typography.labelSmall.copy(
              letterSpacing = 1.3.sp,
              fontWeight = FontWeight.SemiBold,
            ),
            color = tokens.accent,
          )
          Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Light),
            color = tokens.primaryText,
          )
        }
        IconButton(
          onClick = {
            feedback.back()
            onDismiss()
          },
          modifier = Modifier.testTag("legal_dialog_close"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Close,
            contentDescription = "Close dialog",
            tint = tokens.primaryText,
          )
        }
      }
      HorizontalDivider(color = tokens.divider, thickness = 1.dp)

      Column(
        modifier = Modifier
          .weight(1f, fill = false)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        when (type) {
          LegalDialogType.ABOUT -> {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              AnilistMetroBrandMark(size = 56.dp)
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "AniList Metro",
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Light),
                  color = tokens.primaryText,
                )
                Text(
                  text = "Version ${BuildConfig.VERSION_NAME}",
                  style = MaterialTheme.typography.labelMedium,
                  color = tokens.accent,
                )
              }
            }
            LegalParagraph(
              heading = "overview",
              body = "AniList Metro is an unofficial native Android client inspired by Windows Phone 7/8 and Zune Metro design. It connects directly to the official AniList GraphQL API for discovery, schedules, community feeds, profiles, and list tracking.",
            )
            LegalParagraph(
              heading = "data & attribution",
              body = "Anime, manga, character, studio, staff, airing schedule, and streaming link metadata are provided by AniList (anilist.co). AniList Metro is not affiliated with, endorsed by, or sponsored by AniList or any streaming provider.",
            )
            LegalParagraph(
              heading = "artwork, box art & copyright",
              body = "All anime and manga box art, cover posters, key visuals, banners, character/staff portraits, logos, and titles remain the copyright and trademark of their respective studios, publishers, authors, licensors, and creators. Images are loaded live from AniList's CDN solely for identification and personal list tracking—AniList Metro does not host, redistribute, sell, or claim ownership of any artwork.",
            )
            LegalParagraph(
              heading = "content safety",
              body = "Adult (18+) and explicit titles are filtered across discovery, search, airing schedules, activity feeds, and synced lists to keep browsing safe and focused.",
            )
            MetroButton(
              text = "visit anilist.co",
              icon = Icons.Outlined.OpenInNew,
              outlined = true,
              onClick = {
                runCatching {
                  context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://anilist.co")))
                }
              },
              modifier = Modifier.fillMaxWidth(),
            )
          }

          LegalDialogType.TOS -> {
            LegalParagraph(
              heading = "1. acceptance of terms",
              body = "By using AniList Metro, you agree to use the app responsibly and in compliance with applicable laws and the AniList Terms of Service.",
            )
            LegalParagraph(
              heading = "2. unofficial client",
              body = "AniList Metro is an independent companion app built around the public AniList API. Service availability, rate limits, and data accuracy depend on AniList and may change without notice.",
            )
            LegalParagraph(
              heading = "3. streaming services & external links",
              body = "AniList Metro does not host, stream, or distribute video or manga content. All Where to Watch and trailer links open official third-party platforms (such as Crunchyroll, Netflix, YouTube, Tubi, and Pluto TV), each governed by its own terms and regional availability.",
            )
            LegalParagraph(
              heading = "4. box art, posters & intellectual property",
              body = "All box art, cover posters, promotional images, banners, logos, and character or staff artwork shown in the app are the property of their respective copyright holders, studios, publishers, and licensors. They are displayed directly via the AniList API strictly for informational and personal tracking purposes. AniList Metro does not host or redistribute media files, and rights holders may request updates or removal through AniList (anilist.co), which immediately reflects in the app.",
            )
            LegalParagraph(
              heading = "5. accounts & rate limits",
              body = "If you connect an AniList account, you are responsible for keeping your access token secure and respecting AniList's API usage guidelines. You can sign out and clear local data at any time from Settings.",
            )
            LegalParagraph(
              heading = "6. warranty disclaimer",
              body = "The app is provided \"as is\" without warranties of any kind. We are not liable for third-party outages, data loss, or changes made to external services.",
            )
          }

          LegalDialogType.PRIVACY -> {
            LegalParagraph(
              heading = "on-device storage",
              body = "Your theme preferences, Monet toggle, selected streaming services, tile layout, cached library entries, and optional AniList sign-in token are stored locally on your device using Android DataStore and Room.",
            )
            LegalParagraph(
              heading = "network requests",
              body = "When you browse, search, view profiles, or sync your lists, the app communicates directly with graphql.anilist.co. Requests are never sent through an intermediate analytics or advertising server.",
            )
            LegalParagraph(
              heading = "no ads or tracking",
              body = "AniList Metro contains no third-party advertising SDKs, trackers, or behavioral analytics.",
            )
            LegalParagraph(
              heading = "your control",
              body = "Use Settings → account to sign out, or Settings → app → clear library to wipe locally cached list entries at any time.",
            )
          }
        }
      }

      HorizontalDivider(color = tokens.divider, thickness = 1.dp)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
      ) {
        MetroButton(
          text = "close",
          outlined = true,
          onClick = {
            feedback.back()
            onDismiss()
          },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun LegalParagraph(
  heading: String,
  body: String,
) {
  val tokens = MetroTheme.tokens
  Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
    Text(
      text = heading,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
      color = tokens.accent,
    )
    Text(
      text = body,
      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Light),
      color = tokens.primaryText.copy(alpha = 0.88f),
    )
  }
}
