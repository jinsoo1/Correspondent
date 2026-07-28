package com.jsworld.android.correspondent.domain

import com.jsworld.android.correspondent.domain.model.CommuteSettings

// 출근/퇴근 알림 예약을 설정에 맞춰 동기화한다.
interface CommuteNotificationScheduler {
    fun sync(settings: CommuteSettings)
    fun cancelAll()
}
