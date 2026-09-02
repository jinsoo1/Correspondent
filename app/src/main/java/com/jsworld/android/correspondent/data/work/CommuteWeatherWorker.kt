package com.jsworld.android.correspondent.data.work

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.jsworld.android.correspondent.core.CommuteNotifier
import com.jsworld.android.correspondent.domain.CommuteMessageBuilder
import com.jsworld.android.correspondent.domain.CommuteNotificationScheduler
import com.jsworld.android.correspondent.domain.model.CommuteSettings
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

        val builder = CommuteMessageBuilder(sensitivity, LocalDateTime.now(KST))
        val message = if (type == TYPE_EVENING) {
            builder.evening(homeWeather, workWeather, start, settings.durationMinutes)
        } else {
            builder.morning(
                home = homeWeather,
                work = workWeather,
                start = start,
                // 퇴근길 기온까지 봐야 아침 옷차림을 정할 수 있다.
                returnStart = returnStartFor(start, settings.arrivalTime),
                durationMinutes = settings.durationMinutes
            )
        }
        notifier.notify(
            title = if (type == TYPE_EVENING) "🏠 오늘 퇴근길 날씨" else "🏢 오늘 출근길 날씨",
            collapsed = message.collapsed,
            expanded = message.expanded
        )
        commutePreferenceRepository.recordAttempt("알림 발송 완료")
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

    // 출근 알림에서 볼 퇴근 시각. 출근 날짜 기준이고, 퇴근 시각이 출근 시각보다 이르면
    // (야근 뒤 새벽 퇴근) 다음 날로 본다.
    private fun returnStartFor(start: LocalDateTime?, arrivalTime: String): LocalDateTime? {
        if (start == null) return null
        val parts = arrivalTime.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()?.takeIf { it in 0..23 } ?: return null
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0

        val sameDay = start.toLocalDate().atTime(h, m)
        return if (sameDay.isAfter(start)) sameDay else sameDay.plusDays(1)
    }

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
