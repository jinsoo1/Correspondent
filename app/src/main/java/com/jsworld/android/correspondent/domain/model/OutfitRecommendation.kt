package com.jsworld.android.correspondent.domain.model

data class OutfitRecommendation(
    val top: String,
    val bottom: String,
    val outer: String?,
    val accessories: String?,
    val message: String,
    val subMessage: String,
    val reasons: List<String>
)