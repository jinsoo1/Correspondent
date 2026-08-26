package com.jsworld.android.correspondent.presentation.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jsworld.android.correspondent.presentation.screen.SettingsScreen
import com.jsworld.android.correspondent.presentation.viewModel.SettingsViewModel

@Composable
fun SettingsRoute(
    onBackClick: () -> Unit,
    onNoticeClick: () -> Unit,
    onRegionClick: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onNoticeClick = onNoticeClick,
        onCharacterSelected = viewModel::updateCharacter,
        onTemperatureSensitivitySelected = viewModel::updateSensitivity,
        onRegionClick = onRegionClick,
        onCommuteEnabledChange = viewModel::setCommuteEnabled,
        onCommuteDepartureRegionSelected = viewModel::setCommuteDepartureRegion,
        onCommuteArrivalRegionSelected = viewModel::setCommuteArrivalRegion,
        onCommuteDepartureTimeSelected = viewModel::setCommuteDepartureTime,
        onCommuteArrivalTimeSelected = viewModel::setCommuteArrivalTime,
        onCommuteDurationSelected = viewModel::setCommuteDurationMinutes,
        onCommuteMorningNotifyChange = viewModel::setCommuteMorningNotify,
        onCommuteEveningNotifyChange = viewModel::setCommuteEveningNotify
    )
}