package com.macoveialex.persistimer.viewmodel

import android.content.Context
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.macoveialex.persistimer.data.IntervalDao
import com.macoveialex.persistimer.data.IntervalDatabase
import com.macoveialex.persistimer.model.DailyDuration
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Month
import java.time.format.DateTimeFormatter

class AnalyticsViewModel : ViewModel() {
  private lateinit var intervalDao: IntervalDao

  var dailyDurations by mutableStateOf<List<DailyDuration>>(emptyList())
    private set

  var selectedMonth: Month by mutableStateOf(LocalDate.now().month)
    private set

  var selectedYear by mutableIntStateOf(LocalDate.now().year)
    private set

  private var currentStopwatchId: Int = -1
  private val cache = mutableMapOf<Pair<Month, Int>, List<DailyDuration>>()

  fun start(context: Context, stopwatchId: Int) {
    intervalDao = IntervalDatabase.getInstance(context).intervalDao()
    currentStopwatchId = stopwatchId

    val current = LocalDate.of(selectedYear, selectedMonth, 1)
    preloadSurroundingMonths(current)
  }

  fun changeMonthBy(delta: Int) {
    val newDate = LocalDate.of(selectedYear, selectedMonth, 1).plusMonths(delta.toLong())
    selectedMonth = newDate.month
    selectedYear = newDate.year

    val key = selectedMonth to selectedYear
    dailyDurations = cache[key] ?: emptyList()

    // Preload again just in case if user jumps multiple months
    preloadSurroundingMonths(newDate)
  }

  private fun preloadSurroundingMonths(centerDate: LocalDate) {
    val monthsToLoad = (-2..2).map { offset -> centerDate.plusMonths(offset.toLong()) }

    viewModelScope.launch {
      monthsToLoad.forEach { date ->
        val key = date.month to date.year
        if (cache.containsKey(key)) return@forEach

        val monthStr = "%02d".format(date.monthValue)
        val yearStr = date.year.toString()

        val rawDurations = intervalDao.getDailyDurationsForSpecificMonth(
          stopwatchId = currentStopwatchId,
          month = monthStr,
          year = yearStr
        )
        val filled = fillMissingDays(rawDurations, date.month, date.year)
        cache[key] = filled

        // If the loaded month is the currently selected one, update UI
        if (date.month == selectedMonth && date.year == selectedYear) {
          dailyDurations = filled
        }
      }
    }
  }

  private fun fillMissingDays(
    durations: List<DailyDuration>,
    month: Month,
    year: Int
  ): List<DailyDuration> {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val firstDay = LocalDate.of(year, month, 1)
    val lastDay = firstDay.withDayOfMonth(firstDay.lengthOfMonth())

    val map = durations.associateBy { it.day }

    return generateSequence(firstDay) { it.plusDays(1) }
      .takeWhile { it <= lastDay }
      .map { date ->
        val dayStr = date.format(formatter)
        map[dayStr] ?: DailyDuration(dayStr, 0L)
      }
      .toList()
  }
}

