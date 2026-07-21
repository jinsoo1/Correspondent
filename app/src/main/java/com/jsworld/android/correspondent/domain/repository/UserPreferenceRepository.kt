package com.jsworld.android.correspondent.domain.repository

import com.jsworld.android.correspondent.domain.model.CharacterType
import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import kotlinx.coroutines.flow.Flow

interface UserPreferenceRepository {
    val characterType: Flow<CharacterType>
    val temperatureSensitivity: Flow<TemperatureSensitivity>

    suspend fun setCharacterType(characterType: CharacterType)
    suspend fun setTemperatureSensitivity(sensitivity: TemperatureSensitivity)
}