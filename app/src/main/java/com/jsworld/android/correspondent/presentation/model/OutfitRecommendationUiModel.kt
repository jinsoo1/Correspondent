package com.jsworld.android.correspondent.presentation.model

data class OutfitRecommendationUiModel(
    val headline: String,
    val subMessage: String,
    val top: String,
    val bottom: String,
    val outer: String?,
    val accessories: List<String>,
    val reasons: List<String>,
    val rainText: String?,
    val windText: String?,
    val dailyRangeText: String?
)