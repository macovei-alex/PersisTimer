package com.macoveialex.persistimer.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Interval(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val stopwatchId: Int,
  val start: Long,
  val stop: Long
)
