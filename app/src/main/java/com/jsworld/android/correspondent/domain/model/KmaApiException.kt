package com.jsworld.android.correspondent.domain.model

class KmaApiException(
    val errorInfo: KmaApiErrorInfo,
    cause: Throwable? = null
) : Exception(errorInfo.title, cause)