package com.lsmx.day.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.lsmx.day.ui.detail.DetailScreen
import com.lsmx.day.ui.edit.EditScreen
import com.lsmx.day.ui.home.HomeScreen

object Routes {
    const val HOME = "home"
    const val DETAIL = "detail"
    const val DETAIL_WITH_ARG = "detail/{eventId}"
    const val EDIT = "edit"
    const val EDIT_WITH_ARG = "edit?eventId={eventId}"
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        // 首页
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToDetail = { eventId ->
                    navController.navigate("detail/$eventId")
                },
                onNavigateToEdit = { eventId ->
                    if (eventId != null) {
                        navController.navigate("edit?eventId=$eventId")
                    } else {
                        navController.navigate("edit")
                    }
                }
            )
        }

        // 事件详情页
        composable(
            route = Routes.DETAIL_WITH_ARG,
            arguments = listOf(
                navArgument("eventId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getLong("eventId") ?: return@composable
            DetailScreen(
                eventId = eventId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate("edit?eventId=$id")
                }
            )
        }

        // 添加/编辑页
        composable(
            route = Routes.EDIT_WITH_ARG,
            arguments = listOf(
                navArgument("eventId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getLong("eventId") ?: -1L
            EditScreen(
                eventId = if (eventId > 0) eventId else null,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
