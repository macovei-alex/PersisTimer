package com.macoveialex.persistimer.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class SettingsViewModel : ViewModel() {
  private val _enableNotifications = mutableStateOf(false)
  val enableNotifications: State<Boolean> = _enableNotifications

  fun setEnableNotifications(enabled: Boolean) {
    _enableNotifications.value = enabled
  }
}