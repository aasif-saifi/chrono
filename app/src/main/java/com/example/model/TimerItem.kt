package com.example.model

enum class TimerState {
    IDLE,
    RUNNING,
    PAUSED,
    FINISHED
}

data class TimerItem(
    val id: Long = 0L,
    val label: String = "Timer",
    val totalDurationMillis: Long,
    val remainingMillis: Long,
    val targetEndElapsedMillis: Long? = null,
    val targetEndWallClockMillis: Long? = null,
    val state: TimerState = TimerState.IDLE,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun currentRemainingMillis(nowElapsedRealtime: Long): Long {
        return when (state) {
            TimerState.RUNNING -> {
                val end = targetEndElapsedMillis ?: return remainingMillis
                (end - nowElapsedRealtime).coerceAtLeast(0L)
            }
            TimerState.FINISHED -> 0L
            TimerState.IDLE, TimerState.PAUSED -> remainingMillis.coerceAtLeast(0L)
        }
    }

    fun progressFraction(nowElapsedRealtime: Long): Float {
        if (totalDurationMillis <= 0L) return 0f
        val rem = currentRemainingMillis(nowElapsedRealtime)
        return (rem.toFloat() / totalDurationMillis.toFloat()).coerceIn(0f, 1f)
    }
}
