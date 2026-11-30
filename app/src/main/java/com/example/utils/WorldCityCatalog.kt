package com.example.utils

import com.example.model.CityCatalogEntry

object WorldCityCatalog {
    val cities: List<CityCatalogEntry> = listOf(
        CityCatalogEntry("New York", "United States", "America/New_York"),
        CityCatalogEntry("Los Angeles", "United States", "America/Los_Angeles"),
        CityCatalogEntry("Chicago", "United States", "America/Chicago"),
        CityCatalogEntry("Denver", "United States", "America/Denver"),
        CityCatalogEntry("Honolulu", "United States", "Pacific/Honolulu"),
        CityCatalogEntry("Anchorage", "United States", "America/Anchorage"),
        CityCatalogEntry("Toronto", "Canada", "America/Toronto"),
        CityCatalogEntry("Vancouver", "Canada", "America/Vancouver"),
        CityCatalogEntry("Mexico City", "Mexico", "America/Mexico_City"),
        CityCatalogEntry("Sao Paulo", "Brazil", "America/Sao_Paulo"),
        CityCatalogEntry("Buenos Aires", "Argentina", "America/Argentina/Buenos_Aires"),
        CityCatalogEntry("Santiago", "Chile", "America/Santiago"),
        CityCatalogEntry("Bogota", "Colombia", "America/Bogota"),
        CityCatalogEntry("Lima", "Peru", "America/Lima"),
        CityCatalogEntry("London", "United Kingdom", "Europe/London"),
        CityCatalogEntry("Dublin", "Ireland", "Europe/Dublin"),
        CityCatalogEntry("Lisbon", "Portugal", "Europe/Lisbon"),
        CityCatalogEntry("Paris", "France", "Europe/Paris"),
        CityCatalogEntry("Madrid", "Spain", "Europe/Madrid"),
        CityCatalogEntry("Berlin", "Germany", "Europe/Berlin"),
        CityCatalogEntry("Amsterdam", "Netherlands", "Europe/Amsterdam"),
        CityCatalogEntry("Brussels", "Belgium", "Europe/Brussels"),
        CityCatalogEntry("Zurich", "Switzerland", "Europe/Zurich"),
        CityCatalogEntry("Rome", "Italy", "Europe/Rome"),
        CityCatalogEntry("Vienna", "Austria", "Europe/Vienna"),
        CityCatalogEntry("Stockholm", "Sweden", "Europe/Stockholm"),
        CityCatalogEntry("Oslo", "Norway", "Europe/Oslo"),
        CityCatalogEntry("Copenhagen", "Denmark", "Europe/Copenhagen"),
        CityCatalogEntry("Warsaw", "Poland", "Europe/Warsaw"),
        CityCatalogEntry("Athens", "Greece", "Europe/Athens"),
        CityCatalogEntry("Helsinki", "Finland", "Europe/Helsinki"),
        CityCatalogEntry("Istanbul", "Turkey", "Europe/Istanbul"),
        CityCatalogEntry("Cairo", "Egypt", "Africa/Cairo"),
        CityCatalogEntry("Casablanca", "Morocco", "Africa/Casablanca"),
        CityCatalogEntry("Lagos", "Nigeria", "Africa/Lagos"),
        CityCatalogEntry("Nairobi", "Kenya", "Africa/Nairobi"),
        CityCatalogEntry("Johannesburg", "South Africa", "Africa/Johannesburg"),
        CityCatalogEntry("Riyadh", "Saudi Arabia", "Asia/Riyadh"),
        CityCatalogEntry("Dubai", "United Arab Emirates", "Asia/Dubai"),
        CityCatalogEntry("Doha", "Qatar", "Asia/Qatar"),
        CityCatalogEntry("Tehran", "Iran", "Asia/Tehran"),
        CityCatalogEntry("Karachi", "Pakistan", "Asia/Karachi"),
        CityCatalogEntry("Mumbai", "India", "Asia/Kolkata"),
        CityCatalogEntry("New Delhi", "India", "Asia/Kolkata"),
        CityCatalogEntry("Bengaluru", "India", "Asia/Kolkata"),
        CityCatalogEntry("Kathmandu", "Nepal", "Asia/Kathmandu"),
        CityCatalogEntry("Dhaka", "Bangladesh", "Asia/Dhaka"),
        CityCatalogEntry("Bangkok", "Thailand", "Asia/Bangkok"),
        CityCatalogEntry("Jakarta", "Indonesia", "Asia/Jakarta"),
        CityCatalogEntry("Ho Chi Minh City", "Vietnam", "Asia/Ho_Chi_Minh"),
        CityCatalogEntry("Singapore", "Singapore", "Asia/Singapore"),
        CityCatalogEntry("Kuala Lumpur", "Malaysia", "Asia/Kuala_Lumpur"),
        CityCatalogEntry("Manila", "Philippines", "Asia/Manila"),
        CityCatalogEntry("Hong Kong", "China", "Asia/Hong_Kong"),
        CityCatalogEntry("Beijing", "China", "Asia/Shanghai"),
        CityCatalogEntry("Shanghai", "China", "Asia/Shanghai"),
        CityCatalogEntry("Taipei", "Taiwan", "Asia/Taipei"),
        CityCatalogEntry("Seoul", "South Korea", "Asia/Seoul"),
        CityCatalogEntry("Tokyo", "Japan", "Asia/Tokyo"),
        CityCatalogEntry("Perth", "Australia", "Australia/Perth"),
        CityCatalogEntry("Adelaide", "Australia", "Australia/Adelaide"),
        CityCatalogEntry("Sydney", "Australia", "Australia/Sydney"),
        CityCatalogEntry("Melbourne", "Australia", "Australia/Melbourne"),
        CityCatalogEntry("Auckland", "New Zealand", "Pacific/Auckland"),
        CityCatalogEntry("Fiji", "Fiji", "Pacific/Fiji"),
        CityCatalogEntry("UTC", "Coordinated Universal Time", "UTC")
    )

    fun search(query: String): List<CityCatalogEntry> {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return cities
        return cities.filter {
            it.cityName.lowercase().contains(trimmed) ||
                it.countryName.lowercase().contains(trimmed) ||
                it.timeZoneId.lowercase().contains(trimmed)
        }
    }
}
