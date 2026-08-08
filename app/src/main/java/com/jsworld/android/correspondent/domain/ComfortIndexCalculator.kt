package com.jsworld.android.correspondent.domain

import com.jsworld.android.correspondent.domain.model.ComfortAssessment
import com.jsworld.android.correspondent.domain.model.ComfortFactor
import com.jsworld.android.correspondent.domain.model.ComfortFactorType
import com.jsworld.android.correspondent.domain.model.ComfortSeverity
import com.jsworld.android.correspondent.domain.model.PrecipitationType
import com.jsworld.android.correspondent.domain.model.SkyStatus
import com.jsworld.android.correspondent.domain.model.ThermalLevel
import com.jsworld.android.correspondent.domain.model.WeatherInfo
import java.time.LocalDateTime
import kotlin.math.exp
import kotlin.math.roundToInt

// 습도·바람·강수·일교차·햇볕을 종합해 체감온도와 고려 요인을 계산한다.
object ComfortIndexCalculator {

    const val WIND_MILD = 5f
    const val WIND_STRONG = 8f
    const val THI_MILD = 75.0
    const val THI_STRONG = 80.0
    const val STICKY_MIN_FEELS = 24
    const val DIURNAL_MILD = 8
    const val DIURNAL_STRONG = 12
    const val DIURNAL_LAYER_BOUNDARY = 20   // 이 경계를 넘나들 때만 일교차(겉옷) 안내
    private const val HOT_GUARD_TEMP = 33
    private const val COLD_GUARD_TEMP = 0

    // 습도가 체감에 반영되기 시작/최대가 되는 기온
    private const val HUMIDITY_WARM_FLOOR = 24.0
    private const val HUMIDITY_WARM_CEIL = 28.0

    // 바람은 항상 체감을 낮추고, 습도는 더울 때만 체감을 올린다.
    fun apparentTemperature(tempC: Int, humidity: Int?, windMs: Float): Double {
        val t = tempC.toDouble()
        var feels = t - 0.70 * windMs

        if (humidity != null) {
            val e = (humidity / 100.0) * 6.105 * exp(17.27 * t / (237.7 + t))
            val humidHeat = 0.33 * e - 4.00
            val warmFactor = ((t - HUMIDITY_WARM_FLOOR) /
                    (HUMIDITY_WARM_CEIL - HUMIDITY_WARM_FLOOR)).coerceIn(0.0, 1.0)
            feels += humidHeat * warmFactor
        }

        return feels
    }

    // 불쾌지수(THI). 습도가 없으면 null.
    fun discomfortIndex(tempC: Int, humidity: Int?): Double? {
        val rh = humidity ?: return null
        val t = tempC.toDouble()
        return 0.81 * t + 0.01 * rh * (0.99 * t - 14.3) + 46.3
    }

    // 폭염/강추위 구간은 체감이 과소평가되지 않도록 하한/상한을 둔다.
    fun applyAbsoluteGuards(actualTemp: Int, feelsLike: Double): Double = when {
        actualTemp >= HOT_GUARD_TEMP -> maxOf(feelsLike, 28.0)
        actualTemp <= COLD_GUARD_TEMP -> minOf(feelsLike, 4.0)
        else -> feelsLike
    }

    fun thermalLevelOf(feelsLike: Int): ThermalLevel = when {
        feelsLike <= 4 -> ThermalLevel.VERY_COLD
        feelsLike <= 8 -> ThermalLevel.COLD
        feelsLike <= 11 -> ThermalLevel.CHILLY
        feelsLike <= 16 -> ThermalLevel.COOL
        feelsLike <= 19 -> ThermalLevel.MILD
        feelsLike <= 22 -> ThermalLevel.WARM
        feelsLike <= 27 -> ThermalLevel.HOT
        else -> ThermalLevel.VERY_HOT
    }

    // feelsLike 는 이미 민감도까지 반영된 recommendationBaseTemp 를 그대로 쓴다.
    fun assess(
        weather: WeatherInfo,
        now: LocalDateTime = LocalDateTime.now()
    ): ComfortAssessment {
        val feelsLike = weather.recommendationBaseTemp
        val thi = discomfortIndex(weather.currentTemp, weather.humidity)

        val factors = buildList {
            val snowLike = weather.precipitationType == PrecipitationType.SNOW ||
                weather.precipitationType == PrecipitationType.RAIN_SNOW ||
                weather.skyStatus == SkyStatus.SNOW ||
                weather.skyStatus == SkyStatus.SLEET
            val rainLike = weather.precipitationType == PrecipitationType.RAIN ||
                weather.precipitationType == PrecipitationType.SHOWER ||
                weather.skyStatus == SkyStatus.RAIN

            if (snowLike) {
                add(ComfortFactor(ComfortFactorType.SNOW, ComfortSeverity.STRONG))
            } else if (rainLike) {
                add(ComfortFactor(ComfortFactorType.RAIN, ComfortSeverity.MILD))
            }

            when {
                weather.windSpeed >= WIND_STRONG ->
                    add(ComfortFactor(ComfortFactorType.STRONG_WIND, ComfortSeverity.STRONG))
                weather.windSpeed >= WIND_MILD ->
                    add(ComfortFactor(ComfortFactorType.STRONG_WIND, ComfortSeverity.MILD))
            }

            // 일교차 안내는 하루가 '겉옷 필요 경계'를 넘나들 때만 의미가 있다.
            // (한여름 24~36°, 한겨울 -10~2° 처럼 경계를 안 넘으면 겉옷 안내는 짐만 된다)
            val range = weather.maxTemp - weather.minTemp
            val crossesLayerBoundary =
                weather.minTemp < DIURNAL_LAYER_BOUNDARY && weather.maxTemp >= DIURNAL_LAYER_BOUNDARY
            when {
                !crossesLayerBoundary -> Unit
                range >= DIURNAL_STRONG ->
                    add(ComfortFactor(ComfortFactorType.LARGE_DIURNAL, ComfortSeverity.STRONG, range))
                range >= DIURNAL_MILD ->
                    add(ComfortFactor(ComfortFactorType.LARGE_DIURNAL, ComfortSeverity.MILD, range))
            }

            if (thi != null && feelsLike >= STICKY_MIN_FEELS) {
                when {
                    thi >= THI_STRONG ->
                        add(ComfortFactor(ComfortFactorType.HUMID_STICKY, ComfortSeverity.STRONG, thi.roundToInt()))
                    thi >= THI_MILD ->
                        add(ComfortFactor(ComfortFactorType.HUMID_STICKY, ComfortSeverity.MILD, thi.roundToInt()))
                }
            }

            if (weather.skyStatus == SkyStatus.SUNNY &&
                now.monthValue in 6..8 &&
                now.hour in 11..16
            ) {
                add(ComfortFactor(ComfortFactorType.STRONG_SUN, ComfortSeverity.MILD))
            }
        }.sortedBy { it.type.ordinal }

        return ComfortAssessment(
            feelsLike = feelsLike,
            discomfortIndex = thi?.roundToInt(),
            thermalLevel = thermalLevelOf(feelsLike),
            factors = factors
        )
    }
}
