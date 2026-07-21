package com.jsworld.android.correspondent.presentation.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jsworld.android.correspondent.presentation.screen.NoticeScreen
import com.jsworld.android.correspondent.presentation.viewModel.NoticeViewModel

@Composable
fun NoticeRoute(
    onBackClick: () -> Unit,
    viewModel: NoticeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NoticeScreen(
        uiState = uiState,
        onBackClick = onBackClick
    )
}