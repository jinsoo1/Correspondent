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
import java.time.LocalDate
import java.time.ZoneId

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
        val today = LocalDate.now(KST)

        // 주말·일시정지된 날은 알림하지 않는다.
        if (today.dayOfWeek == DayOfWeek.SATURDAY || today.dayOfWeek == DayOfWeek.SUNDAY) {
            Log.d(TAG, "skip: weekend")
            commutePreferenceRepository.recordAttempt("건너뜀: 주말"); return
        }
        if (settings.pausedDate == today.toString()) {
            Log.d(TAG, "skip: pausedDate=$today")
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

        if (type == TYPE_EVENING) {
            notifier.notify(
                title = "🌆 오늘 퇴근길 날씨",
                text = buildEveningText(homeWeather, workWeather)
            )
        } else {
            notifier.notify(
                title = "🌅 오늘 출근길 날씨",
                text = buildMorningText(homeWeather, workWeather)
            )
        }
        commutePreferenceRepository.recordAttempt("알림 발송 완료")
    }

    // 출근: 집(지금) + 회사(낮)
    private fun buildMorningText(home: WeatherInfo, work: WeatherInfo): String {
        val base = "집 지금 ${home.currentTemp}°(체감 ${home.adjustedTemp}°) · 회사 낮 ${work.maxTemp}°"
        return "$base · ${outfitHint(home)}${precipSuffix(home, work)}"
    }

    // 퇴근: 회사(지금) + 집(도착 무렵)
    private fun buildEveningText(home: WeatherInfo, work: WeatherInfo): String {
        val base = "회사 지금 ${work.currentTemp}°(체감 ${work.adjustedTemp}°) · 집 ${home.currentTemp}°"
        return "$base · ${outfitHint(work)}${precipSuffix(home, work)}"
    }

    // 체감 단계별로 확실한 느낌 + 구체적인 옷차림을 알려준다.
    private fun outfitHint(weather: WeatherInfo): String {
        return when (ComfortIndexCalculator.thermalLevelOf(weather.adjustedTemp)) {
            ThermalLevel.VERY_HOT -> "🥵 많이 더워요, 반팔에 시원한 소재로 입으세요"
            ThermalLevel.HOT -> "👕 더워요, 반팔 차림이 좋아요"
            ThermalLevel.WARM -> "👕 따뜻해요, 반팔이나 얇은 긴팔이 좋아요"
            ThermalLevel.MILD -> "🧥 선선해요, 긴팔에 얇은 겉옷 하나 챙기세요"
            ThermalLevel.COOL -> "🧥 쌀쌀해요, 니트나 자켓을 입으세요"
            ThermalLevel.CHILLY -> "🧥 꽤 쌀쌀해요, 코트나 두꺼운 겉옷을 입으세요"
            ThermalLevel.COLD -> "🧣 추워요, 두꺼운 외투로 따뜻하게 입으세요"
            ThermalLevel.VERY_COLD -> "🥶 매우 추워요, 패딩에 목도리까지 챙기세요"
        }
    }

    // 집·회사 어느 한쪽이라도 비/눈이면 뒤에 덧붙인다.
    private fun precipSuffix(home: WeatherInfo, work: WeatherInfo): String = when {
        home.isSnow() || work.isSnow() -> " · 눈 소식 ❄️ 미끄럼 조심하세요"
        home.isRain() || work.isRain() -> " · 비 소식 ☔ 우산 챙기세요"
        else -> ""
    }

    private fun WeatherInfo.isRain(): Boolean =
        precipitationType == PrecipitationType.RAIN ||
                precipitationType == PrecipitationType.SHOWER

    private fun WeatherInfo.isSnow(): Boolean =
        precipitationType == PrecipitationType.SNOW ||
                precipitationType == PrecipitationType.RAIN_SNOW

    companion object {
        const val KEY_TYPE = "commute_type"
        const val TYPE_MORNING = "morning"
        const val TYPE_EVENING = "evening"
        private const val MAX_RETRIES = 3
        private const val FOREGROUND_ID = 1002
        private const val TAG = "CommuteNotify"
        private val KST: ZoneId = ZoneId.of("Asia/Seoul")
    }
}
