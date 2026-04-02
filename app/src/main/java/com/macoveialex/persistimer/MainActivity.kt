package com.macoveialex.persistimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.macoveialex.persistimer.ui.ApplicationNavigationController
import com.macoveialex.persistimer.ui.theme.PersisTimerTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PersisTimerTheme {
        Surface(modifier = Modifier) {
          val navController = rememberNavController()
          ApplicationNavigationController(navController = navController)
        }
      }
    }
  }
}

