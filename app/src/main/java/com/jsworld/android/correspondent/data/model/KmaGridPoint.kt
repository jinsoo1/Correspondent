package com.jsworld.android.correspondent.data.model

data class KmaGridPoint(
    val nx: Int,
    val ny: Int
)

data class KmaBaseDateTime(
    val baseDate: String,
    val baseTime: String
)

data class Coordinate(
    val latitude: Double,
    val longitude: Double
)
