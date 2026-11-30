package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alarm.AlarmScheduler
import com.example.data.repository.AlarmRepository
import com.example.model.Alarm
import com.example.utils.TimeFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NextAlarmSummary(
    val alarm: Alarm,
    val triggerAtMillis: Long,
    val countdownText: String
)

class AlarmViewModel(
    private val alarmRepository: AlarmRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val minuteTicker = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(15_000L)
        }
    }

    val alarms: StateFlow<List<Alarm>> = alarmRepository.alarms
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val nextAlarmSummary: StateFlow<NextAlarmSummary?> = combine(alarms, minuteTicker) { list, now ->
        val enabled = list.filter { it.isEnabled }
        if (enabled.isEmpty()) return@combine null
        enabled.map { alarm ->
            val trigger = TimeFormatter.computeNextAlarmTriggerMillis(alarm, now)
            NextAlarmSummary(
                alarm = alarm,
                triggerAtMillis = trigger,
                countdownText = TimeFormatter.formatTimeUntil(trigger, now)
            )
        }.minByOrNull { it.triggerAtMillis }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    fun saveAlarm(alarm: Alarm) {
        viewModelScope.launch {
            val savedId = alarmRepository.saveAlarm(alarm)
            val savedAlarm = alarm.copy(id = savedId)
            if (savedAlarm.isEnabled) {
                val triggerMillis = alarmScheduler.scheduleAlarm(savedAlarm)
                val until = TimeFormatter.formatTimeUntil(triggerMillis)
                _events.emit("Alarm set for $until")
            } else {
                alarmScheduler.cancelAlarm(savedId)
            }
        }
    }

    fun toggleAlarm(alarm: Alarm, enabled: Boolean) {
        viewModelScope.launch {
            val updated = alarmRepository.setAlarmEnabled(alarm.id, enabled) ?: return@launch
            if (enabled) {
                val triggerMillis = alarmScheduler.scheduleAlarm(updated)
                val until = TimeFormatter.formatTimeUntil(triggerMillis)
                _events.emit("Alarm set for $until")
            } else {
                alarmScheduler.cancelAlarm(updated.id)
            }
        }
    }

    fun deleteAlarm(alarm: Alarm) {
        viewModelScope.launch {
            alarmScheduler.cancelAlarm(alarm.id)
            alarmRepository.deleteAlarm(alarm.id)
            _events.emit("Alarm deleted")
        }
    }
}
