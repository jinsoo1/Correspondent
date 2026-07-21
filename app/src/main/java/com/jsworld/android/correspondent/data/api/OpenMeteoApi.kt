package com.jsworld.android.correspondent.data.api

import com.jsworld.android.correspondent.data.item.OpenMeteoResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApi {

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String =
            "temperature_2m,apparent_temperature,weather_code,wind_speed_10m",
        @Query("daily") daily: String =
            "temperature_2m_min,temperature_2m_max,precipitation_probability_max",
        @Query("hourly") hourly: String =
            "temperature_2m,apparent_temperature,precipitation_probability,weather_code,wind_speed_10m",
        @Query("timezone") timezone: String = "Asia/Seoul",
        @Query("forecast_days") forecastDays: Int = 1
    ): OpenMeteoResponse
}