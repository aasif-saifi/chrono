package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.Alarm

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val hour: Int,
    val minute: Int,
    val label: String,
    val isEnabled: Boolean,
    val repeatDaysMask: Int,
    val soundUri: String?,
    val soundName: String,
    val vibrate: Boolean,
    val snoozeMinutes: Int,
    val createdAt: Long
) {
    fun toDomain(): Alarm = Alarm(
        id = id,
        hour = hour,
        minute = minute,
        label = label,
        isEnabled = isEnabled,
        repeatDaysMask = repeatDaysMask,
        soundUri = soundUri,
        soundName = soundName,
        vibrate = vibrate,
        snoozeMinutes = snoozeMinutes,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(alarm: Alarm): AlarmEntity = AlarmEntity(
            id = alarm.id,
            hour = alarm.hour,
            minute = alarm.minute,
            label = alarm.label,
            isEnabled = alarm.isEnabled,
            repeatDaysMask = alarm.repeatDaysMask,
            soundUri = alarm.soundUri,
            soundName = alarm.soundName,
            vibrate = alarm.vibrate,
            snoozeMinutes = alarm.snoozeMinutes,
            createdAt = alarm.createdAt
        )
    }
}
