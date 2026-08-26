package com.jsworld.android.correspondent.presentation.model

import com.jsworld.android.correspondent.domain.model.CharacterType
import com.jsworld.android.correspondent.domain.model.CommuteSettings
import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity

data class SettingsUiState(
    val selectedCharacter: CharacterType = CharacterType.MALE,
    val temperatureSensitivity: TemperatureSensitivity = TemperatureSensitivity.NORMAL,
    val selectedRegionName: String = "",
    val appVersion: String = "",
    val isLoading: Boolean = false,

    val commuteEnabled: Boolean = false,
    val commuteDepartureRegionId: String? = null,
    val commuteArrivalRegionId: String? = null,
    val commuteDepartureRegionName: String = UNSET_REGION,
    val commuteArrivalRegionName: String = UNSET_REGION,
    val commuteDepartureTime: String = CommuteSettings.DEFAULT_DEPARTURE_TIME,
    val commuteArrivalTime: String = CommuteSettings.DEFAULT_ARRIVAL_TIME,
    val commuteDurationMinutes: Int? = null,
    val commuteMorningNotify: Boolean = true,
    val commuteEveningNotify: Boolean = true,
    val commuteLastAttempt: String? = null,
    val favoriteRegions: List<RegionInfo> = emptyList()
) {
    companion object {
        const val UNSET_REGION = "미설정"
    }
}
