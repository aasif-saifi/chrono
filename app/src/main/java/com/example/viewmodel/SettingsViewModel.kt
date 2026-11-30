package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.SettingsRepository
import com.example.model.ClockSettings
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings: StateFlow<ClockSettings> = settingsRepository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ClockSettings()
        )

    fun set24HourFormat(is24Hour: Boolean) {
        viewModelScope.launch {
            settingsRepository.set24HourFormat(is24Hour)
        }
    }

    fun toggle24HourFormat() {
        viewModelScope.launch {
            settingsRepository.set24HourFormat(!settings.value.is24HourFormat)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setShowSeconds(show: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowSeconds(show)
        }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setUseDynamicColor(enabled)
        }
    }
}
