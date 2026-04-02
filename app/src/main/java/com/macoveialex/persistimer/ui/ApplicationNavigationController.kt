package com.macoveialex.persistimer.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.macoveialex.persistimer.ui.screens.analytics.AnalyticsScreen
import com.macoveialex.persistimer.ui.screens.stopwatch.StopwatchScreen

@Composable
fun ApplicationNavigationController(navController: NavHostController) {
  NavHost(
    navController = navController,
    startDestination = "stopwatch"
  ) {
    composable("stopwatch") {
      StopwatchScreen(
        onNavigateToAnalytics = { stopwatchId ->
          navController.navigate("analytics/$stopwatchId")
        }
      )
    }
    composable("analytics/{stopwatchId}") { backStackEntry ->
      val stopwatchId =
        backStackEntry.arguments?.getString("stopwatchId")?.toIntOrNull() ?: return@composable
      AnalyticsScreen(stopwatchId = stopwatchId)
    }
  }
}