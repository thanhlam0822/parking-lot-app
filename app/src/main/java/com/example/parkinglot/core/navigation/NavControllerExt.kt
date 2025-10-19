package com.example.parkinglot.core.navigation

import android.util.Log
import androidx.navigation.NavController

fun NavController.safeNavigate(route: String) {
    val currentRoute = currentDestination?.route
    if (currentRoute != route) {
        try {
            navigate(route) {
                launchSingleTop = true
            }
        } catch (e: Exception) {
            Log.d("exception",e.toString())
        }
    }
}