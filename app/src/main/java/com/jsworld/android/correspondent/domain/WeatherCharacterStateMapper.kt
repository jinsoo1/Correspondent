package com.jsworld.android.correspondent.domain

import com.jsworld.android.correspondent.domain.model.PrecipitationType
import com.jsworld.android.correspondent.domain.model.SkyStatus
import com.jsworld.android.correspondent.domain.model.WeatherCharacterState
import com.jsworld.android.correspondent.domain.model.WeatherInfo

object WeatherCharacterStateMapper {

    fun map(weatherInfo: WeatherInfo): WeatherCharacterState {
        return when {
            isSnow(weatherInfo) -> WeatherCharacterState.SNOWY

            isRain(weatherInfo) -> WeatherCharacterState.RAINY

            weatherInfo.adjustedTemp >= HOT_TEMP -> WeatherCharacterState.HOT

            weatherInfo.adjustedTemp <= COLD_TEMP -> WeatherCharacterState.COLD

            weatherInfo.skyStatus == SkyStatus.CLOUDY ||
                    weatherInfo.skyStatus == SkyStatus.OVERCAST -> WeatherCharacterState.CLOUDY

            else -> WeatherCharacterState.SUNNY
        }
    }

    private fun isRain(weatherInfo: WeatherInfo): Boolean {
        return weatherInfo.precipitationType == PrecipitationType.RAIN ||
                weatherInfo.precipitationType == PrecipitationType.SHOWER ||
                weatherInfo.skyStatus == SkyStatus.RAIN
    }

    private fun isSnow(weatherInfo: WeatherInfo): Boolean {
        return weatherInfo.precipitationType == PrecipitationType.SNOW ||
                weatherInfo.precipitationType == PrecipitationType.RAIN_SNOW ||
                weatherInfo.skyStatus == SkyStatus.SNOW ||
                weatherInfo.skyStatus == SkyStatus.SLEET
    }

    private const val HOT_TEMP = 28
    private const val COLD_TEMP = 4
}