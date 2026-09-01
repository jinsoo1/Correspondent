package com.jsworld.android.correspondent.presentation.theme

import androidx.compose.ui.unit.dp

/** 4dp 그리드. 화면에서 dp 를 직접 쓰지 말고 여기서 고른다. */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val huge = 40.dp

    /** 화면 좌우 기본 여백. */
    val screenHorizontal = 16.dp

    /** 카드 안쪽 여백. */
    val cardInner = 16.dp

    /** 카드 사이 간격. */
    val betweenCards = 12.dp
}

object Radius {
    val sm = 10.dp
    val md = 14.dp
    val lg = 20.dp
    val xl = 28.dp
    val pill = 999.dp
}

object Sizes {
    /** 최소 터치 타깃. */
    val minTouchTarget = 48.dp

    val iconSm = 16.dp
    val iconMd = 20.dp
    val iconLg = 24.dp
    val iconXl = 32.dp

    /** 히어로 캐릭터 높이. */
    val heroCharacter = 200.dp

    /** 시간별 예보 한 칸 폭. */
    val hourlyColumn = 56.dp

    /** 시간별 예보 온도 그래프 높이. */
    val hourlyChart = 44.dp
}
