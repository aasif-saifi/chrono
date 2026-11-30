package com.example.data.repository

import com.example.data.local.TimerDao
import com.example.data.local.TimerEntity
import com.example.model.TimerItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TimerRepository(private val timerDao: TimerDao) {

    val timers: Flow<List<TimerItem>> = timerDao.observeAllTimers().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun getAllTimersOnce(): List<TimerItem> =
        timerDao.getAllTimersOnce().map { it.toDomain() }

    suspend fun getTimerById(id: Long): TimerItem? =
        timerDao.getTimerById(id)?.toDomain()

    suspend fun insertTimer(timer: TimerItem): Long =
        timerDao.insertTimer(TimerEntity.fromDomain(timer))

    suspend fun updateTimer(timer: TimerItem) {
        timerDao.updateTimer(TimerEntity.fromDomain(timer))
    }

    suspend fun deleteTimer(id: Long) {
        timerDao.deleteTimerById(id)
    }
}
