package com.example.data.repository

import com.example.data.local.WorldCityDao
import com.example.data.local.WorldCityEntity
import com.example.model.CityCatalogEntry
import com.example.model.WorldCity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WorldClockRepository(private val worldCityDao: WorldCityDao) {

    val worldCities: Flow<List<WorldCity>> = worldCityDao.observeAllCities().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun addCity(entry: CityCatalogEntry) {
        val maxOrder = worldCityDao.getMaxSortOrder() ?: -1
        worldCityDao.insertCity(
            WorldCityEntity(
                cityName = entry.cityName,
                countryName = entry.countryName,
                timeZoneId = entry.timeZoneId,
                sortOrder = maxOrder + 1
            )
        )
    }

    suspend fun removeCity(id: Long) {
        worldCityDao.deleteCityById(id)
    }

    suspend fun reorderCities(reordered: List<WorldCity>) {
        val updatedEntities = reordered.mapIndexed { index, city ->
            WorldCityEntity.fromDomain(city.copy(sortOrder = index))
        }
        worldCityDao.updateCities(updatedEntities)
    }
}
