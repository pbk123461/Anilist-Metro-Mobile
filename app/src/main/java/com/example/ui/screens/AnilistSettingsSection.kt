package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AniListUserDto
import com.example.ui.LocalMetroFeedback
import com.example.ui.components.MetroButton
import com.example.ui.components.MetroFilterChip
import com.example.ui.components.MetroSectionHeader
import com.example.ui.theme.MetroTheme
import com.example.ui.theme.contrastContentColor

private val ANILIST_PROFILE_COLORS = listOf(
  "blue" to Color(0xFF3DB4F2),
  "purple" to Color(0xFFC063FF),
  "pink" to Color(0xFFFC9DD6),
  "orange" to Color(0xFFEF881A),
  "red" to Color(0xFFE13333),
  "green" to Color(0xFF4CCA51),
  "gray" to Color(0xFF677B94),
)

private val SCORE_FORMATS = listOf(
  "POINT_100" to "100-pt",
  "POINT_10_DECIMAL" to "10.0",
  "POINT_10" to "10-pt",
  "POINT_5" to "5 stars",
  "POINT_3" to "3 smiley",
)

private val ROW_ORDERS = listOf(
  "score" to "score",
  "title" to "title",
  "updatedAt" to "updated",
  "id" to "added",
)

private val STAFF_NAME_LANGUAGES = listOf(
  "ROMAJI_WESTERN" to "romaji (western)",
  "ROMAJI" to "romaji",
  "NATIVE" to "native",
)

private val TITLE_LANGUAGES = listOf(
  "ENGLISH" to "english",
  "ROMAJI" to "romaji",
  "NATIVE" to "native",
)

private val MERGE_TIMES = listOf(
  0 to "off",
  30 to "30m",
  60 to "1h",
  120 to "2h",
  720 to "12h",
  1440 to "1d",
  10080 to "1w",
)

data class AnilistSettingsUpdate(
  val about: String? = null,
  val titleLanguage: String? = null,
  val airingNotifications: Boolean? = null,
  val profileColor: String? = null,
  val activityMergeTime: Int? = null,
  val staffNameLanguage: String? = null,
  val restrictMessagesToFollowing: Boolean? = null,
  val timezone: String? = null,
  val scoreFormat: String? = null,
  val rowOrder: String? = null,
  val animeCustomLists: List<String>? = null,
  val mangaCustomLists: List<String>? = null,
  val animeSplitCompletedByFormat: Boolean? = null,
  val mangaSplitCompletedByFormat: Boolean? = null,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnilistAccountSettingsSection(
  profile: AniListUserDto?,
  isSyncing: Boolean,
  onUpdate: (AnilistSettingsUpdate) -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val opts = profile?.options
  val listOpts = profile?.mediaListOptions
  var bioDraft by remember(profile?.about) { mutableStateOf(profile?.about.orEmpty()) }
  var timezoneDraft by remember(opts?.timezone) { mutableStateOf(opts?.timezone.orEmpty()) }
  var newAnimeListDraft by remember { mutableStateOf("") }
  var newMangaListDraft by remember { mutableStateOf("") }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    MetroSectionHeader(title = "anilist preferences")

    if (profile == null) {
      Text(
        text = if (isSyncing) "loading your AniList settings..." else "sign in with AniList to edit your synced account settings.",
        style = MaterialTheme.typography.bodySmall,
        color = tokens.subtleText,
        modifier = Modifier.padding(horizontal = 16.dp),
      )
      return@Column
    }

    // 1. Title Language (synced to AniList)
    OptionGroup(title = "title language") {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        TITLE_LANGUAGES.forEach { (apiVal, label) ->
          MetroFilterChip(
            label = label,
            selected = opts?.titleLanguage.equals(apiVal, ignoreCase = true),
            onClick = { onUpdate(AnilistSettingsUpdate(titleLanguage = apiVal)) },
          )
        }
      }
    }

    // 2. Staff & Character Name Language
    OptionGroup(title = "staff & character names") {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        STAFF_NAME_LANGUAGES.forEach { (apiVal, label) ->
          MetroFilterChip(
            label = label,
            selected = opts?.staffNameLanguage.equals(apiVal, ignoreCase = true),
            onClick = { onUpdate(AnilistSettingsUpdate(staffNameLanguage = apiVal)) },
          )
        }
      }
    }

    // 3. Scoring Format
    OptionGroup(title = "scoring system") {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        SCORE_FORMATS.forEach { (apiVal, label) ->
          MetroFilterChip(
            label = label,
            selected = listOpts?.scoreFormat.equals(apiVal, ignoreCase = true),
            onClick = { onUpdate(AnilistSettingsUpdate(scoreFormat = apiVal)) },
          )
        }
      }
    }

    // 4. Default List Order
    OptionGroup(title = "default list order") {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ROW_ORDERS.forEach { (apiVal, label) ->
          MetroFilterChip(
            label = label,
            selected = listOpts?.rowOrder.equals(apiVal, ignoreCase = true),
            onClick = { onUpdate(AnilistSettingsUpdate(rowOrder = apiVal)) },
          )
        }
      }
    }

    // 5. Activity Merge Time
    OptionGroup(title = "activity merge time") {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        MERGE_TIMES.forEach { (minutes, label) ->
          MetroFilterChip(
            label = label,
            selected = (opts?.activityMergeTime ?: 720) == minutes,
            onClick = { onUpdate(AnilistSettingsUpdate(activityMergeTime = minutes)) },
          )
        }
      }
    }

    // 6. AniList Profile Color
    OptionGroup(title = "profile color  ·  ${opts?.profileColor ?: "blue"}") {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 4.dp),
      ) {
        ANILIST_PROFILE_COLORS.forEach { (name, color) ->
          val selected = opts?.profileColor.equals(name, ignoreCase = true)
          Box(
            modifier = Modifier
              .size(48.dp)
              .background(color, RectangleShape)
              .then(
                if (selected) Modifier.border(2.dp, tokens.primaryText, RectangleShape) else Modifier,
              )
              .clickable {
                feedback.pivotSwitch()
                onUpdate(AnilistSettingsUpdate(profileColor = name))
              }
              .testTag("anilist_profile_color_$name"),
            contentAlignment = Alignment.Center,
          ) {
            if (selected) {
              Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = "$name selected",
                tint = contrastContentColor(color),
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }

    // 7. Notifications & Privacy Switches
    Column(modifier = Modifier.fillMaxWidth()) {
      AnilistSwitchRow(
        title = "airing notifications",
        checked = opts?.airingNotifications ?: false,
        onCheckedChange = { onUpdate(AnilistSettingsUpdate(airingNotifications = it)) },
      )
      AnilistSwitchRow(
        title = "restrict messages to following",
        checked = opts?.restrictMessagesToFollowing ?: false,
        onCheckedChange = { onUpdate(AnilistSettingsUpdate(restrictMessagesToFollowing = it)) },
      )
      AnilistSwitchRow(
        title = "split completed anime by format",
        checked = listOpts?.animeList?.splitCompletedSectionByFormat ?: false,
        onCheckedChange = { onUpdate(AnilistSettingsUpdate(animeSplitCompletedByFormat = it)) },
      )
      AnilistSwitchRow(
        title = "split completed manga by format",
        checked = listOpts?.mangaList?.splitCompletedSectionByFormat ?: false,
        onCheckedChange = { onUpdate(AnilistSettingsUpdate(mangaSplitCompletedByFormat = it)) },
      )
    }

    // 7b. Online Custom Lists (Anime & Manga)
    OptionGroup(title = "online anime custom lists") {
      val animeLists = listOpts?.animeList?.customLists.orEmpty()
      if (animeLists.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          animeLists.forEach { name ->
            MetroFilterChip(
              label = "$name  ×",
              selected = true,
              onClick = {
                onUpdate(AnilistSettingsUpdate(animeCustomLists = animeLists.filterNot { it == name }))
              },
            )
          }
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = newAnimeListDraft,
          onValueChange = { newAnimeListDraft = it },
          label = { Text("New anime list") },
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
            .weight(1f)
            .testTag("anilist_new_anime_list_input"),
        )
        MetroButton(
          text = "add",
          outlined = true,
          onClick = {
            val trimmed = newAnimeListDraft.trim()
            if (trimmed.isNotEmpty() && animeLists.none { it.equals(trimmed, true) }) {
              onUpdate(AnilistSettingsUpdate(animeCustomLists = animeLists + trimmed))
              newAnimeListDraft = ""
            }
          },
          modifier = Modifier.testTag("anilist_new_anime_list_add"),
        )
      }
    }

    OptionGroup(title = "online manga custom lists") {
      val mangaLists = listOpts?.mangaList?.customLists.orEmpty()
      if (mangaLists.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          mangaLists.forEach { name ->
            MetroFilterChip(
              label = "$name  ×",
              selected = true,
              onClick = {
                onUpdate(AnilistSettingsUpdate(mangaCustomLists = mangaLists.filterNot { it == name }))
              },
            )
          }
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = newMangaListDraft,
          onValueChange = { newMangaListDraft = it },
          label = { Text("New manga list") },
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
            .weight(1f)
            .testTag("anilist_new_manga_list_input"),
        )
        MetroButton(
          text = "add",
          outlined = true,
          onClick = {
            val trimmed = newMangaListDraft.trim()
            if (trimmed.isNotEmpty() && mangaLists.none { it.equals(trimmed, true) }) {
              onUpdate(AnilistSettingsUpdate(mangaCustomLists = mangaLists + trimmed))
              newMangaListDraft = ""
            }
          },
          modifier = Modifier.testTag("anilist_new_manga_list_add"),
        )
      }
    }

    // 8. Timezone
    OptionGroup(title = "timezone") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = timezoneDraft,
          onValueChange = { timezoneDraft = it },
          label = { Text("UTC offset (e.g. -05:00)") },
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
            .weight(1f)
            .testTag("anilist_timezone_input"),
        )
        MetroButton(
          text = "save",
          outlined = true,
          onClick = { onUpdate(AnilistSettingsUpdate(timezone = timezoneDraft.trim())) },
          modifier = Modifier.testTag("anilist_timezone_save"),
        )
      }
    }

    // 9. Profile Bio
    OptionGroup(title = "profile bio") {
      OutlinedTextField(
        value = bioDraft,
        onValueChange = { bioDraft = it },
        label = { Text("About me") },
        minLines = 2,
        maxLines = 5,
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
          .testTag("anilist_bio_input"),
      )
      MetroButton(
        text = if (isSyncing) "saving..." else "save bio",
        outlined = true,
        onClick = { onUpdate(AnilistSettingsUpdate(about = bioDraft)) },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("anilist_bio_save"),
      )
    }
  }
}

@Composable
private fun OptionGroup(
  title: String,
  content: @Composable () -> Unit,
) {
  val tokens = MetroTheme.tokens
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
      color = tokens.primaryText,
    )
    content()
  }
}

@Composable
private fun AnilistSwitchRow(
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
      modifier = Modifier.weight(1f),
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
