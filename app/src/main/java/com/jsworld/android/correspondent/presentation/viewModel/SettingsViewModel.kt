package com.jsworld.android.correspondent.presentation.viewModel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jsworld.android.correspondent.domain.CommuteNotificationScheduler
import com.jsworld.android.correspondent.domain.model.CharacterType
import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.presentation.model.SettingsUiState
import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import com.jsworld.android.correspondent.domain.repository.CommutePreferenceRepository
import com.jsworld.android.correspondent.domain.repository.RegionRepository
import com.jsworld.android.correspondent.domain.repository.UserPreferenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferenceRepository: UserPreferenceRepository,
    private val regionRepository: RegionRepository,
    private val commutePreferenceRepository: CommutePreferenceRepository,
    private val commuteNotificationScheduler: CommuteNotificationScheduler,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> =
        combine(
            userPreferenceRepository.characterType,
            userPreferenceRepository.temperatureSensitivity,
            regionRepository.observeSelectedRegion(),
            commutePreferenceRepository.settings,
            regionRepository.observeFavoriteRegions()
        ) { characterType, sensitivity, selectedRegion, commute, favorites ->
            SettingsUiState(
                selectedCharacter = characterType,
                temperatureSensitivity = sensitivity,
                selectedRegionName = selectedRegion?.let {
                    "${it.level1} ${it.level2}"
                } ?: "지역을 선택해 주세요",
                appVersion = getAppVersion(context),
                isLoading = false,
                commuteEnabled = commute.enabled,
                commuteDepartureRegionId = commute.departureRegionId,
                commuteArrivalRegionId = commute.arrivalRegionId,
                commuteDepartureRegionName = favorites.displayNameOf(commute.departureRegionId),
                commuteArrivalRegionName = favorites.displayNameOf(commute.arrivalRegionId),
                commuteDepartureTime = commute.departureTime,
                commuteArrivalTime = commute.arrivalTime,
                commuteDurationMinutes = commute.durationMinutes,
                commuteMorningNotify = commute.morningNotify,
                commuteEveningNotify = commute.eveningNotify,
                commuteLastAttempt = commute.lastAttempt,
                favoriteRegions = favorites
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState(isLoading = true)
        )

    fun updateCharacter(characterType: CharacterType) {
        viewModelScope.launch {
            userPreferenceRepository.setCharacterType(characterType)
        }
    }

    fun updateSensitivity(sensitivity: TemperatureSensitivity) {
        viewModelScope.launch {
            userPreferenceRepository.setTemperatureSensitivity(sensitivity)
        }
    }

    fun setCommuteEnabled(enabled: Boolean) = updateCommute { setEnabled(enabled) }

    fun setCommuteDepartureRegion(regionId: String) = updateCommute { setDepartureRegionId(regionId) }

    fun setCommuteArrivalRegion(regionId: String) = updateCommute { setArrivalRegionId(regionId) }

    fun setCommuteDepartureTime(time: String) = updateCommute { setDepartureTime(time) }

    fun setCommuteArrivalTime(time: String) = updateCommute { setArrivalTime(time) }

    fun setCommuteDurationMinutes(minutes: Int?) = updateCommute { setDurationMinutes(minutes) }

    fun setCommuteMorningNotify(enabled: Boolean) = updateCommute { setMorningNotify(enabled) }

    fun setCommuteEveningNotify(enabled: Boolean) = updateCommute { setEveningNotify(enabled) }

    // 설정 변경 후 알림 예약을 즉시 갱신한다(홈 화면에 의존하지 않음).
    private fun updateCommute(change: suspend CommutePreferenceRepository.() -> Unit) {
        viewModelScope.launch {
            commutePreferenceRepository.change()
            resyncCommuteNotifications()
        }
    }

    private suspend fun resyncCommuteNotifications() {
        val settings = commutePreferenceRepository.settings.first()
        val favorites = regionRepository.observeFavoriteRegions().first()
        val schedulable = settings.enabled && favorites.size >= 2 &&
                settings.departureRegionId != null && settings.arrivalRegionId != null
        if (schedulable) {
            commuteNotificationScheduler.sync(settings)
        } else {
            commuteNotificationScheduler.cancelAll()
        }
    }

    private fun List<RegionInfo>.displayNameOf(regionId: String?): String {
        val region = firstOrNull { it.id == regionId } ?: return SettingsUiState.UNSET_REGION
        return "${region.level1} ${region.level2}"
    }

    private fun getAppVersion(context: Context): String {
        return try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            packageInfo.versionName ?: ""
        } catch (e: Exception) {
            ""
        }
    }
}
