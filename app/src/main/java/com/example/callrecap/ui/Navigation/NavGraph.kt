package com.example.callrecap.ui.navigation

import androidx.compose.animation.*
import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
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
                onOpenRecap = {
                    navController.navigate("recap")
                }
            )
        }

        composable("recap") {
            RecapScreen(
                onClose = { navController.popBackStack() }
            )
        }
    }
}
