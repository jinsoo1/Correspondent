package com.jsworld.android.correspondent.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Notice(
    val id: String = "",
    val version: String = "",
    val date: String = "",
    val title: String = "",
    val content: String = "",
    val next: List<String> = emptyList()
)
