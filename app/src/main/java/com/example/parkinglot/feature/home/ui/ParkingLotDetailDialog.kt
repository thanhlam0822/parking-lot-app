package com.example.parkinglot.feature.home.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.parkinglot.dto.parking_lot.ParkingLotDetailDto
import com.example.parkinglot.dto.parking_lot.price_block.PriceBlockDto
import java.math.BigDecimal
import java.time.LocalTime

@Preview(showBackground = true)
@Composable
fun PreviewParkingLotDialogContent() {
    val sampleDetail = ParkingLotDetailDto(
        id = 1L,
        name = "Bãi đỗ xe Vincom Center",
        rate = 4.5,
        address = "72 Lê Thánh Tôn, Quận 1, TP.HCM",
        available = 12,
        latitude = null,
        longitude = null,
        priceDefault = BigDecimal(10000),
        reviewCount = 120,
        priceBlocks = listOf(
            PriceBlockDto(
                startTime = LocalTime.of(6, 0),
                endTime = LocalTime.of(7, 0),
                priceUnit = BigDecimal("8000")
            ),
            PriceBlockDto(
                startTime = LocalTime.of(8, 0),
                endTime = LocalTime.of(9, 0),
                priceUnit = BigDecimal("10000")
            ),
            PriceBlockDto(
                startTime = LocalTime.of(10, 0),
                endTime = LocalTime.of(11, 0),
                priceUnit = BigDecimal("12000")
            )
        )
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {
        ParkingLotDialogContent(
            detail = sampleDetail,
            currentDistance = 2.4,
            onNavigateClick = {},
            onBookClick = {}
        )
    }
}

@Composable
fun ParkingLotDetailDialog(
    detail: ParkingLotDetailDto?,
    detailDialogLoading: Boolean,
    onDismiss: () -> Unit,
    onNavigateClick: () -> Unit,
    onBookClick: () -> Unit,
    currentDistance: Double
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                ParkingLotDialogContent(
                    detail = detail,
                    currentDistance = currentDistance,
                    onNavigateClick = onNavigateClick,
                    onBookClick = onBookClick
                )

                if (detailDialogLoading) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ParkingLotDialogContent(
    detail: ParkingLotDetailDto?,
    currentDistance: Double,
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
            detail?.name?.let {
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        8.dp,
                        Alignment.CenterHorizontally
                    ),
                ) {
                    val imageUrls = listOf(
                        "https://c.pxhere.com/photos/c9/8f/multi_storey_car_park_parking_park_level_park_alternate_space_parking_level_full_autos-642744.jpg!d",
                        "https://c.pxhere.com/photos/c9/8f/multi_storey_car_park_parking_park_level_park_alternate_space_parking_level_full_autos-642744.jpg!d",
                        "https://c.pxhere.com/photos/c9/8f/multi_storey_car_park_parking_park_level_park_alternate_space_parking_level_full_autos-642744.jpg!d"
                    )

                    imageUrls.forEach { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = "Parking lot",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(100.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                }
            }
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
                        "${detail?.rate} (${detail?.reviewCount} đánh giá)",
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 4.dp),
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.Default.Place,
                        contentDescription = null,
                        tint = Color.Gray
                    )
                    Text("$currentDistance km", color = Color.Gray)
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
                        "CÒN ${detail?.available} CHỖ TRỐNG",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                Section(title = "Thông tin chi tiết") {
                    Text("Địa chỉ: ${detail?.address}")
                    Text("Thời gian hoạt động: 24/7")
                }
            }

            item {
                Section(title = "Bảng giá") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Giá mặc định", fontWeight = FontWeight.Medium)
                            Text("${detail?.priceDefault} / giờ")
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Giá theo khung giờ", fontWeight = FontWeight.Medium)
                            detail?.priceBlocks?.forEach { (startTime, endTime, price) ->
                                Text("$startTime $endTime ${price}đ")
                            }
                        }
                    }
                }
            }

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