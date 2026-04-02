package com.macoveialex.persistimer.ui.screens.analytics

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.macoveialex.persistimer.viewmodel.AnalyticsViewModel

@Composable
fun AnalyticsScreen(viewModel: AnalyticsViewModel = viewModel(), stopwatchId: Int) {
  val context = LocalContext.current
  val durations = viewModel.dailyDurations

  val maxDuration = remember(durations) {
    durations.maxOfOrNull { it.totalDuration }?.takeIf { it > 0 } ?: 1L
  }

  LaunchedEffect(stopwatchId) {
    viewModel.start(context, stopwatchId)
  }

  Scaffold { padding ->
    Column(modifier = Modifier.padding(padding)) {
      AnalyticsHeader(
        year = viewModel.selectedYear,
        month = viewModel.selectedMonth,
        changeMonthBy = { delta -> viewModel.changeMonthBy(delta) }
      )

      LazyColumn {
        // Daily bars
        itemsIndexed(durations, key = { _, item -> item.day }) { index, item ->
          AnalyticsRow(
            item = item,
            maxDuration = maxDuration
          )
        }
      }
    }
  }
}
