package com.jsworld.android.correspondent.presentation.model

data class WeatherSummaryUiModel(
    val regionName: String,
    val currentTempText: String,
    val feelsLikeText: String,
    val highLowText: String,
    val weatherDescription: String
)