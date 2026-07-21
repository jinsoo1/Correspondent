package com.jsworld.android.correspondent.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class RegionPreferenceDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    companion object {
        private val SELECTED_REGION_ID = stringPreferencesKey("selected_region_id")
        private val FAVORITE_REGION_IDS = stringSetPreferencesKey("favorite_region_ids")
    }

    suspend fun getSelectedRegionId(): String? {
        return dataStore.data.first()[SELECTED_REGION_ID]
    }

    fun observeSelectedRegionId(): Flow<String?> {
        return dataStore.data.map { preferences ->
            preferences[SELECTED_REGION_ID]
        }
    }

    suspend fun saveSelectedRegionId(regionId: String) {
        dataStore.edit { preferences ->
            preferences[SELECTED_REGION_ID] = regionId
        }
    }

    fun observeFavoriteRegionIds(): Flow<Set<String>> {
        return dataStore.data.map { preferences ->
            preferences[FAVORITE_REGION_IDS].orEmpty()
        }
    }

    suspend fun getFavoriteRegionIds(): Set<String> {
        return dataStore.data.first()[FAVORITE_REGION_IDS].orEmpty()
    }

    suspend fun addFavoriteRegionId(regionId: String): Boolean {
        val currentIds = getFavoriteRegionIds()

        if (regionId in currentIds) {
            return true
        }

        if (currentIds.size >= 3) {
            return false
        }

        dataStore.edit { preferences ->
            preferences[FAVORITE_REGION_IDS] = currentIds + regionId
        }

        return true
    }

    suspend fun removeFavoriteRegionId(regionId: String) {
        val currentIds = getFavoriteRegionIds()

        dataStore.edit { preferences ->
            preferences[FAVORITE_REGION_IDS] = currentIds - regionId
        }
    }

    suspend fun toggleFavoriteRegionId(regionId: String): Boolean {
        val currentIds = getFavoriteRegionIds()

        return if (regionId in currentIds) {
            removeFavoriteRegionId(regionId)
            true
        } else {
            addFavoriteRegionId(regionId)
        }
    }
}