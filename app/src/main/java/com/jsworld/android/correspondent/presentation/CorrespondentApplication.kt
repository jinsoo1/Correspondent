package com.jsworld.android.correspondent.presentation

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class CorrespondentApplication: Application() {

    override fun onCreate() {
        super.onCreate()
        val testDeviceIds = listOf("D78E21867A96DB8D0A5429356188EAF6")

        val configuration = RequestConfiguration.Builder()
            .setTestDeviceIds(testDeviceIds)
            .build()

        MobileAds.setRequestConfiguration(configuration)

        MobileAds.initialize(this)
    }
}