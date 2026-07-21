package com.jsworld.android.correspondent.domain.usecase

import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import com.jsworld.android.correspondent.domain.model.WeatherInfo
import jakarta.inject.Inject

class ApplyWeatherSensitivityUseCase @Inject constructor() {

    operator fun invoke(
        weatherInfo: WeatherInfo,
        sensitivity: TemperatureSensitivity
    ): WeatherInfo {
        return weatherInfo.applySensitivity(sensitivity)
    }
}