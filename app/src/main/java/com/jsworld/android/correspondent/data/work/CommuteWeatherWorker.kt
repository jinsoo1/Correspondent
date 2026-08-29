package com.jsworld.android.correspondent.data.work

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.jsworld.android.correspondent.core.CommuteNotifier
import com.jsworld.android.correspondent.domain.ComfortIndexCalculator
import com.jsworld.android.correspondent.domain.CommuteNotificationScheduler
import com.jsworld.android.correspondent.domain.model.ThermalLevel
import com.jsworld.android.correspondent.domain.model.CommuteSettings
import com.jsworld.android.correspondent.domain.model.HourlyWeatherInfo
import com.jsworld.android.correspondent.domain.model.PrecipitationType
import com.jsworld.android.correspondent.domain.model.WeatherInfo
import com.jsworld.android.correspondent.domain.repository.CommutePreferenceRepository
import com.jsworld.android.correspondent.domain.repository.RegionRepository
import com.jsworld.android.correspondent.domain.repository.UserPreferenceRepository
import com.jsworld.android.correspondent.domain.usecase.ApplyWeatherSensitivityUseCase
import com.jsworld.android.correspondent.domain.usecase.FetchTodayWeatherUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.math.abs

@HiltWorker
class CommuteWeatherWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val commutePreferenceRepository: CommutePreferenceRepository,
    private val regionRepository: RegionRepository,
    private val userPreferenceRepository: UserPreferenceRepository,
    private val fetchTodayWeatherUseCase: FetchTodayWeatherUseCase,
    private val applyWeatherSensitivityUseCase: ApplyWeatherSensitivityUseCase,
    private val scheduler: CommuteNotificationScheduler,
    private val notifier: CommuteNotifier
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val type = inputData.getString(KEY_TYPE) ?: TYPE_MORNING
        val settings = commutePreferenceRepository.settings.first()

        Log.d(TAG, "doWork start type=$type attempt=$runAttemptCount enabled=${settings.enabled}")

        if (!settings.enabled) return Result.success()

        commutePreferenceRepository.recordAttempt("작업 시작($type)")

        val attempt = runCatching { notifyIfReady(settings, type) }
        attempt.exceptionOrNull()?.let {
            Log.e(TAG, "notifyIfReady failed", it)
            commutePreferenceRepository.recordAttempt("실패: ${it.javaClass.simpleName}")
        }

        // 네트워크 일시 오류 등은 잠시 후 재시도(백오프). 재시도 한도를 넘으면 다음 날로 넘어간다.
        if (attempt.isFailure && runAttemptCount < MAX_RETRIES) {
            Log.w(TAG, "retrying (attempt=$runAttemptCount)")
            return Result.retry()
        }

        scheduler.sync(settings)   // 다음 발생 예약(매일 이어짐)
        return Result.success()
    }

    // expedited 작업이 API 31 미만에서 포그라운드로 실행될 때 필요.
    override suspend fun getForegroundInfo(): ForegroundInfo =
        ForegroundInfo(FOREGROUND_ID, notifier.buildWorkingNotification())

    private suspend fun notifyIfReady(settings: CommuteSettings, type: String) {
        val startTime = if (type == TYPE_EVENING) settings.arrivalTime else settings.departureTime
        val start = effectiveStart(startTime)

        // 자정 직후 출퇴근이면 알림이 전날 울리므로, 울린 날짜가 아니라 실제 출퇴근 날짜로 판단한다.
        val commuteDate = start?.toLocalDate() ?: LocalDate.now(KST)

        // 주말·일시정지된 날은 알림하지 않는다.
        if (commuteDate.dayOfWeek == DayOfWeek.SATURDAY || commuteDate.dayOfWeek == DayOfWeek.SUNDAY) {
            Log.d(TAG, "skip: weekend ($commuteDate)")
            commutePreferenceRepository.recordAttempt("건너뜀: 주말"); return
        }
        if (settings.pausedDate == commuteDate.toString()) {
            Log.d(TAG, "skip: pausedDate=$commuteDate")
            commutePreferenceRepository.recordAttempt("건너뜀: 오늘 일시정지"); return
        }

        // 타입별 on/off 확인
        val active = if (type == TYPE_EVENING) settings.eveningNotify else settings.morningNotify
        if (!active) {
            Log.d(TAG, "skip: $type notify off")
            commutePreferenceRepository.recordAttempt("건너뜀: 알림 꺼짐"); return
        }

        val favorites = regionRepository.observeFavoriteRegions().first()
        val depId = settings.departureRegionId
        val arrId = settings.arrivalRegionId
        if (favorites.size < 2 || depId == null || arrId == null) {
            Log.d(TAG, "skip: favorites=${favorites.size} dep=$depId arr=$arrId")
            commutePreferenceRepository.recordAttempt("건너뜀: 지역 설정 부족"); return
        }

        val homeRegion = regionRepository.getRegionById(depId)
            ?: run { Log.d(TAG, "skip: homeRegion not found $depId"); return }
        val workRegion = regionRepository.getRegionById(arrId)
            ?: run { Log.d(TAG, "skip: workRegion not found $arrId"); return }

        val sensitivity = userPreferenceRepository.temperatureSensitivity.first()
        val homeWeather = applyWeatherSensitivityUseCase(
            fetchTodayWeatherUseCase(homeRegion), sensitivity
        )
        val workWeather = applyWeatherSensitivityUseCase(
            fetchTodayWeatherUseCase(workRegion), sensitivity
        )
        Log.d(TAG, "weather ok home=${homeWeather.currentTemp} work=${workWeather.currentTemp}, notifying")

        val message = if (type == TYPE_EVENING) {
            buildEveningMessage(homeWeather, workWeather, start, settings.durationMinutes)
        } else {
            buildMorningMessage(homeWeather, workWeather, start, settings.durationMinutes)
        }
        notifier.notify(
            title = if (type == TYPE_EVENING) "🏠 오늘 퇴근길 날씨" else "🏢 오늘 출근길 날씨",
            collapsed = message.collapsed,
            expanded = message.expanded
        )
        commutePreferenceRepository.recordAttempt("알림 발송 완료")
    }

    /**
     * 알림 본문. 접힌 상태는 한 줄만 보이므로 챙길 것과 기온 요약만 담고,
     * 펼친 상태는 줄을 나눠 라벨과 값을 구분한다.
     */
    private data class CommuteMessage(val collapsed: String, val expanded: String)

    // 출근: 집(지금) → 회사(도착 무렵). 낮 최고기온은 함께 남긴다.
    // 겹쳐 입기 안내가 "낮엔 오른다"를 전제로 하기 때문이다.
    private fun buildMorningMessage(
        home: WeatherInfo,
        work: WeatherInfo,
        start: LocalDateTime?,
        durationMinutes: Int?
    ): CommuteMessage {
        val arrival = arrivalForecast(work, start, durationMinutes)
        val precip = precipLine(home, work, arrival, destination = "회사")
        val outfit = outfitHint(home, work.maxTemp, start)

        val arrivalPart = arrival?.let { "도착 무렵 회사: ${it.temp}° (낮 최고 ${work.maxTemp}°)" }
            ?: "회사 낮 최고: ${work.maxTemp}°"

        return CommuteMessage(
            collapsed = collapsedLine(precip, "집 ${home.currentTemp}°", arrival?.let { "회사 ${it.temp}°" }, outfit),
            expanded = listOfNotNull(
                precip?.line,
                "지금 집: ${home.currentTemp}° (체감 ${home.adjustedTemp}°)",
                arrivalPart,
                outfit
            ).joinToString("\n")
        )
    }

    // 퇴근: 회사(지금) → 집(도착 무렵).
    private fun buildEveningMessage(
        home: WeatherInfo,
        work: WeatherInfo,
        start: LocalDateTime?,
        durationMinutes: Int?
    ): CommuteMessage {
        val arrival = arrivalForecast(home, start, durationMinutes)
        val precip = precipLine(home, work, arrival, destination = "집")
        val outfit = outfitHint(work)

        val arrivalPart = arrival?.let { "도착 무렵 집: ${it.temp}°" }
            ?: "지금 집: ${home.currentTemp}°"

        return CommuteMessage(
            collapsed = collapsedLine(precip, "회사 ${work.currentTemp}°", arrival?.let { "집 ${it.temp}°" }, outfit),
            expanded = listOfNotNull(
                precip?.line,
                "지금 회사: ${work.currentTemp}° (체감 ${work.adjustedTemp}°)",
                arrivalPart,
                outfit
            ).joinToString("\n")
        )
    }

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

    // 알림은 출발 30분 전에 오지만 지연·재시도로 늦게 돌 수 있고, 자정을 걸친 출퇴근이면
    // 실제 출발 날짜가 어제나 내일일 수 있다. 같은 HH:mm 후보 중 현재에 가장 가까운 날짜를 출발로 본다.
    private fun effectiveStart(startTime: String): LocalDateTime? {
        val parts = startTime.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()?.takeIf { it in 0..23 } ?: return null
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0

        val now = LocalDateTime.now(KST)
        return (-1L..1L)
            .map { now.toLocalDate().plusDays(it).atTime(h, m) }
            .minBy { abs(Duration.between(now, it).toMinutes()) }
    }

    // 출발 시각 + 소요 시간 = 도착 시각에 가장 가까운 도착지 시간별 예보.
    // 소요 시간 미설정이거나 예보가 그 시각을 덮지 못하면 null(기존 판단만 사용).
    private fun arrivalForecast(
        destination: WeatherInfo,
        start: LocalDateTime?,
        durationMinutes: Int?
    ): HourlyWeatherInfo? {
        if (start == null || durationMinutes == null) return null

        val now = LocalDateTime.now(KST)
        val target = start.plusMinutes(durationMinutes.toLong())

        // 이미 지난 시각(알림이 크게 늦게 도착)이거나 이번 출퇴근으로 보기 어려울 만큼
        // 먼 시각이면 판단하지 않는다. 엉뚱한 날짜의 예보를 도착 예보로 말하는 일을 막는다.
        if (target.isBefore(now) || target.isAfter(now.plusHours(MAX_LOOKAHEAD_HOURS))) return null

        return destination.hourlyForecasts
            .minByOrNull { abs(Duration.between(target, it.dateTime).toMinutes()) }
            ?.takeIf { abs(Duration.between(target, it.dateTime).toMinutes()) <= MAX_FORECAST_GAP_MINUTES }
    }

    // 체감 단계별로 확실한 느낌 + 구체적인 옷차림을 알려준다.
    // dayMaxTemp를 넘기면(출근) 낮에 크게 오르는 날은 한 벌 추천 대신 겹쳐 입기를 권한다.
    private fun outfitHint(
        weather: WeatherInfo,
        dayMaxTemp: Int? = null,
        start: LocalDateTime? = null
    ): String {
        val level = ComfortIndexCalculator.thermalLevelOf(weather.adjustedTemp)
        if (dayMaxTemp != null && needsLayering(weather.adjustedTemp, dayMaxTemp)) {
            // 교대·오후 출근도 있으므로 출발 시각이 오전일 때만 '아침'이라고 말한다.
            val whenLabel = if (start != null && start.hour in MORNING_HOURS) "아침만" else "지금은"
            // 낮 기온은 이미 앞에 표시되므로 문구에서 다시 말하지 않는다.
            return "${level.emoji()} $whenLabel ${level.feel()}, 벗기 쉬운 겉옷으로 입으세요"
        }
        return "${level.emoji()} ${level.feel()}, ${level.wear()}"
    }

    // 지금은 겉옷이 필요한데 낮엔 그 경계를 넘어설 만큼 오르는 날.
    // 한여름(24~34°)·한겨울(-8~0°)처럼 경계를 아예 넘지 않으면 일교차가 커도 겉옷 안내는 짐만 된다.
    // '지금'은 바람·민감도가 반영된 체감, '낮'은 예보 기온이라 겉옷 쪽으로 조금 후하게 판단된다.
    private fun needsLayering(feelsNow: Int, dayMaxTemp: Int): Boolean =
        feelsNow < ComfortIndexCalculator.DIURNAL_LAYER_BOUNDARY &&
                dayMaxTemp >= ComfortIndexCalculator.DIURNAL_LAYER_BOUNDARY &&
                dayMaxTemp - feelsNow >= ComfortIndexCalculator.DIURNAL_MILD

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

    // 챙길 것(우산 등)을 알리는 첫 줄. 지금 내리는 비·눈과 도착 무렵 예보를 함께 보고
    // 더 위험한 쪽을 알리며, 지금은 괜찮고 도착 무렵에만 오는 경우엔 도착지와 시각을 밝힌다.
    private data class PrecipAlert(val emoji: String, val advice: String, val line: String)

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
        const val KEY_TYPE = "commute_type"
        const val TYPE_MORNING = "morning"
        const val TYPE_EVENING = "evening"
        private const val MAX_RETRIES = 3
        // 시간별 예보는 정시마다 있어 도착 시각을 덮고 있으면 격차가 30분을 넘지 않는다.
        // 더 벌어지면 그 시간대 예보가 없는 것이므로 옆 시간대를 도착 예보처럼 말하지 않는다.
        private const val MAX_FORECAST_GAP_MINUTES = 30L
        // 출발 30분 전 알림 + 최대 소요 시간(120분)을 감안한 여유. 이보다 먼 시각은 이번 출퇴근이 아니다.
        private const val MAX_LOOKAHEAD_HOURS = 4L
        // 이 시간대에 출발하면 '아침'이라고 불러도 자연스러운 범위.
        private val MORNING_HOURS = 4..11
        private const val FOREGROUND_ID = 1002
        private const val TAG = "CommuteNotify"
        private val KST: ZoneId = ZoneId.of("Asia/Seoul")
    }
}
