package com.jsworld.android.correspondent.data.item

data class OpenMeteoResponse(
    val current: CurrentDto,
    val daily: DailyDto,
    val hourly: HourlyDto
)

data class CurrentDto(
    val temperature_2m: Double,
    val apparent_temperature: Double,
    val weather_code: Int,
    val wind_speed_10m: Double
)

data class DailyDto(
    val temperature_2m_min: List<Double>,
    val temperature_2m_max: List<Double>,
    val precipitation_probability_max: List<Int>
)

data class HourlyDto(
    val time: List<String>,
    val temperature_2m: List<Double>,
    val apparent_temperature: List<Double>,
    val precipitation_probability: List<Int>,
    val weather_code: List<Int>,
    val wind_speed_10m: List<Double>
)