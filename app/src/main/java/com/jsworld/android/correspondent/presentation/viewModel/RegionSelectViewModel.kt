package com.jsworld.android.correspondent.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.presentation.model.RegionSelectUiState
import com.jsworld.android.correspondent.domain.repository.RegionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.filter

@HiltViewModel
class RegionSelectViewModel @Inject constructor(
    private val regionRepository: RegionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegionSelectUiState())
    val uiState: StateFlow<RegionSelectUiState> = _uiState.asStateFlow()

    private var allRegions: List<RegionInfo> = emptyList()

    init {
        loadRegions()
        observeSelectedRegion()
        observeFavoriteRegions()
    }

    private fun loadRegions() {
        viewModelScope.launch {
            allRegions = regionRepository.getRegions()

            val level1List = allRegions
                .map { it.level1 }
                .distinct()

            _uiState.update {
                it.copy(
                    isLoading = false,
                    level1List = level1List
                )
            }
        }
    }

    private fun observeSelectedRegion() {
        viewModelScope.launch {
            regionRepository.observeSelectedRegion()
                .collect { selectedRegion ->
                    _uiState.update {
                        it.copy(
                            selectedRegionId = selectedRegion?.id,
                            selectedRegionLevel1 = selectedRegion?.level1
                        )
                    }
                }
        }
    }

    private fun observeFavoriteRegions() {
        viewModelScope.launch {
            combine(
                regionRepository.observeFavoriteRegionIds(),
                regionRepository.observeFavoriteRegions()
            ) { favoriteIds, favoriteRegions ->
                favoriteIds to favoriteRegions
            }.collect { (favoriteIds, favoriteRegions) ->
                _uiState.update {
                    it.copy(
                        favoriteRegionIds = favoriteIds,
                        favoriteRegions = favoriteRegions
                    )
                }
            }
        }
    }

    fun selectLevel1(level1: String) {
        val level2List = allRegions.filter { it.level1 == level1 }

        _uiState.update {
            it.copy(
                selectedLevel1 = level1,
                level2List = level2List
            )
        }
    }

    fun selectRegion(
        region: RegionInfo,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            regionRepository.saveSelectedRegionId(region.id)
            onComplete()
        }
    }

    fun toggleFavorite(region: RegionInfo) {
        viewModelScope.launch {
            val success = regionRepository.toggleFavoriteRegion(region.id)

            if (!success) {
                _uiState.update {
                    it.copy(
                        favoriteLimitMessage = "즐겨찾기는 최대 3개까지 가능해요"
                    )
                }
            }
        }
    }

    fun consumeFavoriteLimitMessage() {
        _uiState.update {
            it.copy(favoriteLimitMessage = null)
        }
    }

    /**
     * 지역 검색.
     *
     * 시도 17개를 하나씩 열어 시군구를 찾는 것이 유일한 경로였다.
     * 이미 메모리에 있는 [allRegions] 를 그대로 걸러 쓴다.
     */
    fun updateSearchQuery(query: String) {
        val trimmed = query.trim()

        val results = if (trimmed.isBlank()) {
            emptyList()
        } else {
            allRegions
                .filter { region ->
                    region.level2.contains(trimmed, ignoreCase = true) ||
                            region.level1.contains(trimmed, ignoreCase = true) ||
                            region.displayName.contains(trimmed, ignoreCase = true)
                }
                .take(SEARCH_RESULT_LIMIT)
        }

        _uiState.update {
            it.copy(
                searchQuery = query,
                searchResults = results
            )
        }
    }

    fun clearSearchQuery() {
        _uiState.update {
            it.copy(searchQuery = "", searchResults = emptyList())
        }
    }

    fun clearSelectedLevel1() {
        _uiState.update {
            it.copy(
                selectedLevel1 = null,
                level2List = emptyList()
            )
        }
    }

    private companion object {
        // 목록이 길어져도 스크롤이 끝없이 늘어나지 않게 자른다.
        const val SEARCH_RESULT_LIMIT = 60
    }
}