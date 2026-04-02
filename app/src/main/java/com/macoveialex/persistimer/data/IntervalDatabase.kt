package com.macoveialex.persistimer.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.macoveialex.persistimer.model.Interval

@Database(entities = [Interval::class], version = 1)
abstract class IntervalDatabase : RoomDatabase() {
  abstract fun intervalDao(): IntervalDao

  companion object {
    @Volatile
    private var INSTANCE: IntervalDatabase? = null

    fun getInstance(context: Context): IntervalDatabase =
      INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          IntervalDatabase::class.java,
          "interval_db"
        ).build().also { INSTANCE = it }
      }

    fun closeInstance() {
      synchronized(this) {
        INSTANCE?.close()
        INSTANCE = null
      }
    }
  }
}
