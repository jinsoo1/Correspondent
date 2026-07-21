package com.jsworld.android.correspondent.data.local

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.regionDataStore by preferencesDataStore(name = "region_prefs")