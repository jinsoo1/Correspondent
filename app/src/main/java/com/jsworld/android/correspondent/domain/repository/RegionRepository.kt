package com.jsworld.android.correspondent.domain.repository

import com.jsworld.android.correspondent.domain.model.RegionInfo
import kotlinx.coroutines.flow.Flow

interface RegionRepository {

    suspend fun getRegions(): List<RegionInfo>

    suspend fun getRegionById(id: String): RegionInfo?

    fun observeSelectedRegion(): Flow<RegionInfo?>

    suspend fun saveSelectedRegionId(regionId: String)

    fun observeFavoriteRegions(): Flow<List<RegionInfo>>

    fun observeFavoriteRegionIds(): Flow<Set<String>>

    suspend fun toggleFavoriteRegion(regionId: String): Boolean

    suspend fun removeFavoriteRegion(regionId: String)
}