package com.jsworld.android.correspondent.di

import com.jsworld.android.correspondent.domain.repository.WeatherRepository
import com.jsworld.android.correspondent.domain.usecase.GetTodayWeatherUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object UseCaseModule {
    @Provides
    fun provideGetTodayWeatherUseCase(
        weatherRepository: WeatherRepository
    ): GetTodayWeatherUseCase {
        return GetTodayWeatherUseCase(weatherRepository)
    }
}