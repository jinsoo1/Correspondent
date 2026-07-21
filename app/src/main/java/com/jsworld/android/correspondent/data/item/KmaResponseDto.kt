package com.jsworld.android.correspondent.data.item

data class KmaResponseDto(
    val response: KmaResponseWrapperDto
)

data class KmaResponseWrapperDto(
    val header: KmaHeaderDto,
    val body: KmaBodyDto
)

data class KmaHeaderDto(
    val resultCode: String,
    val resultMsg: String
)

data class KmaBodyDto(
    val dataType: String,
    val items: KmaItemsDto,
    val pageNo: Int,
    val numOfRows: Int,
    val totalCount: Int
)

data class KmaItemsDto(
    val item: List<KmaForecastItemDto>
)

data class KmaForecastItemDto(
    val baseDate: String,
    val baseTime: String,
    val category: String,
    val obsrValue: String? = null,
    val fcstDate: String? = null,
    val fcstTime: String? = null,
    val fcstValue: String? = null,
    val nx: Int,
    val ny: Int
)