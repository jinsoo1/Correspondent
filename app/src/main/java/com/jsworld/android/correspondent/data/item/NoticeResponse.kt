package com.jsworld.android.correspondent.data.item

import com.jsworld.android.correspondent.domain.model.Notice
import kotlinx.serialization.Serializable

@Serializable
data class NoticeResponse(
    val notices: List<Notice> = emptyList()
)
