package com.macoveialex.persistimer.ui.screens.stopwatch

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsModal(
  exportInProgress: Boolean,
  importInProgress: Boolean,
  onExportClick: () -> Unit,
  onImportClick: () -> Unit
) {
  val actionInProgress = exportInProgress || importInProgress

  ModalDrawerSheet (
    modifier = Modifier.width(240.dp)
  ) {
    Text(
      text = "Settings",
      style = MaterialTheme.typography.titleMedium,
      modifier = Modifier.padding(16.dp)
    )
    HorizontalDivider()
    Button(
      onClick = onExportClick,
      enabled = !actionInProgress,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      Text(if (exportInProgress) "Exporting..." else "Export now")
    }
    Button(
      onClick = onImportClick,
      enabled = !actionInProgress,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 0.dp)
    ) {
      Text(if (importInProgress) "Importing..." else "Import now")
    }
  }
}