package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorldCityDao {
    @Query("SELECT * FROM world_cities ORDER BY sortOrder ASC, id ASC")
    fun observeAllCities(): Flow<List<WorldCityEntity>>

    @Query("SELECT MAX(sortOrder) FROM world_cities")
    suspend fun getMaxSortOrder(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCity(city: WorldCityEntity): Long

    @Update
    suspend fun updateCities(cities: List<WorldCityEntity>)

    @Query("DELETE FROM world_cities WHERE id = :id")
    suspend fun deleteCityById(id: Long)
}
