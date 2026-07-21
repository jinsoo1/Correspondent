package com.jsworld.android.correspondent.domain.model

// 체감온도와 고려 요인을 함께 담는 판정 결과.
data class ComfortAssessment(
    val feelsLike: Int,
    val discomfortIndex: Int?,   // 불쾌지수(THI), 습도 없으면 null
    val thermalLevel: ThermalLevel,
    val factors: List<ComfortFactor>
)

// 체감온도 구간
enum class ThermalLevel {
    VERY_COLD,   // ≤ 4°
    COLD,        // 5~8°
    CHILLY,      // 9~11°
    COOL,        // 12~16°
    MILD,        // 17~19°
    WARM,        // 20~22°
    HOT,         // 23~27°
    VERY_HOT     // ≥ 28°
}

// ordinal 순서가 곧 안내 우선순위
enum class ComfortFactorType {
    SNOW,
    RAIN,
    STRONG_WIND,
    LARGE_DIURNAL,
    HUMID_STICKY,
    STRONG_SUN
}

enum class ComfortSeverity {
    MILD,
    STRONG
}

data class ComfortFactor(
    val type: ComfortFactorType,
    val severity: ComfortSeverity,
    val detail: Int? = null   // 부가 수치 (예: 일교차 ℃, 불쾌지수)
)
