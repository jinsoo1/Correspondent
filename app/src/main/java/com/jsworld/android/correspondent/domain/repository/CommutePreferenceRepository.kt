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
    suspend fun setPausedDate(date: String?)
    suspend fun setMorningNotify(enabled: Boolean)
    suspend fun setEveningNotify(enabled: Boolean)
}
