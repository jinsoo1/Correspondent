package com.jsworld.android.correspondent.data.work

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.jsworld.android.correspondent.domain.CommuteNotificationScheduler
import com.jsworld.android.correspondent.domain.repository.CommutePreferenceRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

// 알람 발화 시점에 워커를 실행하고, 다음 알람을 여기서 다시 장전한다.
// 재장전을 워커에 맡기면 워커가 실패했을 때 알림 체인이 영구히 끊기므로 수신기가 책임진다.
@AndroidEntryPoint
class CommuteAlarmReceiver : BroadcastReceiver() {

    @Inject
    lateinit var commutePreferenceRepository: CommutePreferenceRepository

    @Inject
    lateinit var scheduler: CommuteNotificationScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(CommuteWeatherWorker.KEY_TYPE)
            ?: CommuteWeatherWorker.TYPE_MORNING

        Log.d(TAG, "alarm fired type=$type")

        enqueueWork(context, type)
        rearmNextAlarm()
    }

    private fun enqueueWork(context: Context, type: String) {
        val request = OneTimeWorkRequestBuilder<CommuteWeatherWorker>()
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.LINEAR, 5, TimeUnit.MINUTES)
            .setInputData(workDataOf(CommuteWeatherWorker.KEY_TYPE to type))
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "commute_weather_run_$type",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    private fun rearmNextAlarm() {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                commutePreferenceRepository.recordAttempt("알람 수신")
                val settings = commutePreferenceRepository.settings.first()
                if (settings.enabled) {
                    scheduler.sync(settings)
                }
            } catch (throwable: Throwable) {
                Log.e(TAG, "re-arm failed", throwable)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "CommuteNotify"
    }
}
