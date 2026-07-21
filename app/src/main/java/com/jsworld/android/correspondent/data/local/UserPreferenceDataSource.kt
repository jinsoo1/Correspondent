package com.jsworld.android.correspondent.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferenceDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    companion object {
        private val TEMPERATURE_SENSITIVITY =
            stringPreferencesKey("temperature_sensitivity")
    }

    fun observeTemperatureSensitivity(): Flow<TemperatureSensitivity> {
        return dataStore.data.map { preferences ->
            val saved = preferences[TEMPERATURE_SENSITIVITY]
            saved?.let { TemperatureSensitivity.valueOf(it) }
                ?: TemperatureSensitivity.NORMAL
        }
    }

    suspend fun saveTemperatureSensitivity(sensitivity: TemperatureSensitivity) {
        dataStore.edit { preferences ->
            preferences[TEMPERATURE_SENSITIVITY] = sensitivity.name
        }
    }
}