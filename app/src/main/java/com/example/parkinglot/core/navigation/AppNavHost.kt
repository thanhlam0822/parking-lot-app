package com.example.parkinglot.core.navigation

import com.example.parkinglot.feature.register.RegisterScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.parkinglot.api.ApiClient
import com.example.parkinglot.feature.login.ui.LoginScreen
import com.example.parkinglot.layout.MainScreen
import com.example.parkinglot.store.TokenManager
import com.example.parkinglot.utils.JwtUtils
import kotlinx.coroutines.flow.first


@Composable
fun AppNavHost(navController: NavHostController) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }

    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val savedToken = tokenManager.getToken.first()
        if (!savedToken.isNullOrEmpty() && !JwtUtils.isTokenExpired(savedToken)) {
            ApiClient.setToken(savedToken)
            startDestination = NavRoutes.Main.route
        } else {
            if (!savedToken.isNullOrEmpty() && JwtUtils.isTokenExpired(savedToken)) {
                tokenManager.clearToken()
            }
            startDestination = NavRoutes.Login.route
        }
    }

    val currentStartDestination = startDestination

    if (currentStartDestination == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        NavHost(navController = navController, startDestination = currentStartDestination) {
            composable(NavRoutes.Login.route) { LoginScreen(navController) }
            composable(
                route = NavRoutes.Main.route + "?targetTab={targetTab}",
                arguments = listOf(navArgument("targetTab") {
                    nullable = true
                    defaultValue = null
                })
            ) { backStackEntry ->
                val targetTab = backStackEntry.arguments?.getString("targetTab")
                MainScreen(targetTab = targetTab)
            }
            composable(NavRoutes.Register.route) { RegisterScreen(navController) }
        }
    }
}