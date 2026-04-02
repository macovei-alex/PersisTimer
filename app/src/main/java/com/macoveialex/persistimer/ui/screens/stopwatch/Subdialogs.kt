package com.macoveialex.persistimer.ui.screens.stopwatch

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun DeleteSubdialog(
  closeDialog: () -> Unit,
  onDelete: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = closeDialog,
    title = { Text("Delete Stopwatch?") },
    text = { Text("Are you sure you want to delete this stopwatch? This cannot be undone.") },
    confirmButton = {
      TextButton(onClick = {
        onDelete()
        closeDialog()
      }) {
        Text("Delete")
      }
    },
    dismissButton = {
      TextButton(onClick = closeDialog) {
        Text("Cancel")
      }
    }
  )
}

@Composable
fun ResetSubdialog(
  closeDialog: () -> Unit,
  onReset: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = closeDialog,
    title = { Text("Reset Stopwatch?") },
    text = { Text("Are you sure you want to reset this stopwatch? This cannot be undone.") },
    confirmButton = {
      TextButton(onClick = {
        onReset()
        closeDialog()
      }) {
        Text("Reset")
      }
    },
    dismissButton = {
      TextButton(onClick = closeDialog) {
        Text("Cancel")
      }
    }
  )
}