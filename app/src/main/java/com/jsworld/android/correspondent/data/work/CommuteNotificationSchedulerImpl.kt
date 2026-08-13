package com.jsworld.android.correspondent.data.work

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.jsworld.android.correspondent.domain.CommuteNotificationScheduler
import com.jsworld.android.correspondent.domain.model.CommuteSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject

/**
 * WorkManager 지연 작업은 제조사 절전 정책·앱 대기 버킷에 의해 수 시간 밀리거나
 * 앱을 열 때까지 보류될 수 있어, 발화 시점은 AlarmManager(setAndAllowWhileIdle)로 잡고
 * 실제 작업은 알람 수신 시 즉시 워커로 실행한다.
 */
class CommuteNotificationSchedulerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : CommuteNotificationScheduler {

    override fun sync(settings: CommuteSettings) {
        arm(
            type = CommuteWeatherWorker.TYPE_MORNING,
            active = settings.enabled && settings.morningNotify,
            time = settings.departureTime
        )
        arm(
            type = CommuteWeatherWorker.TYPE_EVENING,
            active = settings.enabled && settings.eveningNotify,
            time = settings.arrivalTime
        )
    }

    override fun cancelAll() {
        alarmManager().cancel(pendingIntent(CommuteWeatherWorker.TYPE_MORNING))
        alarmManager().cancel(pendingIntent(CommuteWeatherWorker.TYPE_EVENING))
    }

    private fun arm(type: String, active: Boolean, time: String) {
        val pi = pendingIntent(type)
        if (!active) {
            alarmManager().cancel(pi)
            return
        }

        val triggerAt = nextTriggerMillis(time)
        // Doze 에서도 발화가 허용되는 비정확 알람(권한 불필요).
        alarmManager().setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        Log.d(TAG, "alarm armed type=$type at=${ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(triggerAt), KST)}")
    }

    private fun alarmManager(): AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private fun pendingIntent(type: String): PendingIntent {
        val intent = Intent(context, CommuteAlarmReceiver::class.java)
            .setAction("com.jsworld.android.correspondent.COMMUTE_ALARM_$type")
            .putExtra(CommuteWeatherWorker.KEY_TYPE, type)
        val requestCode = if (type == CommuteWeatherWorker.TYPE_EVENING) 1 else 0
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    // 지정 시각 NOTIFY_BEFORE_MINUTES 분 전(다음 발생)의 epoch millis.
    private fun nextTriggerMillis(time: String): Long {
        val parts = time.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 8
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val notifyMinuteOfDay = ((h * 60 + m - NOTIFY_BEFORE_MINUTES) % 1440 + 1440) % 1440

        val now = ZonedDateTime.now(KST)
        var target = now.toLocalDate()
            .atTime(notifyMinuteOfDay / 60, notifyMinuteOfDay % 60)
            .atZone(KST)
        // 발화 직후 재장전할 때 같은 날로 다시 잡히지 않도록 최소 여유를 둔다.
        if (target.toInstant().toEpochMilli() <= now.toInstant().toEpochMilli() + MIN_LEAD_MILLIS) {
            target = target.plusDays(1)
        }
        return target.toInstant().toEpochMilli()
    }

    companion object {
        private const val NOTIFY_BEFORE_MINUTES = 30
        private const val MIN_LEAD_MILLIS = 60_000L
        private const val TAG = "CommuteNotify"
        private val KST: ZoneId = ZoneId.of("Asia/Seoul")
    }
}
