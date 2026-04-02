package com.macoveialex.persistimer.ui.screens.stopwatch

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsModal() {
  ModalDrawerSheet (
    modifier = Modifier.width(240.dp)
  ) {
    Text(
      text = "Settings",
      style = MaterialTheme.typography.titleMedium,
      modifier = Modifier.padding(16.dp)
    )
    HorizontalDivider()
    // Add actual settings items here
    TextButton(onClick = { /* Handle setting 1 */ }) {
      Text("Setting 1")
    }
    TextButton(onClick = { /* Handle setting 2 */ }) {
      Text("Setting 2")
    }
  }
}