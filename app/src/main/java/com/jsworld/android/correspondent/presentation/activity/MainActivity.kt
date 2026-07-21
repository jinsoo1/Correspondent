package com.jsworld.android.correspondent.presentation.activity

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.jsworld.android.correspondent.BuildConfig
import com.jsworld.android.correspondent.presentation.theme.CorrespondentTheme
import com.jsworld.android.correspondent.presentation.navhost.ReporterNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // super.onCreate() 전에 호출
        enableEdgeToEdge()

        super.onCreate(savedInstanceState)

        setContent {
            CorrespondentTheme {
                ReporterApp()
            }
        }
    }

    @Composable
    fun ReporterApp() {
        val navController = rememberNavController()

        MaterialTheme {
            ReporterNavHost(
                navController = navController
            )
        }
    }

}
