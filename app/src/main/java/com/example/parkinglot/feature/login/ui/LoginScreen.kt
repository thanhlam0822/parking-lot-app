package com.example.parkinglot.feature.login.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.parkinglot.R
import com.example.parkinglot.core.navigation.NavRoutes
import com.example.parkinglot.ui.theme.ParkingLotTheme


//@Composable
//@Preview(showBackground = true)
//fun LoginScreenPreview() {
//    ParkingLotTheme {
//        LoginScreen()
//    }
//}

@Composable
fun LoginScreen(navController: NavController) {
    var text = ""
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.parking_lot_icon4),
            contentDescription = "App Logo",
            modifier = Modifier
                .fillMaxWidth(0.3f)
                .padding(top = 70.dp, bottom = 40.dp),
        )
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("E-mail") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Mật khẩu") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(8.dp)
        )
        Spacer(modifier = Modifier.height(40.dp))
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { navController.navigate(NavRoutes.Home.route) },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4697FD),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Login")
        }
        Spacer(modifier = Modifier.height(20.dp))
        Row {
            Text("Chưa có tài khoản?")
            Text(
                "Đăng kí",
                modifier = Modifier.padding(start = 8.dp),
                color = Color(0xFF1A0DA8)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text("Quên mật khẩu", color = Color(0xFF1A0DA8))
    }
}