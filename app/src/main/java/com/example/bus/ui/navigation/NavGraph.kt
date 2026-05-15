package com.example.bus.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bus.ui.screens.DashboardScreen
import com.example.bus.ui.screens.LoginScreen
import com.example.bus.ui.screens.SignupScreen
import com.example.bus.ui.screens.BusTrackerScreen
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Dashboard : Screen("dashboard")
    object BusTracker : Screen("busTracker/{busId}") {
        fun createRoute(busId: String) = "busTracker/$busId"
    }
}

@Composable
fun VidhyarthiNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current
    
    // Safely check for current user to avoid crash if Firebase is not initialized
    val currentUser = try {
        if (FirebaseApp.getApps(context).isNotEmpty()) {
            FirebaseAuth.getInstance().currentUser
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
    
    val startDestination = if (currentUser != null) Screen.Dashboard.route else Screen.Login.route

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onSignupClick = {
                    navController.navigate(Screen.Signup.route)
                }
            )
        }
        composable(Screen.Signup.route) {
            SignupScreen(
                onSignupSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(onBusClick = { busId ->
                navController.navigate(Screen.BusTracker.createRoute(busId))
            })
        }
        composable(
            route = Screen.BusTracker.route,
            arguments = listOf(navArgument("busId") { type = NavType.StringType })
        ) { backStackEntry ->
            val busId = backStackEntry.arguments?.getString("busId") ?: ""
            BusTrackerScreen(busId = busId, onBack = {
                navController.popBackStack()
            })
        }
    }
}
