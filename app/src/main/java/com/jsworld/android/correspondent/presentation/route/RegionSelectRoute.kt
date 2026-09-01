package com.jsworld.android.correspondent.presentation.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jsworld.android.correspondent.presentation.screen.RegionSelectScreen
import com.jsworld.android.correspondent.presentation.viewModel.RegionSelectViewModel

@Composable
fun RegionSelectRoute(
    onBack: () -> Unit,
    viewModel: RegionSelectViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RegionSelectScreen(
        uiState = uiState,
        onBack = {
            // 검색 중이면 검색을 먼저 닫고, 그다음 시군구 → 화면 순서로 되돌린다.
            when {
                uiState.isSearching -> viewModel.clearSearchQuery()
                uiState.selectedLevel1 != null -> viewModel.clearSelectedLevel1()
                else -> onBack()
            }
        },
        onSelectLevel1 = viewModel::selectLevel1,
        onSelectRegion = { region ->
            viewModel.selectRegion(
                region = region,
                onComplete = onBack
            )
        },
        onToggleFavorite = viewModel::toggleFavorite,
        onConsumeFavoriteLimitMessage = viewModel::consumeFavoriteLimitMessage,
        onSearchQueryChange = viewModel::updateSearchQuery
    )
}