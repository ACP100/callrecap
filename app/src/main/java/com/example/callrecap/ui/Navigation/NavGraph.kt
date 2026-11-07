package com.example.callrecap.ui.Navigation

import androidx.compose.animation.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.callrecap.ui.screen.CallLogScreen
import com.example.callrecap.ui.screen.RecapScreen

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            CallLogScreen(
                onOpenRecap = { year ->
                    navController.navigate("recap/$year")
                }
            )
        }

        composable(
            route = "recap/{year}",
            arguments = listOf(navArgument("year") { type = NavType.IntType })
        ) { entry ->
            RecapScreen(
                selectedYear = entry.arguments!!.getInt("year"),
                onClose = { navController.popBackStack() }
            )
        }
    }
}
