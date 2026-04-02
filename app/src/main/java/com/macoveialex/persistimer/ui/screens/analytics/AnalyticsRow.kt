package com.macoveialex.persistimer.ui.screens.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.macoveialex.persistimer.model.DailyDuration
import java.util.Locale

@Composable
fun AnalyticsRow(item: DailyDuration, maxDuration: Long) {
  val fillFraction = item.totalDuration.toFloat() / maxDuration.toFloat()
  val roundShape = RoundedCornerShape(
    topStart = 4.dp,
    topEnd = 12.dp,
    bottomEnd = 12.dp,
    bottomStart = 4.dp
  )
  val day = item.day.split("-").last()
  val duration = formatDuration(item.totalDuration)

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(48.dp)
      .padding(horizontal = 8.dp, vertical = 4.dp)
  ) {
    // Background bar
    Box(
      modifier = Modifier
        .fillMaxWidth(fillFraction.coerceIn(0f, 1f))
        .fillMaxHeight()
        .clip(roundShape)
        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    )

    // Foreground Row
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(text = day)
      Text(text = duration)
    }
  }
}

fun formatDuration(seconds: Long): String {
  val h = seconds / 3600
  val m = (seconds % 3600) / 60
  val s = seconds % 60

  return buildString {
    if (h > 0) append("${h}h ")
    if (m > 0) append("${m}m ")
    if (s > 0) append("${s}s")
  }.trim()
}
