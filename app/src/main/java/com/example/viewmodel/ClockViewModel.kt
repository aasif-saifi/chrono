package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.WorldClockRepository
import com.example.model.CityCatalogEntry
import com.example.model.WorldCity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class ClockViewModel(
    private val worldClockRepository: WorldClockRepository
) : ViewModel() {

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    val worldCities: StateFlow<List<WorldCity>> = worldClockRepository.worldCities
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            while (isActive) {
                _nowMillis.value = System.currentTimeMillis()
                delay(50L)
            }
        }
    }

    fun addCity(entry: CityCatalogEntry) {
        viewModelScope.launch {
            val alreadyAdded = worldCities.value.any {
                it.cityName == entry.cityName && it.timeZoneId == entry.timeZoneId
            }
            if (!alreadyAdded) {
                worldClockRepository.addCity(entry)
            }
        }
    }

    fun removeCity(cityId: Long) {
        viewModelScope.launch {
            worldClockRepository.removeCity(cityId)
        }
    }

    fun moveCityUp(index: Int) {
        val current = worldCities.value.toMutableList()
        if (index <= 0 || index >= current.size) return
        val item = current.removeAt(index)
        current.add(index - 1, item)
        viewModelScope.launch {
            worldClockRepository.reorderCities(current)
        }
    }

    fun moveCityDown(index: Int) {
        val current = worldCities.value.toMutableList()
        if (index < 0 || index >= current.lastIndex) return
        val item = current.removeAt(index)
        current.add(index + 1, item)
        viewModelScope.launch {
            worldClockRepository.reorderCities(current)
        }
    }
}
