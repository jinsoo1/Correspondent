package com.jsworld.android.correspondent.presentation.model

import com.jsworld.android.correspondent.domain.model.RegionInfo

data class RegionSelectUiState(
    val isLoading: Boolean = true,
    val level1List: List<String> = emptyList(),
    val selectedLevel1: String? = null,
    val level2List: List<RegionInfo> = emptyList(),
    val selectedRegionId: String? = null,
    val selectedRegionLevel1: String? = null,
    val favoriteRegionIds: Set<String> = emptySet(),
    val favoriteRegions: List<RegionInfo> = emptyList(),
    val favoriteLimitMessage: String? = null
)