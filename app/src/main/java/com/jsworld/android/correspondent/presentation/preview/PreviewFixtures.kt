package com.jsworld.android.correspondent.presentation.preview

import com.jsworld.android.correspondent.domain.model.CharacterType
import com.jsworld.android.correspondent.domain.model.HourlyWeatherInfo
import com.jsworld.android.correspondent.domain.model.KmaApiErrorInfo
import com.jsworld.android.correspondent.domain.model.KmaApiErrorType
import com.jsworld.android.correspondent.domain.model.Notice
import com.jsworld.android.correspondent.domain.model.PrecipitationType
import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.domain.model.SkyStatus
import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import com.jsworld.android.correspondent.domain.model.WeatherCharacterState
import com.jsworld.android.correspondent.domain.model.WeatherCondition
import com.jsworld.android.correspondent.presentation.model.CommuteComparison
import com.jsworld.android.correspondent.presentation.model.CommuteRegionWeather
import com.jsworld.android.correspondent.presentation.model.DayTempUiModel
import com.jsworld.android.correspondent.presentation.model.HomeRecommendationUiModel
import com.jsworld.android.correspondent.presentation.model.HomeUiState
import com.jsworld.android.correspondent.presentation.model.HomeWeatherUiModel
import com.jsworld.android.correspondent.presentation.model.OutfitTimeSlot
import com.jsworld.android.correspondent.presentation.model.RegionSelectUiState
import com.jsworld.android.correspondent.presentation.model.SettingsUiState
import com.jsworld.android.correspondent.presentation.model.TimeOutfitRecommendationUiModel
import com.jsworld.android.correspondent.presentation.viewModel.NoticeUiState
import java.time.LocalDateTime

/**
 * 프리뷰용 가짜 데이터.
 *
 * 기기에 올리지 않고도 화면을 볼 수 있게 하려고 둔다. 기온이 오르내리는 값을 넣어
 * 시간별 그래프가 평평하지 않은 상태까지 확인할 수 있게 했다.
 */
object PreviewFixtures {

    val regions = listOf(
        RegionInfo(
            id = "1156000000",
            level1 = "서울특별시",
            level2 = "영등포구",
            displayName = "서울특별시 영등포구",
            nx = 58,
            ny = 126
        ),
        RegionInfo(
            id = "4136000000",
            level1 = "경기도",
            level2 = "남양주시",
            displayName = "경기도 남양주시",
            nx = 64,
            ny = 128
        ),
        RegionInfo(
            id = "4131000000",
            level1 = "경기도",
            level2 = "구리시",
            displayName = "경기도 구리시",
            nx = 62,
            ny = 127
        )
    )

    val hourlyForecasts: List<HourlyWeatherInfo> = listOf(
        22 to PrecipitationType.NONE,
        23 to PrecipitationType.NONE,
        25 to PrecipitationType.NONE,
        27 to PrecipitationType.NONE,
        29 to PrecipitationType.NONE,
        28 to PrecipitationType.RAIN,
        26 to PrecipitationType.RAIN,
        24 to PrecipitationType.SHOWER,
        23 to PrecipitationType.NONE,
        22 to PrecipitationType.NONE,
        21 to PrecipitationType.NONE,
        20 to PrecipitationType.NONE
    ).mapIndexed { index, (temp, precipitation) ->
        val hour = (8 + index) % 24

        HourlyWeatherInfo(
            dateTime = LocalDateTime.of(2026, 9, 1, hour, 0),
            displayTime = if (index == 0) "지금" else "${hour}시",
            hour = hour,
            temp = temp,
            precipitationType = precipitation,
            skyStatus = when {
                precipitation != PrecipitationType.NONE -> SkyStatus.RAIN
                index < 3 -> SkyStatus.SUNNY
                index < 5 -> SkyStatus.CLOUDY
                else -> SkyStatus.OVERCAST
            },
            windSpeed = 2.4f,
            humidity = 65
        )
    }

    val weather = HomeWeatherUiModel(
        regionName = "서울특별시 영등포구",
        temperatureText = "22°",
        weatherText = "흐림",
        feelsLikeText = "24°",
        highTempText = "29°",
        lowTempText = "20°",
        dayTemps = listOf(
            DayTempUiModel("아침", "22°"),
            DayTempUiModel("낮", "29°"),
            DayTempUiModel("저녁", "23°")
        ),
        sourceText = "기상청 단기예보 · 21:47 업데이트",
        weatherCondition = WeatherCondition.CLOUDY,
        characterState = WeatherCharacterState.CLOUDY,
        skyStatus = SkyStatus.OVERCAST,
        precipitationType = PrecipitationType.NONE
    )

    val recommendation = HomeRecommendationUiModel(
        headline = "오늘은 포근하고 따뜻해요",
        subMessage = "얇은 겉옷 하나면 충분해요",
        top = "반팔 티 / 얇은 셔츠",
        bottom = "긴바지 / 얇은 팬츠",
        outer = "얇은 겉옷",
        accessories = listOf("우산"),
        reasons = listOf(
            "현재 기온 22°를 기준으로 추천했어요",
            "낮 최고 29°까지 올라 겉옷은 벗게 될 수 있어요",
            "오후에 비 예보가 있어 우산을 넣었어요"
        ),
        timeBasedNotice = "낮에는 겉옷이 더울 수 있어요",
        timeRecommendations = listOf(
            TimeOutfitRecommendationUiModel(
                timeSlot = OutfitTimeSlot.NOW,
                title = "지금 외출",
                temperatureText = "현재 22° · 추천 기준 24°",
                top = "반팔 티 / 얇은 셔츠",
                bottom = "긴바지 / 얇은 팬츠",
                outer = "얇은 겉옷",
                accessories = listOf("우산"),
                reasons = listOf("지금은 가볍게 입기 좋아요")
            ),
            TimeOutfitRecommendationUiModel(
                timeSlot = OutfitTimeSlot.AFTERNOON,
                title = "낮 외출",
                temperatureText = "낮 예보 29° · 추천 기준 30°",
                top = "반팔 티",
                bottom = "얇은 팬츠",
                outer = null,
                accessories = listOf("우산", "모자"),
                reasons = listOf("낮에는 겉옷 없이도 충분해요")
            )
        )
    )

    val commuteComparison = CommuteComparison(
        departure = CommuteRegionWeather(
            label = "집",
            regionName = "경기도 남양주시",
            temperatureText = "20° · 체감 21°",
            weatherText = "비"
        ),
        arrival = CommuteRegionWeather(
            label = "회사·학교",
            regionName = "서울특별시 영등포구",
            temperatureText = "22° · 체감 24°",
            weatherText = "흐림"
        ),
        message = "집은 비·눈, 회사는 갬 — 나갈 때 우산 챙기세요",
        focusIsArrival = false
    )

    val homeUiState = HomeUiState(
        weather = weather,
        recommendation = recommendation,
        selectedCharacter = CharacterType.FEMALE,
        hourlyForecasts = hourlyForecasts,
        regionName = "서울특별시 영등포구",
        favoriteRegions = regions.take(2),
        selectedRegionId = regions.first().id,
        commuteComparison = commuteComparison
    )

    val homeErrorUiState = HomeUiState(
        regionName = "서울특별시 영등포구",
        errorInfo = KmaApiErrorInfo(
            type = KmaApiErrorType.NETWORK_ERROR,
            title = "날씨를 가져오지 못했어요",
            description = "네트워크 연결이 불안정한 것 같아요.",
            actionMessage = "잠시 뒤에 다시 시도해주세요."
        )
    )

    val settingsUiState = SettingsUiState(
        selectedCharacter = CharacterType.FEMALE,
        temperatureSensitivity = TemperatureSensitivity.NORMAL,
        selectedRegionName = "서울특별시 영등포구",
        appVersion = "1.4.4",
        commuteEnabled = true,
        commuteDepartureRegionId = regions[1].id,
        commuteArrivalRegionId = regions[0].id,
        commuteDepartureRegionName = "경기도 남양주시",
        commuteArrivalRegionName = "서울특별시 영등포구",
        commuteDepartureTime = "06:45",
        commuteArrivalTime = "17:30",
        commuteDurationMinutes = 100,
        commuteLastAttempt = "09-01 17:05 · 알림 발송 완료",
        favoriteRegions = regions.take(2)
    )

    val regionSelectUiState = RegionSelectUiState(
        isLoading = false,
        level1List = listOf(
            "서울특별시",
            "부산광역시",
            "대구광역시",
            "인천광역시",
            "광주광역시",
            "경기도"
        ),
        selectedRegionId = regions.first().id,
        selectedRegionLevel1 = "서울특별시",
        favoriteRegionIds = regions.take(2).map { it.id }.toSet(),
        favoriteRegions = regions.take(2)
    )

    val noticeUiState = NoticeUiState(
        isLoading = false,
        notices = listOf(
            Notice(
                id = "1.4.4",
                version = "1.4.4",
                date = "2026-08-31",
                title = "1.4.4 알림 권한 문제 수정 안내",
                content = "안녕하세요! 오늘의 특파원 1.4.4 업데이트를 배포했어요.\n\n" +
                        "알림 권한을 거부해도 출퇴근 모드가 켜지던 문제를 고쳤어요.",
                next = listOf("홈 화면 위젯", "미세먼지 안내")
            ),
            Notice(
                id = "1.4.3",
                version = "1.4.3",
                date = "2026-08-26",
                title = "1.4.3 도착 시간대 날씨 안내 추가",
                content = "안녕하세요! 오늘의 특파원 1.4.3 업데이트를 배포했어요.\n\n" +
                        "출퇴근 소요 시간을 설정하면 도착 시간대 비·눈 예보까지 함께 알려드려요."
            )
        )
    )
}
