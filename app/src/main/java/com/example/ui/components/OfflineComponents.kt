package com.example.ui.components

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
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.MetroTheme

/**
 * Prominent flat Metro warning banner for offline-only lists and follows.
 */
@Composable
fun MetroOfflineWarningBanner(
  message: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val tokens = MetroTheme.tokens
  val warnColor = MaterialTheme.colorScheme.error
  Row(
    modifier = modifier
      .fillMaxWidth()
      .background(tokens.tileSurface, RectangleShape)
      .border(1.dp, warnColor.copy(alpha = 0.55f), RectangleShape)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon(
      imageVector = Icons.Outlined.CloudOff,
      contentDescription = "Offline only warning",
      tint = warnColor,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = message,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
      color = tokens.primaryText,
      modifier = Modifier.weight(1f),
    )
    if (actionLabel != null && onAction != null) {
      Text(
        text = actionLabel.lowercase(),
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = tokens.accent,
        modifier = Modifier
          .clickable(onClick = onAction)
          .padding(horizontal = 6.dp, vertical = 8.dp),
      )
    }
  }
}

@Composable
fun CreateOfflineListDialog(
  onCreate: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val tokens = MetroTheme.tokens
  var nameInput by remember { mutableStateOf("") }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp)
        .background(tokens.surface, RectangleShape)
        .border(1.dp, tokens.primaryText.copy(alpha = 0.25f), RectangleShape)
        .padding(20.dp)
        .testTag("create_offline_list_dialog"),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
          text = "new offline list",
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Light),
          color = tokens.primaryText,
        )
        Text(
          text = "stored only on this device and won't be backed up. logging in later automatically merges your offline entries.",
          style = MaterialTheme.typography.bodySmall,
          color = tokens.subtleText,
        )
        OutlinedTextField(
          value = nameInput,
          onValueChange = { nameInput = it },
          label = { Text("List name (e.g. Weekend Watch)") },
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
            .testTag("offline_list_name_input"),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          MetroButton(
            text = "cancel",
            outlined = true,
            onClick = onDismiss,
            modifier = Modifier.weight(1f),
          )
          MetroButton(
            text = "create",
            onClick = {
              val trimmed = nameInput.trim()
              if (trimmed.isNotEmpty()) {
                onCreate(trimmed)
                onDismiss()
              }
            },
            modifier = Modifier
              .weight(1f)
              .testTag("confirm_create_offline_list_button"),
          )
        }
      }
    }
  }
}
