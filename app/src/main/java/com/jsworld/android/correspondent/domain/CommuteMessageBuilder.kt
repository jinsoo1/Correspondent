package com.jsworld.android.correspondent.domain

import com.jsworld.android.correspondent.domain.model.HourlyWeatherInfo
import com.jsworld.android.correspondent.domain.model.PrecipitationType
import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import com.jsworld.android.correspondent.domain.model.ThermalLevel
import com.jsworld.android.correspondent.domain.model.WeatherForecastInfo
import com.jsworld.android.correspondent.domain.model.WeatherInfo
import java.time.Duration
import java.time.LocalDateTime
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * 출퇴근 알림 본문.
 *
 * 출근 알림은 옷을 고르기 직전에 오고, 퇴근 알림은 아침에 고른 옷을 입은 채로 온다.
 * 그래서 옷차림을 정해 주는 건 출근 알림만이고, 퇴근 알림은 입은 옷을 어떻게 할지
 * (겉옷을 벗어도 되는지, 여미고 나가야 하는지)만 말한다. 출근 알림의 옷차림은 밖에 있는
 * 두 시점 — 출근길과 퇴근길 — 중 더 추운 쪽을 기준으로 정한다. 아침만 보고 반팔을 권하면
 * 퇴근길에 떨어지는 날 그대로 떨며 돌아온다.
 *
 * Android 의존이 없어 단위 테스트로 문구를 바로 확인할 수 있다.
 */
class CommuteMessageBuilder(
    private val sensitivity: TemperatureSensitivity,
    private val now: LocalDateTime
) {

    /** 접힌 알림은 한 줄만 보이므로 챙길 것과 기온 요약만, 펼치면 줄을 나눠 보여준다. */
    data class Message(val collapsed: String, val expanded: String)

    /** 예보 한 시점의 기온과, 민감도까지 반영한 체감. */
    data class Point(val hour: Int, val temp: Int, val feels: Int)

    // ── 출근 ────────────────────────────────────────────────────────────

    /**
     * 집(지금) → 회사(도착 무렵) → 퇴근길(회사, [returnStart] 무렵).
     * 퇴근길 예보가 없으면(예보 범위 밖·시각 미설정) 아침과 낮 최고만으로 판단한다.
     */
    fun morning(
        home: WeatherInfo,
        work: WeatherInfo,
        start: LocalDateTime?,
        returnStart: LocalDateTime?,
        durationMinutes: Int?
    ): Message {
        val arrival = forecastNear(work, start?.plusMinutesOrNull(durationMinutes), COMMUTE_LOOKAHEAD_HOURS)
        val returnPoint = returnPoint(work, returnStart)
        val precip = precipLine(home, work, arrival, destination = "회사")
        val outfit = morningOutfit(
            homeFeels = home.adjustedTemp,
            dayMaxTemp = work.maxTemp,
            returnFeels = returnPoint?.feels,
            start = start
        )

        val arrivalPart = arrival?.let { "도착 무렵 회사: ${it.temp}° (낮 최고 ${work.maxTemp}°)" }
            ?: "회사 낮 최고: ${work.maxTemp}°"
        val returnPart = returnPoint?.let { "퇴근 무렵(${it.hour}시) 회사: ${it.temp}°" }

        return Message(
            collapsed = collapsedLine(precip, "집 ${home.currentTemp}°", arrival?.let { "회사 ${it.temp}°" }, outfit),
            expanded = listOfNotNull(
                precip?.line,
                "지금 집: ${home.currentTemp}° (체감 ${home.adjustedTemp}°)",
                arrivalPart,
                returnPart,
                outfit
            ).joinToString("\n")
        )
    }

    /**
     * 출근 옷차림. 기준은 출근길·퇴근길 중 더 추운 체감이고, 낮이 그 기준보다 크게
     * 더워지면 벗기 쉬운 겉옷을 권한다.
     */
    private fun morningOutfit(
        homeFeels: Int,
        dayMaxTemp: Int,
        returnFeels: Int?,
        start: LocalDateTime?
    ): String {
        val nowLevel = ComfortIndexCalculator.thermalLevelOf(homeFeels)

        // 퇴근길이 아침보다 한 단계 이상 춥고 겉옷 경계 아래로 내려가는 날만 따로 말한다.
        // 둘 다 20° 위(한여름)면 몇 도 떨어져도 입는 옷이 달라지지 않는다.
        val eveningColder = returnFeels != null &&
                returnFeels < ComfortIndexCalculator.DIURNAL_LAYER_BOUNDARY &&
                ComfortIndexCalculator.thermalLevelOf(returnFeels) < nowLevel

        val baseFeels = if (eveningColder) returnFeels!! else homeFeels
        val base = ComfortIndexCalculator.thermalLevelOf(baseFeels)

        // 겹쳐 입기는 '아침에 겉옷이 필요한데 낮엔 벗게 되는' 얘기라 아침 체감으로 판단한다.
        // 퇴근길 기온으로 판단하면 아침이 22°인 날에도 "아침이 쌀쌀하다"고 말하게 된다.
        val layering = needsLayering(homeFeels, dayMaxTemp)
        val morningNeedsLayer = homeFeels < ComfortIndexCalculator.DIURNAL_LAYER_BOUNDARY

        return when {
            layering && eveningColder ->
                "${base.emoji()} 아침·퇴근길은 ${base.feel()}, 낮엔 더워요 — 벗기 쉬운 겉옷으로 입으세요"

            layering -> {
                // 교대·오후 출근도 있으므로 출발 시각이 오전일 때만 '아침'이라고 말한다.
                val whenLabel = if (start != null && start.hour in MORNING_HOURS) "아침만" else "지금은"
                "${base.emoji()} $whenLabel ${base.feel()}, 벗기 쉬운 겉옷으로 입으세요"
            }

            // 아침은 그대로 나가도 되고 퇴근길만 추운 날. 아침부터 입으라고 하면 낮에 덥다.
            eveningColder -> {
                val action = if (morningNeedsLayer) base.wear() else base.carry()
                "${base.emoji()} 퇴근길 ${baseFeels}°까지 떨어져요, $action"
            }

            // 아침 20~22°에 낮이 28° 위로 가는 날. "반팔이나 얇은 긴팔"의 긴팔 쪽은 낮에 후회한다.
            nowLevel == ThermalLevel.WARM && dayMaxTemp >= HOT_DAY_MAX ->
                "${nowLevel.emoji()} 지금은 ${nowLevel.feel()}, 낮엔 많이 더워요 — 반팔이 좋아요"

            else -> "${nowLevel.emoji()} ${nowLevel.feel()}, ${nowLevel.wear()}"
        }
    }

    // 기준 시점엔 겉옷이 필요한데 낮엔 그 경계를 넘어설 만큼 오르는 날.
    // 한여름(24~34°)·한겨울(-8~0°)처럼 경계를 아예 넘지 않으면 일교차가 커도 겉옷 안내는 짐만 된다.
    private fun needsLayering(baseFeels: Int, dayMaxTemp: Int): Boolean =
        baseFeels < ComfortIndexCalculator.DIURNAL_LAYER_BOUNDARY &&
                dayMaxTemp >= ComfortIndexCalculator.DIURNAL_LAYER_BOUNDARY &&
                dayMaxTemp - baseFeels >= ComfortIndexCalculator.DIURNAL_MILD

    // ── 퇴근 ────────────────────────────────────────────────────────────

    /** 회사(지금) → 집(도착 무렵). 옷은 이미 입고 있으니 조절만 말한다. */
    fun evening(
        home: WeatherInfo,
        work: WeatherInfo,
        start: LocalDateTime?,
        durationMinutes: Int?
    ): Message {
        val arrival = forecastNear(home, start?.plusMinutesOrNull(durationMinutes), COMMUTE_LOOKAHEAD_HOURS)
        val precip = precipLine(home, work, arrival, destination = "집")
        val outfit = eveningAdjustment(
            workFeels = work.adjustedTemp,
            homeFeels = arrival?.let(::hourlyFeels) ?: home.adjustedTemp,
            arrivalKnown = arrival != null
        )

        val arrivalPart = arrival?.let { "도착 무렵 집: ${it.temp}°" }
            ?: "지금 집: ${home.currentTemp}°"

        return Message(
            collapsed = collapsedLine(precip, "회사 ${work.currentTemp}°", arrival?.let { "집 ${it.temp}°" }, outfit),
            expanded = listOfNotNull(
                precip?.line,
                "지금 회사: ${work.currentTemp}° (체감 ${work.adjustedTemp}°)",
                arrivalPart,
                outfit
            ).joinToString("\n")
        )
    }

    /**
     * 퇴근길 옷 조절. 회사 앞과 집 도착 무렵 중 더 추운 쪽을 기준으로 하고,
     * 집이 뚜렷하게 더 추우면 그 사실을 앞에 말한다.
     */
    private fun eveningAdjustment(
        workFeels: Int,
        homeFeels: Int,
        arrivalKnown: Boolean
    ): String {
        val workLevel = ComfortIndexCalculator.thermalLevelOf(workFeels)
        val homeLevel = ComfortIndexCalculator.thermalLevelOf(homeFeels)
        val dropping = homeLevel < workLevel &&
                homeFeels < ComfortIndexCalculator.DIURNAL_LAYER_BOUNDARY

        val base = if (dropping) homeLevel else minOf(workLevel, homeLevel)

        return when {
            dropping && arrivalKnown ->
                "${base.emoji()} 집 도착 무렵 ${homeFeels}°까지 떨어져요, ${base.adjust()}"

            dropping ->
                "${base.emoji()} 집은 ${homeFeels}°로 더 서늘해요, ${base.adjust()}"

            else -> "${base.emoji()} ${base.feel()}, ${base.adjust()}"
        }
    }

    // ── 공통 ────────────────────────────────────────────────────────────

    // 접힌 알림은 한 줄만 보인다. 챙길 것이 있으면 그것부터, 없으면 기온과 옷차림을 보여준다.
    private fun collapsedLine(
        precip: PrecipAlert?,
        fromTemp: String,
        toTemp: String?,
        outfit: String
    ): String {
        val temps = if (toTemp != null) "$fromTemp → $toTemp" else fromTemp
        return if (precip != null) {
            "${precip.emoji} ${precip.advice} · $temps"
        } else {
            "$temps · ${outfit.substringBefore(",")}"
        }
    }

    private fun LocalDateTime.plusMinutesOrNull(minutes: Int?): LocalDateTime? =
        minutes?.let { plusMinutes(it.toLong()) }

    /**
     * 목표 시각에 가장 가까운 시간별 예보.
     * 이미 지난 시각이거나 이번 출퇴근으로 보기 어려울 만큼 먼 시각이면 null —
     * 엉뚱한 날짜의 예보를 도착 예보처럼 말하는 일을 막는다. 시간별 예보는 정시마다 있어
     * 그 시각을 덮고 있으면 격차가 30분을 넘지 않는다.
     */
    private fun forecastNear(
        source: WeatherInfo,
        target: LocalDateTime?,
        lookaheadHours: Long
    ): HourlyWeatherInfo? {
        if (target == null) return null
        if (target.isBefore(now) || target.isAfter(now.plusHours(lookaheadHours))) return null

        return source.hourlyForecasts
            .minByOrNull { abs(Duration.between(target, it.dateTime).toMinutes()) }
            ?.takeIf { abs(Duration.between(target, it.dateTime).toMinutes()) <= MAX_FORECAST_GAP_MINUTES }
    }

    /**
     * 퇴근 무렵 회사 예보. 시간별 예보(12시간)가 그 시각을 덮지 못하면 오늘 예보
     * (3시간 간격, 습도 없음)에서 같은 시각을 찾는다. 그것도 없으면 null.
     */
    private fun returnPoint(work: WeatherInfo, returnStart: LocalDateTime?): Point? {
        if (returnStart == null) return null

        forecastNear(work, returnStart, RETURN_LOOKAHEAD_HOURS)?.let {
            return Point(hour = it.hour, temp = it.temp, feels = hourlyFeels(it))
        }

        if (returnStart.toLocalDate() != now.toLocalDate()) return null
        return work.todayForecasts
            .minByOrNull { abs(it.hour - returnStart.hour) }
            ?.takeIf { abs(it.hour - returnStart.hour) <= MAX_TODAY_FORECAST_GAP_HOURS }
            ?.let { Point(hour = it.hour, temp = it.temp, feels = forecastFeels(it)) }
    }

    // 예보 시점의 체감. 현재 체감(adjustedTemp)과 같은 식으로 바람·습도·민감도를 반영한다.
    private fun hourlyFeels(forecast: HourlyWeatherInfo): Int =
        feelsOf(forecast.temp, forecast.humidity, forecast.windSpeed)

    private fun forecastFeels(forecast: WeatherForecastInfo): Int =
        feelsOf(forecast.temp, humidity = null, windMs = forecast.windSpeed)

    private fun feelsOf(temp: Int, humidity: Int?, windMs: Float): Int {
        val apparent = ComfortIndexCalculator.apparentTemperature(temp, humidity, windMs)
        return ComfortIndexCalculator
            .applyAbsoluteGuards(temp, apparent + sensitivity.feelsLikeOffset)
            .roundToInt()
    }

    private fun ThermalLevel.emoji(): String = when (this) {
        ThermalLevel.VERY_HOT -> "🥵"
        ThermalLevel.HOT, ThermalLevel.WARM -> "👕"
        ThermalLevel.MILD, ThermalLevel.COOL, ThermalLevel.CHILLY -> "🧥"
        ThermalLevel.COLD -> "🧣"
        ThermalLevel.VERY_COLD -> "🥶"
    }

    private fun ThermalLevel.feel(): String = when (this) {
        ThermalLevel.VERY_HOT -> "많이 더워요"
        ThermalLevel.HOT -> "더워요"
        ThermalLevel.WARM -> "따뜻해요"
        ThermalLevel.MILD -> "선선해요"
        ThermalLevel.COOL -> "쌀쌀해요"
        ThermalLevel.CHILLY -> "꽤 쌀쌀해요"
        ThermalLevel.COLD -> "추워요"
        ThermalLevel.VERY_COLD -> "매우 추워요"
    }

    /** 출근 알림용 — 무엇을 입을지. */
    private fun ThermalLevel.wear(): String = when (this) {
        ThermalLevel.VERY_HOT -> "반팔에 시원한 소재로 입으세요"
        ThermalLevel.HOT -> "반팔 차림이 좋아요"
        ThermalLevel.WARM -> "반팔이나 얇은 긴팔이 좋아요"
        ThermalLevel.MILD -> "긴팔에 얇은 겉옷 하나 챙기세요"
        ThermalLevel.COOL -> "니트나 자켓을 입으세요"
        ThermalLevel.CHILLY -> "코트나 두꺼운 겉옷을 입으세요"
        ThermalLevel.COLD -> "두꺼운 외투로 따뜻하게 입으세요"
        ThermalLevel.VERY_COLD -> "패딩에 목도리까지 챙기세요"
    }

    /** 출근 알림용 — 아침엔 필요 없지만 퇴근길을 위해 들고 나갈 것. */
    private fun ThermalLevel.carry(): String = when (this) {
        ThermalLevel.MILD -> "얇은 겉옷 하나 챙기세요"
        ThermalLevel.COOL -> "니트나 자켓을 챙겨 나가세요"
        ThermalLevel.CHILLY -> "두꺼운 겉옷을 챙겨 나가세요"
        ThermalLevel.COLD, ThermalLevel.VERY_COLD -> "두꺼운 외투를 챙겨 나가세요"
        // 20° 위에서는 퇴근길이 더 춥다고 말하지 않으므로 오지 않는 가지.
        ThermalLevel.WARM, ThermalLevel.HOT, ThermalLevel.VERY_HOT -> wear()
    }

    /** 퇴근 알림용 — 이미 입은 옷을 어떻게 할지. 새 옷을 권하지 않는다. */
    private fun ThermalLevel.adjust(): String = when (this) {
        // 아침에 반팔을 권한 날이면 넣을 겉옷이 없다. 있어도 없어도 맞는 말로 둔다.
        ThermalLevel.VERY_HOT -> "겉옷은 필요 없어요, 시원하게 나가세요"
        ThermalLevel.HOT -> "겉옷 없이 나가도 좋아요"
        ThermalLevel.WARM -> "겉옷 없이도 괜찮아요"
        ThermalLevel.MILD -> "얇은 겉옷 걸치고 나가세요"
        ThermalLevel.COOL -> "겉옷 여미고 나가세요"
        ThermalLevel.CHILLY -> "겉옷 단단히 여미세요"
        ThermalLevel.COLD -> "목까지 감싸고 나가세요"
        ThermalLevel.VERY_COLD -> "목도리·장갑까지 다 하고 나가세요"
    }

    // ── 강수 ────────────────────────────────────────────────────────────

    private data class PrecipAlert(val emoji: String, val advice: String, val line: String)

    // 챙길 것(우산 등)을 알리는 첫 줄. 지금 내리는 비·눈과 도착 무렵 예보를 함께 보고
    // 더 위험한 쪽을 알리며, 지금은 괜찮고 도착 무렵에만 오는 경우엔 도착지와 시각을 밝힌다.
    private fun precipLine(
        home: WeatherInfo,
        work: WeatherInfo,
        arrival: HourlyWeatherInfo?,
        destination: String
    ): PrecipAlert? {
        val current = listOf(home.precipitationType, work.precipitationType)
            .maxBy { it.alertPriority() }
        val forecast = arrival?.precipitationType ?: PrecipitationType.NONE

        val worst = if (forecast.alertPriority() > current.alertPriority()) forecast else current
        if (worst.alertPriority() == 0) return null

        // 표제는 더 위험한 쪽을 따르되, 조언은 지금과 도착 무렵을 합쳐서 낸다.
        // 지금 비가 오고 도착 무렵 눈이면 우산도 필요하고 미끄럼도 조심해야 한다.
        val umbrella = listOf(current, forecast).any { it.hasRain() }
        val slippery = listOf(current, forecast).any { it.hasSnow() }
        val advice = when {
            umbrella && slippery -> "우산 챙기고 미끄럼 조심하세요"
            umbrella -> "우산 챙기세요"
            else -> "미끄럼 조심하세요"
        }

        val (emoji, name) = when (worst) {
            PrecipitationType.SNOW -> "❄️" to "눈"
            PrecipitationType.RAIN_SNOW -> "🌨️" to "진눈깨비"
            else -> "☔" to "비"
        }

        // 예보 쪽이 더 위험할 때만 도착 시각을 밝힌다(지금 이미 오는 중이면 시각이 무의미).
        val situation = if (arrival != null && forecast.alertPriority() > current.alertPriority()) {
            "${arrival.hour}시 도착 무렵 ${destination}에 $name"
        } else {
            "$name 소식"
        }
        return PrecipAlert(emoji, advice, "$emoji $situation — $advice")
    }

    private fun PrecipitationType.hasRain(): Boolean =
        this == PrecipitationType.RAIN || this == PrecipitationType.SHOWER ||
                this == PrecipitationType.RAIN_SNOW

    private fun PrecipitationType.hasSnow(): Boolean =
        this == PrecipitationType.SNOW || this == PrecipitationType.RAIN_SNOW

    // 미끄럼 위험이 큰 눈을 가장 앞세우고, 진눈깨비·비 순으로 알린다. 0은 강수 없음.
    private fun PrecipitationType.alertPriority(): Int = when (this) {
        PrecipitationType.SNOW -> 3
        PrecipitationType.RAIN_SNOW -> 2
        PrecipitationType.RAIN, PrecipitationType.SHOWER -> 1
        PrecipitationType.NONE, PrecipitationType.UNKNOWN -> 0
    }

    companion object {
        // 출발 30분 전 알림 + 최대 소요 시간(120분)을 감안한 여유. 이보다 먼 시각은 이번 출퇴근이 아니다.
        private const val COMMUTE_LOOKAHEAD_HOURS = 4L
        // 아침 알림에서 퇴근 시각까지. 새벽 출근·야근 퇴근까지 덮는다.
        private const val RETURN_LOOKAHEAD_HOURS = 16L
        private const val MAX_FORECAST_GAP_MINUTES = 30L
        // 오늘 예보는 3시간 간격이라 한 시간 차이까지는 같은 시간대로 본다.
        private const val MAX_TODAY_FORECAST_GAP_HOURS = 1
        // 이 시간대에 출발하면 '아침'이라고 불러도 자연스러운 범위.
        private val MORNING_HOURS = 4..11
        // 낮 최고가 이 위면 '많이 더운 날'로 보고 아침 옷차림에서 긴팔 선택지를 뺀다(VERY_HOT 경계).
        private const val HOT_DAY_MAX = 28
    }
}
