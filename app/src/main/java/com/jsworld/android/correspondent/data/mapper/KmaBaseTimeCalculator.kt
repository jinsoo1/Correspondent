package com.jsworld.android.correspondent.data.mapper

import com.jsworld.android.correspondent.data.model.KmaBaseDateTime
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object KmaBaseTimeCalculator {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")

    fun getUltraSrtNcstBase(now: LocalDateTime): KmaBaseDateTime {
        val adjusted = now.minusHours(1)
        val baseDate = adjusted.toLocalDate().format(dateFormatter)
        val baseTime = adjusted.minute.let {
            String.format("%02d00", adjusted.hour)
        }
        return KmaBaseDateTime(baseDate, baseTime)
    }

    fun getVilageFcstBase(now: LocalDateTime): KmaBaseDateTime {
        val 발표시각 = listOf(2, 5, 8, 11, 14, 17, 20, 23)
        val currentHour = now.hour

        val selectedHour = 발표시각.lastOrNull { currentHour >= it } ?: 23
        val baseDate: LocalDate = if (currentHour < 2) {
            now.toLocalDate().minusDays(1)
        } else {
            now.toLocalDate()
        }

        return KmaBaseDateTime(
            baseDate = baseDate.format(dateFormatter),
            baseTime = String.format("%02d00", selectedHour)
        )
    }
}