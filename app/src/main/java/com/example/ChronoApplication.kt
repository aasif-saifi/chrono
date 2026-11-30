package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.alarm.AlarmScheduler
import com.example.alarm.TimerNotificationHelper
import com.example.data.local.ChronoDatabase
import com.example.data.repository.AlarmRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.TimerRepository
import com.example.data.repository.WorldClockRepository

class AppContainer(application: Application) {
    private val database: ChronoDatabase by lazy {
        ChronoDatabase.getInstance(application)
    }

    val alarmRepository: AlarmRepository by lazy {
        AlarmRepository(database.alarmDao())
    }

    val worldClockRepository: WorldClockRepository by lazy {
        WorldClockRepository(database.worldCityDao())
    }

    val timerRepository: TimerRepository by lazy {
        TimerRepository(database.timerDao())
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(application)
    }

    val alarmScheduler: AlarmScheduler by lazy {
        AlarmScheduler(application)
    }

    val timerNotificationHelper: TimerNotificationHelper by lazy {
        TimerNotificationHelper(application)
    }
}

class ChronoApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return

            val alarmChannel = NotificationChannel(
                CHANNEL_ALARMS,
                getString(R.string.channel_alarms_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.channel_alarms_desc)
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }

            val timerChannel = NotificationChannel(
                CHANNEL_TIMERS,
                getString(R.string.channel_timers_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.channel_timers_desc)
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }

            val ongoingTimerChannel = NotificationChannel(
                CHANNEL_TIMER_ONGOING,
                "Running Timers",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Active countdown status"
                setShowBadge(false)
            }

            manager.createNotificationChannels(
                listOf(alarmChannel, timerChannel, ongoingTimerChannel)
            )
        }
    }

    companion object {
        const val CHANNEL_ALARMS = "chrono_alarms_channel"
        const val CHANNEL_TIMERS = "chrono_timers_channel"
        const val CHANNEL_TIMER_ONGOING = "chrono_timer_ongoing_channel"
    }
}
