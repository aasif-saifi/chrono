package com.example.model

data class WorldCity(
    val id: Long = 0L,
    val cityName: String,
    val countryName: String,
    val timeZoneId: String,
    val sortOrder: Int = 0
)

data class CityCatalogEntry(
    val cityName: String,
    val countryName: String,
    val timeZoneId: String
)
