package com.jsworld.android.correspondent.domain

import com.jsworld.android.correspondent.domain.model.KmaApiErrorInfo
import com.jsworld.android.correspondent.domain.model.KmaApiErrorType

object KmaApiErrorMapper {

    fun map(
        httpCode: Int? = null,
        resultCode: String? = null,
        rawMessage: String? = null,
        throwable: Throwable? = null
    ): KmaApiErrorInfo {
        val message = rawMessage.orEmpty()

        return when {
            resultCode == "01" ||
                    httpCode == 401 ||
                    message.containsAny("Unauthorized", "인증키", "유효하지", "SERVICE_KEY", "SERVICE KEY") -> {
                KmaApiErrorInfo(
                    type = KmaApiErrorType.UNAUTHORIZED,
                    title = "API 인증키 오류",
                    description = "API 인증키가 없거나 유효하지 않을 수 있어요.",
                    actionMessage = "공공데이터포털 인증키 정보를 확인해 주세요.",
                    rawMessage = rawMessage
                )
            }

            resultCode == "03" ||
                    message.containsAny("NO_DATA", "데이터없음", "데이터 없음", "NODATA") -> {
                KmaApiErrorInfo(
                    type = KmaApiErrorType.NO_DATA,
                    title = "날씨 데이터 없음",
                    description = "현재 기준 시간에 조회 가능한 날씨 데이터가 없어요.",
                    actionMessage = "잠시 후 다시 시도하거나 다른 지역으로 조회해 주세요.",
                    rawMessage = rawMessage
                )
            }

            httpCode == 403 ||
                    message.containsAny("Forbidden", "신청내역", "승인", "권한") -> {
                KmaApiErrorInfo(
                    type = KmaApiErrorType.FORBIDDEN,
                    title = "API 사용 권한 오류",
                    description = "API 활용 신청 또는 승인 상태에 문제가 있을 수 있어요.",
                    actionMessage = "해당 API 활용신청 여부와 승인 상태를 확인해 주세요.",
                    rawMessage = rawMessage
                )
            }

            httpCode == 404 ||
                    message.containsAny("API not found", "not found", "존재하지", "HTTP ROUTING ERROR") -> {
                KmaApiErrorInfo(
                    type = KmaApiErrorType.API_NOT_FOUND,
                    title = "API 경로 오류",
                    description = "호출한 API 주소가 올바르지 않을 수 있어요.",
                    actionMessage = "Base URL, path, 요청 파라미터를 확인해 주세요.",
                    rawMessage = rawMessage
                )
            }

            httpCode == 429 ||
                    message.containsAny("API rate limit exceeded", "rate limit", "동시 요청", "최대 동시") -> {
                KmaApiErrorInfo(
                    type = KmaApiErrorType.RATE_LIMIT_EXCEEDED,
                    title = "요청량 초과",
                    description = "현재 요청이 많아 날씨 정보를 불러오지 못했어요.",
                    actionMessage = "잠시 후 다시 시도해 주세요.",
                    rawMessage = rawMessage
                )
            }

            message.containsAny("API token quota exceeded", "quota", "일일 호출", "호출 허용량") -> {
                KmaApiErrorInfo(
                    type = KmaApiErrorType.TOKEN_QUOTA_EXCEEDED,
                    title = "일일 호출량 초과",
                    description = "API 일일 호출 허용량을 초과했을 수 있어요.",
                    actionMessage = "호출량 초기화 이후 다시 이용해 주세요.",
                    rawMessage = rawMessage
                )
            }

            throwable is java.net.SocketTimeoutException -> {
                KmaApiErrorInfo(
                    type = KmaApiErrorType.TIMEOUT,
                    title = "응답 시간 초과",
                    description = "날씨 서버 응답이 지연되고 있어요.",
                    actionMessage = "잠시 후 다시 시도해 주세요.",
                    rawMessage = rawMessage
                )
            }

            throwable is java.net.UnknownHostException ||
                    throwable is java.io.IOException -> {
                KmaApiErrorInfo(
                    type = KmaApiErrorType.NETWORK_ERROR,
                    title = "네트워크 오류",
                    description = "인터넷 연결이 불안정하거나 서버에 연결할 수 없어요.",
                    actionMessage = "네트워크 상태를 확인한 뒤 다시 시도해 주세요.",
                    rawMessage = rawMessage
                )
            }

            else -> {
                KmaApiErrorInfo(
                    type = KmaApiErrorType.UNKNOWN,
                    title = "날씨 정보를 불러오지 못했어요",
                    description = "알 수 없는 오류가 발생했어요.",
                    actionMessage = "잠시 후 다시 시도해 주세요.",
                    rawMessage = rawMessage
                )
            }
        }
    }

    private fun String.containsAny(
        vararg keywords: String
    ): Boolean {
        return keywords.any { keyword ->
            contains(keyword, ignoreCase = true)
        }
    }
}