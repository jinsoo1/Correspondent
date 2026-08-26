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
import java.time.ZoneId
import java.time.ZonedDateTime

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
                durationMinutes = prefs[PreferenceKeys.COMMUTE_DURATION_MINUTES],
                pausedDate = prefs[PreferenceKeys.COMMUTE_PAUSED_DATE].orNull(),
                morningNotify = prefs[PreferenceKeys.COMMUTE_MORNING_NOTIFY] ?: true,
                eveningNotify = prefs[PreferenceKeys.COMMUTE_EVENING_NOTIFY] ?: true,
                lastAttempt = prefs[PreferenceKeys.COMMUTE_LAST_ATTEMPT].orNull()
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

    // Int 키는 빈 문자열 같은 표식이 없으므로 null이면 키를 지운다.
    override suspend fun setDurationMinutes(minutes: Int?) {
        dataStore.edit {
            if (minutes == null) it.remove(PreferenceKeys.COMMUTE_DURATION_MINUTES)
            else it[PreferenceKeys.COMMUTE_DURATION_MINUTES] = minutes
        }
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

    override suspend fun recordAttempt(stage: String) {
        val now = ZonedDateTime.now(KST)
        val stamp = "%02d-%02d %02d:%02d".format(
            now.monthValue, now.dayOfMonth, now.hour, now.minute
        )
        dataStore.edit { it[PreferenceKeys.COMMUTE_LAST_ATTEMPT] = "$stamp · $stage" }
    }

    private fun String?.orNull(): String? = this?.ifBlank { null }

    private companion object {
        val KST: ZoneId = ZoneId.of("Asia/Seoul")
    }
}
