package com.jsworld.android.correspondent.data.work

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.jsworld.android.correspondent.domain.CommuteNotificationScheduler
import com.jsworld.android.correspondent.domain.repository.CommutePreferenceRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

// 재부팅·앱 업데이트·시간 변경 시 알람이 사라지므로 설정에 맞춰 다시 장전한다.
@AndroidEntryPoint
class CommuteAlarmBootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var commutePreferenceRepository: CommutePreferenceRepository

    @Inject
    lateinit var scheduler: CommuteNotificationScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action !in HANDLED_ACTIONS) return

        Log.d(TAG, "re-arming alarms after $action")

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val settings = commutePreferenceRepository.settings.first()
                if (settings.enabled) {
                    scheduler.sync(settings)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "CommuteNotify"
        private val HANDLED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED
        )
    }
}
