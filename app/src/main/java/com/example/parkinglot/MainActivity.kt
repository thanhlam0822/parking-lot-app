package com.example.parkinglot

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.parkinglot.core.navigation.AppNavHost
import com.example.parkinglot.deeplink.DeepLinkViewModel
import com.example.parkinglot.deeplink.HandleDeepLink
import com.example.parkinglot.ui.theme.ParkingLotTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ParkingLotTheme {
                val deepLinkViewModel: DeepLinkViewModel = viewModel()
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