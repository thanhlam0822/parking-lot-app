package com.example.parkinglot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import com.example.parkinglot.core.navigation.AppNavHost
import com.example.parkinglot.ui.theme.ParkingLotTheme
import org.maplibre.android.MapLibre


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        setContent {
            ParkingLotTheme {
                val navController = rememberNavController()
                AppNavHost(navController)
            }
        }
    }
}