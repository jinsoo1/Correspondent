package com.jsworld.android.correspondent.presentation.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/**
 * 라이트·다크를 한 번에 띄우는 멀티 프리뷰.
 *
 * 다크 모드는 배포하고 나서야 문제가 보이는 일이 많아, 프리뷰에서 항상 같이 보게 한다.
 */
@Preview(name = "01 라이트", showBackground = true)
@Preview(
    name = "02 다크",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
annotation class ThemePreviews

/** 글자 크기를 키운 상태까지 확인할 때. */
@Preview(name = "03 큰 글씨", showBackground = true, fontScale = 1.3f)
annotation class LargeFontPreview
