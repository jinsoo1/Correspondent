package com.jsworld.android.correspondent.domain

import com.jsworld.android.correspondent.domain.model.HourlyWeatherInfo
import com.jsworld.android.correspondent.domain.model.PrecipitationType
import com.jsworld.android.correspondent.domain.model.SkyStatus
import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity
import com.jsworld.android.correspondent.domain.model.WeatherInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 출퇴근 알림 문구.
 *
 * 바람 0·습도 없음으로 두면 체감 == 기온이라 숫자를 그대로 읽을 수 있다.
 * 출근 알림은 07:30(08:00 출발 30분 전), 퇴근 알림은 17:30(18:00 퇴근 30분 전)에 온다고 가정한다.
 */
class CommuteMessageBuilderTest {

    private val day: LocalDate = LocalDate.of(2026, 9, 2)
    private val morningNow = day.atTime(7, 30)
    private val eveningNow = day.atTime(17, 30)
    private val departure = day.atTime(8, 0)
    private val leaveWork = day.atTime(18, 0)

    // ── 사용자가 지적한 사례: 아침 "얇은 겉옷" → 퇴근길 "반팔 입어라" ──

    @Test
    fun `퇴근 알림은 옷을 처방하지 않고 입은 옷을 어떻게 할지만 말한다`() {
        val work = weather(temp = 25, max = 28)
        val home = weather(temp = 17, max = 28, hourlyAt = mapOf(19 to 16))

        val message = builder(eveningNow).evening(home, work, leaveWork, durationMinutes = 60)

        assertFalse("퇴근길에 새 옷을 권하면 안 된다: ${message.expanded}", message.expanded.contains("반팔"))
        assertTrue(message.expanded.contains("집 도착 무렵 16°까지 떨어져요"))
        assertTrue(message.expanded.contains("겉옷 여미고 나가세요"))
    }

    @Test
    fun `출근 알림은 퇴근길이 아침보다 추우면 그 기온 기준으로 옷을 정한다`() {
        // 아침 22°(반팔 권할 기온) · 낮 27° · 퇴근길 15°. 예전엔 "반팔이나 얇은 긴팔"만 나갔다.
        val home = weather(temp = 22, max = 27)
        val work = weather(temp = 23, max = 27, hourlyAt = mapOf(18 to 15))

        val message = builder(morningNow).morning(home, work, departure, leaveWork, durationMinutes = null)

        assertTrue(message.expanded, message.expanded.contains("퇴근길 15°까지 떨어져요"))
        // 아침 22°에 니트를 '입으라'고 하면 낮에 덥다. 들고 나가라고 해야 한다.
        assertTrue(message.expanded, message.expanded.contains("니트나 자켓을 챙겨 나가세요"))
        assertFalse(message.expanded.contains("반팔"))
        assertFalse(message.expanded.contains("아침·퇴근길은"))
        assertTrue(message.expanded.contains("퇴근 무렵(18시) 회사: 15°"))
    }

    @Test
    fun `아침도 퇴근길도 선선하고 낮만 더우면 벗기 쉬운 겉옷을 권한다`() {
        val home = weather(temp = 18, max = 28)
        val work = weather(temp = 19, max = 28, hourlyAt = mapOf(18 to 16))

        val message = builder(morningNow).morning(home, work, departure, leaveWork, durationMinutes = null)

        assertTrue(message.expanded, message.expanded.contains("아침·퇴근길은 쌀쌀해요, 낮엔 더워요 — 벗기 쉬운 겉옷으로 입으세요"))
    }

    @Test
    fun `아침만 선선하고 퇴근길은 따뜻하면 기존처럼 아침만 겉옷을 권한다`() {
        val home = weather(temp = 18, max = 28)
        val work = weather(temp = 19, max = 28, hourlyAt = mapOf(18 to 25))

        val message = builder(morningNow).morning(home, work, departure, leaveWork, durationMinutes = null)

        assertTrue(message.expanded, message.expanded.contains("아침만 선선해요, 벗기 쉬운 겉옷으로 입으세요"))
    }

    @Test
    fun `하루 내내 더우면 아침엔 반팔을 권하고 퇴근엔 겉옷이 필요 없다고 한다`() {
        val homeMorning = weather(temp = 26, max = 32)
        val workMorning = weather(temp = 27, max = 32, hourlyAt = mapOf(18 to 27))
        val morning = builder(morningNow).morning(homeMorning, workMorning, departure, leaveWork, null)
        assertTrue(morning.expanded, morning.expanded.contains("반팔 차림이 좋아요"))
        assertFalse(morning.expanded.contains("겉옷"))

        val workEvening = weather(temp = 27, max = 32)
        val homeEvening = weather(temp = 26, max = 32, hourlyAt = mapOf(19 to 26))
        val evening = builder(eveningNow).evening(homeEvening, workEvening, leaveWork, durationMinutes = 60)
        assertTrue(evening.expanded, evening.expanded.contains("더워요, 겉옷 없이 나가도 좋아요"))
    }

    @Test
    fun `아침부터 퇴근까지 많이 더운 날 퇴근 알림은 없는 겉옷을 전제하지 않는다`() {
        // 아침에 반팔을 권했으니 "겉옷은 가방에 넣으세요"라고 하면 넣을 것이 없다.
        val work = weather(temp = 31, max = 34)
        val home = weather(temp = 30, max = 34, hourlyAt = mapOf(19 to 30))

        val message = builder(eveningNow).evening(home, work, leaveWork, durationMinutes = 60)

        assertTrue(message.expanded, message.expanded.contains("많이 더워요, 겉옷은 필요 없어요, 시원하게 나가세요"))
        assertFalse(message.expanded.contains("가방"))
    }

    @Test
    fun `아침은 따뜻하고 낮이 많이 더운 날은 긴팔을 선택지로 주지 않는다`() {
        val home = weather(temp = 21, max = 31)
        val work = weather(temp = 22, max = 31, hourlyAt = mapOf(18 to 25))

        val message = builder(morningNow).morning(home, work, departure, leaveWork, durationMinutes = null)

        assertTrue(message.expanded, message.expanded.contains("지금은 따뜻해요, 낮엔 많이 더워요 — 반팔이 좋아요"))
        assertFalse(message.expanded.contains("긴팔"))
    }

    @Test
    fun `아침이 따뜻하고 낮도 그 정도면 기존처럼 반팔이나 얇은 긴팔을 권한다`() {
        val home = weather(temp = 21, max = 26)
        val work = weather(temp = 22, max = 26, hourlyAt = mapOf(18 to 22))

        val message = builder(morningNow).morning(home, work, departure, leaveWork, durationMinutes = null)

        assertTrue(message.expanded, message.expanded.contains("따뜻해요, 반팔이나 얇은 긴팔이 좋아요"))
    }

    @Test
    fun `퇴근 알림은 어떤 기온에서도 새 옷을 권하는 표현을 쓰지 않는다`() {
        for (temp in -8..36) {
            val work = weather(temp = temp, max = temp + 3)
            val home = weather(temp = temp - 2, max = temp + 3, hourlyAt = mapOf(19 to temp - 2))
            val message = builder(eveningNow).evening(home, work, leaveWork, durationMinutes = 60)

            for (banned in listOf("차림이 좋아요", "으로 입으세요", "을 입으세요", "챙기세요")) {
                assertFalse("$temp°: '$banned' 가 퇴근 알림에 나왔다 → ${message.expanded}",
                    message.expanded.contains(banned))
            }
        }
    }

    @Test
    fun `아침도 서늘하고 퇴근길이 더 추운데 낮이 안 오르면 아침부터 입으라고 한다`() {
        val home = weather(temp = 18, max = 21)
        val work = weather(temp = 18, max = 21, hourlyAt = mapOf(18 to 14))

        val message = builder(morningNow).morning(home, work, departure, leaveWork, durationMinutes = null)

        assertTrue(message.expanded, message.expanded.contains("퇴근길 14°까지 떨어져요, 니트나 자켓을 입으세요"))
    }

    @Test
    fun `퇴근길 예보가 없으면 출근 알림은 아침과 낮 최고만으로 판단한다`() {
        val home = weather(temp = 22, max = 27)
        val work = weather(temp = 23, max = 27)  // 시간별·오늘 예보 모두 비어 있음

        val message = builder(morningNow).morning(home, work, departure, leaveWork, durationMinutes = null)

        assertTrue(message.expanded, message.expanded.contains("따뜻해요, 반팔이나 얇은 긴팔이 좋아요"))
        assertFalse(message.expanded.contains("퇴근 무렵"))
    }

    @Test
    fun `추위를 많이 타는 사용자는 같은 예보에서 한 단계 더 따뜻하게 권한다`() {
        val home = weather(temp = 22, max = 27)
        val work = weather(temp = 23, max = 27, hourlyAt = mapOf(18 to 18))

        val normal = builder(morningNow, TemperatureSensitivity.NORMAL)
            .morning(home, work, departure, leaveWork, null)
        val coldSensitive = builder(morningNow, TemperatureSensitivity.COLD_SENSITIVE)
            .morning(home, work, departure, leaveWork, null)

        // 보통: 퇴근길 18°(선선) → 얇은 겉옷 / 추위 타면: 체감 16°(쌀쌀) → 니트나 자켓
        assertTrue(normal.expanded, normal.expanded.contains("얇은 겉옷 하나 챙기세요"))
        assertTrue(coldSensitive.expanded, coldSensitive.expanded.contains("니트나 자켓을 챙겨 나가세요"))
    }

    @Test
    fun `접힌 한 줄은 챙길 것이 있으면 그것부터 보여준다`() {
        val home = weather(temp = 18, max = 24, precipitation = PrecipitationType.RAIN)
        val work = weather(temp = 19, max = 24)

        val message = builder(morningNow).morning(home, work, departure, leaveWork, null)

        assertTrue(message.collapsed, message.collapsed.startsWith("☔ 우산 챙기세요 · 집 18°"))
        assertEquals("☔ 비 소식 — 우산 챙기세요", message.expanded.lines().first())
    }

    // ── helpers ────────────────────────────────────────────────────────

    private fun builder(
        now: LocalDateTime,
        sensitivity: TemperatureSensitivity = TemperatureSensitivity.NORMAL
    ) = CommuteMessageBuilder(sensitivity, now)

    /** 바람 0·습도 없음 → 체감 == 기온. [hourlyAt] 은 시각 → 기온. */
    private fun weather(
        temp: Int,
        max: Int,
        min: Int = minOf(temp, max) - 3,
        precipitation: PrecipitationType = PrecipitationType.NONE,
        hourlyAt: Map<Int, Int> = emptyMap()
    ): WeatherInfo = WeatherInfo(
        location = "테스트",
        currentTemp = temp,
        adjustedTemp = temp,
        minTemp = min,
        maxTemp = max,
        skyStatus = SkyStatus.CLOUDY,
        precipitationType = precipitation,
        windSpeed = 0f,
        humidity = null,
        recommendationBaseTemp = temp,
        fetchedAtMillis = 0L,
        todayForecasts = emptyList(),
        hourlyForecasts = hourlyAt.map { (hour, t) ->
            HourlyWeatherInfo(
                dateTime = day.atTime(hour, 0),
                displayTime = "${hour}시",
                hour = hour,
                temp = t,
                precipitationType = PrecipitationType.NONE,
                skyStatus = SkyStatus.CLOUDY,
                windSpeed = 0f,
                humidity = null
            )
        }
    )
}
