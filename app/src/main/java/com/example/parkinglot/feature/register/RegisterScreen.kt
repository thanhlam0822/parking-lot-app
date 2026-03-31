package com.example.parkinglot.feature.register

import android.app.DatePickerDialog
import android.util.Patterns
import android.widget.DatePicker
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.parkinglot.core.navigation.NavRoutes
import com.example.parkinglot.dto.request.auth.SaveAuthRequestDto
import com.example.parkinglot.enums.Gender
import com.example.parkinglot.feature.register.view_model.RegisterState
import com.example.parkinglot.feature.register.view_model.RegisterViewModel
import kotlinx.coroutines.delay
import java.util.Calendar

// --- UI Models for Alert ---
enum class AlertType(val color: Color, val icon: ImageVector, val title: String) {
    SUCCESS(Color(0xFF4CAF50), Icons.Default.CheckCircle, "Thành công"),
    ERROR(Color(0xFFE91E63), Icons.Default.Error, "Lỗi")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController, viewModel: RegisterViewModel = viewModel()) {
    val state = viewModel.registerState
    val context = LocalContext.current
    val mainBlue = Color(0xFF4697FD)

    // Alert states
    var showAlert by remember { mutableStateOf(false) }
    var alertMessage by remember { mutableStateOf("") }
    var alertType by remember { mutableStateOf(AlertType.SUCCESS) }

    // Form data states
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var birthdayDisplay by remember { mutableStateOf("") }
    var birthdayForBackend by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    val genderMap = mapOf(Gender.MALE to "Nam", Gender.FEMALE to "Nữ")
    var selectedGender by remember { mutableStateOf(Gender.MALE) }

    // Error states
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var birthdayError by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    // DatePicker setup
    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, y: Int, m: Int, d: Int ->
            birthdayDisplay = "$d/${m + 1}/$y"
            birthdayForBackend = String.format("%04d-%02d-%02d", y, m + 1, d)
            birthdayError = null
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    // Side Effects cho Alert & Navigation
    LaunchedEffect(state) {
        when (state) {
            is RegisterState.Success -> {
                alertType = AlertType.SUCCESS
                alertMessage = "Tài khoản đã được tạo thành công!"
                showAlert = true
                delay(2000)
                showAlert = false
                navController.navigate(NavRoutes.Login.route) {
                    popUpTo(NavRoutes.Register.route) { inclusive = true }
                }
            }
            is RegisterState.Error -> {
                alertType = AlertType.ERROR
                alertMessage = state.message
                showAlert = true
                delay(4000) // Hiện lỗi lâu hơn một chút
                showAlert = false
            }
            else -> {}
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.padding(top = 16.dp, start = 8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Quay lại", tint = Color.Black)
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                CustomInputField(
                    value = email,
                    onValueChange = { email = it; emailError = null },
                    label = "E-Mail",
                    keyboardType = KeyboardType.Email,
                    errorText = emailError
                )

                CustomInputField(
                    value = password,
                    onValueChange = { password = it; passwordError = null },
                    label = "Mật khẩu",
                    isPassword = true,
                    errorText = passwordError
                )

                CustomInputField(
                    value = name,
                    onValueChange = { name = it; nameError = null },
                    label = "Họ và tên",
                    errorText = nameError
                )

                CustomInputField(
                    value = phone,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) {
                            phone = input
                            phoneError = null
                        }
                    },
                    label = "Số điện thoại",
                    keyboardType = KeyboardType.Number,
                    errorText = phoneError
                )

                Box(modifier = Modifier.fillMaxWidth().clickable { datePickerDialog.show() }) {
                    CustomInputField(
                        value = birthdayDisplay,
                        onValueChange = { },
                        label = "Ngày sinh",
                        readOnly = true,
                        enabled = false,
                        errorText = birthdayError,
                        trailingIcon = { Icon(Icons.Default.DateRange, null, tint = Color.Gray) }
                    )
                }

                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text("Giới tính", color = Color.Gray, fontSize = 14.sp)
                    Row(Modifier.selectableGroup()) {
                        genderMap.forEach { (genderEnum, displayText) ->
                            Row(
                                Modifier.padding(end = 16.dp).height(48.dp).selectable(
                                    selected = (genderEnum == selectedGender),
                                    onClick = { selectedGender = genderEnum },
                                    role = Role.RadioButton
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = (genderEnum == selectedGender),
                                    onClick = null,
                                    colors = RadioButtonDefaults.colors(selectedColor = mainBlue)
                                )
                                Text(text = displayText, modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    }
                }

                CustomInputField(value = address, onValueChange = { address = it }, label = "Địa chỉ")

                Spacer(modifier = Modifier.height(30.dp))

                Button(
                    onClick = {
                        emailError = if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) "Email không hợp lệ" else null
                        passwordError = if (password.length < 6) "Mật khẩu tối thiểu 6 ký tự" else null
                        phoneError = if (phone.length < 10 || phone.length > 11) "SĐT phải từ 10-11 số" else null
                        nameError = if (name.isEmpty()) "Vui lòng nhập họ tên" else null
                        birthdayError = if (birthdayForBackend.isEmpty()) "Vui lòng chọn ngày sinh" else null

                        if (emailError == null && passwordError == null && phoneError == null &&
                            nameError == null && birthdayError == null
                        ) {
                            val request = SaveAuthRequestDto(
                                email = email,
                                password = password,
                                role = com.example.parkinglot.enums.Role.USER,
                                name = name,
                                phoneNumber = phone,
                                birthday = birthdayForBackend,
                                gender = selectedGender,
                                address = address,
                                avatarUrl = ""
                            )
                            viewModel.register(request)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = state !is RegisterState.Loading,
                    colors = ButtonDefaults.buttonColors(containerColor = mainBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (state is RegisterState.Loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("ĐĂNG KÝ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                Spacer(modifier = Modifier.height(30.dp))
            }
        }

        // --- Custom Alert at Top End ---
        CustomAlert(
            visible = showAlert,
            message = alertMessage,
            type = alertType,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 40.dp, end = 16.dp)
        )
    }
}

@Composable
fun CustomAlert(
    visible: Boolean,
    message: String,
    type: AlertType,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        // Hiệu ứng đi vào: Slide từ phải (full width) vào vị trí gốc
        enter = slideInHorizontally(initialOffsetX = { fullWidth -> fullWidth }) + fadeIn(),
        // Hiệu ứng đi ra: Slide từ vị trí gốc ra ngoài bên phải
        exit = slideOutHorizontally(targetOffsetX = { fullWidth -> fullWidth }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color.White,
            shadowElevation = 6.dp,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Thanh màu bên trái
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(32.dp)
                        .background(type.color, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                // Icon
                Icon(
                    imageVector = type.icon,
                    contentDescription = null,
                    tint = type.color,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                // Nội dung
                Column {
                    Text(
                        text = type.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                    Text(
                        text = message,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun CustomInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    trailingIcon: @Composable (() -> Unit)? = null,
    errorText: String? = null,
    readOnly: Boolean = false,
    enabled: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(text = label, color = Color.Gray, fontSize = 14.sp) },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            trailingIcon = trailingIcon,
            isError = errorText != null,
            readOnly = readOnly,
            enabled = enabled,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = Color(0xFF4697FD),
                unfocusedIndicatorColor = Color.LightGray,
                disabledIndicatorColor = Color.LightGray,
                disabledTextColor = Color.Black,
                cursorColor = Color.Black
            ),
            singleLine = true
        )
        if (errorText != null) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
            )
        }
    }
}