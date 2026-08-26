package com.jsworld.android.correspondent.domain.model

// 시각은 "HH:mm", 지역은 지역 id(미설정 시 null)
data class CommuteSettings(
    val enabled: Boolean = false,
    val departureRegionId: String? = null,   // 집 (아침)
    val arrivalRegionId: String? = null,     // 회사·학교 (낮·저녁)
    val departureTime: String = DEFAULT_DEPARTURE_TIME,  // 출근 시각
    val arrivalTime: String = DEFAULT_ARRIVAL_TIME,      // 퇴근 시각
    val durationMinutes: Int? = null,        // 편도 소요 시간(분), 미설정 시 null
    val pausedDate: String? = null,          // 주말 '오늘만 끄기' 적용 날짜(yyyy-MM-dd)
    val morningNotify: Boolean = true,       // 출근 알림
    val eveningNotify: Boolean = true,       // 퇴근 알림
    val lastAttempt: String? = null          // 마지막 알림 시도 기록(진단용)
) {
    companion object {
        const val DEFAULT_DEPARTURE_TIME = "08:00"
        const val DEFAULT_ARRIVAL_TIME = "18:00"
    }
}
