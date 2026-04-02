package com.macoveialex.persistimer.ui.screens.stopwatch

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

  LaunchedEffect(Unit) {
    viewModel.start(context)
  }

  BackHandler(enabled = drawerState.isOpen) {
    scope.launch { drawerState.close() }
  }

  ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = { SettingsModal() }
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
