package com.example.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.navigation.BottomNavDestination
import com.example.navigation.ChronoRoute
import com.example.ui.components.SettingsDialog
import com.example.ui.screens.AlarmScreen
import com.example.ui.screens.ClockScreen
import com.example.ui.screens.StopwatchScreen
import com.example.ui.screens.TimerScreen
import com.example.utils.HapticHelper
import com.example.viewmodel.AlarmViewModel
import com.example.viewmodel.ClockViewModel
import com.example.viewmodel.SettingsViewModel
import com.example.viewmodel.StopwatchViewModel
import com.example.viewmodel.TimerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChronoApp(
    clockViewModel: ClockViewModel,
    alarmViewModel: AlarmViewModel,
    stopwatchViewModel: StopwatchViewModel,
    timerViewModel: TimerViewModel,
    settingsViewModel: SettingsViewModel,
    initialTab: String? = null
) {
    val navController = rememberNavController()
    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val nowMillis by clockViewModel.nowMillis.collectAsStateWithLifecycle()
    val worldCities by clockViewModel.worldCities.collectAsStateWithLifecycle()
    val alarms by alarmViewModel.alarms.collectAsStateWithLifecycle()
    val nextAlarmSummary by alarmViewModel.nextAlarmSummary.collectAsStateWithLifecycle()
    val stopwatchState by stopwatchViewModel.stopwatchState.collectAsStateWithLifecycle()
    val elapsedMillis by stopwatchViewModel.elapsedMillis.collectAsStateWithLifecycle()
    val timers by timerViewModel.timers.collectAsStateWithLifecycle()
    val nowElapsedRealtime by timerViewModel.nowElapsedRealtime.collectAsStateWithLifecycle()

    LaunchedEffect(alarmViewModel) {
        alarmViewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(initialTab) {
        if (initialTab == "timer") {
            navController.navigate(ChronoRoute.Timer) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val activeTab = BottomNavDestination.entries.firstOrNull { dest ->
        currentDestination?.hierarchy?.any { it.hasRoute(dest.route::class) } == true
    } ?: BottomNavDestination.CLOCK

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = activeTab.label,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                HapticHelper.performClickHaptic(haptic)
                                showSettingsDialog = true
                            },
                            modifier = Modifier.testTag("settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Clock Settings"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 4.dp
                    ) {
                        BottomNavDestination.entries.forEach { dest ->
                            val selected = activeTab == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    HapticHelper.performClickHaptic(haptic)
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        BottomNavDestination.entries.forEach { dest ->
                            val selected = activeTab == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    HapticHelper.performClickHaptic(haptic)
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ChronoRoute.Clock,
                    enterTransition = { fadeIn(animationSpec = tween(220)) },
                    exitTransition = { fadeOut(animationSpec = tween(180)) },
                    modifier = Modifier.weight(1f)
                ) {
                    composable<ChronoRoute.Clock> {
                        ClockScreen(
                            nowMillis = nowMillis,
                            worldCities = worldCities,
                            settings = settings,
                            onToggle24Hour = settingsViewModel::toggle24HourFormat,
                            onAddCity = clockViewModel::addCity,
                            onRemoveCity = clockViewModel::removeCity,
                            onMoveCityUp = clockViewModel::moveCityUp,
                            onMoveCityDown = clockViewModel::moveCityDown
                        )
                    }

                    composable<ChronoRoute.Alarm> {
                        AlarmScreen(
                            alarms = alarms,
                            nextAlarmSummary = nextAlarmSummary,
                            is24HourFormat = settings.is24HourFormat,
                            onSaveAlarm = alarmViewModel::saveAlarm,
                            onToggleAlarm = alarmViewModel::toggleAlarm,
                            onDeleteAlarm = alarmViewModel::deleteAlarm
                        )
                    }

                    composable<ChronoRoute.Stopwatch> {
                        StopwatchScreen(
                            stopwatchState = stopwatchState,
                            elapsedMillis = elapsedMillis,
                            onStartOrResume = stopwatchViewModel::startOrResume,
                            onPause = stopwatchViewModel::pause,
                            onReset = stopwatchViewModel::reset,
                            onLap = stopwatchViewModel::recordLap
                        )
                    }

                    composable<ChronoRoute.Timer> {
                        TimerScreen(
                            timers = timers,
                            nowElapsedRealtime = nowElapsedRealtime,
                            onCreateTimer = timerViewModel::createTimer,
                            onStartOrResume = timerViewModel::startOrResumeTimer,
                            onPause = timerViewModel::pauseTimer,
                            onReset = timerViewModel::resetTimer,
                            onAddOneMinute = timerViewModel::addOneMinute,
                            onDelete = timerViewModel::deleteTimer
                        )
                    }
                }
            }
        }
    }

    if (showSettingsDialog) {
        SettingsDialog(
            settings = settings,
            on24HourChanged = settingsViewModel::set24HourFormat,
            onShowSecondsChanged = settingsViewModel::setShowSeconds,
            onThemeModeChanged = settingsViewModel::setThemeMode,
            onDynamicColorChanged = settingsViewModel::setUseDynamicColor,
            onDismiss = { showSettingsDialog = false }
        )
    }
}
