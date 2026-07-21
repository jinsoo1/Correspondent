package com.jsworld.android.correspondent.domain

import com.jsworld.android.correspondent.domain.model.TemperatureSensitivity

object TemperatureSensitivityAdjuster {

    fun adjust(
        temp: Int,
        sensitivity: TemperatureSensitivity
    ): Int {
        return when (sensitivity) {
            TemperatureSensitivity.COLD_SENSITIVE -> temp - 2
            TemperatureSensitivity.NORMAL -> temp
            TemperatureSensitivity.HEAT_SENSITIVE -> temp + 2
        }
    }
}