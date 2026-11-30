package com.example.viewmodel

import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alarm.AlarmScheduler
import com.example.alarm.TimerNotificationHelper
import com.example.alarm.TimerRingingService
import com.example.data.repository.TimerRepository
import com.example.model.TimerItem
import com.example.model.TimerState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TimerViewModel(
    private val appContext: Context,
    private val timerRepository: TimerRepository,
    private val alarmScheduler: AlarmScheduler,
    private val timerNotificationHelper: TimerNotificationHelper
) : ViewModel() {

    val timers: StateFlow<List<TimerItem>> = timerRepository.timers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _nowElapsedRealtime = MutableStateFlow(SystemClock.elapsedRealtime())
    val nowElapsedRealtime: StateFlow<Long> = _nowElapsedRealtime.asStateFlow()

    init {
        viewModelScope.launch {
            timers.collectLatest { list ->
                val running = list.filter { it.state == TimerState.RUNNING }
                timerNotificationHelper.updateOngoingTimerNotification(running)

                if (running.isNotEmpty()) {
                    while (isActive) {
                        val now = SystemClock.elapsedRealtime()
                        _nowElapsedRealtime.value = now
                        // Ensure UI transitions cleanly even if BroadcastReceiver takes a few ms
                        running.forEach { timer ->
                            if (timer.currentRemainingMillis(now) <= 0L && timer.state == TimerState.RUNNING) {
                                // Let TimerReceiver handle ringing; UI will show 00:00
                            }
                        }
                        delay(100L)
                    }
                } else {
                    _nowElapsedRealtime.value = SystemClock.elapsedRealtime()
                }
            }
        }
    }

    fun createTimer(durationMillis: Long, label: String, autoStart: Boolean = true) {
        if (durationMillis <= 0L) return
        viewModelScope.launch {
            val nowElapsed = SystemClock.elapsedRealtime()
            val nowWall = System.currentTimeMillis()
            val cleanLabel = label.trim().ifBlank { "Timer" }
            val newTimer = TimerItem(
                label = cleanLabel,
                totalDurationMillis = durationMillis,
                remainingMillis = durationMillis,
                targetEndElapsedMillis = if (autoStart) nowElapsed + durationMillis else null,
                targetEndWallClockMillis = if (autoStart) nowWall + durationMillis else null,
                state = if (autoStart) TimerState.RUNNING else TimerState.IDLE
            )
            val id = timerRepository.insertTimer(newTimer)
            if (autoStart) {
                alarmScheduler.scheduleTimer(newTimer.copy(id = id), nowWall + durationMillis)
            }
        }
    }

    fun startOrResumeTimer(timer: TimerItem) {
        viewModelScope.launch {
            val remaining = if (timer.remainingMillis > 0L) timer.remainingMillis else timer.totalDurationMillis
            if (remaining <= 0L) return@launch
            val nowElapsed = SystemClock.elapsedRealtime()
            val nowWall = System.currentTimeMillis()
            val updated = timer.copy(
                remainingMillis = remaining,
                targetEndElapsedMillis = nowElapsed + remaining,
                targetEndWallClockMillis = nowWall + remaining,
                state = TimerState.RUNNING
            )
            timerRepository.updateTimer(updated)
            alarmScheduler.scheduleTimer(updated, nowWall + remaining)
        }
    }

    fun pauseTimer(timer: TimerItem) {
        if (timer.state != TimerState.RUNNING) return
        viewModelScope.launch {
            alarmScheduler.cancelTimer(timer.id)
            val nowElapsed = SystemClock.elapsedRealtime()
            val remaining = timer.currentRemainingMillis(nowElapsed)
            val updated = timer.copy(
                remainingMillis = remaining,
                targetEndElapsedMillis = null,
                targetEndWallClockMillis = null,
                state = TimerState.PAUSED
            )
            timerRepository.updateTimer(updated)
        }
    }

    fun resetTimer(timer: TimerItem) {
        viewModelScope.launch {
            alarmScheduler.cancelTimer(timer.id)
            if (timer.state == TimerState.FINISHED) {
                appContext.stopService(Intent(appContext, TimerRingingService::class.java))
            }
            val updated = timer.copy(
                remainingMillis = timer.totalDurationMillis,
                targetEndElapsedMillis = null,
                targetEndWallClockMillis = null,
                state = TimerState.IDLE
            )
            timerRepository.updateTimer(updated)
        }
    }

    fun addOneMinute(timer: TimerItem) {
        viewModelScope.launch {
            val extraMillis = 60_000L
            val nowElapsed = SystemClock.elapsedRealtime()
            val nowWall = System.currentTimeMillis()
            if (timer.state == TimerState.FINISHED) {
                appContext.stopService(Intent(appContext, TimerRingingService::class.java))
            }
            when (timer.state) {
                TimerState.RUNNING -> {
                    val currentRem = timer.currentRemainingMillis(nowElapsed)
                    val newRem = currentRem + extraMillis
                    val updated = timer.copy(
                        totalDurationMillis = timer.totalDurationMillis + extraMillis,
                        remainingMillis = newRem,
                        targetEndElapsedMillis = nowElapsed + newRem,
                        targetEndWallClockMillis = nowWall + newRem,
                        state = TimerState.RUNNING
                    )
                    timerRepository.updateTimer(updated)
                    alarmScheduler.scheduleTimer(updated, nowWall + newRem)
                }
                TimerState.FINISHED -> {
                    val updated = timer.copy(
                        totalDurationMillis = timer.totalDurationMillis + extraMillis,
                        remainingMillis = extraMillis,
                        targetEndElapsedMillis = nowElapsed + extraMillis,
                        targetEndWallClockMillis = nowWall + extraMillis,
                        state = TimerState.RUNNING
                    )
                    timerRepository.updateTimer(updated)
                    alarmScheduler.scheduleTimer(updated, nowWall + extraMillis)
                }
                TimerState.IDLE, TimerState.PAUSED -> {
                    val newRem = timer.remainingMillis + extraMillis
                    val updated = timer.copy(
                        totalDurationMillis = timer.totalDurationMillis + extraMillis,
                        remainingMillis = newRem
                    )
                    timerRepository.updateTimer(updated)
                }
            }
        }
    }

    fun deleteTimer(timer: TimerItem) {
        viewModelScope.launch {
            alarmScheduler.cancelTimer(timer.id)
            if (timer.state == TimerState.FINISHED) {
                appContext.stopService(Intent(appContext, TimerRingingService::class.java))
            }
            timerRepository.deleteTimer(timer.id)
        }
    }
}
