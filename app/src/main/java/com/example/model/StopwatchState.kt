package com.example.model

import kotlinx.serialization.Serializable

@Serializable
data class LapRecord(
    val lapNumber: Int,
    val lapDurationMillis: Long,
    val totalElapsedMillis: Long,
    val isFastest: Boolean = false,
    val isSlowest: Boolean = false
)

@Serializable
data class StopwatchState(
    val isRunning: Boolean = false,
    val startElapsedRealtimeMillis: Long = 0L,
    val accumulatedMillis: Long = 0L,
    val laps: List<LapRecord> = emptyList()
) {
    fun currentElapsedMillis(nowElapsedRealtime: Long): Long {
        return if (isRunning) {
            accumulatedMillis + (nowElapsedRealtime - startElapsedRealtimeMillis).coerceAtLeast(0L)
        } else {
            accumulatedMillis
        }
    }
}
