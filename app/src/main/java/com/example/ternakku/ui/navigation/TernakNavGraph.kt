package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.screen.*
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanViewModel

@Composable
fun TernakNavGraph(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    val navController = rememberNavController()
    val startDestination = if (authViewModel.isLoggedIn()) "home" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(
                authViewModel = authViewModel,
                onBackToLogin = { navController.popBackStack() }
            )
        }
        composable("home") {
            HomeHewanScreen(
                hewanViewModel = hewanViewModel,
                onDetailClick = { id -> navController.navigate("detail/$id") },
                onAddClick = { navController.navigate("form") },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = "form?hewanId={hewanId}",
            arguments = listOf(navArgument("hewanId") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { backStackEntry ->
            val argId = backStackEntry.arguments?.getInt("hewanId") ?: -1
            FormHewanScreen(
                hewanId = if (argId == -1) null else argId,
                hewanViewModel = hewanViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "detail/{hewanId}",
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            DetailHewanScreen(
                hewanId = id,
                hewanViewModel = hewanViewModel,
                onEditClick = { editId -> navController.navigate("form?hewanId=$editId") },
                onBack = { navController.popBackStack() }
            )
        }
    }
}