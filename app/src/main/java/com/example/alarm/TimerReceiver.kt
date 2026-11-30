package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.example.ChronoApplication
import com.example.model.TimerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TimerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as ChronoApplication
        val timerId = intent.getLongExtra(AlarmScheduler.EXTRA_TIMER_ID, -1L)
        val timerLabel = intent.getStringExtra(AlarmScheduler.EXTRA_TIMER_LABEL) ?: "Timer"

        when (intent.action) {
            ACTION_TIMER_FINISHED -> {
                if (timerId == -1L) return
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val timer = app.container.timerRepository.getTimerById(timerId)
                        if (timer != null && timer.state == TimerState.RUNNING) {
                            app.container.timerRepository.updateTimer(
                                timer.copy(
                                    remainingMillis = 0L,
                                    targetEndElapsedMillis = null,
                                    targetEndWallClockMillis = null,
                                    state = TimerState.FINISHED
                                )
                            )
                            val serviceIntent = Intent(context, TimerRingingService::class.java).apply {
                                putExtra(AlarmScheduler.EXTRA_TIMER_ID, timer.id)
                                putExtra(AlarmScheduler.EXTRA_TIMER_LABEL, timer.label)
                            }
                            ContextCompat.startForegroundService(context, serviceIntent)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            ACTION_STOP_TIMER_RING -> {
                context.stopService(Intent(context, TimerRingingService::class.java))
                if (timerId != -1L) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val timer = app.container.timerRepository.getTimerById(timerId)
                            if (timer != null && timer.state == TimerState.FINISHED) {
                                app.container.timerRepository.updateTimer(
                                    timer.copy(
                                        remainingMillis = timer.totalDurationMillis,
                                        state = TimerState.IDLE
                                    )
                                )
                            }
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            }

            ACTION_ADD_ONE_MINUTE -> {
                context.stopService(Intent(context, TimerRingingService::class.java))
                if (timerId != -1L) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val timer = app.container.timerRepository.getTimerById(timerId)
                            if (timer != null) {
                                val extraMillis = 60_000L
                                val nowElapsed = SystemClock.elapsedRealtime()
                                val nowWall = System.currentTimeMillis()
                                val updated = timer.copy(
                                    label = timerLabel,
                                    totalDurationMillis = timer.totalDurationMillis + extraMillis,
                                    remainingMillis = extraMillis,
                                    targetEndElapsedMillis = nowElapsed + extraMillis,
                                    targetEndWallClockMillis = nowWall + extraMillis,
                                    state = TimerState.RUNNING
                                )
                                app.container.timerRepository.updateTimer(updated)
                                app.container.alarmScheduler.scheduleTimer(updated, nowWall + extraMillis)
                            }
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_TIMER_FINISHED = "com.example.action.TIMER_FINISHED"
        const val ACTION_STOP_TIMER_RING = "com.example.action.STOP_TIMER_RING"
        const val ACTION_ADD_ONE_MINUTE = "com.example.action.ADD_ONE_MINUTE"
    }
}
