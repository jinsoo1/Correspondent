package com.jsworld.android.correspondent.presentation.activity

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.jsworld.android.correspondent.BuildConfig
import com.jsworld.android.correspondent.domain.repository.CommutePreferenceRepository
import com.jsworld.android.correspondent.presentation.theme.CorrespondentTheme
import com.jsworld.android.correspondent.presentation.navhost.ReporterNavHost
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var commutePreferenceRepository: CommutePreferenceRepository

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        // super.onCreate() 전에 호출
        enableEdgeToEdge()

        super.onCreate(savedInstanceState)

        requestNotificationPermissionIfCommuteEnabled()

        setContent {
            CorrespondentTheme {
                ReporterApp()
            }
        }
    }

    // 이미 출퇴근 모드를 켜둔 사용자(이전 버전 포함)를 위해 실행 시 1회 확인.
    // 아직 안 켠 사용자는 설정에서 켜는 순간 요청한다.
    private fun requestNotificationPermissionIfCommuteEnabled() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) return

        lifecycleScope.launch {
            if (commutePreferenceRepository.settings.first().enabled) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    @Composable
    fun ReporterApp() {
        val navController = rememberNavController()

        // CorrespondentTheme 안에서 MaterialTheme 를 한 번 더 감싸지 않는다.
        // 인자 없는 MaterialTheme 는 상위 값을 그대로 물려받아 아무 일도 하지 않으면서,
        // 테마가 두 겹인 것처럼 보이게 만든다.
        ReporterNavHost(
            navController = navController
        )
    }

}
