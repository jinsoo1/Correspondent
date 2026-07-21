package com.jsworld.android.correspondent.domain.model

data class KmaApiErrorInfo(
    val type: KmaApiErrorType,
    val title: String,
    val description: String,
    val actionMessage: String,
    val rawMessage: String? = null
)

enum class KmaApiErrorType {
    UNAUTHORIZED,
    FORBIDDEN,
    API_NOT_FOUND,
    BACKEND_FORWARDING_ERROR,
    BACKEND_RESPONSE_ERROR,
    RATE_LIMIT_EXCEEDED,
    TOKEN_QUOTA_EXCEEDED,
    NO_DATA,
    NETWORK_ERROR,
    TIMEOUT,
    UNKNOWN
}