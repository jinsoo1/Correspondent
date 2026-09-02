package com.jsworld.android.correspondent.domain.model

/** 체감온도에 더하는 보정값. 추위를 타면 더 춥게(−), 더위를 타면 더 덥게(+) 느낀다. */
enum class TemperatureSensitivity(val feelsLikeOffset: Int) {
    COLD_SENSITIVE(-2),
    NORMAL(0),
    HEAT_SENSITIVE(2)
}

enum class SkyStatus {
    SUNNY,
    CLOUDY,
    OVERCAST,
    RAIN,
    SNOW,
    SLEET,
    UNKNOWN
}

enum class PrecipitationType {
    NONE,
    RAIN,
    RAIN_SNOW,
    SNOW,
    SHOWER,
    UNKNOWN
}