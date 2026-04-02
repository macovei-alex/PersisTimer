package com.macoveialex.persistimer.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.macoveialex.persistimer.model.DailyDuration

import com.macoveialex.persistimer.model.Interval
import com.macoveialex.persistimer.model.MonthlyDuration
import java.time.Month

@Dao
interface IntervalDao {
  @Insert
  suspend fun insert(interval: Interval)

  @Query("SELECT * FROM Interval ORDER BY start ASC")
  suspend fun getAll(): List<Interval>

  @Query("DELETE FROM Interval WHERE stopwatchId = :stopwatchId")
  suspend fun clearAll(stopwatchId: Int)

  @Query("""
  SELECT 
    date(start / 1000, 'unixepoch') AS day,
    SUM((stop - start) / 1000) AS totalDuration
  FROM Interval
  WHERE stopwatchId = :stopwatchId
    AND strftime('%m', start / 1000, 'unixepoch') = :month
    AND strftime('%Y', start / 1000, 'unixepoch') = :year
  GROUP BY day
  ORDER BY day ASC
""")
  suspend fun getDailyDurationsForSpecificMonth(
    stopwatchId: Int,
    month: String,
    year: String
  ): List<DailyDuration>

  @Query("""
    SELECT 
      strftime('%Y-%m', start / 1000, 'unixepoch') as month,
      SUM((stop - start) / 1000) as totalDuration
    FROM Interval
    WHERE stopwatchId = :stopwatchId
    GROUP BY month
    ORDER BY month ASC
  """)
  suspend fun getMonthlyDurations(stopwatchId: Int): List<MonthlyDuration>
}

