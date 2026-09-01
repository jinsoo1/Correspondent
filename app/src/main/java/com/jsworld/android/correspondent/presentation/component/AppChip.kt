package com.jsworld.android.correspondent.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jsworld.android.correspondent.presentation.theme.Radius
import com.jsworld.android.correspondent.presentation.theme.Spacing

/** 칩의 강조 단계. 화면을 옮겨 다니는 칩과 카드 안에서 거르는 칩을 구분한다. */
enum class ChipEmphasis {
    /** 보고 있는 대상 자체를 바꾼다 — 지역 전환처럼. 꽉 찬 primary. */
    Strong,

    /** 카드 안에서 보기만 바꾼다 — 시간대 전환처럼. 옅은 primaryContainer. */
    Soft
}

/**
 * 앱 공통 칩.
 *
 * FilterChip 기본 스타일은 선택 색이 secondaryContainer 로 고정돼, 지역 칩과
 * 시간대 칩이 서로 다른 계열로 보였다. 두 쓰임을 한 컴포넌트로 모으고
 * 강조 단계만 다르게 준다.
 */
@Composable
fun AppFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasis: ChipEmphasis = ChipEmphasis.Soft
) {
    val containerColor = when {
        !selected -> MaterialTheme.colorScheme.surface
        emphasis == ChipEmphasis.Strong -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.primaryContainer
    }

    val contentColor = when {
        !selected -> MaterialTheme.colorScheme.onSurfaceVariant
        emphasis == ChipEmphasis.Strong -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(Radius.pill),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) containerColor else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = Spacing.lg,
                vertical = Spacing.sm
            ),
            style = MaterialTheme.typography.labelLarge,
            color = contentColor
        )
    }
}
