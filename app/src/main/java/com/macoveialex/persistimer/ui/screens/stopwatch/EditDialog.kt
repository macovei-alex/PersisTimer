package com.macoveialex.persistimer.ui.screens.stopwatch

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EditStopwatchDialog(
  isRunning: Boolean,
  initialLabel: String,
  initialMillis: Long,
  onConfirmEdit: (Boolean, String, Long) -> Unit,
  onReset: () -> Unit,
  onDelete: () -> Unit,
  onDismiss: () -> Unit
) {
  var hours by remember { mutableStateOf((initialMillis / 3600000).toString()) }
  var minutes by remember { mutableStateOf(((initialMillis / 60000) % 60).toString()) }
  var seconds by remember { mutableStateOf(((initialMillis / 1000) % 60).toString()) }
  var label by remember { mutableStateOf(initialLabel) }

  var menuExpanded by remember { mutableStateOf(false) }
  var showResetDialog by remember { mutableStateOf(false) }
  var showDeleteDialog by remember { mutableStateOf(false) }

  if (showResetDialog) {
    ResetSubdialog(closeDialog = { showResetDialog = false }, onReset = onReset)
  }

  if (showDeleteDialog) {
    DeleteSubdialog(closeDialog = { showDeleteDialog = false }, onDelete = onDelete)
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Edit Stopwatch", style = MaterialTheme.typography.titleLarge)
        Box {
          IconButton(onClick = { menuExpanded = true }) {
            Icon(
              imageVector = Icons.Default.MoreVert,
              contentDescription = "More Options"
            )
          }

          DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
          ) {
            DropdownMenuItem(
              text = { Text("Reset") },
              onClick = {
                showResetDialog = true
                menuExpanded = false
              }
            )
            DropdownMenuItem(
              text = { Text("Delete") },
              onClick = {
                showDeleteDialog = true
                menuExpanded = false
              }
            )
          }
        }
      }
    },
    text = {
      Column {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            label = { Text("Label") },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(8.dp)
          )
        }
        if (!isRunning) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = hours,
              onValueChange = { hours = it.filter { c -> c.isDigit() } },
              label = { Text("hh") },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(8.dp),
            )
            OutlinedTextField(
              value = minutes,
              onValueChange = { minutes = it.filter { c -> c.isDigit() } },
              label = { Text("mm") },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(8.dp),
            )
            OutlinedTextField(
              value = seconds,
              onValueChange = { seconds = it.filter { c -> c.isDigit() } },
              label = { Text("ss") },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(8.dp),
            )
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = {
        val h = hours.toLongOrNull() ?: 0
        val m = minutes.toLongOrNull() ?: 0
        val s = seconds.toLongOrNull() ?: 0
        val totalMillis = (h * 3600 + m * 60 + s) * 1000
        onConfirmEdit(isRunning, label, totalMillis)
      }) {
        Text("OK")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    }
  )
}
