package com.example.parkinglot

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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

    private var currentIntent by mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentIntent = intent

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

                currentIntent?.let { validIntent ->
                    HandleDeepLink(validIntent, navController, deepLinkViewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        currentIntent = intent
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