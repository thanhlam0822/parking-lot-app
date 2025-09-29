package com.example.parkinglot.login.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.parkinglot.R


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
        TextField(value = text, onValueChange = {})
        Button(
            onClick = {}, colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4697FD),
                contentColor = Color.White
            )
        ) {
            Text("Login")
        }
    }
}