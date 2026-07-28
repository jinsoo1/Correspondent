package com.jsworld.android.correspondent.di

import com.jsworld.android.correspondent.data.api.KmaWeatherApiService
import com.jsworld.android.correspondent.data.repository.CommutePreferenceRepositoryImpl
import com.jsworld.android.correspondent.data.repository.NoticeRepositoryImpl
import com.jsworld.android.correspondent.data.work.CommuteNotificationSchedulerImpl
import com.jsworld.android.correspondent.domain.CommuteNotificationScheduler
import com.jsworld.android.correspondent.domain.repository.CommutePreferenceRepository
import com.jsworld.android.correspondent.domain.repository.NoticeRepository
import com.jsworld.android.correspondent.domain.repository.RegionRepository
import com.jsworld.android.correspondent.data.repository.RegionRepositoryImpl
import com.jsworld.android.correspondent.domain.repository.UserPreferenceRepository
import com.jsworld.android.correspondent.data.repository.UserPreferenceRepositoryImpl
import com.jsworld.android.correspondent.domain.repository.WeatherRepository
import com.jsworld.android.correspondent.data.repository.WeatherRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindWeatherRepository(
        impl: WeatherRepositoryImpl
    ): WeatherRepository

    @Binds
    abstract fun bindRegionRepository(
        impl: RegionRepositoryImpl
    ): RegionRepository

    @Binds
    abstract fun bindUserPreferenceRepository(
        impl: UserPreferenceRepositoryImpl
    ): UserPreferenceRepository

    @Binds
    abstract fun bindNoticeRepository(
        impl: NoticeRepositoryImpl
    ): NoticeRepository

    @Binds
    abstract fun bindCommutePreferenceRepository(
        impl: CommutePreferenceRepositoryImpl
    ): CommutePreferenceRepository

    @Binds
    abstract fun bindCommuteNotificationScheduler(
        impl: CommuteNotificationSchedulerImpl
    ): CommuteNotificationScheduler
}