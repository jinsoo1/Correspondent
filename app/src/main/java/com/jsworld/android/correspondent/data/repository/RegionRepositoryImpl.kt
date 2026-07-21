package com.jsworld.android.correspondent.data.repository

import com.jsworld.android.correspondent.domain.repository.RegionRepository

import com.jsworld.android.correspondent.data.local.RegionLocalDataSource
import com.jsworld.android.correspondent.data.local.RegionPreferenceDataSource
import com.jsworld.android.correspondent.domain.model.RegionInfo
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Singleton
class RegionRepositoryImpl @Inject constructor(
    private val regionLocalDataSource: RegionLocalDataSource,
    private val regionPreferenceDataSource: RegionPreferenceDataSource
) : RegionRepository {

    override suspend fun getRegions(): List<RegionInfo> {
        return regionLocalDataSource.getRegions()
    }

    override suspend fun getRegionById(id: String): RegionInfo? {
        return regionLocalDataSource.getRegions().firstOrNull { it.id == id }
    }

    override fun observeSelectedRegion(): Flow<RegionInfo?> {
        return regionPreferenceDataSource.observeSelectedRegionId()
            .map { selectedRegionId ->
                if (selectedRegionId.isNullOrBlank()) {
                    null
                } else {
                    getRegionById(selectedRegionId)
                }
            }
            .distinctUntilChanged()
    }

    override suspend fun saveSelectedRegionId(regionId: String) {
        regionPreferenceDataSource.saveSelectedRegionId(regionId)
    }

    override fun observeFavoriteRegionIds(): Flow<Set<String>> {
        return regionPreferenceDataSource.observeFavoriteRegionIds()
            .distinctUntilChanged()
    }

    override fun observeFavoriteRegions(): Flow<List<RegionInfo>> {
        return regionPreferenceDataSource.observeFavoriteRegionIds()
            .map { favoriteIds ->
                val regions = regionLocalDataSource.getRegions()

                favoriteIds.mapNotNull { favoriteId ->
                    regions.firstOrNull { it.id == favoriteId }
                }
            }
            .distinctUntilChanged()
    }

    override suspend fun toggleFavoriteRegion(regionId: String): Boolean {
        return regionPreferenceDataSource.toggleFavoriteRegionId(regionId)
    }

    override suspend fun removeFavoriteRegion(regionId: String) {
        regionPreferenceDataSource.removeFavoriteRegionId(regionId)
    }
}