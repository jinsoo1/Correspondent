package com.jsworld.android.correspondent.presentation.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jsworld.android.correspondent.domain.CommuteNotificationScheduler
import com.jsworld.android.correspondent.domain.KmaApiErrorMapper
import com.jsworld.android.correspondent.presentation.mapper.toHomeRecommendationUiModel
import com.jsworld.android.correspondent.presentation.mapper.toHomeWeatherUiModel
import com.jsworld.android.correspondent.domain.model.CharacterType
import com.jsworld.android.correspondent.domain.model.CommuteSettings
import com.jsworld.android.correspondent.presentation.model.CommuteComparison
import com.jsworld.android.correspondent.presentation.model.CommuteRegionWeather
import com.jsworld.android.correspondent.presentation.model.HomeUiState
import com.jsworld.android.correspondent.domain.model.KmaApiException
import com.jsworld.android.correspondent.domain.model.PrecipitationType
import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import com.jsworld.android.correspondent.domain.model.WeatherInfo
import com.jsworld.android.correspondent.domain.model.toDisplayName
import com.jsworld.android.correspondent.domain.model.toWeatherCondition
import com.jsworld.android.correspondent.domain.repository.CommutePreferenceRepository
import com.jsworld.android.correspondent.domain.repository.RegionRepository
import com.jsworld.android.correspondent.domain.repository.UserPreferenceRepository
import com.jsworld.android.correspondent.domain.usecase.ApplyWeatherSensitivityUseCase
import com.jsworld.android.correspondent.domain.usecase.FetchTodayWeatherUseCase
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val fetchTodayWeatherUseCase: FetchTodayWeatherUseCase,
    private val applyWeatherSensitivityUseCase: ApplyWeatherSensitivityUseCase,
    private val regionRepository: RegionRepository,
    private val userPreferenceRepository: UserPreferenceRepository,
    private val commutePreferenceRepository: CommutePreferenceRepository,
    private val commuteNotificationScheduler: CommuteNotificationScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var latestBaseWeatherInfo: WeatherInfo? = null
    private var lastRegion: RegionInfo? = null
    private var lastSensitivity: TemperatureSensitivity = TemperatureSensitivity.NORMAL
    private var weekendPromptHandledDate: String? = null

    init {
        Log.d("Weather429", "HomeViewModel init=${this.hashCode()}")

        observeRegion()
        observeSensitivity()
        observeCharacterType()
        observeFavoriteRegions()
        observeCommute()
    }

    private fun observeCommute() {
        viewModelScope.launch {
            combine(
                commutePreferenceRepository.settings,
                regionRepository.observeFavoriteRegions()
            ) { settings, favorites -> settings to favorites }
                .distinctUntilChanged()
                .collectLatest { (settings, favorites) ->
                    handleCommute(settings, favorites)
                }
        }
    }

    private suspend fun handleCommute(
        settings: CommuteSettings,
        favorites: List<RegionInfo>
    ) {
        val now = LocalDateTime.now()
        val today = now.toLocalDate().toString()
        val isWeekend = now.dayOfWeek == DayOfWeek.SATURDAY ||
                now.dayOfWeek == DayOfWeek.SUNDAY
        val pausedToday = settings.pausedDate == today

        // 출퇴근 모드는 즐겨찾기 지역이 2곳 이상일 때만 사용 가능
        val hasEnoughFavorites = favorites.size >= 2

        // 아침 알림 예약/취소 (주말·일시정지 판단은 워커가 실행 시점에 처리)
        val schedulable = settings.enabled && hasEnoughFavorites &&
                settings.departureRegionId != null && settings.arrivalRegionId != null
        if (schedulable) {
            commuteNotificationScheduler.sync(settings)
        } else {
            commuteNotificationScheduler.cancelAll()
        }

        val showDialog = isWeekend && settings.enabled && !pausedToday &&
                hasEnoughFavorites && weekendPromptHandledDate != today

        val active = settings.enabled && !pausedToday && hasEnoughFavorites &&
                settings.departureRegionId != null &&
                settings.arrivalRegionId != null

        val comparison = if (active) buildCommuteComparison(settings, now) else null

        _uiState.value = _uiState.value.copy(
            commuteComparison = comparison,
            showWeekendCommuteDialog = showDialog
        )
    }

    private suspend fun buildCommuteComparison(
        settings: CommuteSettings,
        now: LocalDateTime
    ): CommuteComparison? {
        val depRegion = regionRepository.getRegionById(
            settings.departureRegionId ?: return null
        ) ?: return null
        val arrRegion = regionRepository.getRegionById(
            settings.arrivalRegionId ?: return null
        ) ?: return null

        val depWeather = runCatching {
            applyWeatherSensitivityUseCase(fetchTodayWeatherUseCase(depRegion), lastSensitivity)
        }.getOrElse { return null }
        val arrWeather = runCatching {
            applyWeatherSensitivityUseCase(fetchTodayWeatherUseCase(arrRegion), lastSensitivity)
        }.getOrElse { return null }

        return CommuteComparison(
            departure = depWeather.toCommuteRegion("집"),
            arrival = arrWeather.toCommuteRegion("회사·학교"),
            message = buildCommuteMessage(depWeather, arrWeather),
            focusIsArrival = isWorkHours(settings, now)
        )
    }

    private fun WeatherInfo.toCommuteRegion(label: String) = CommuteRegionWeather(
        label = label,
        regionName = location,
        temperatureText = "${currentTemp}° · 체감 ${adjustedTemp}°",
        weatherText = toWeatherCondition().toDisplayName()
    )

    private fun buildCommuteMessage(dep: WeatherInfo, arr: WeatherInfo): String {
        val depWet = dep.isRainOrSnow()
        val arrWet = arr.isRainOrSnow()
        return when {
            depWet && arrWet -> "집도 회사도 비·눈 소식이에요. 우산 꼭 챙기세요"
            !depWet && arrWet -> "집은 괜찮지만 회사 쪽은 비·눈 소식 — 우산 챙기세요"
            depWet && !arrWet -> "집은 비·눈, 회사는 갬 — 나갈 때 우산 챙기세요"
            else -> {
                val diff = kotlin.math.abs(dep.adjustedTemp - arr.adjustedTemp)
                if (diff >= 3) "집과 회사 체감이 ${diff}° 차이나요. 겉옷으로 조절하세요"
                else "집·회사 날씨가 비슷해요"
            }
        }
    }

    private fun WeatherInfo.isRainOrSnow(): Boolean =
        precipitationType == PrecipitationType.RAIN ||
                precipitationType == PrecipitationType.SHOWER ||
                precipitationType == PrecipitationType.RAIN_SNOW ||
                precipitationType == PrecipitationType.SNOW

    private fun isWorkHours(settings: CommuteSettings, now: LocalDateTime): Boolean {
        val cur = now.hour * 60 + now.minute
        return cur in parseMinutes(settings.departureTime) until parseMinutes(settings.arrivalTime)
    }

    private fun parseMinutes(hhmm: String): Int {
        val p = hhmm.split(":")
        val h = p.getOrNull(0)?.toIntOrNull() ?: 0
        val m = p.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 60 + m
    }

    /** 주말 다이얼로그: 오늘은 그대로 유지. */
    fun keepCommuteToday() {
        weekendPromptHandledDate = LocalDate.now().toString()
        _uiState.value = _uiState.value.copy(showWeekendCommuteDialog = false)
    }

    /** 주말 다이얼로그: 오늘 하루만 출퇴근 모드 해제. */
    fun pauseCommuteToday() {
        val today = LocalDate.now().toString()
        weekendPromptHandledDate = today
        _uiState.value = _uiState.value.copy(showWeekendCommuteDialog = false)
        viewModelScope.launch {
            commutePreferenceRepository.setPausedDate(today)
        }
    }

    private fun observeFavoriteRegions() {
        viewModelScope.launch {
            regionRepository.observeFavoriteRegions()
                .distinctUntilChanged()
                .collectLatest { favorites ->
                    _uiState.value = _uiState.value.copy(
                        favoriteRegions = favorites
                    )
                }
        }
    }

    fun selectRegion(regionId: String) {
        viewModelScope.launch {
            regionRepository.saveSelectedRegionId(regionId)
        }
    }

    private fun observeRegion() {
        viewModelScope.launch {
            regionRepository.observeSelectedRegion()
                .distinctUntilChanged()
                .collectLatest { region ->
                    if (region == null) {
                        latestBaseWeatherInfo = null
                        lastRegion = null

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorInfo = null,
                            weather = null,
                            recommendation = null,
                            hourlyForecasts = emptyList(),
                            regionName = "",
                            selectedRegionId = null
                        )
                        return@collectLatest
                    }

                    lastRegion = region
                    loadWeatherInternal(region)
                }
        }
    }

    private fun observeSensitivity() {
        viewModelScope.launch {
            userPreferenceRepository.temperatureSensitivity
                .distinctUntilChanged()
                .collectLatest { sensitivity ->
                    lastSensitivity = sensitivity

                    val baseWeatherInfo = latestBaseWeatherInfo
                        ?: return@collectLatest

                    val adjustedWeatherInfo = applyWeatherSensitivityUseCase(
                        weatherInfo = baseWeatherInfo,
                        sensitivity = sensitivity
                    )

                    updateWeatherUi(adjustedWeatherInfo)
                }
        }
    }

    private fun observeCharacterType() {
        viewModelScope.launch {
            userPreferenceRepository.characterType
                .distinctUntilChanged()
                .collectLatest { characterType ->
                    _uiState.value = _uiState.value.copy(
                        selectedCharacter = characterType
                    )
                }
        }
    }

    private suspend fun loadWeatherInternal(
        region: RegionInfo
    ) {
        Log.d(
            "Weather429",
            "loadWeatherInternal region=${region.id}, time=${System.currentTimeMillis()}"
        )

        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorInfo = null,
            regionName = buildRegionName(region),
            selectedRegionId = region.id
        )

        runCatching {
            fetchTodayWeatherUseCase(region)
        }.onSuccess { baseWeatherInfo ->
            latestBaseWeatherInfo = baseWeatherInfo

            val adjustedWeatherInfo = applyWeatherSensitivityUseCase(
                weatherInfo = baseWeatherInfo,
                sensitivity = lastSensitivity
            )

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorInfo = null,
                regionName = buildRegionName(region),
                weather = adjustedWeatherInfo.toHomeWeatherUiModel(),
                recommendation = adjustedWeatherInfo.toHomeRecommendationUiModel(),
                hourlyForecasts = adjustedWeatherInfo.hourlyForecasts
            )
        }.onFailure { throwable ->

            val errorInfo = when (throwable) {
                is KmaApiException -> {
                    throwable.errorInfo
                }

                is retrofit2.HttpException -> {
                    KmaApiErrorMapper.map(
                        httpCode = throwable.code(),
                        rawMessage = throwable.message(),
                        throwable = throwable
                    )
                }

                else -> {
                    KmaApiErrorMapper.map(
                        rawMessage = throwable.message,
                        throwable = throwable
                    )
                }
            }

            Log.e(
                "Weather429",
                "ERROR type=${errorInfo.type}, title=${errorInfo.title}, raw=${errorInfo.rawMessage}",
                throwable
            )

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorInfo = errorInfo,
                regionName = buildRegionName(region),
                weather = null,
                recommendation = null,
                hourlyForecasts = emptyList()
            )
        }
    }

    private fun updateWeatherUi(
        weatherInfo: WeatherInfo
    ) {
        _uiState.value = _uiState.value.copy(
            weather = weatherInfo.toHomeWeatherUiModel(),
            recommendation = weatherInfo.toHomeRecommendationUiModel(),
            hourlyForecasts = weatherInfo.hourlyForecasts
        )
    }

    fun retryLoadWeather() {
        val region = lastRegion ?: return

        viewModelScope.launch {
            loadWeatherInternal(region)
        }
    }

    fun selectCharacter(characterType: CharacterType) {
        viewModelScope.launch {
            userPreferenceRepository.setCharacterType(characterType)
        }
    }

    private fun buildRegionName(region: RegionInfo): String {
        return "${region.level1} ${region.level2}"
    }
}