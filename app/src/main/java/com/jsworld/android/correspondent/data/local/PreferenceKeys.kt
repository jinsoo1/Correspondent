package com.jsworld.android.correspondent.data.local

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object PreferenceKeys {
    val CHARACTER_TYPE = stringPreferencesKey("character_type")
    val TEMPERATURE_SENSITIVITY = stringPreferencesKey("temperature_sensitivity")

    // 출퇴근 모드(B)
    val COMMUTE_ENABLED = booleanPreferencesKey("commute_enabled")
    val COMMUTE_DEPARTURE_REGION = stringPreferencesKey("commute_departure_region")
    val COMMUTE_ARRIVAL_REGION = stringPreferencesKey("commute_arrival_region")
    val COMMUTE_DEPARTURE_TIME = stringPreferencesKey("commute_departure_time")
    val COMMUTE_ARRIVAL_TIME = stringPreferencesKey("commute_arrival_time")
    val COMMUTE_DURATION_MINUTES = intPreferencesKey("commute_duration_minutes")
    val COMMUTE_PAUSED_DATE = stringPreferencesKey("commute_paused_date")
    val COMMUTE_MORNING_NOTIFY = booleanPreferencesKey("commute_morning_notify")
    val COMMUTE_EVENING_NOTIFY = booleanPreferencesKey("commute_evening_notify")
    val COMMUTE_LAST_ATTEMPT = stringPreferencesKey("commute_last_attempt")
}