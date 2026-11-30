package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.WorldCity

@Entity(tableName = "world_cities")
data class WorldCityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val cityName: String,
    val countryName: String,
    val timeZoneId: String,
    val sortOrder: Int
) {
    fun toDomain(): WorldCity = WorldCity(
        id = id,
        cityName = cityName,
        countryName = countryName,
        timeZoneId = timeZoneId,
        sortOrder = sortOrder
    )

    companion object {
        fun fromDomain(city: WorldCity): WorldCityEntity = WorldCityEntity(
            id = city.id,
            cityName = city.cityName,
            countryName = city.countryName,
            timeZoneId = city.timeZoneId,
            sortOrder = city.sortOrder
        )
    }
}
