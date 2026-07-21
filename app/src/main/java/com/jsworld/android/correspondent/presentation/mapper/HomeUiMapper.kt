package com.jsworld.android.correspondent.presentation.mapper

import android.util.Log
import com.jsworld.android.correspondent.presentation.model.HomeRecommendationUiModel
import com.jsworld.android.correspondent.presentation.model.HomeWeatherUiModel
import com.jsworld.android.correspondent.domain.model.OutfitRecommendation
import com.jsworld.android.correspondent.presentation.model.OutfitTimeSlot
import com.jsworld.android.correspondent.domain.model.PrecipitationType
import com.jsworld.android.correspondent.domain.model.SkyStatus
import com.jsworld.android.correspondent.presentation.model.TimeOutfitRecommendationUiModel
import com.jsworld.android.correspondent.domain.model.WeatherCondition
import com.jsworld.android.correspondent.domain.model.WeatherForecastInfo
import com.jsworld.android.correspondent.domain.model.WeatherInfo
import com.jsworld.android.correspondent.domain.model.toDisplayName
import com.jsworld.android.correspondent.domain.ComfortIndexCalculator
import com.jsworld.android.correspondent.domain.model.ComfortFactorType
import com.jsworld.android.correspondent.domain.WeatherCharacterStateMapper
import com.jsworld.android.correspondent.domain.model.toWeatherCondition
import java.time.LocalDateTime
import kotlin.collections.first
import kotlin.math.roundToInt

fun WeatherInfo.toHomeWeatherUiModel(): HomeWeatherUiModel {
    val weatherCondition = toWeatherCondition()

    val feelsLike = adjustedTemp

    val morningForecasts = todayForecasts.filter { it.hour in 5..10 }
    val afternoonForecasts = todayForecasts.filter { it.hour in 11..16 }
    val eveningForecasts = todayForecasts.filter { it.hour in 17..22 }

    val morningTemp = morningForecasts
        .getRepresentativeTempOrNull(OutfitTimeSlot.MORNING)
        ?: minTemp

    val afternoonTemp = afternoonForecasts
        .getRepresentativeTempOrNull(OutfitTimeSlot.AFTERNOON)
        ?: maxTemp

    val eveningTemp = eveningForecasts
        .getRepresentativeTempOrNull(OutfitTimeSlot.EVENING)
        ?: currentTemp

    Log.d(
        "WeatherDebug",
        """
    [toHomeWeatherUiModel]
    all=${todayForecasts.joinToString { "${it.hour}시=${it.temp}°/${it.timeLabel}" }}
    morning=${morningForecasts.joinToString { "${it.hour}시=${it.temp}°" }}
    afternoon=${afternoonForecasts.joinToString { "${it.hour}시=${it.temp}°" }}
    evening=${eveningForecasts.joinToString { "${it.hour}시=${it.temp}°" }}
    """.trimIndent()
    )

    return HomeWeatherUiModel(
        regionName = location,
        forecastNotice = buildForecastNotice(),
        temperatureText = "${currentTemp}°",
        weatherText = weatherCondition.toDisplayName(),
        feelsLikeText = "${feelsLike}°",
        highLowText = "최고 ${maxTemp}° / 최저 ${minTemp}°",
        morningTempText = morningTemp.toTimeTempText("아침"),
        afternoonTempText = afternoonTemp.toTimeTempText("낮"),
        eveningTempText = eveningTemp.toTimeTempText("저녁"),
        sourceText = "기상청 단기예보 기준",
        weatherCondition = weatherCondition,
        characterState = WeatherCharacterStateMapper.map(this)
    )
}

fun WeatherInfo.buildForecastNotice(): String {
    val comfort = ComfortIndexCalculator.assess(this)
    val head = ComfortMessageBuilder.thermalHeadline(comfort.thermalLevel)
    val topNotice = comfort.factors.firstOrNull()
        ?.let { ComfortMessageBuilder.notice(it) }

    return if (topNotice != null) "$head. $topNotice" else head
}

fun WeatherInfo.toHomeRecommendationUiModel(): HomeRecommendationUiModel {
    val baseTemp = recommendationBaseTemp

    return HomeRecommendationUiModel(
        headline = buildHeadline(baseTemp),
        subMessage = buildSubMessage(baseTemp),
        top = recommendTop(baseTemp),
        bottom = recommendBottom(baseTemp),
        outer = recommendOuter(baseTemp),
        accessories = recommendAccessories(),
        reasons = buildReasons(),
        rainInfo = buildRainInfo(),
        windInfo = buildWindInfo(),
        dailyRangeInfo = buildDailyRangeInfo(),
        timeBasedNotice = buildTimeBasedNotice(),
        timeRecommendations = buildTimeRecommendations()
    )
}

private fun WeatherInfo.buildHeadline(baseTemp: Int): String {
    return ComfortMessageBuilder.headline(ComfortIndexCalculator.assess(this))
}

private fun WeatherInfo.buildSubMessage(baseTemp: Int): String {
    return ComfortMessageBuilder.subMessage(ComfortIndexCalculator.assess(this))
}

private fun WeatherInfo.recommendTop(baseTemp: Int): String {
    return when {
        baseTemp <= 4 -> "두꺼운 니트 / 기모 상의"
        baseTemp <= 11 -> "니트 / 맨투맨"
        baseTemp <= 19 -> "긴팔 티 / 얇은 니트"
        baseTemp <= 27 -> "반팔 티 / 얇은 셔츠"
        else -> "반팔"
    }
}

private fun WeatherInfo.recommendBottom(baseTemp: Int): String {
    return when {
        baseTemp <= 11 -> "긴바지"
        baseTemp <= 19 -> "긴바지 / 슬랙스"
        baseTemp <= 27 -> "긴바지 / 얇은 팬츠"
        else -> "반바지 / 얇은 바지"
    }
}

private fun WeatherInfo.recommendOuter(baseTemp: Int): String? {
    return when {
        baseTemp <= 4 -> "패딩 / 두꺼운 코트"
        baseTemp <= 11 -> "코트 / 자켓"
        baseTemp <= 19 -> "가디건 / 자켓"
        baseTemp <= 23 -> "얇은 겉옷"
        else -> null
    }
}

private fun WeatherInfo.recommendAccessories(): List<String> {
    return buildList {
        val willRainToday = todayForecasts.any {
            it.precipitationType == PrecipitationType.RAIN ||
                    it.precipitationType == PrecipitationType.SHOWER ||
                    it.precipitationType == PrecipitationType.RAIN_SNOW
        }

        val willSnowToday = todayForecasts.any {
            it.precipitationType == PrecipitationType.SNOW ||
                    it.precipitationType == PrecipitationType.RAIN_SNOW
        }

        val willBeWindyToday = todayForecasts.any {
            it.windSpeed >= ComfortIndexCalculator.WIND_STRONG
        }

        if (willRainToday) {
            add("우산")
        }

        if (willSnowToday) {
            add("목도리")
            add("장갑")
        }

        if (willBeWindyToday) {
            add("바람막이")
        }

        val hasStrongSun = ComfortIndexCalculator.assess(this@recommendAccessories)
            .factors.any { it.type == ComfortFactorType.STRONG_SUN }
        if (hasStrongSun) {
            add("모자")
            add("선글라스")
        }
    }.distinct()
}

private fun WeatherInfo.buildAccessoryReasons(): List<String> {
    return buildList {

        val rainForecast = todayForecasts.firstOrNull {
            it.precipitationType == PrecipitationType.RAIN ||
                    it.precipitationType == PrecipitationType.SHOWER ||
                    it.precipitationType == PrecipitationType.RAIN_SNOW
        }

        val snowForecast = todayForecasts.firstOrNull {
            it.precipitationType == PrecipitationType.SNOW ||
                    it.precipitationType == PrecipitationType.RAIN_SNOW
        }

        // 현재는 안 오지만 이후 시간대에 오는 경우만 안내
        if (rainForecast != null &&
            precipitationType != PrecipitationType.RAIN &&
            precipitationType != PrecipitationType.SHOWER &&
            precipitationType != PrecipitationType.RAIN_SNOW
        ) {
            add("${rainForecast.timeLabel}에 비 예보가 있어 우산을 챙기면 좋아요")
        }

        if (snowForecast != null &&
            precipitationType != PrecipitationType.SNOW &&
            precipitationType != PrecipitationType.RAIN_SNOW
        ) {
            add("${snowForecast.timeLabel}에 눈 예보가 있어 미리 대비하는 것이 좋아요")
        }
    }
}

private fun WeatherInfo.buildReasons(): List<String> {
    val comfort = ComfortIndexCalculator.assess(this)

    return buildList {
        if (recommendationBaseTemp == currentTemp) {
            add("현재 기온 ${currentTemp}°를 기준으로 추천했어요")
        } else {
            add("현재 기온은 ${currentTemp}°예요")
            add("습도·바람·평소 추위·더위 성향을 고려한 체감 ${recommendationBaseTemp}° 기준으로 추천했어요")
        }

        comfort.discomfortIndex?.let { thi ->
            if (thi >= ComfortIndexCalculator.THI_MILD.toInt()) {
                add("불쾌지수 ${thi}로 다소 높은 편이에요")
            }
        }

        addAll(ComfortMessageBuilder.factorNotices(comfort, limit = 3))

        addAll(buildAccessoryReasons())
    }.distinct()
}

private fun WeatherInfo.buildRainInfo(): String? {
    return when (precipitationType) {
        PrecipitationType.RAIN,
        PrecipitationType.SHOWER -> "비 소식이 있어요"
        PrecipitationType.RAIN_SNOW -> "비나 눈이 섞여 내릴 수 있어요"
        PrecipitationType.SNOW -> "눈이 올 수 있어요"
        else -> null
    }
}

private fun WeatherInfo.buildWindInfo(): String? {
    return if (windSpeed >= ComfortIndexCalculator.WIND_STRONG) "바람이 강한 편이에요" else null
}

private fun WeatherInfo.buildDailyRangeInfo(): String? {
    val range = maxTemp - minTemp
    return if (range >= ComfortIndexCalculator.DIURNAL_MILD) "일교차가 ${range}°로 큰 편이에요" else null
}

private fun WeatherInfo.buildTimeBasedNotice(): String {
    val dailyRange = maxTemp - minTemp

    return when {
        dailyRange >= ComfortIndexCalculator.DIURNAL_STRONG -> {
            "일교차가 커서 외출 시간에 맞춰 옷을 고르는 게 좋아요"
        }

        todayForecasts.any { it.windSpeed >= ComfortIndexCalculator.WIND_STRONG } -> {
            "바람이 부는 시간대에는 겉옷을 챙기면 좋아요"
        }

        else -> {
            "오늘은 시간대별 옷차림 차이가 크지 않아요"
        }
    }
}

private fun WeatherInfo.buildTimeRecommendations(): List<TimeOutfitRecommendationUiModel> {
    val nowHour = LocalDateTime.now().hour

    return buildList {
        add(buildCurrentRecommendation())

        if (nowHour <= 10) {
            buildSlotRecommendation(
                slot = OutfitTimeSlot.MORNING,
                title = "아침 외출",
                startHour = 5,
                endHour = 10
            )?.let { add(it) }
        }

        if (nowHour <= 16) {
            buildSlotRecommendation(
                slot = OutfitTimeSlot.AFTERNOON,
                title = "낮 외출",
                startHour = 11,
                endHour = 16
            )?.let { add(it) }
        }

        if (nowHour <= 22) {
            buildSlotRecommendation(
                slot = OutfitTimeSlot.EVENING,
                title = "저녁 외출",
                startHour = 17,
                endHour = 22
            )?.let { add(it) }
        }
    }
}

private fun WeatherInfo.buildCurrentRecommendation(): TimeOutfitRecommendationUiModel {
    val baseTemp = recommendationBaseTemp

    val willRain = precipitationType == PrecipitationType.RAIN ||
            precipitationType == PrecipitationType.RAIN_SNOW ||
            precipitationType == PrecipitationType.SHOWER

    val willSnow = precipitationType == PrecipitationType.SNOW ||
            precipitationType == PrecipitationType.RAIN_SNOW

    val willBeWindy = windSpeed >= ComfortIndexCalculator.WIND_STRONG

    return TimeOutfitRecommendationUiModel(
        timeSlot = OutfitTimeSlot.NOW,
        title = "지금 외출",
        temperatureText = "현재 ${currentTemp}° · 추천 기준 ${baseTemp}°",
        top = recommendTop(baseTemp),
        bottom = recommendBottom(baseTemp),
        outer = recommendOuter(baseTemp),
        accessories = buildSlotAccessories(
            willRain = willRain,
            willSnow = willSnow,
            willBeWindy = willBeWindy
        ),
        reasons = buildSlotReasons(
            slot = OutfitTimeSlot.NOW,
            baseTemp = baseTemp,
            willRain = willRain,
            willSnow = willSnow,
            willBeWindy = willBeWindy
        )
    )
}

private fun WeatherInfo.buildSlotRecommendation(
    slot: OutfitTimeSlot,
    title: String,
    startHour: Int,
    endHour: Int
): TimeOutfitRecommendationUiModel? {
    val slotForecasts = todayForecasts.filter { forecast ->
        forecast.hour in startHour..endHour
    }

    val forecastTemp = slotForecasts.getRepresentativeTempOrNull(slot)
        ?: return null

    val slotWind = slotForecasts.map { it.windSpeed }.average().toFloat()
    val baseTemp = slotFeelsLike(forecastTemp, slotWind)

    val willRain = slotForecasts.any {
        it.precipitationType == PrecipitationType.RAIN ||
                it.precipitationType == PrecipitationType.RAIN_SNOW ||
                it.precipitationType == PrecipitationType.SHOWER
    }

    val willSnow = slotForecasts.any {
        it.precipitationType == PrecipitationType.SNOW ||
                it.precipitationType == PrecipitationType.RAIN_SNOW
    }

    val willBeWindy = slotForecasts.any {
        it.windSpeed >= ComfortIndexCalculator.WIND_STRONG
    }

    return TimeOutfitRecommendationUiModel(
        timeSlot = slot,
        title = title,
        temperatureText = "${slot.label} 예보 ${forecastTemp}° · 추천 기준 ${baseTemp}°",
        top = recommendTop(baseTemp),
        bottom = recommendBottom(baseTemp),
        outer = recommendOuter(baseTemp),
        accessories = buildSlotAccessories(
            willRain = willRain,
            willSnow = willSnow,
            willBeWindy = willBeWindy
        ),
        reasons = buildSlotReasons(
            slot = slot,
            baseTemp = baseTemp,
            willRain = willRain,
            willSnow = willSnow,
            willBeWindy = willBeWindy
        )
    )
}

// 슬롯 기온·바람으로 체감온도를 구하고 현재 민감도를 더한다. 습도는 현재 값을 사용.
private fun WeatherInfo.slotFeelsLike(slotTemp: Int, slotWind: Float): Int {
    val at = ComfortIndexCalculator.apparentTemperature(slotTemp, humidity, slotWind)
    return (at + currentSensitivityOffset()).roundToInt()
}

// recommendationBaseTemp 와 현재 AT 의 차이로 민감도 보정값을 복원한다.
private fun WeatherInfo.currentSensitivityOffset(): Int {
    val currentAt = ComfortIndexCalculator
        .apparentTemperature(currentTemp, humidity, windSpeed)
        .roundToInt()
    return (recommendationBaseTemp - currentAt).coerceIn(-2, 2)
}

private fun buildSlotReasons(
    slot: OutfitTimeSlot,
    baseTemp: Int,
    willRain: Boolean,
    willSnow: Boolean,
    willBeWindy: Boolean
): List<String> {
    return buildList {
        when {
            willSnow -> {
                add("${slot.label}에는 눈 예보가 있어 따뜻한 옷차림이 좋아요")
            }

            willRain -> {
                add("${slot.label}에는 비 예보가 있어 우산을 챙기면 좋아요")
            }

            willBeWindy -> {
                add("${slot.label}에는 바람이 강해서 겉옷이 있으면 좋아요")
            }

            baseTemp <= 4 -> {
                add("${slot.label}에는 많이 추워서 두꺼운 외투가 필요해요")
            }

            baseTemp <= 11 -> {
                add("${slot.label}에는 쌀쌀해서 겉옷을 추천해요")
            }

            baseTemp <= 19 -> {
                add("${slot.label}에는 선선해서 가디건이나 자켓이 좋아요")
            }

            baseTemp <= 27 -> {
                add("${slot.label}에는 가볍게 입기 좋아요")
            }

            else -> {
                add("${slot.label}에는 더울 수 있어 시원한 옷차림이 좋아요")
            }
        }
    }
}



private fun buildSlotAccessories(
    willRain: Boolean,
    willSnow: Boolean,
    willBeWindy: Boolean
): List<String> {
    return buildList {
        if (willRain) {
            add("우산")
        }

        if (willSnow) {
            add("목도리")
            add("장갑")
        }

        if (willBeWindy) {
            add("바람막이")
        }
    }.distinct()
}

private fun List<WeatherForecastInfo>.getRepresentativeTempOrNull(
    slot: OutfitTimeSlot
): Int? {
    if (isEmpty()) return null

    return when (slot) {
        OutfitTimeSlot.MORNING -> {
            map { it.temp }.average().roundToInt()
        }

        OutfitTimeSlot.AFTERNOON -> {
            maxOf { it.temp }
        }

        OutfitTimeSlot.EVENING -> {
            map { it.temp }.average().roundToInt()
        }

        OutfitTimeSlot.NOW -> {
            first().temp
        }
    }
}

private fun Int?.toTimeTempText(label: String): String {
    return this?.let { temp ->
        "$label ${temp}°"
    } ?: "$label -"
}

