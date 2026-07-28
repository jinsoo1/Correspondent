package com.jsworld.android.correspondent.data.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.jsworld.android.correspondent.domain.CommuteNotificationScheduler
import com.jsworld.android.correspondent.domain.model.CommuteSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class CommuteNotificationSchedulerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : CommuteNotificationScheduler {

    override fun sync(settings: CommuteSettings) {
        reconcile(
            type = CommuteWeatherWorker.TYPE_MORNING,
            active = settings.enabled && settings.morningNotify,
            time = settings.departureTime
        )
        reconcile(
            type = CommuteWeatherWorker.TYPE_EVENING,
            active = settings.enabled && settings.eveningNotify,
            time = settings.arrivalTime
        )
    }

    override fun cancelAll() {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(uniqueName(CommuteWeatherWorker.TYPE_MORNING))
        workManager.cancelUniqueWork(uniqueName(CommuteWeatherWorker.TYPE_EVENING))
    }

    private fun reconcile(type: String, active: Boolean, time: String) {
        val workManager = WorkManager.getInstance(context)
        val name = uniqueName(type)

        if (!active) {
            workManager.cancelUniqueWork(name)
            return
        }

        val request = OneTimeWorkRequestBuilder<CommuteWeatherWorker>()
            .setInitialDelay(minutesUntilNextTrigger(time), TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setInputData(workDataOf(CommuteWeatherWorker.KEY_TYPE to type))
            .build()

        workManager.enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request)
    }

    private fun uniqueName(type: String): String = "commute_weather_$type"

    // 지정 시각 NOTIFY_BEFORE_MINUTES 분 전(다음 발생)까지 남은 분.
    private fun minutesUntilNextTrigger(time: String): Long {
        val parts = time.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 8
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val notifyMinuteOfDay = ((h * 60 + m - NOTIFY_BEFORE_MINUTES) % 1440 + 1440) % 1440

        val now = ZonedDateTime.now(KST)
        var target = now.toLocalDate()
            .atTime(notifyMinuteOfDay / 60, notifyMinuteOfDay % 60)
            .atZone(KST)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        return Duration.between(now, target).toMinutes().coerceAtLeast(1)
    }

    companion object {
        private const val NOTIFY_BEFORE_MINUTES = 30
        private val KST: ZoneId = ZoneId.of("Asia/Seoul")
    }
}
