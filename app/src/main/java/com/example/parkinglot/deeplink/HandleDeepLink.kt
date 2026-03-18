package com.example.parkinglot.deeplink

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.toColorInt
import androidx.navigation.NavController
import com.example.parkinglot.R
import com.example.parkinglot.core.navigation.safeNavigate
import com.example.parkinglot.dto.response.vnpay.payment_transaction.BookingPaymentTransactionDto
import com.example.parkinglot.dto.response.vnpay.payment_transaction.PaymentStatus
import com.example.parkinglot.utils.FormatUtils.formatCurrency

@Composable
fun HandleDeepLink(intent: Intent, navController: NavController, viewModel: DeepLinkViewModel) {
    val currentData = intent.dataString
    val paymentResult by viewModel.paymentResult.collectAsState()
    var lastHandledData by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(intent) {
        if (currentData != null && currentData != lastHandledData) {
            lastHandledData = currentData
            viewModel.handle(intent)
        }
    }
    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { route ->
            navController.safeNavigate(route)
        }
    }

    if (paymentResult != null) {
        PaymentResultDialog(paymentResult, navController, viewModel)
    }
}

@Composable
fun PaymentResultDialog(
    paymentResult: BookingPaymentTransactionDto?,
    navController: NavController,
    viewModel: DeepLinkViewModel,
) {
    Dialog(onDismissRequest = { viewModel.dismissPaymentResult() }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
        ) {
            PaymentResultContent(paymentResult, navController, viewModel)
        }
    }
}

@Composable
fun PaymentResultContent(
    paymentResult: BookingPaymentTransactionDto?,
    navController: NavController,
    viewModel: DeepLinkViewModel
) {
    val paymentStatus = paymentResult?.status
    when (paymentStatus) {
        PaymentStatus.SUCCESS -> PaymentSuccess(paymentResult, navController, viewModel)
        PaymentStatus.PENDING -> PaymentPending(viewModel)
        PaymentStatus.FAILED -> PaymentFailed()
        else -> Text(stringResource(R.string.undefine_payment_status))
    }
}

@Composable
fun PaymentSuccess(
    paymentResult: BookingPaymentTransactionDto?,
    navController: NavController,
    viewModel: DeepLinkViewModel
) {
    val navigationEvent = viewModel.navigationEvent

    LaunchedEffect(Unit) {
        navigationEvent.collect { route ->
            navController.safeNavigate(route)
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .wrapContentHeight()
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Icon(
                painter = painterResource(id = R.drawable.payment_success),
                contentDescription = null,
                tint = Color(0xFF4CAF50),
                modifier = Modifier.size(100.dp)
            )

            Text(
                stringResource(R.string.success_payment_title),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color(0xFF1A1A1A)
            )
            Text(
                stringResource(R.string.success_payment_subtitle),
                fontSize = 14.sp,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Mã đặt chỗ: ${paymentResult?.txnRef}",
                fontSize = 14.sp,
                color = Color.Black
            )
            Text(
                "Tổng tiền: ${formatCurrency(paymentResult?.amount)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.navigateToTicketDetail() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Xem chi tiết đặt chỗ")
            }
        }
    }
}

@Composable
fun PaymentPending(viewModel: DeepLinkViewModel) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .wrapContentHeight()
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.payment_pending),
                contentDescription = null,
                modifier = Modifier.size(100.dp)
            )

            Text(
                "Đang xử lý thanh toán...",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color(0xFF1A1A1A)
            )
            Text(
                "Giao dịch của bạn đang được xử lý. Vui lòng chờ trong giây lát.",
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { viewModel.dismissPaymentResult() },
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color("#adb2b8".toColorInt()),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Đóng", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PaymentFailed() {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .wrapContentHeight()
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.payment_failed),
                contentDescription = null,
                modifier = Modifier.size(100.dp)
            )

            Text(
                "Thanh toán thất bại!",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.Red
            )
            Text(
                "Giao dịch của bạn không thể hoàn tất. Vui lòng thử lại hoặc chọn phuong thực khác",
                fontSize = 14.sp,
                textAlign = TextAlign.Justify
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {},
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, Color(0xFF2696EB)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF2696EB)
                    )
                ) {
                    Text("Hỗ trợ")
                }
                Button(
                    onClick = {},
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red,
                        contentColor = Color.White
                    )
                ) {
                    Text("Thử lại")
                }
            }
        }
    }
}