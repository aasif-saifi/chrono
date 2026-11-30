package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.alarm.TimerRingingService
import com.example.model.ClockSettings
import com.example.ui.ChronoApp
import com.example.ui.theme.ChronoTheme
import com.example.viewmodel.AlarmViewModel
import com.example.viewmodel.ChronoViewModelFactory
import com.example.viewmodel.ClockViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.StopwatchViewModel
import com.example.viewmodel.TimerViewModel

class MainActivity : ComponentActivity() {

    private var requestedTab by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestedTab = intent?.getStringExtra(TimerRingingService.EXTRA_OPEN_TAB)

        val app = application as ChronoApplication
        val factory = ChronoViewModelFactory(applicationContext, app.container)

        val clockViewModel = ViewModelProvider(this, factory)[ClockViewModel::class.java]
        val alarmViewModel = ViewModelProvider(this, factory)[AlarmViewModel::class.java]
        val stopwatchViewModel = ViewModelProvider(this, factory)[StopwatchViewModel::class.java]
        val timerViewModel = ViewModelProvider(this, factory)[TimerViewModel::class.java]
        val settingsViewModel = ViewModelProvider(this, factory)[SettingsViewModel::class.java]

        setContent {
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle(
                initialValue = ClockSettings()
            )

            ChronoTheme(
                themeMode = settings.themeMode,
                dynamicColor = settings.useDynamicColor
            ) {
                ChronoApp(
                    clockViewModel = clockViewModel,
                    alarmViewModel = alarmViewModel,
                    stopwatchViewModel = stopwatchViewModel,
                    timerViewModel = timerViewModel,
                    settingsViewModel = settingsViewModel,
                    initialTab = requestedTab
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedTab = intent.getStringExtra(TimerRingingService.EXTRA_OPEN_TAB)
    }
}
