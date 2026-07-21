package com.jsworld.android.correspondent.domain.model

enum class TemperatureSensitivity {
    COLD_SENSITIVE,
    NORMAL,
    HEAT_SENSITIVE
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