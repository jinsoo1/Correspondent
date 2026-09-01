package com.jsworld.android.correspondent.presentation.component

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection

/** 말풍선 꼬리 방향. */
enum class BubbleTail {
    /** 오른쪽에 있는 캐릭터를 가리킨다. */
    END,

    /** 위에 있는 캐릭터를 가리킨다. */
    TOP
}

/**
 * 말풍선 모양.
 *
 * dp 가 아니라 px 를 받던 걸 Density 로 환산하게 바꿨다. 기기 밀도에 따라
 * 꼬리 크기와 모서리 반경이 달라 보이던 문제가 있었다.
 */
class SpeechBubbleShape(
    private val tail: BubbleTail = BubbleTail.END,
    private val cornerRadiusDp: Float = 20f,
    private val tailWidthDp: Float = 18f,
    private val tailLengthDp: Float = 12f,
    /** 꼬리 위치 비율. END 는 세로, TOP 은 가로 기준. */
    private val tailPositionRatio: Float = 0.5f
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val corner = with(density) { cornerRadiusDp.dp.toPx() }
        val tailWidth = with(density) { tailWidthDp.dp.toPx() }
        val tailLength = with(density) { tailLengthDp.dp.toPx() }

        val body = when (tail) {
            BubbleTail.END -> Rect(
                left = 0f,
                top = 0f,
                right = (size.width - tailLength).coerceAtLeast(0f),
                bottom = size.height
            )

            BubbleTail.TOP -> Rect(
                left = 0f,
                top = tailLength,
                right = size.width,
                bottom = size.height
            )
        }

        val radius = corner.coerceAtMost(minOf(body.width, body.height) / 2f)

        val path = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = body,
                    cornerRadius = CornerRadius(radius, radius)
                )
            )
        }

        val tailPath = Path().apply {
            when (tail) {
                BubbleTail.END -> {
                    val centerY = (size.height * tailPositionRatio)
                        .coerceIn(radius + tailWidth / 2, size.height - radius - tailWidth / 2)
                    moveTo(body.right - 1f, centerY - tailWidth / 2)
                    lineTo(size.width, centerY)
                    lineTo(body.right - 1f, centerY + tailWidth / 2)
                    close()
                }

                BubbleTail.TOP -> {
                    val centerX = (size.width * tailPositionRatio)
                        .coerceIn(radius + tailWidth / 2, size.width - radius - tailWidth / 2)
                    moveTo(centerX - tailWidth / 2, body.top + 1f)
                    lineTo(centerX, 0f)
                    lineTo(centerX + tailWidth / 2, body.top + 1f)
                    close()
                }
            }
        }

        path.op(path1 = path, path2 = tailPath, operation = PathOperation.Union)

        return Outline.Generic(path)
    }
}
