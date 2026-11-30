package com.example.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

@Serializable
sealed interface ChronoRoute {
    @Serializable
    data object Clock : ChronoRoute

    @Serializable
    data object Alarm : ChronoRoute

    @Serializable
    data object Stopwatch : ChronoRoute

    @Serializable
    data object Timer : ChronoRoute
}

enum class BottomNavDestination(
    val route: ChronoRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    CLOCK(
        route = ChronoRoute.Clock,
        label = "Clock",
        selectedIcon = Icons.Filled.AccessTimeFilled,
        unselectedIcon = Icons.Outlined.AccessTime,
        testTag = "nav_tab_clock"
    ),
    ALARM(
        route = ChronoRoute.Alarm,
        label = "Alarm",
        selectedIcon = Icons.Filled.Alarm,
        unselectedIcon = Icons.Outlined.Alarm,
        testTag = "nav_tab_alarm"
    ),
    STOPWATCH(
        route = ChronoRoute.Stopwatch,
        label = "Stopwatch",
        selectedIcon = Icons.Filled.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        testTag = "nav_tab_stopwatch"
    ),
    TIMER(
        route = ChronoRoute.Timer,
        label = "Timer",
        selectedIcon = Icons.Filled.HourglassBottom,
        unselectedIcon = Icons.Outlined.HourglassEmpty,
        testTag = "nav_tab_timer"
    )
}
