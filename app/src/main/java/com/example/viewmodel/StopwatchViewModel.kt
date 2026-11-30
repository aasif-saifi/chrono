package com.example.viewmodel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.SettingsRepository
import com.example.model.LapRecord
import com.example.model.StopwatchState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class StopwatchViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val stopwatchState: StateFlow<StopwatchState> = settingsRepository.stopwatchState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = StopwatchState()
        )

    private val _elapsedMillis = MutableStateFlow(0L)
    val elapsedMillis: StateFlow<Long> = _elapsedMillis.asStateFlow()

    init {
        viewModelScope.launch {
            stopwatchState.collectLatest { state ->
                if (state.isRunning) {
                    while (isActive) {
                        _elapsedMillis.value = state.currentElapsedMillis(SystemClock.elapsedRealtime())
                        delay(20L)
                    }
                } else {
                    _elapsedMillis.value = state.accumulatedMillis
                }
            }
        }
    }

    fun startOrResume() {
        val current = stopwatchState.value
        if (current.isRunning) return
        val updated = current.copy(
            isRunning = true,
            startElapsedRealtimeMillis = SystemClock.elapsedRealtime()
        )
        viewModelScope.launch {
            settingsRepository.saveStopwatchState(updated)
        }
    }

    fun pause() {
        val current = stopwatchState.value
        if (!current.isRunning) return
        val nowElapsed = current.currentElapsedMillis(SystemClock.elapsedRealtime())
        val updated = current.copy(
            isRunning = false,
            startElapsedRealtimeMillis = 0L,
            accumulatedMillis = nowElapsed
        )
        viewModelScope.launch {
            settingsRepository.saveStopwatchState(updated)
        }
    }

    fun reset() {
        viewModelScope.launch {
            settingsRepository.saveStopwatchState(StopwatchState())
        }
    }

    fun recordLap() {
        val current = stopwatchState.value
        val totalNow = current.currentElapsedMillis(SystemClock.elapsedRealtime())
        if (totalNow <= 0L) return

        val previousTotal = current.laps.firstOrNull()?.totalElapsedMillis ?: 0L
        val lapDuration = (totalNow - previousTotal).coerceAtLeast(1L)
        val newLap = LapRecord(
            lapNumber = current.laps.size + 1,
            lapDurationMillis = lapDuration,
            totalElapsedMillis = totalNow
        )

        // Most recent lap at the top
        val updatedLapsRaw = listOf(newLap) + current.laps
        val updatedLaps = markFastestAndSlowest(updatedLapsRaw)

        viewModelScope.launch {
            settingsRepository.saveStopwatchState(
                current.copy(laps = updatedLaps)
            )
        }
    }

    private fun markFastestAndSlowest(laps: List<LapRecord>): List<LapRecord> {
        if (laps.size < 2) {
            return laps.map { it.copy(isFastest = false, isSlowest = false) }
        }
        val minDuration = laps.minOf { it.lapDurationMillis }
        val maxDuration = laps.maxOf { it.lapDurationMillis }
        if (minDuration == maxDuration) {
            return laps.map { it.copy(isFastest = false, isSlowest = false) }
        }
        return laps.map { lap ->
            lap.copy(
                isFastest = lap.lapDurationMillis == minDuration,
                isSlowest = lap.lapDurationMillis == maxDuration
            )
        }
    }
}
