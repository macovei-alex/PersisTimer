package com.macoveialex.persistimer.ui.screens.stopwatch

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.macoveialex.persistimer.model.Stopwatch
import com.macoveialex.persistimer.viewmodel.StopwatchViewModel
import kotlinx.coroutines.delay

@Composable
fun StopwatchCard(
  stopwatch: Stopwatch,
  viewModel: StopwatchViewModel,
  onNavigateToAnalytics: (Int) -> Unit
) {
  val context = LocalContext.current
  var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

  LaunchedEffect(key1 = stopwatch.id) {
    while (true) {
      currentTime = System.currentTimeMillis()
      delay(500L)
    }
  }

  val displayTime = stopwatch.formatTime(currentTime)

  var showEditDialog by remember { mutableStateOf(false) }

  Card(
    modifier = Modifier
      .padding(8.dp)
      .fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row {
        Column(modifier = Modifier.weight(0.8f)) {
          Text(text = stopwatch.label, style = MaterialTheme.typography.headlineSmall)
          Text(text = displayTime, style = MaterialTheme.typography.headlineMedium)
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
      ) {
        Button(onClick = {
          if (stopwatch.isRunning()) {
            viewModel.pauseStopwatch(context, stopwatch.id)
          } else {
            viewModel.startStopwatch(context, stopwatch.id)
          }
        }) {
            Icon(
              imageVector = if (stopwatch.isRunning()) Icons.Default.Pause else Icons.Default.PlayArrow,
              contentDescription = if (stopwatch.isRunning()) "Pause" else "Start"
            )
        }

        Button(onClick = { showEditDialog = true }) {
          Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = "Edit"
          )
        }

        Button(onClick = { onNavigateToAnalytics(stopwatch.id) }) {
          Icon(
            imageVector = Icons.Default.BarChart,
            contentDescription = "Navigate to Analytics",
          )
        }
      }
    }
  }


  if (showEditDialog) {
    val initialMillis = (stopwatch.elapsedTime
        + (if (stopwatch.isRunning()) System.currentTimeMillis() - stopwatch.baseTime else 0)
        )

    EditStopwatchDialog(
      isRunning = stopwatch.isRunning(),
      initialLabel = stopwatch.label,
      initialMillis,
      onConfirmEdit = { isRunning, newLabel, newTimeMillis ->
        viewModel.updateStopwatch(context, stopwatch.id) {
          if (!isRunning) {
            it.copy(
              label = newLabel,
              elapsedTime = newTimeMillis,
              baseTime = 0L
            )
          } else {
            it.copy(label = newLabel)
          }
        }
        showEditDialog = false
      },
      onDismiss = { showEditDialog = false },
      onReset = {
        viewModel.resetStopwatch(context, stopwatch.id)
        showEditDialog = false
      },
      onDelete = {
        viewModel.deleteStopwatch(context, stopwatch.id)
        showEditDialog = false
      }
    )
  }

}