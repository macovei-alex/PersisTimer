package com.macoveialex.persistimer.ui.screens.stopwatch

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.macoveialex.persistimer.data.ExportManager
import com.macoveialex.persistimer.data.ImportManager
import com.macoveialex.persistimer.viewmodel.StopwatchViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@Composable
fun StopwatchScreen(
  viewModel: StopwatchViewModel = viewModel(),
  onNavigateToAnalytics: (Int) -> Unit
) {
  val context = LocalContext.current
  val drawerState = rememberDrawerState(DrawerValue.Closed)
  val scope = rememberCoroutineScope()
  var exportInProgress by remember { mutableStateOf(false) }
  var importInProgress by remember { mutableStateOf(false) }

  val runImport: (Uri) -> Unit = import@{ uri ->
    if (exportInProgress || importInProgress) return@import
    importInProgress = true
    scope.launch {
      val resultMessage = try {
        ImportManager.importFromZip(context, uri)
        "Import finished."
      } catch (e: Exception) {
        "Import failed: ${e.message ?: "Unknown error"}"
      }

      Toast.makeText(context, resultMessage, Toast.LENGTH_LONG).show()
      importInProgress = false
      drawerState.close()
    }
  }

  val runExport: () -> Unit = export@{
    if (exportInProgress || importInProgress) return@export
    exportInProgress = true
    scope.launch {
      val resultMessage = try {
        val exportResult = ExportManager.createExport(context)
        "Export saved to ${exportResult.location} as ${exportResult.displayName}"
      } catch (e: Exception) {
        "Export failed: ${e.message ?: "Unknown error"}"
      }

      Toast.makeText(context, resultMessage, Toast.LENGTH_LONG).show()
      exportInProgress = false
      drawerState.close()
    }
  }

  val importLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
    onResult = { uri ->
      if (uri == null) {
        Toast.makeText(context, "Import canceled", Toast.LENGTH_SHORT).show()
      } else {
        runImport(uri)
      }
    }
  )

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
    onResult = { granted ->
      if (granted) {
        runExport()
      } else {
        Toast.makeText(context, "Storage permission is required for export on this Android version", Toast.LENGTH_LONG).show()
      }
    }
  )

  LaunchedEffect(Unit) {
    viewModel.start(context)
  }

  BackHandler(enabled = drawerState.isOpen) {
    scope.launch { drawerState.close() }
  }

  ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = {
      SettingsModal(
        exportInProgress = exportInProgress,
        importInProgress = importInProgress,
        onExportClick = {
          if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            val hasPermission = ContextCompat.checkSelfPermission(
              context,
              Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
              runExport()
            } else {
              permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
          } else {
            runExport()
          }
        },
        onImportClick = {
          if (!exportInProgress && !importInProgress) {
            importLauncher.launch(arrayOf("application/zip", "application/octet-stream"))
          }
        }
      )
    }
  ) {
    Scaffold { padding ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(padding)
      ) {
        Header(
          createStopwatch = { viewModel.addStopwatch(context) },
          openDrawer = { scope.launch { drawerState.open() } }
        )

        LazyColumn {
          items(viewModel.stopwatches, key = { it.id }) {
            StopwatchCard(it, viewModel, onNavigateToAnalytics)
          }
        }
      }
    }
  }
}

@Composable
fun Header(
  createStopwatch: () -> Unit,
  openDrawer: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .background(MaterialTheme.colorScheme.background)
      .padding(horizontal = 16.dp, vertical = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    FloatingActionButton(
      onClick = openDrawer,
      modifier = Modifier.size(48.dp),
    ) {
      Icon(
        imageVector = Icons.Default.Menu,
        contentDescription = "Open drawer"
      )
    }
    Text(
      text = "PersisTimer",
      style = MaterialTheme.typography.headlineLarge,
      color = MaterialTheme.colorScheme.primary
    )
    FloatingActionButton(
      onClick = createStopwatch,
      modifier = Modifier.size(48.dp)
    ) {
      Icon(
        imageVector = Icons.Default.Add,
        contentDescription = "Add Stopwatch"
      )
    }
  }
}
