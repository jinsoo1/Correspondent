package com.jsworld.android.correspondent.data.mapper

import com.jsworld.android.correspondent.domain.model.PrecipitationType
import com.jsworld.android.correspondent.domain.model.SkyStatus
import kotlin.math.roundToInt

fun String?.toIntOrZero(): Int = this?.toDoubleOrNull()?.roundToInt() ?: 0
fun String?.toFloatOrZero(): Float = this?.toFloatOrNull() ?: 0f

fun String?.toSkyStatus(pty: PrecipitationType): SkyStatus {
    if (pty != PrecipitationType.NONE && pty != PrecipitationType.UNKNOWN) {
        return when (pty) {
            PrecipitationType.RAIN, PrecipitationType.SHOWER -> SkyStatus.RAIN
            PrecipitationType.SNOW -> SkyStatus.SNOW
            PrecipitationType.RAIN_SNOW -> SkyStatus.SLEET
            else -> SkyStatus.UNKNOWN
        }
    }

    return when (this) {
        "1" -> SkyStatus.SUNNY
        "3" -> SkyStatus.CLOUDY
        "4" -> SkyStatus.OVERCAST
        else -> SkyStatus.UNKNOWN
    }
}

fun String?.toPrecipitationType(): PrecipitationType {
    return when (this) {
        "0" -> PrecipitationType.NONE
        "1" -> PrecipitationType.RAIN
        "2" -> PrecipitationType.RAIN_SNOW
        "3" -> PrecipitationType.SNOW
        "4" -> PrecipitationType.SHOWER
        else -> PrecipitationType.UNKNOWN
    }
}
