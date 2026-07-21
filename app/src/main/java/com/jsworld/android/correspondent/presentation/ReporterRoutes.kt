package com.jsworld.android.correspondent.presentation

object ReporterRoutes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val REGION_SELECT = "region_select"
    const val NOTIFICATION_SETTINGS = "notification_settings"
    const val CHARACTER_SELECT = "character_select"

    const val NOTICE = "notice"

    const val OUTFIT_DETAIL = "outfit_detail/{date}"

    fun outfitDetail(date: String): String = "outfit_detail/$date"
}