package com.macoveialex.persistimer.model

import kotlinx.serialization.Serializable
import java.util.Locale

@Serializable
data class Stopwatch(
    val id: Int = 0,
    val label: String = "Timer",
    val elapsedTime: Long = 0L,
    val baseTime: Long = 0L,
) {
    fun isRunning(): Boolean {
        return baseTime > 0L
    }

    private fun totalMillis(currentTime: Long): Long {
        return if (isRunning()) elapsedTime + (currentTime - baseTime) else elapsedTime
    }

    fun formatTime(currentTime: Long): String {
        val totalSeconds = totalMillis(currentTime) / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
    }
}
