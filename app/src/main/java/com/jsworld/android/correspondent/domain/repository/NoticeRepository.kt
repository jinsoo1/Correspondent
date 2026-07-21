package com.jsworld.android.correspondent.domain.repository

import com.jsworld.android.correspondent.domain.model.Notice

interface NoticeRepository {
    fun getNotices(): List<Notice>
}
