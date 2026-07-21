package com.jsworld.android.correspondent.data.repository

import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import com.jsworld.android.correspondent.domain.model.WeatherCondition
import com.jsworld.android.correspondent.domain.model.WeatherInfo
import jakarta.inject.Inject
import kotlinx.coroutines.delay

//class FakeWeatherRepository @Inject constructor() : WeatherRepository {
//
//    override suspend fun getTodayWeather(
//        location: String,
//        sensitivity: TemperatureSensitivity
//    ): WeatherInfo {
//        delay(700)
//
//        val adjustedFeelsLike = when (sensitivity) {
//            TemperatureSensitivity.COLD_SENSITIVE -> 8
//            TemperatureSensitivity.NORMAL -> 10
//            TemperatureSensitivity.HEAT_SENSITIVE -> 12
//        }
//
//        return WeatherInfo(
//            locationName = location,
//            currentTemp = 11,
//            feelsLikeTemp = adjustedFeelsLike,
//            minTemp = 7,
//            maxTemp = 15,
//            weatherCondition = WeatherCondition.CLOUDY,
//            rainProbability = 40,
//            windSpeed = 4.1,
//            diurnalRange = 8
//        )
//    }
//}