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
import java.util.concurrent.TimeUnit

// 알람 발화 시점에 워커를 즉시 실행한다. 다음 날 알람 재장전은 워커가 담당.
class CommuteAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(CommuteWeatherWorker.KEY_TYPE)
            ?: CommuteWeatherWorker.TYPE_MORNING

        Log.d(TAG, "alarm fired type=$type")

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

    companion object {
        private const val TAG = "CommuteNotify"
    }
}
