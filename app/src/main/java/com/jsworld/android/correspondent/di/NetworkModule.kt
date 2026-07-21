package com.jsworld.android.correspondent.di

import com.jsworld.android.correspondent.data.api.KmaWeatherApiService
import com.jsworld.android.correspondent.data.api.OpenMeteoApi
import com.jsworld.android.correspondent.domain.repository.WeatherRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Qualifier
import jakarta.inject.Singleton
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class KmaRetrofit

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @KmaRetrofit
    fun provideKmaRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://apis.data.go.kr/1360000/VilageFcstInfoService_2.0/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideKmaWeatherApiService(
        @KmaRetrofit retrofit: Retrofit
    ): KmaWeatherApiService {
        return retrofit.create(KmaWeatherApiService::class.java)
    }
}