package com.jsworld.android.correspondent.domain.model

data class RegionInfo(
    val id: String,
    val level1: String,
    val level2: String,
    val displayName: String,
    val nx: Int,
    val ny: Int
)