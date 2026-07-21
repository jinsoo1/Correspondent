package com.jsworld.android.correspondent.presentation.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jsworld.android.correspondent.presentation.screen.HomeScreen
import com.jsworld.android.correspondent.presentation.viewModel.HomeViewModel

@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    onClickSettings: () -> Unit,
    onClickRegionSelect: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onRetryClick = viewModel::retryLoadWeather,
        onClickSettings = onClickSettings,
        onClickRegionSelect = onClickRegionSelect,
        onSelectRegion = viewModel::selectRegion,
        onKeepCommuteToday = viewModel::keepCommuteToday,
        onPauseCommuteToday = viewModel::pauseCommuteToday,
    )
}