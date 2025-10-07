package com.example.parkinglot.feature.home.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.parkinglot.dto.parking_lot.ParkingLotDto
import java.math.BigDecimal
import java.util.Date

@Composable
@Preview(showBackground = true)
fun Test() {
    val mockParkingLot = ParkingLotDto(
        id = 1L,
        ownerId = 101L,
        name = "Bãi xe Trung Tâm Quận 1",
        address = "25 Nguyễn Huệ, Quận 1, TP.HCM",
        latitude = 10.776889,
        longitude = 106.700806,
        capacity = 150,
        available = 45,
        priceDefault = BigDecimal("5000.00"),
        status = "ACTIVE",
        createdAt = Date(),
        updatedAt = Date()
    )
    Text("lam")
    ParkingLotDialogContent(
        lot = mockParkingLot,
        onBookClick = {},
        onNavigateClick = {}
    )
}

@Composable
fun ParkingLotDetailDialog(
    lot: ParkingLotDto,
    onDismiss: () -> Unit,
    onNavigateClick: () -> Unit,
    onBookClick: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            ParkingLotDialogContent(
                lot = lot,
                onNavigateClick = onNavigateClick,
                onBookClick = onBookClick
            )
        }
    }
}

@Composable
fun ParkingLotDialogContent(
    lot: ParkingLotDto,
    onNavigateClick: () -> Unit,
    onBookClick: () -> Unit
) {
    Column {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF22292D))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally

        ) {
            lot.name?.let {
                Text(
                    it,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
            }
        }
        LazyColumn(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFB300)
                    )
                    Text(
                        "4.5",
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.Default.Place,
                        contentDescription = null,
                        tint = Color.Gray
                    )
                    Text("1.2 km", color = Color.Gray)
                }
            }
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF2DC275), shape = RoundedCornerShape(8.dp))
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "CÒN ${lot.capacity} CHỖ TRỐNG",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
//                    Text("Giá ưu tiên: ${lot.price}đ/giờ", color = Color.Gray)
                Text(
                    "Giá ưu tiên: 1000đ/giờ",
                    textAlign = TextAlign.Center,
                    color = Color.Gray,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Section(title = "Thông tin chi tiết") {
                    Text("Địa chỉ: ${lot.address}")
//                        Text("Thời gian hoạt động: ${lot.openingHours}")
                    Text("Thời gian hoạt động: 10h")
                }
            }

            // Bảng giá
//                item {
//                    Section(title = "Bảng giá") {
//                        lot.prices.forEach { (type, price) ->
//                            Text("$type: $price")
//                        }
//                    }
//                }

//                    item {
//                        Section(title = "Tiện ích & Dịch vụ") {
//                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
//                                IconWithLabel(Icons.Default.Videocam, "Giám sát an ninh")
//                                IconWithLabel(Icons.Default.Home, "Có mái che")
//                                IconWithLabel(Icons.Default.QrCode, "Thanh toán QR")
//                            }
//                        }
//                    }
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onNavigateClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2696EB),
                            contentColor = Color.White
                        )
                    ) { Text("CHỈ ĐƯỜNG") }

                    OutlinedButton(
                        onClick = onBookClick,
                        modifier = Modifier
                            .weight(1f),
                        border = BorderStroke(1.dp, Color(0xFF2696EB)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF2696EB)
                        )
                    ) { Text("ĐẶT CHỖ") }
                }
            }
        }
    }
}

@Composable
fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.height(4.dp))
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
        Spacer(Modifier.height(8.dp))
        content()
    }
}

//@Composable
//fun IconWithLabel(icon: ImageVector, label: String) {
//    Column(horizontalAlignment = Alignment.CenterHorizontally) {
//        Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp))
//        Text(label, fontSize = 12.sp, textAlign = TextAlign.Center)
//    }
//}