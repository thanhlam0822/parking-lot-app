package com.example.parkinglot.login.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import com.example.parkinglot.R
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview


@Composable
@Preview(showBackground = true)
fun LoginScreenPreview() {
    LoginScreen()
}

@Composable
fun LoginScreen() {
    val text = ""
    Column {
        Image(
            painter = painterResource(id = R.drawable.parking_lot_icon4),
            contentDescription = "App Logo"
        )
        TextField(value = text, onValueChange = {})
    }
}