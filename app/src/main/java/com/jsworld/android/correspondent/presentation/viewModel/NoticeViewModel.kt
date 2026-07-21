package com.jsworld.android.correspondent.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jsworld.android.correspondent.domain.model.Notice
import com.jsworld.android.correspondent.domain.repository.NoticeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NoticeUiState(
    val isLoading: Boolean = true,
    val notices: List<Notice> = emptyList()
)

@HiltViewModel
class NoticeViewModel @Inject constructor(
    private val noticeRepository: NoticeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoticeUiState())
    val uiState: StateFlow<NoticeUiState> = _uiState.asStateFlow()

    init {
        loadNotices()
    }

    private fun loadNotices() {
        viewModelScope.launch {
            val notices = noticeRepository.getNotices()

            _uiState.value = NoticeUiState(
                isLoading = false,
                notices = notices.sortedByDescending { it.date }
            )
        }
    }
}