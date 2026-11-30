package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.AppContainer

class ChronoViewModelFactory(
    private val context: Context,
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(ClockViewModel::class.java) ->
                ClockViewModel(container.worldClockRepository) as T
            modelClass.isAssignableFrom(AlarmViewModel::class.java) ->
                AlarmViewModel(container.alarmRepository, container.alarmScheduler) as T
            modelClass.isAssignableFrom(StopwatchViewModel::class.java) ->
                StopwatchViewModel(container.settingsRepository) as T
            modelClass.isAssignableFrom(TimerViewModel::class.java) ->
                TimerViewModel(
                    appContext = context.applicationContext,
                    timerRepository = container.timerRepository,
                    alarmScheduler = container.alarmScheduler,
                    timerNotificationHelper = container.timerNotificationHelper
                ) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(container.settingsRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
