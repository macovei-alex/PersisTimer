package com.macoveialex.persistimer.ui.screens.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun AnalyticsHeader(
  year: Int,
  month: Month,
  changeMonthBy: (Int) -> Unit
) {
  val headerShape = RoundedCornerShape(
    topStart = 0.dp,
    topEnd = 0.dp,
    bottomEnd = 32.dp,
    bottomStart = 32.dp
  )

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(headerShape)
      .background(MaterialTheme.colorScheme.primaryContainer)
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    IconButton(onClick = { changeMonthBy(-1) }) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = "Previous Month",
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.size(32.dp)
      )
    }

    val monthYear = "${month.getDisplayName(TextStyle.FULL, Locale.getDefault())}, $year"
    Text(
      text = monthYear,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onPrimaryContainer
    )

    IconButton(onClick = { changeMonthBy(1) }) {
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = "Next Month",
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.size(32.dp)
      )
    }
  }
}