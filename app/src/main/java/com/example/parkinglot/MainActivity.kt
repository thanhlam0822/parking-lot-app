package com.example.parkinglot

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.parkinglot.core.navigation.AppNavHost
import com.example.parkinglot.deeplink.DeepLinkViewModel
import com.example.parkinglot.deeplink.HandleDeepLink
import com.example.parkinglot.ui.theme.ParkingLotTheme
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ParkingLotTheme {
                val deepLinkViewModel: DeepLinkViewModel = viewModel()
                val coroutineScope = rememberCoroutineScope()
                LaunchedEffect(Unit) {
                    coroutineScope.launch {
                        getFCMToken()
                    }
                }
                val navController = rememberNavController()
                AppNavHost(navController)
                HandleDeepLink(intent, navController, deepLinkViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

suspend fun getFCMToken(): String? {
    return try {
        val token = FirebaseMessaging.getInstance().token.await()
        Log.d("FCM_TOKEN", "Current token: $token")
        token
    } catch (e: Exception) {
        Log.e("FCM_TOKEN", "Error getting FCM token", e)
        null
    }
}