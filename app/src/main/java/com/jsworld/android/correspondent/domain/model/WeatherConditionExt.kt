package com.jsworld.android.correspondent.domain.model

fun WeatherInfo.toWeatherCondition(): WeatherCondition {
    return when (precipitationType) {
        PrecipitationType.RAIN,
        PrecipitationType.RAIN_SNOW,
        PrecipitationType.SHOWER -> WeatherCondition.RAINY

        PrecipitationType.SNOW -> WeatherCondition.SNOWY

        PrecipitationType.NONE -> {
            when (skyStatus) {
                SkyStatus.SUNNY -> WeatherCondition.SUNNY
                SkyStatus.CLOUDY,
                SkyStatus.OVERCAST -> WeatherCondition.CLOUDY
                SkyStatus.RAIN -> WeatherCondition.RAINY
                SkyStatus.SNOW -> WeatherCondition.SNOWY
                SkyStatus.SLEET -> WeatherCondition.RAINY
                SkyStatus.UNKNOWN -> WeatherCondition.CLOUDY
            }
        }

        PrecipitationType.UNKNOWN -> {
            when (skyStatus) {
                SkyStatus.SUNNY -> WeatherCondition.SUNNY
                SkyStatus.SNOW -> WeatherCondition.SNOWY
                else -> WeatherCondition.CLOUDY
            }
        }
    }
}
