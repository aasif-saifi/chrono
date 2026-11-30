package com.example.data.repository

import com.example.data.local.AlarmDao
import com.example.data.local.AlarmEntity
import com.example.model.Alarm
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AlarmRepository(private val alarmDao: AlarmDao) {

    val alarms: Flow<List<Alarm>> = alarmDao.observeAllAlarms().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun getEnabledAlarms(): List<Alarm> =
        alarmDao.getEnabledAlarms().map { it.toDomain() }

    suspend fun getAlarmById(id: Long): Alarm? =
        alarmDao.getAlarmById(id)?.toDomain()

    suspend fun saveAlarm(alarm: Alarm): Long {
        val entity = AlarmEntity.fromDomain(alarm)
        return if (alarm.id == 0L) {
            alarmDao.insertAlarm(entity)
        } else {
            alarmDao.updateAlarm(entity)
            alarm.id
        }
    }

    suspend fun setAlarmEnabled(id: Long, enabled: Boolean): Alarm? {
        val existing = alarmDao.getAlarmById(id)?.toDomain() ?: return null
        val updated = existing.copy(isEnabled = enabled)
        alarmDao.updateAlarm(AlarmEntity.fromDomain(updated))
        return updated
    }

    suspend fun deleteAlarm(id: Long) {
        alarmDao.deleteAlarmById(id)
    }
}
