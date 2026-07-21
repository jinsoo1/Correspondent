package com.jsworld.android.correspondent.data.repository

import com.jsworld.android.correspondent.domain.repository.UserPreferenceRepository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.jsworld.android.correspondent.domain.model.CharacterType
import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import com.jsworld.android.correspondent.data.local.PreferenceKeys
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferenceRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : UserPreferenceRepository {

    override val characterType: Flow<CharacterType> =
        dataStore.data.map { preferences ->
            CharacterType.valueOf(
                preferences[PreferenceKeys.CHARACTER_TYPE]
                    ?: CharacterType.MALE.name
            )
        }

    override val temperatureSensitivity: Flow<TemperatureSensitivity> =
        dataStore.data.map { preferences ->
            TemperatureSensitivity.valueOf(
                preferences[PreferenceKeys.TEMPERATURE_SENSITIVITY]
                    ?: TemperatureSensitivity.NORMAL.name
            )
        }

    override suspend fun setCharacterType(characterType: CharacterType) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.CHARACTER_TYPE] = characterType.name
        }
    }

    override suspend fun setTemperatureSensitivity(sensitivity: TemperatureSensitivity) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.TEMPERATURE_SENSITIVITY] = sensitivity.name
        }
    }
}