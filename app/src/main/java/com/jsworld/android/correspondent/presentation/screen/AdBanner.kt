package com.jsworld.android.correspondent.presentation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.jsworld.android.correspondent.BuildConfig
import com.jsworld.android.correspondent.core.AdConfig

@Composable
fun AdBanner(
    modifier: Modifier = Modifier,
    productionAdUnitId: String
) {
    // @Preview 에서는 AdView 를 만들지 않는다. MobileAds 초기화 없이 생성하면
    // 프리뷰 렌더링이 깨져서, 화면 전체를 프리뷰로 볼 수 없게 된다.
    if (LocalInspectionMode.current) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(50.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "광고 배너 영역",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val context = LocalContext.current
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val isDebug = BuildConfig.DEBUG

    var isAdLoaded by remember { mutableStateOf(false) }

    val adView = remember(productionAdUnitId) {
        AdView(context).apply {
            adUnitId = if (isDebug) {
                AdConfig.TEST_BANNER
            } else {
                productionAdUnitId
            }

            setAdSize(
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                    context,
                    screenWidth
                )
            )

            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    isAdLoaded = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isAdLoaded = false
                }
            }
        }
    }

    DisposableEffect(adView) {
        onDispose {
            adView.destroy()
        }
    }

    LaunchedEffect(adView) {
        adView.loadAd(AdRequest.Builder().build())
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        if (isAdLoaded) {
            AndroidView(
                modifier = Modifier.fillMaxWidth(),
                factory = { adView }
            )
        }
    }
}