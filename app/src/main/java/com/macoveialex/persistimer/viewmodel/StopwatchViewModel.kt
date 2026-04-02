package com.macoveialex.persistimer.viewmodel

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.macoveialex.persistimer.data.IntervalDao
import com.macoveialex.persistimer.data.IntervalDatabase
import com.macoveialex.persistimer.data.StopwatchDataStore
import com.macoveialex.persistimer.model.Interval
import com.macoveialex.persistimer.model.Stopwatch
import kotlinx.coroutines.*
import kotlinx.serialization.json.Json

class StopwatchViewModel : ViewModel() {

  private lateinit var intervalDao: IntervalDao
  val stopwatches = mutableStateListOf<Stopwatch>()
  private var tickJob: Job? = null

  fun printIntervals() {
    viewModelScope.launch {
      val intervals = intervalDao.getAll()
      intervals.forEach { interval ->
        println("Interval: ${interval.stopwatchId}, Start: ${interval.start}, Stop: ${interval.stop}")
      }
    }
  }

  fun start(context: Context) {
    intervalDao = IntervalDatabase.getInstance(context).intervalDao()
    loadStopwatches(context)
    startTicking()
  }

  fun addStopwatch(context: Context) {
    val newId = stopwatches.maxOfOrNull { it.id }?.plus(1) ?: 0
    stopwatches.add(Stopwatch(id = newId, label = "Timer"))
    persistStopwatches(context)
  }

  fun startStopwatch(context: Context, id: Int) {
    val now = System.currentTimeMillis()
    updateStopwatch(context, id) {
      if (!it.isRunning()) {
        it.copy(baseTime = now)
      } else it
    }
  }

  fun pauseStopwatch(context: Context, id: Int) {
    val now = System.currentTimeMillis()

    val stopwatch = stopwatches.find { it.id == id }
    if (stopwatch == null) return

    updateStopwatch(context, id) { if (stopwatch.isRunning()) {
      stopwatch.copy(elapsedTime = stopwatch.elapsedTime + (now - stopwatch.baseTime), baseTime = 0)
    } else stopwatch }

    viewModelScope.launch {
      val newInterval = Interval(
        stopwatchId = id,
        start = stopwatch.baseTime,
        stop = now,
      )
      println(newInterval)
      intervalDao.insert(newInterval)
    }
  }

  fun resetStopwatch(context: Context, id: Int) {
    updateStopwatch(context, id) {
      if (it.isRunning()) {
        it.copy(elapsedTime = 0L, baseTime = System.currentTimeMillis())
      } else {
        it.copy(elapsedTime = 0L, baseTime = 0L)
      }
    }
    viewModelScope.launch {
      intervalDao.clearAll(id)
    }
  }

  fun deleteStopwatch(context: Context, id: Int) {
    stopwatches.removeIf { it.id == id }
    persistStopwatches(context)
    viewModelScope.launch {
      intervalDao.clearAll(id)
    }
  }

  fun updateStopwatch(context: Context, id: Int, update: (Stopwatch) -> Stopwatch) {
    stopwatches.indexOfFirst { it.id == id }.takeIf { it >= 0 }?.let { index ->
      stopwatches[index] = update(stopwatches[index])
    } ?: return
    persistStopwatches(context)
  }

  private fun startTicking() {
    tickJob?.cancel()
    tickJob = viewModelScope.launch {
      while (isActive) {
        delay(500L)
      }
    }
  }

  private fun persistStopwatches(context: Context) {
    val json = Json.encodeToString(stopwatches.toList())
    viewModelScope.launch {
      try {
        StopwatchDataStore.save(context, json)
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }

  private fun loadStopwatches(context: Context) {
    viewModelScope.launch {
      try {
        val json = StopwatchDataStore.load(context)
        if (json != null) {
          val list = Json.decodeFromString<List<Stopwatch>>(json)
          if (stopwatches.isNotEmpty()) {
            stopwatches.clear()
          }
          stopwatches.addAll(list)
        }
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    tickJob?.cancel()
  }
}

