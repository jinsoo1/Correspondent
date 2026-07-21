package com.jsworld.android.correspondent.data.repository

import android.content.Context
import android.util.Log
import com.jsworld.android.correspondent.data.item.NoticeResponse
import com.jsworld.android.correspondent.domain.model.Notice
import com.jsworld.android.correspondent.domain.repository.NoticeRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Singleton
class NoticeRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : NoticeRepository {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    }

    override fun getNotices(): List<Notice> {
        return runCatching {
            val jsonString = context.assets
                .open("correspondent_notices.json")
                .bufferedReader()
                .use { it.readText() }

            val response = json.decodeFromString<NoticeResponse>(jsonString)

            Log.d("NoticeDebug", "공지사항 개수=${response.notices.size}")

            response.notices
        }.getOrElse { throwable ->
            Log.e("NoticeDebug", "공지사항 파싱 실패", throwable)
            emptyList()
        }
    }
}
