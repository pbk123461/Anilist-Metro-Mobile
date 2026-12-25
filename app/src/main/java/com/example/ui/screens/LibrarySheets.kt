package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.LibraryStatus
import com.example.ui.LocalMetroFeedback
import com.example.ui.components.MetroButton
import com.example.ui.theme.MetroTheme

sealed interface LibraryListKey {
  data object All : LibraryListKey
  data class Status(val status: LibraryStatus) : LibraryListKey
  data object Favorites : LibraryListKey
  data class Custom(val name: String) : LibraryListKey
}

data class LibraryListOption(
  val key: LibraryListKey,
  val label: String,
  val count: Int,
)

enum class LibrarySortOption(
  val label: String,
  val descHint: String,
  val ascHint: String,
) {
  TITLE("Title", "Z to A", "A to Z"),
  SCORE("Score", "Highest score first", "Lowest score first"),
  PROGRESS("Progress", "Most progress first", "Least progress first"),
  UNIT_COUNT("Episode count", "Longest first", "Shortest first"),
  DATE_UPDATED("Date updated", "Recently updated first", "Oldest updated first"),
  DATE_ADDED("Date added", "Recently added first", "Oldest added first"),
  START_DATE("Start date", "Most recently started", "Earliest started"),
  COMPLETED_DATE("Completed date", "Most recently completed", "Earliest completed"),
  RELEASE_DATE("Release date", "Newest release first", "Oldest release first"),
  POPULARITY("Popularity", "Most popular first", "Least popular first");

  fun displayLabel(mediaType: String?): String = when (this) {
    UNIT_COUNT -> if (mediaType.equals("MANGA", true)) "Chapter count" else "Episode count"
    else -> label
  }

  fun directionHint(descending: Boolean): String = if (descending) descHint else ascHint
}

data class LibraryFilterState(
  val formats: Set<String> = emptySet(),
  val statuses: Set<String> = emptySet(),
  val countries: Set<String> = emptySet(),
  val genres: Set<String> = emptySet(),
  val year: Int? = null,
) {
  val activeCount: Int
    get() = formats.size + statuses.size + countries.size + genres.size + (if (year != null) 1 else 0)

  fun isEmpty(): Boolean = activeCount == 0
}

private val ANIME_FORMATS = listOf(
  "TV" to "TV",
  "TV_SHORT" to "TV Short",
  "MOVIE" to "Movie",
  "SPECIAL" to "Special",
  "OVA" to "OVA",
  "ONA" to "ONA",
)

private val MANGA_FORMATS = listOf(
  "MANGA" to "Manga",
  "NOVEL" to "Novel",
  "ONE_SHOT" to "One-shot",
)

private val RELEASE_STATUSES = listOf(
  "FINISHED" to "Finished",
  "RELEASING" to "Releasing",
  "NOT_YET_RELEASED" to "Not yet released",
  "CANCELLED" to "Cancelled",
)

private val COUNTRIES = listOf(
  "JP" to "Japan",
  "KR" to "South Korea",
  "CN" to "China",
  "TW" to "Taiwan",
)

// PG-13 safe genre list
private val LIBRARY_FILTER_GENRES = listOf(
  "Action", "Adventure", "Comedy", "Drama", "Fantasy",
  "Horror", "Mahou Shoujo", "Mecha", "Music", "Mystery",
  "Psychological", "Romance", "Sci-Fi", "Slice of Life",
  "Sports", "Supernatural", "Thriller",
)

@Composable
fun LibraryListsSheetDialog(
  options: List<LibraryListOption>,
  selectedKey: LibraryListKey,
  unitWord: String,
  onSelect: (LibraryListKey) -> Unit,
  onCreateCustomList: (() -> Unit)? = null,
  onDeleteCustomList: ((String) -> Unit)? = null,
  newListLabel: String = "new offline list",
  onDismiss: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current

  MetroSheetDialogShell(
    title = "lists",
    onDismiss = onDismiss,
    testTag = "library_lists_dialog",
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState()),
    ) {
      if (onCreateCustomList != null) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(tokens.tileSurface, RectangleShape)
            .clickable {
              feedback.tileTap()
              onCreateCustomList()
            }
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag("library_sheet_new_list_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.Add,
            contentDescription = null,
            tint = tokens.accent,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = newListLabel,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = tokens.accent,
          )
        }
        HorizontalDivider(color = tokens.divider, thickness = 1.dp)
      }

      options.forEach { opt ->
        val isSelected = opt.key == selectedKey
        val customKey = opt.key as? LibraryListKey.Custom
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(if (isSelected) tokens.accent else tokens.surface, RectangleShape)
            .clickable {
              feedback.pivotSwitch()
              onSelect(opt.key)
              onDismiss()
            }
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag("library_list_option_${opt.label.lowercase().replace(" ", "_")}"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = opt.label,
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
              ),
              color = if (isSelected) tokens.onAccent else tokens.primaryText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${opt.count} $unitWord${if (customKey != null) "  ·  custom" else ""}",
              style = MaterialTheme.typography.bodySmall,
              color = if (isSelected) tokens.onAccent.copy(alpha = 0.85f) else tokens.subtleText,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            if (customKey != null && onDeleteCustomList != null) {
              IconButton(
                onClick = {
                  feedback.destructive()
                  onDeleteCustomList(customKey.name)
                },
              ) {
                Icon(
                  imageVector = Icons.Outlined.DeleteOutline,
                  contentDescription = "Delete ${customKey.name}",
                  tint = if (isSelected) tokens.onAccent else tokens.mutedText,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
            if (isSelected) {
              Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = tokens.onAccent,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
        HorizontalDivider(color = tokens.divider.copy(alpha = 0.55f), thickness = 1.dp)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryFilterSheetDialog(
  mediaType: String?,
  filter: LibraryFilterState,
  availableYears: List<Int>,
  matchingCount: Int,
  onChange: (LibraryFilterState) -> Unit,
  onClear: () -> Unit,
  onDismiss: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current
  val formats = when {
    mediaType.equals("MANGA", true) -> MANGA_FORMATS
    mediaType.equals("ANIME", true) -> ANIME_FORMATS
    else -> ANIME_FORMATS + MANGA_FORMATS
  }

  MetroSheetDialogShell(
    title = "filter",
    onDismiss = onDismiss,
    trailingAction = {
      Text(
        text = "clear",
        style = MaterialTheme.typography.labelLarge,
        color = if (filter.isEmpty()) tokens.mutedText else tokens.accent,
        modifier = Modifier
          .clickable(enabled = !filter.isEmpty()) {
            feedback.destructive()
            onClear()
          }
          .padding(horizontal = 10.dp, vertical = 12.dp)
          .testTag("library_filter_clear_button"),
      )
    },
    testTag = "library_filter_dialog",
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Column(
        modifier = Modifier
          .weight(1f, fill = false)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        FilterGroup(title = "Format") {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            formats.forEach { (api, label) ->
              val selected = api in filter.formats
              MetroFilterToggleTile(
                label = label,
                selected = selected,
                onClick = {
                  feedback.tileTap()
                  val next = if (selected) filter.formats - api else filter.formats + api
                  onChange(filter.copy(formats = next))
                },
              )
            }
          }
        }

        FilterGroup(title = "Status") {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            RELEASE_STATUSES.forEach { (api, label) ->
              val selected = api in filter.statuses
              MetroFilterToggleTile(
                label = label,
                selected = selected,
                onClick = {
                  feedback.tileTap()
                  val next = if (selected) filter.statuses - api else filter.statuses + api
                  onChange(filter.copy(statuses = next))
                },
              )
            }
          }
        }

        FilterGroup(title = "Country") {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            COUNTRIES.forEach { (code, label) ->
              val selected = code in filter.countries
              MetroFilterToggleTile(
                label = label,
                selected = selected,
                onClick = {
                  feedback.tileTap()
                  val next = if (selected) filter.countries - code else filter.countries + code
                  onChange(filter.copy(countries = next))
                },
              )
            }
          }
        }

        FilterGroup(title = "Genres") {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            LIBRARY_FILTER_GENRES.forEach { genre ->
              val selected = genre in filter.genres
              MetroFilterToggleTile(
                label = genre,
                selected = selected,
                onClick = {
                  feedback.tileTap()
                  val next = if (selected) filter.genres - genre else filter.genres + genre
                  onChange(filter.copy(genres = next))
                },
              )
            }
          }
        }

        if (availableYears.isNotEmpty()) {
          FilterGroup(title = "Year") {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              MetroFilterToggleTile(
                label = "All",
                selected = filter.year == null,
                onClick = {
                  feedback.pivotSwitch()
                  onChange(filter.copy(year = null))
                },
              )
              availableYears.forEach { yr ->
                MetroFilterToggleTile(
                  label = yr.toString(),
                  selected = filter.year == yr,
                  onClick = {
                    feedback.pivotSwitch()
                    onChange(filter.copy(year = if (filter.year == yr) null else yr))
                  },
                )
              }
            }
          }
        }
      }

      HorizontalDivider(color = tokens.divider, thickness = 1.dp)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp, vertical = 12.dp),
      ) {
        MetroButton(
          text = "show $matchingCount titles",
          onClick = {
            feedback.confirm()
            onDismiss()
          },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("library_filter_apply_button"),
        )
      }
    }
  }
}

@Composable
fun LibrarySortSheetDialog(
  mediaType: String?,
  selectedSort: LibrarySortOption,
  descending: Boolean,
  onSelect: (LibrarySortOption) -> Unit,
  onDismiss: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current

  MetroSheetDialogShell(
    title = "sort",
    onDismiss = onDismiss,
    testTag = "library_sort_dialog",
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState()),
    ) {
      LibrarySortOption.entries.forEach { option ->
        val isSelected = option == selectedSort
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(if (isSelected) tokens.accent else tokens.surface, RectangleShape)
            .clickable {
              feedback.pivotSwitch()
              onSelect(option)
              onDismiss()
            }
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag("library_sort_option_${option.name.lowercase()}"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = option.displayLabel(mediaType),
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (isSelected) tokens.onAccent else tokens.primaryText,
          )
          if (isSelected) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = option.directionHint(descending),
                style = MaterialTheme.typography.bodySmall,
                color = tokens.onAccent.copy(alpha = 0.88f),
              )
              Icon(
                imageVector = if (descending) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
                contentDescription = if (descending) "Descending" else "Ascending",
                tint = tokens.onAccent,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
        HorizontalDivider(color = tokens.divider.copy(alpha = 0.55f), thickness = 1.dp)
      }
    }
  }
}

@Composable
private fun MetroSheetDialogShell(
  title: String,
  onDismiss: () -> Unit,
  trailingAction: @Composable (() -> Unit)? = null,
  testTag: String,
  content: @Composable () -> Unit,
) {
  val tokens = MetroTheme.tokens
  val feedback = LocalMetroFeedback.current

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 28.dp)
        .heightIn(max = 660.dp)
        .background(tokens.surface, RectangleShape)
        .border(1.dp, tokens.primaryText.copy(alpha = 0.22f), RectangleShape)
        .testTag(testTag),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 20.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title.lowercase(),
          style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
          color = tokens.primaryText,
          modifier = Modifier.weight(1f),
        )
        trailingAction?.invoke()
        IconButton(
          onClick = {
            feedback.back()
            onDismiss()
          },
        ) {
          Icon(Icons.Outlined.Close, contentDescription = "Close", tint = tokens.primaryText)
        }
      }
      HorizontalDivider(color = tokens.divider, thickness = 1.dp)
      content()
    }
  }
}

@Composable
private fun FilterGroup(
  title: String,
  content: @Composable () -> Unit,
) {
  val tokens = MetroTheme.tokens
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelLarge.copy(
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.4.sp,
      ),
      color = tokens.accent,
    )
    content()
  }
}

@Composable
private fun MetroFilterToggleTile(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  Box(
    modifier = Modifier
      .height(40.dp)
      .background(if (selected) tokens.accent else tokens.tileSurface, RectangleShape)
      .border(
        width = 1.dp,
        color = if (selected) tokens.accent else tokens.primaryText.copy(alpha = 0.24f),
        shape = RectangleShape,
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall.copy(
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
      ),
      color = if (selected) tokens.onAccent else tokens.primaryText,
      maxLines = 1,
    )
  }
}
