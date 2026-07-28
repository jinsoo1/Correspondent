package com.jsworld.android.correspondent.data.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.jsworld.android.correspondent.core.CommuteNotifier
import com.jsworld.android.correspondent.domain.CommuteNotificationScheduler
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

        if (settings.enabled) {
            runCatching { notifyIfReady(settings, type) }
            scheduler.sync(settings)   // 다음 발생 예약(매일 이어짐)
        }
        return Result.success()
    }

    private suspend fun notifyIfReady(settings: CommuteSettings, type: String) {
        val today = LocalDate.now(KST)

        // 주말·일시정지된 날은 알림하지 않는다.
        if (today.dayOfWeek == DayOfWeek.SATURDAY || today.dayOfWeek == DayOfWeek.SUNDAY) return
        if (settings.pausedDate == today.toString()) return

        // 타입별 on/off 확인
        val active = if (type == TYPE_EVENING) settings.eveningNotify else settings.morningNotify
        if (!active) return

        val favorites = regionRepository.observeFavoriteRegions().first()
        val depId = settings.departureRegionId
        val arrId = settings.arrivalRegionId
        if (favorites.size < 2 || depId == null || arrId == null) return

        val homeRegion = regionRepository.getRegionById(depId) ?: return
        val workRegion = regionRepository.getRegionById(arrId) ?: return

        val sensitivity = userPreferenceRepository.temperatureSensitivity.first()
        val homeWeather = applyWeatherSensitivityUseCase(
            fetchTodayWeatherUseCase(homeRegion), sensitivity
        )
        val workWeather = applyWeatherSensitivityUseCase(
            fetchTodayWeatherUseCase(workRegion), sensitivity
        )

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
    }

    // 출근: 집(지금) + 회사(낮)
    private fun buildMorningText(home: WeatherInfo, work: WeatherInfo): String {
        val base = "집 지금 ${home.currentTemp}°(체감 ${home.adjustedTemp}°) · 회사 낮 ${work.maxTemp}°"
        return "$base ${tailHint(home)}"
    }

    // 퇴근: 회사(지금) + 집(도착 무렵)
    private fun buildEveningText(home: WeatherInfo, work: WeatherInfo): String {
        val base = "회사 지금 ${work.currentTemp}°(체감 ${work.adjustedTemp}°) · 집 ${home.currentTemp}°"
        return "$base ${tailHint(work)}"
    }

    // 비/눈이면 우산 안내, 아니면 체감 기준 옷차림 한 줄.
    private fun tailHint(weather: WeatherInfo): String {
        return when {
            weather.isSnow() -> "· 눈 소식 ❄️ 미끄럼 조심하세요"
            weather.isRain() -> "· 비 소식 ☔ 우산 챙기세요"
            weather.adjustedTemp >= 23 -> "👕 가볍게 입어도 좋아요"
            weather.adjustedTemp >= 17 -> "🧥 얇은 겉옷 하나 챙기세요"
            weather.adjustedTemp >= 9 -> "🧥 겉옷 챙기세요"
            else -> "🧣 따뜻하게 입으세요"
        }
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
        private val KST: ZoneId = ZoneId.of("Asia/Seoul")
    }
}
