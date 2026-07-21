package com.jsworld.android.correspondent.domain.usecase

import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.domain.model.WeatherInfo
import com.jsworld.android.correspondent.domain.repository.WeatherRepository
import jakarta.inject.Inject

class FetchTodayWeatherUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(
        region: RegionInfo
    ): WeatherInfo {
        return weatherRepository.getTodayWeather(region)
    }
}