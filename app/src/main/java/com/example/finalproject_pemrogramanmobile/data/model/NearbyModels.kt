package com.example.finalproject_pemrogramanmobile.data.model

enum class NearbyCategory {
    AUTO_REPAIR,
    HARDWARE_STORE,
    GAS_STATION
}

data class NearbyPlace(
    val name: String,
    val categoryLabel: String,
    val lat: Double,
    val lon: Double,
    val distanceMeters: Double,
    val addressHint: String
)

data class WeatherBrief(
    val tempCelsius: Double,
    val weatherCode: Int,
    val isRaining: Boolean
)

data class RoutePoint(
    val lat: Double,
    val lon: Double
)

data class RouteStep(
    val instruction: String,
    val maneuverType: String,
    val modifier: String,
    val distanceMeters: Double,
    val lat: Double,
    val lon: Double
)

data class NavigationRoute(
    val points: List<RoutePoint>,
    val steps: List<RouteStep>,
    val totalDistanceMeters: Double,
    val totalDurationSeconds: Double,
    val isStraightLineFallback: Boolean = false
)
