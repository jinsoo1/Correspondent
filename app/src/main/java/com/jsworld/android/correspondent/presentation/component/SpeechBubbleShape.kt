package com.jsworld.android.correspondent.presentation.component

import android.util.LayoutDirection
import android.util.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density

class SpeechBubbleShape(
    private val cornerRadius: Float = 28f,
    private val pointerWidth: Float = 28f,
    private val pointerHeight: Float = 22f,
    private val pointerCenterYRatio: Float = 0.55f
) : Shape {

    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: Density
    ): Outline {
        val bodyWidth = size.width - pointerHeight
        val radius = cornerRadius.coerceAtMost(size.height / 2)

        val bodyPath = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(
                        left = 0f,
                        top = 0f,
                        right = bodyWidth,
                        bottom = size.height
                    ),
                    cornerRadius = CornerRadius(radius, radius)
                )
            )
        }

        val centerY = size.height * pointerCenterYRatio

        val pointerPath = Path().apply {
            moveTo(bodyWidth - 1f, centerY - pointerWidth / 2)
            lineTo(size.width, centerY)
            lineTo(bodyWidth - 1f, centerY + pointerWidth / 2)
            close()
        }

        bodyPath.op(
            path1 = bodyPath,
            path2 = pointerPath,
            operation = PathOperation.Union
        )

        return Outline.Generic(bodyPath)
    }
}