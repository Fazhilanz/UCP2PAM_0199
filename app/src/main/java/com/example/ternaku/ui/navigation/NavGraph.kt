
package com.example.ternaku.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.ternaku.ui.auth.AuthViewModel
import com.example.ternaku.ui.auth.LoginScreen
import com.example.ternaku.ui.auth.RegisterScreen

import com.example.ternaku.ui.hewan.HewanDeleteConfirmScreen
import com.example.ternaku.ui.hewan.HewanFormScreen
import com.example.ternaku.ui.hewan.HewanListScreen

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val FORM = "form"
    const val DELETE_CONFIRM = "delete-confirm"

    fun form(id: Int = -1) = "$FORM/$id"
    fun deleteConfirm(id: Int) = "$DELETE_CONFIRM/$id"
}

@Composable
fun NavGraph() {

    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {

        // SPLASH
        composable(Routes.SPLASH) {
            LaunchedEffect(Unit) {
                val loggedIn = authViewModel.hasSession()

                navController.navigate(
                    if (loggedIn) Routes.HOME else Routes.LOGIN
                ) {
                    popUpTo(Routes.SPLASH) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        // LOGIN
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,

                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },

                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }


        // REGISTER
        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,

                onRegisterSuccess = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTER) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },

                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }


        // HOME / KATALOG HEWAN
        composable(Routes.HOME) {
            HewanListScreen(
                navController = navController,
                onLogout = {
                    authViewModel.logout {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.HOME) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        // FORM TAMBAH / EDIT HEWAN
        composable(
            route = "${Routes.FORM}/{id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val hewanId =
                backStackEntry.arguments?.getInt("id") ?: -1

            HewanFormScreen(
                navController = navController,
                hewanId = if (hewanId > 0) hewanId else null,
                isEditMode = hewanId > 0
            )
        }

        // KONFIRMASI HAPUS HEWAN
        composable(
            route = "${Routes.DELETE_CONFIRM}/{id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val hewanId =
                backStackEntry.arguments?.getInt("id") ?: -1

            HewanDeleteConfirmScreen(
                navController = navController,
                hewanId = hewanId
            )
        }
    }
}
