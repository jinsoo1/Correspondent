package com.jsworld.android.correspondent.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

/**
 * 한글 기준으로 다시 잡은 타입 스케일.
 *
 * - 자간 0: M3 기본 스케일의 양수 tracking 은 라틴 기준이라 한글에서 자모가 벌어져 보인다.
 * - 행간 1.4~1.5배: 한글은 글자 높이가 꽉 차서 라틴보다 행간이 더 필요하다.
 * - `includeFontPadding = false` + LineHeightStyle: 한 줄 텍스트의 위아래 여백을 잘라
 *   Row/Column 안에서 세로 정렬이 어긋나지 않게 한다.
 *
 * 폰트는 시스템 한글 폰트를 그대로 쓴다(기기 폰트 설정 존중 · APK 용량 증가 없음).
 */
private val KoreanPlatformStyle = PlatformTextStyle(includeFontPadding = false)

private val KoreanLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

private fun hangul(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal
) = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp,
    platformStyle = KoreanPlatformStyle,
    lineHeightStyle = KoreanLineHeightStyle
)

val AppTypography = Typography(
    displayLarge = hangul(52, 60, FontWeight.Bold),
    displayMedium = hangul(44, 52, FontWeight.Bold),
    displaySmall = hangul(36, 44, FontWeight.Bold),

    headlineLarge = hangul(32, 42, FontWeight.Bold),
    headlineMedium = hangul(28, 38, FontWeight.Bold),
    headlineSmall = hangul(24, 34, FontWeight.Bold),

    titleLarge = hangul(21, 30, FontWeight.Bold),
    titleMedium = hangul(18, 26, FontWeight.SemiBold),
    titleSmall = hangul(16, 24, FontWeight.SemiBold),

    bodyLarge = hangul(16, 26),
    bodyMedium = hangul(14, 22),
    bodySmall = hangul(13, 20),

    labelLarge = hangul(14, 20, FontWeight.SemiBold),
    labelMedium = hangul(12, 17, FontWeight.SemiBold),
    labelSmall = hangul(11, 16, FontWeight.Medium)
)

/** Typography 슬롯에 없는, 화면 전용 스타일. */
object AppTextStyle {

    /** 히어로의 현재 기온. 숫자만 들어가므로 행간을 바짝 붙인다. */
    val heroTemperature: TextStyle = hangul(64, 68, FontWeight.Bold)

    /** 지표 그리드의 값. */
    val metricValue: TextStyle = hangul(19, 26, FontWeight.Bold)

    /** 시간별 예보의 기온. */
    val hourlyTemperature: TextStyle = hangul(15, 20, FontWeight.Bold)
}
