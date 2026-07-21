package com.jsworld.android.correspondent.data.mapper

import android.util.Log
import com.jsworld.android.correspondent.data.item.KmaForecastItemDto
import com.jsworld.android.correspondent.domain.model.HourlyWeatherInfo
import com.jsworld.android.correspondent.domain.model.PrecipitationType
import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import com.jsworld.android.correspondent.domain.model.WeatherForecastInfo
import com.jsworld.android.correspondent.domain.model.WeatherInfo
import com.jsworld.android.correspondent.domain.TemperatureSensitivityAdjuster
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

object KmaWeatherMapper {

    fun toWeatherInfo(
        location: String,
        ncstItems: List<KmaForecastItemDto>,
        fcstItems: List<KmaForecastItemDto>,
        now: LocalDateTime = LocalDateTime.now()
    ): WeatherInfo {
        val currentTemp = ncstItems.findObservedValue("T1H").toIntOrZero()
        val windSpeed = ncstItems.findObservedValue("WSD").toFloatOrZero()
        val humidity = ncstItems.findObservedValue("REH")?.toDoubleOrNull()?.roundToInt()

        val minTemp = fcstItems.findForecastValue("TMN")?.toDoubleOrNull()?.roundToInt() ?: currentTemp
        val maxTemp = fcstItems.findForecastValue("TMX")?.toDoubleOrNull()?.roundToInt() ?: currentTemp

        val nearestPty = fcstItems.findNearestForecastCategory("PTY")?.fcstValue.toPrecipitationType()
        val nearestSky = fcstItems.findNearestForecastCategory("SKY")?.fcstValue.toSkyStatus(nearestPty)

        val todayForecasts = buildTodayForecasts(fcstItems)

        // 추가
        val hourlyForecasts = buildNext12HourForecasts(
            fcstItems = fcstItems,
            now = now
        )

        return WeatherInfo(
            location = location,
            currentTemp = currentTemp,
            adjustedTemp = currentTemp,
            minTemp = minTemp,
            maxTemp = maxTemp,
            skyStatus = nearestSky,
            precipitationType = nearestPty,
            windSpeed = windSpeed,
            humidity = humidity,
            recommendationBaseTemp = currentTemp,
            fetchedAtMillis = System.currentTimeMillis(),
            todayForecasts = todayForecasts,
            hourlyForecasts = hourlyForecasts
        )
    }

    private fun List<KmaForecastItemDto>.findObservedValue(category: String): String? {
        return firstOrNull { it.category == category }?.obsrValue
    }

    private fun List<KmaForecastItemDto>.findForecastValue(category: String): String? {
        return firstOrNull { it.category == category }?.fcstValue
    }

    private fun List<KmaForecastItemDto>.findNearestForecastCategory(category: String): KmaForecastItemDto? {
        return asSequence()
            .filter { it.category == category }
            .sortedWith(
                compareBy<KmaForecastItemDto> { it.fcstDate.orEmpty() }
                    .thenBy { it.fcstTime.orEmpty() }
            )
            .firstOrNull()
    }

    private fun buildTodayForecasts(
        fcstItems: List<KmaForecastItemDto>,
        today: LocalDate = LocalDate.now()
    ): List<WeatherForecastInfo> {
        val todayText = today.format(DateTimeFormatter.ofPattern("yyyyMMdd"))

        return fcstItems
            .filter { it.fcstDate == todayText }
            .groupBy { item ->
                item.fcstDate to item.fcstTime
            }
            .mapNotNull { (key, items) ->
                val fcstTime = key.second
                val hour = fcstTime?.take(2)?.toIntOrNull() ?: return@mapNotNull null

                val temp = items
                    .firstOrNull { it.category == "TMP" }
                    ?.fcstValue
                    ?.toIntOrNull()
                    ?: return@mapNotNull null

                val precipitationType = items
                    .firstOrNull { it.category == "PTY" }
                    ?.fcstValue
                    ?.toPrecipitationType()
                    ?: PrecipitationType.NONE

                val windSpeed = items
                    .firstOrNull { it.category == "WSD" }
                    ?.fcstValue
                    ?.toFloatOrNull()
                    ?: 0f

                WeatherForecastInfo(
                    timeLabel = hour.toTimeLabel(),
                    hour = hour,
                    temp = temp,
                    precipitationType = precipitationType,
                    windSpeed = windSpeed
                )
            }
            .sortedBy { it.hour }
    }

    private fun buildNext12HourForecasts(
        fcstItems: List<KmaForecastItemDto>,
        now: LocalDateTime = LocalDateTime.now()
    ): List<HourlyWeatherInfo> {
        val startTime = now
            .withMinute(0)
            .withSecond(0)
            .withNano(0)

        val endTime = startTime.plusHours(12)

        return fcstItems
            .groupBy { item ->
                item.fcstDate to item.fcstTime
            }
            .mapNotNull { (key, items) ->
                val fcstDate = key.first ?: return@mapNotNull null
                val fcstTime = key.second ?: return@mapNotNull null

                val dateTime = parseKmaDateTime(
                    date = fcstDate,
                    time = fcstTime
                ) ?: return@mapNotNull null

                if (dateTime.isBefore(startTime) || !dateTime.isBefore(endTime)) {
                    return@mapNotNull null
                }

                val temp = items
                    .firstOrNull { it.category == "TMP" }
                    ?.fcstValue
                    ?.toIntOrNull()
                    ?: return@mapNotNull null

                val precipitationType = items
                    .firstOrNull { it.category == "PTY" }
                    ?.fcstValue
                    .toPrecipitationType()

                val skyStatus = items
                    .firstOrNull { it.category == "SKY" }
                    ?.fcstValue
                    .toSkyStatus(precipitationType)

                val windSpeed = items
                    .firstOrNull { it.category == "WSD" }
                    ?.fcstValue
                    ?.toFloatOrNull()
                    ?: 0f

                val humidity = items
                    .firstOrNull { it.category == "REH" }
                    ?.fcstValue
                    ?.toIntOrNull()

                HourlyWeatherInfo(
                    dateTime = dateTime,
                    displayTime = dateTime.toDisplayHour(now),
                    hour = dateTime.hour,
                    temp = temp,
                    precipitationType = precipitationType,
                    skyStatus = skyStatus,
                    windSpeed = windSpeed,
                    humidity = humidity
                )
            }
            .sortedBy { it.dateTime }
    }

    private fun String.toTimeLabel(): String {
        val hour = take(2).toIntOrNull() ?: return "오늘"

        return when (hour) {
            in 5..11 -> "오전"
            in 12..17 -> "오후"
            in 18..23 -> "저녁"
            else -> "밤"
        }
    }

    private fun Int.toTimeLabel(): String {
        return when (this) {
            in 5..10 -> "오전"
            in 11..16 -> "오후"
            in 17..22 -> "저녁"
            else -> "밤"
        }
    }

    private fun String.toForecastHour(): Int {
        return take(2).toIntOrNull() ?: 0
    }

    private fun parseKmaDateTime(
        date: String,
        time: String
    ): LocalDateTime? {
        return runCatching {
            val year = date.take(4).toInt()
            val month = date.substring(4, 6).toInt()
            val day = date.substring(6, 8).toInt()

            val hour = time.take(2).toInt()
            val minute = time.substring(2, 4).toInt()

            LocalDateTime.of(
                year,
                month,
                day,
                hour,
                minute
            )
        }.getOrNull()
    }

    private fun LocalDateTime.toDisplayHour(
        now: LocalDateTime
    ): String {
        val currentHour = now
            .withMinute(0)
            .withSecond(0)
            .withNano(0)

        return when {
            this == currentHour -> "지금"
            this.toLocalDate() == now.toLocalDate() -> "${hour}시"
            else -> "${hour}시"
        }
    }
}