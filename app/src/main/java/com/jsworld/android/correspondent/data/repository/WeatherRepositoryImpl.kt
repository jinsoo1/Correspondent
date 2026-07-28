package com.jsworld.android.correspondent.data.repository

import com.jsworld.android.correspondent.domain.repository.WeatherRepository

import android.util.Log
import com.jsworld.android.correspondent.BuildConfig
import com.jsworld.android.correspondent.data.api.KmaWeatherApiService
import com.jsworld.android.correspondent.data.item.KmaResponseDto
import com.jsworld.android.correspondent.domain.KmaApiErrorMapper
import com.jsworld.android.correspondent.data.mapper.KmaBaseTimeCalculator
import com.jsworld.android.correspondent.data.mapper.KmaWeatherMapper
import com.jsworld.android.correspondent.domain.model.KmaApiException
import com.jsworld.android.correspondent.domain.model.RegionInfo
import com.jsworld.android.correspondent.domain.model.WeatherInfo
import jakarta.inject.Inject
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap

private val KST: ZoneId = ZoneId.of("Asia/Seoul")

class WeatherRepositoryImpl @Inject constructor(
    private val kmaWeatherApiService: KmaWeatherApiService
) : WeatherRepository {

    // 지역별 캐시. 키의 base time 이 바뀌면 자동으로 무효화된다.
    private val cache = ConcurrentHashMap<String, CachedWeather>()

    override suspend fun getTodayWeather(
        region: RegionInfo
    ): WeatherInfo {
        return try {
            getTodayWeatherInternal(region)
        } catch (e: KmaApiException) {
            throw e
        } catch (e: retrofit2.HttpException) {
            val rawError = runCatching {
                e.response()?.errorBody()?.string()
            }.getOrNull()

            throw KmaApiException(
                errorInfo = KmaApiErrorMapper.map(
                    httpCode = e.code(),
                    rawMessage = rawError ?: e.message(),
                    throwable = e
                ),
                cause = e
            )
        } catch (e: Throwable) {
            throw KmaApiException(
                errorInfo = KmaApiErrorMapper.map(
                    httpCode = null,
                    rawMessage = e.message,
                    throwable = e
                ),
                cause = e
            )
        }
    }

    private suspend fun getTodayWeatherInternal(
        region: RegionInfo
    ): WeatherInfo {
        // 기기 시간대와 무관하게 항상 한국 표준시(KST) 기준으로 계산한다.
        val now = LocalDateTime.now(KST)
        val ultraNcstBase = KmaBaseTimeCalculator.getUltraSrtNcstBase(now)
        val villageBase = KmaBaseTimeCalculator.getVilageFcstBase(now)

        val cacheKey = WeatherCacheKey(
            regionId = region.id,
            nx = region.nx,
            ny = region.ny,
            ncstBaseDate = ultraNcstBase.baseDate,
            ncstBaseTime = ultraNcstBase.baseTime,
            villageBaseDate = villageBase.baseDate,
            villageBaseTime = villageBase.baseTime
        )

        cache[region.id]?.let { cached ->
            if (cached.key == cacheKey) {
                return cached.weatherInfo
            }
        }

        Log.d(
            "Weather429",
            "CALL START getUltraSrtNcst base=${ultraNcstBase.baseDate} ${ultraNcstBase.baseTime}, nx=${region.nx}, ny=${region.ny}"
        )

        val ncstResponse = kmaWeatherApiService.getUltraSrtNcst(
            serviceKey = BuildConfig.KMA_SERVICE_KEY,
            baseDate = ultraNcstBase.baseDate,
            baseTime = ultraNcstBase.baseTime,
            nx = region.nx,
            ny = region.ny
        )

        Log.d("Weather429", "CALL SUCCESS getUltraSrtNcst")

        validateResponse(ncstResponse)

        Log.d(
            "Weather429",
            "CALL START getVilageFcst base=${villageBase.baseDate} ${villageBase.baseTime}, nx=${region.nx}, ny=${region.ny}"
        )

        val villageResponse = kmaWeatherApiService.getVilageFcst(
            serviceKey = BuildConfig.KMA_SERVICE_KEY,
            baseDate = villageBase.baseDate,
            baseTime = villageBase.baseTime,
            nx = region.nx,
            ny = region.ny
        )

        Log.d("Weather429", "CALL SUCCESS getVilageFcst")

        validateResponse(villageResponse)

        val weatherInfo = KmaWeatherMapper.toWeatherInfo(
            location = "${region.level1} ${region.level2}",
            ncstItems = ncstResponse.response.body.items.item,
            fcstItems = villageResponse.response.body.items.item,
            now = now
        )

        cache[region.id] = CachedWeather(
            key = cacheKey,
            weatherInfo = weatherInfo
        )

        return weatherInfo
    }

    private fun validateResponse(response: KmaResponseDto) {
        val header = response.response.header

        if (header.resultCode != "00") {
            val rawMessage = "${header.resultMsg} (${header.resultCode})"

            throw KmaApiException(
                errorInfo = KmaApiErrorMapper.map(
                    resultCode = header.resultCode,
                    rawMessage = rawMessage
                )
            )
        }
    }
}

private data class WeatherCacheKey(
    val regionId: String,
    val nx: Int,
    val ny: Int,
    val ncstBaseDate: String,
    val ncstBaseTime: String,
    val villageBaseDate: String,
    val villageBaseTime: String
)

private data class CachedWeather(
    val key: WeatherCacheKey,
    val weatherInfo: WeatherInfo
)