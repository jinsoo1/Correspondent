package com.jsworld.android.correspondent.domain.repository

import com.jsworld.android.correspondent.domain.model.CommuteSettings
import kotlinx.coroutines.flow.Flow

interface CommutePreferenceRepository {
    val settings: Flow<CommuteSettings>

    suspend fun setEnabled(enabled: Boolean)
    suspend fun setDepartureRegionId(regionId: String?)
    suspend fun setArrivalRegionId(regionId: String?)
    suspend fun setDepartureTime(time: String)
    suspend fun setArrivalTime(time: String)
    suspend fun setDurationMinutes(minutes: Int?)
    suspend fun setPausedDate(date: String?)
    suspend fun setMorningNotify(enabled: Boolean)
    suspend fun setEveningNotify(enabled: Boolean)

    /** 알림 처리 단계를 시각과 함께 기록한다(진단용). */
    suspend fun recordAttempt(stage: String)
}
