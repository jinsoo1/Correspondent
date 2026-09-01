package com.jsworld.android.correspondent.presentation.preview

import androidx.compose.runtime.Composable
import com.jsworld.android.correspondent.presentation.screen.HomeScreen
import com.jsworld.android.correspondent.presentation.screen.NoticeScreen
import com.jsworld.android.correspondent.presentation.screen.RegionSelectScreen
import com.jsworld.android.correspondent.presentation.screen.SettingsScreen
import com.jsworld.android.correspondent.presentation.theme.CorrespondentTheme

@ThemePreviews
@Composable
private fun HomeScreenPreview() {
    CorrespondentTheme {
        HomeScreen(
            uiState = PreviewFixtures.homeUiState,
            onRetryClick = {},
            onClickSettings = {},
            onClickRegionSelect = {},
            onSelectRegion = {},
            onKeepCommuteToday = {},
            onPauseCommuteToday = {}
        )
    }
}

@LargeFontPreview
@Composable
private fun HomeScreenLargeFontPreview() {
    CorrespondentTheme {
        HomeScreen(
            uiState = PreviewFixtures.homeUiState,
            onRetryClick = {},
            onClickSettings = {},
            onClickRegionSelect = {},
            onSelectRegion = {},
            onKeepCommuteToday = {},
            onPauseCommuteToday = {}
        )
    }
}

@ThemePreviews
@Composable
private fun HomeScreenErrorPreview() {
    CorrespondentTheme {
        HomeScreen(
            uiState = PreviewFixtures.homeErrorUiState,
            onRetryClick = {},
            onClickSettings = {},
            onClickRegionSelect = {},
            onSelectRegion = {},
            onKeepCommuteToday = {},
            onPauseCommuteToday = {}
        )
    }
}

@ThemePreviews
@Composable
private fun SettingsScreenPreview() {
    CorrespondentTheme {
        SettingsScreen(
            uiState = PreviewFixtures.settingsUiState,
            onBackClick = {},
            onNoticeClick = {},
            onCharacterSelected = {},
            onTemperatureSensitivitySelected = {},
            onRegionClick = {},
            onCommuteEnabledChange = {},
            onCommuteDepartureRegionSelected = {},
            onCommuteArrivalRegionSelected = {},
            onCommuteDepartureTimeSelected = {},
            onCommuteArrivalTimeSelected = {},
            onCommuteDurationSelected = {},
            onCommuteMorningNotifyChange = {},
            onCommuteEveningNotifyChange = {}
        )
    }
}

@ThemePreviews
@Composable
private fun RegionSelectScreenPreview() {
    CorrespondentTheme {
        RegionSelectScreen(
            uiState = PreviewFixtures.regionSelectUiState,
            onBack = {},
            onSelectLevel1 = {},
            onSelectRegion = {},
            onToggleFavorite = {},
            onConsumeFavoriteLimitMessage = {},
            onSearchQueryChange = {}
        )
    }
}

@ThemePreviews
@Composable
private fun NoticeScreenPreview() {
    CorrespondentTheme {
        NoticeScreen(
            uiState = PreviewFixtures.noticeUiState,
            onBackClick = {}
        )
    }
}
