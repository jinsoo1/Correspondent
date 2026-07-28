package com.jsworld.android.correspondent.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.jsworld.android.correspondent.data.local.PreferenceKeys
import com.jsworld.android.correspondent.domain.model.CommuteSettings
import com.jsworld.android.correspondent.domain.repository.CommutePreferenceRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CommutePreferenceRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : CommutePreferenceRepository {

    override val settings: Flow<CommuteSettings> =
        dataStore.data.map { prefs ->
            CommuteSettings(
                enabled = prefs[PreferenceKeys.COMMUTE_ENABLED] ?: false,
                departureRegionId = prefs[PreferenceKeys.COMMUTE_DEPARTURE_REGION].orNull(),
                arrivalRegionId = prefs[PreferenceKeys.COMMUTE_ARRIVAL_REGION].orNull(),
                departureTime = prefs[PreferenceKeys.COMMUTE_DEPARTURE_TIME]
                    ?: CommuteSettings.DEFAULT_DEPARTURE_TIME,
                arrivalTime = prefs[PreferenceKeys.COMMUTE_ARRIVAL_TIME]
                    ?: CommuteSettings.DEFAULT_ARRIVAL_TIME,
                pausedDate = prefs[PreferenceKeys.COMMUTE_PAUSED_DATE].orNull(),
                morningNotify = prefs[PreferenceKeys.COMMUTE_MORNING_NOTIFY] ?: true,
                eveningNotify = prefs[PreferenceKeys.COMMUTE_EVENING_NOTIFY] ?: true
            )
        }

    override suspend fun setEnabled(enabled: Boolean) {
        dataStore.edit { it[PreferenceKeys.COMMUTE_ENABLED] = enabled }
    }

    override suspend fun setDepartureRegionId(regionId: String?) {
        dataStore.edit { it[PreferenceKeys.COMMUTE_DEPARTURE_REGION] = regionId.orEmpty() }
    }

    override suspend fun setArrivalRegionId(regionId: String?) {
        dataStore.edit { it[PreferenceKeys.COMMUTE_ARRIVAL_REGION] = regionId.orEmpty() }
    }

    override suspend fun setDepartureTime(time: String) {
        dataStore.edit { it[PreferenceKeys.COMMUTE_DEPARTURE_TIME] = time }
    }

    override suspend fun setArrivalTime(time: String) {
        dataStore.edit { it[PreferenceKeys.COMMUTE_ARRIVAL_TIME] = time }
    }

    override suspend fun setPausedDate(date: String?) {
        dataStore.edit { it[PreferenceKeys.COMMUTE_PAUSED_DATE] = date.orEmpty() }
    }

    override suspend fun setMorningNotify(enabled: Boolean) {
        dataStore.edit { it[PreferenceKeys.COMMUTE_MORNING_NOTIFY] = enabled }
    }

    override suspend fun setEveningNotify(enabled: Boolean) {
        dataStore.edit { it[PreferenceKeys.COMMUTE_EVENING_NOTIFY] = enabled }
    }

    private fun String?.orNull(): String? = this?.ifBlank { null }
}
