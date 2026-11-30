package com.example.model

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class ClockSettings(
    val is24HourFormat: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showSeconds: Boolean = true,
    val useDynamicColor: Boolean = false
)
