package com.jsworld.android.correspondent.domain.repository

import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import com.jsworld.android.correspondent.domain.model.WeatherInfo

interface WeatherRepository {
    suspend fun getTodayWeather(
        region: RegionInfo
    ): WeatherInfo
}