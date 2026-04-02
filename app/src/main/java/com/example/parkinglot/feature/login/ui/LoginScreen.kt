package com.example.parkinglot.feature.login.ui

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.parkinglot.R
import com.example.parkinglot.core.navigation.NavRoutes
import com.example.parkinglot.feature.login.ui.view_model.LoginState
import com.example.parkinglot.feature.login.ui.view_model.LoginViewModel
import com.example.parkinglot.store.TokenManager
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: LoginViewModel = viewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val state = viewModel.loginState
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(state) {
        if (state is LoginState.Success) {
            coroutineScope.launch {
                tokenManager.saveToken(state.token)
                Log.d("LoginScreen", "Đã lưu token thành công!")

                navController.navigate(NavRoutes.Main.route) {
                    popUpTo(NavRoutes.Login.route) { inclusive = true }
                }
            }
        }
    }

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
            value = email,
            onValueChange = { email = it },
            label = { Text("E-mail") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Mật khẩu") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(8.dp)
        )

        if (state is LoginState.Error) {
            Text(
                text = state.message,
                color = Color.Red,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { viewModel.login(email, password) },
            enabled = state !is LoginState.Loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4697FD),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            if (state is LoginState.Loading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Login")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Row {
            Text("Chưa có tài khoản?")
            Text(
                text = "Đăng ký",
                modifier = Modifier
                    .padding(start = 8.dp)
                    .clickable {
                        navController.navigate(NavRoutes.Register.route)
                    },
                color = Color(0xFF1A0DA8),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text("Quên mật khẩu", color = Color(0xFF1A0DA8))
    }
}