package com.jsworld.android.correspondent.presentation.navhost

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.jsworld.android.correspondent.presentation.ReporterRoutes
import com.jsworld.android.correspondent.presentation.route.HomeRoute
import com.jsworld.android.correspondent.presentation.route.NoticeRoute
import com.jsworld.android.correspondent.presentation.route.RegionSelectRoute
import com.jsworld.android.correspondent.presentation.route.SettingsRoute
import com.jsworld.android.correspondent.presentation.screen.SettingsScreen
import com.jsworld.android.correspondent.presentation.viewModel.SettingsViewModel

private const val ENTER = 260
private const val EXIT = 220

@Composable
fun ReporterNavHost(
    navController: NavHostController,
) {
    NavHost(
        navController = navController,
        startDestination = ReporterRoutes.HOME,

        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                tween(ENTER)
            ) + fadeIn(tween(ENTER))
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                tween(EXIT)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                tween(ENTER)
            ) + fadeIn(tween(ENTER))
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                tween(EXIT)
            )
        }
    ) {
        composable(ReporterRoutes.HOME) {
            HomeRoute(
                viewModel = hiltViewModel(),
                onClickSettings = {
                    navController.navigate(ReporterRoutes.SETTINGS) {
                        launchSingleTop = true
                    }
                },
                onClickRegionSelect = {
                    navController.navigate(ReporterRoutes.REGION_SELECT) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = ReporterRoutes.REGION_SELECT
        ) {
            RegionSelectRoute(
                onBack = { navController.popBackStack() }
            )
        }

        composable(ReporterRoutes.SETTINGS) {
            SettingsRoute(
                onBackClick = { navController.popBackStack() },
                onNoticeClick = {
                    navController.navigate(ReporterRoutes.NOTICE) {
                        launchSingleTop = true
                    }
                },
                onRegionClick = {
                    navController.navigate(ReporterRoutes.REGION_SELECT) {
                        launchSingleTop = true
                    }
                },
                viewModel = hiltViewModel()
            )
        }

        composable(ReporterRoutes.NOTICE) {
            NoticeRoute(
                onBackClick = { navController.popBackStack() }
            )
        }
//
//        composable(ReporterRoutes.REGION_SELECT) {
//            RegionSelectScreen(
//                onBack = { navController.popBackStack() }
//            )
//        }
//
//        composable(ReporterRoutes.NOTIFICATION_SETTINGS) {
//            NotificationSettingsScreen(
//                onBack = { navController.popBackStack() }
//            )
//        }
//
//        composable(ReporterRoutes.CHARACTER_SELECT) {
//            CharacterSelectScreen(
//                onBack = { navController.popBackStack() }
//            )
//        }
//
//        composable(
//            route = ReporterRoutes.OUTFIT_DETAIL,
//            arguments = listOf(
//                navArgument("date") {
//                    type = NavType.StringType
//                }
//            )
//        ) { backStackEntry ->
//            val date = backStackEntry.arguments?.getString("date").orEmpty()
//
//            OutfitDetailScreen(
//                date = date,
//                onBack = { navController.popBackStack() }
//            )
//        }
    }
}