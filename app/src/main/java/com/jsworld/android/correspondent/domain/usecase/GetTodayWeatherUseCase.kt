package com.jsworld.android.correspondent.domain.usecase

import com.jsworld.android.correspondent.domain.ComfortIndexCalculator
import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import com.jsworld.android.correspondent.domain.model.WeatherInfo
import com.jsworld.android.correspondent.domain.repository.WeatherRepository
import javax.inject.Inject
import kotlin.math.roundToInt

class GetTodayWeatherUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(
        region: RegionInfo,
        sensitivity: TemperatureSensitivity
    ): WeatherInfo {
        val baseWeatherInfo = weatherRepository.getTodayWeather(region)

        return baseWeatherInfo.applySensitivity(sensitivity)
    }
}

fun WeatherInfo.applySensitivity(
    sensitivity: TemperatureSensitivity
): WeatherInfo {
    val sensitivityOffset = when (sensitivity) {
        TemperatureSensitivity.COLD_SENSITIVE -> -2
        TemperatureSensitivity.NORMAL -> 0
        TemperatureSensitivity.HEAT_SENSITIVE -> 2
    }

    // 기온·습도·바람을 융합한 체감온도(AT)에 사용자 민감도를 더하고,
    // 극단(폭염/강추위)은 절대 기준으로 보정한다.
    val feelsLike = ComfortIndexCalculator.apparentTemperature(
        tempC = currentTemp,
        humidity = humidity,
        windMs = windSpeed
    )
    val guarded = ComfortIndexCalculator.applyAbsoluteGuards(
        actualTemp = currentTemp,
        feelsLike = feelsLike + sensitivityOffset
    )
    val adjusted = guarded.roundToInt()

    return copy(
        adjustedTemp = adjusted,
        recommendationBaseTemp = adjusted
    )
}