package com.jsworld.android.correspondent.domain.model

import java.time.LocalDateTime

data class WeatherInfo(
    val location: String,
    val currentTemp: Int,
    val adjustedTemp: Int,
    val minTemp: Int,
    val maxTemp: Int,
    val skyStatus: SkyStatus,
    val precipitationType: PrecipitationType,
    val windSpeed: Float,
    val humidity: Int?,
    val recommendationBaseTemp: Int,
    val fetchedAtMillis: Long,

    val todayForecasts: List<WeatherForecastInfo>,
    val hourlyForecasts: List<HourlyWeatherInfo> = emptyList()
)

data class WeatherForecastInfo(
    val timeLabel: String, // "오전", "오후", "저녁"
    val hour: Int,
    val temp: Int,
    val precipitationType: PrecipitationType,
    val windSpeed: Float
)

data class HourlyWeatherInfo(
    val dateTime: LocalDateTime,
    val displayTime: String,
    val hour: Int,
    val temp: Int,
    val precipitationType: PrecipitationType,
    val skyStatus: SkyStatus,
    val windSpeed: Float,
    val humidity: Int? = null
)

enum class WeatherCondition {
    SUNNY,
    CLOUDY,
    RAINY,
    SNOWY
}

fun WeatherCondition.toDisplayName(): String {
    return when (this) {
        WeatherCondition.SUNNY -> "맑음"
        WeatherCondition.CLOUDY -> "흐림"
        WeatherCondition.RAINY -> "비"
        WeatherCondition.SNOWY -> "눈"
    }
}