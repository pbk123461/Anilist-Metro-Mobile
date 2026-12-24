package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.ui.LocalMetroFeedback
import com.example.ui.UserSearchUiState
import com.example.ui.components.MetroEmptyPanel
import com.example.ui.components.MetroErrorPanel
import com.example.ui.components.MetroLoadingDots
import com.example.ui.theme.MetroTheme

@Composable
fun UserSearchDialog(
  state: UserSearchUiState,
  onQueryChange: (String) -> Unit,
  onSearchSubmit: () -> Unit,
  onUserClick: (String) -> Unit,
  onDismiss: () -> Unit,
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
        .padding(horizontal = 16.dp, vertical = 24.dp)
        .imePadding()
        .background(tokens.background, RectangleShape)
        .border(1.dp, tokens.divider, RectangleShape)
        .testTag("user_search_dialog"),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 18.dp, end = 6.dp, top = 12.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "ANILIST USERS",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = tokens.accent,
          )
          Text(
            text = "find users",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Light),
            color = tokens.primaryText,
          )
        }
        IconButton(
          onClick = {
            feedback.back()
            onDismiss()
          },
          modifier = Modifier.testTag("user_search_close_button"),
        ) {
          Icon(Icons.Outlined.Close, contentDescription = "Close", tint = tokens.primaryText)
        }
      }

      OutlinedTextField(
        value = state.query,
        onValueChange = onQueryChange,
        placeholder = { Text("Enter AniList username...") },
        singleLine = true,
        leadingIcon = {
          Icon(Icons.Outlined.Search, contentDescription = null, tint = tokens.subtleText)
        },
        trailingIcon = {
          if (state.query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }) {
              Icon(Icons.Outlined.Close, contentDescription = "Clear", tint = tokens.subtleText)
            }
          }
        },
        shape = RectangleShape,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = tokens.accent,
          unfocusedBorderColor = tokens.divider,
          focusedTextColor = tokens.primaryText,
          unfocusedTextColor = tokens.primaryText,
          focusedPlaceholderColor = tokens.subtleText,
          unfocusedPlaceholderColor = tokens.subtleText,
          cursorColor = tokens.accent,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp)
          .testTag("user_search_input"),
      )

      when {
        state.isLoading -> MetroLoadingDots(label = "searching users...")
        state.error != null -> MetroErrorPanel(
          message = state.error,
          onRetry = onSearchSubmit,
        )
        state.query.isBlank() -> MetroEmptyPanel(
          title = "search by username",
          message = "Look up any AniList user to browse their profile, favorites, anime list, and activity.",
          icon = Icons.Outlined.PersonSearch,
        )
        state.results.isEmpty() -> MetroEmptyPanel(
          title = "no users found",
          message = "No AniList users matched \"${state.query.trim()}\".",
          icon = Icons.Outlined.PersonSearch,
        )
        else -> {
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(max = 420.dp)
              .testTag("user_search_results"),
            contentPadding = PaddingValues(bottom = 12.dp),
          ) {
            items(state.results, key = { it.id }) { u ->
              val animeCount = u.statistics?.anime?.count ?: 0
              val mangaCount = u.statistics?.manga?.count ?: 0
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 64.dp)
                  .clickable {
                    feedback.openHub()
                    onUserClick(u.name)
                  }
                  .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                AsyncImage(
                  model = u.avatar?.large ?: u.avatar?.medium,
                  contentDescription = u.name,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(46.dp)
                    .background(tokens.tileSurface),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = u.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                    color = tokens.primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "$animeCount anime  ·  $mangaCount manga",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.subtleText,
                    maxLines = 1,
                  )
                }
                Text(
                  text = "open",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = tokens.accent,
                )
              }
              HorizontalDivider(
                color = tokens.divider.copy(alpha = 0.4f),
                modifier = Modifier.padding(horizontal = 16.dp),
              )
            }
          }
        }
      }
    }
  }
}
