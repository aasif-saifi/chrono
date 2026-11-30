package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.TimerItem
import com.example.model.TimerState

@Entity(tableName = "timers")
data class TimerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val label: String,
    val totalDurationMillis: Long,
    val remainingMillis: Long,
    val targetEndElapsedMillis: Long?,
    val targetEndWallClockMillis: Long?,
    val stateName: String,
    val createdAt: Long
) {
    fun toDomain(): TimerItem = TimerItem(
        id = id,
        label = label,
        totalDurationMillis = totalDurationMillis,
        remainingMillis = remainingMillis,
        targetEndElapsedMillis = targetEndElapsedMillis,
        targetEndWallClockMillis = targetEndWallClockMillis,
        state = runCatching { TimerState.valueOf(stateName) }.getOrDefault(TimerState.IDLE),
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(timer: TimerItem): TimerEntity = TimerEntity(
            id = timer.id,
            label = timer.label,
            totalDurationMillis = timer.totalDurationMillis,
            remainingMillis = timer.remainingMillis,
            targetEndElapsedMillis = timer.targetEndElapsedMillis,
            targetEndWallClockMillis = timer.targetEndWallClockMillis,
            stateName = timer.state.name,
            createdAt = timer.createdAt
        )
    }
}
