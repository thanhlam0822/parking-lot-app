package com.example.parkinglot.feature.home.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.parkinglot.R
import com.example.parkinglot.components.Section
import com.example.parkinglot.dto.response.parking_lot.ParkingLotDetailDto
import com.example.parkinglot.feature.home.ui.view_model.ParkingLotDetailDialogViewModel
import com.example.parkinglot.utils.FormatUtils.formatCurrency
import org.maplibre.android.geometry.LatLng

@Composable
fun ParkingLotDetailDialog(
    detail: ParkingLotDetailDto?,
    detailDialogLoading: Boolean,
    onDismiss: () -> Unit,
    viewModel: ParkingLotDetailDialogViewModel = viewModel(),
    userLocation: LatLng?,
    closeDialog: () -> Unit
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
                    viewModel = viewModel,
                    userLocation = userLocation,
                    closeDialog = closeDialog
                )
                if (detailDialogLoading) {
                    LoadingOverlay()
                }
            }
        }
    }
}

@Composable
private fun LoadingOverlay() {
    Box(
        modifier = Modifier
            .background(Color.Black.copy(alpha = 0.3f)),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Color.White)
    }
}

@Composable
fun ParkingLotDialogContent(
    detail: ParkingLotDetailDto?,
    viewModel: ParkingLotDetailDialogViewModel = viewModel(),
    userLocation: LatLng?,
    closeDialog: () -> Unit
) {

    var currentDistance by remember { mutableDoubleStateOf(0.0) }
    val isShowBookingForm by viewModel.isShowBookingForm.collectAsState()
    val licensePlate by viewModel.licensePlate.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedTime by viewModel.selectedTime.collectAsState()
    val duration by viewModel.duration.collectAsState()
    val priceInfo by viewModel.priceInfo.collectAsState()
    val isConfirm by viewModel.isConfirm.collectAsState()
    LaunchedEffect(detail) {
        detail?.let { d ->
            viewModel.refreshUserDistance(
                d.latitude?.toDouble(),
                d.longitude?.toDouble()
            ) { distance ->
                currentDistance = distance
            }
        }
    }

    Column {
        // Header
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

        // Body
        LazyColumn(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {

            item { ParkingImagesRow() }
            if (!isShowBookingForm) {

                item {
                    RatingAndDistanceRow(
                        rate = detail?.rate,
                        reviewCount = detail?.reviewCount,
                        currentDistance = currentDistance
                    )
                }

                item {
                    AvailableSlotBox(available = detail?.available)
                }

                item {
                    Section(title = "Thông tin chi tiết") {
                        Text("Địa chỉ: ${detail?.address}")
                        Text("Thời gian hoạt động: 24/7")
                    }
                }

                item {
                    PriceSection(detail, viewModel)
                }

                item {
                    ActionButtons(
                        event1 = {
                            userLocation?.let { location ->
                                closeDialog()
                                viewModel.loadRoute(
                                    LatLng(location.latitude, location.longitude),
                                    LatLng(
                                        detail?.latitude?.toDouble() ?: 0.0,
                                        detail?.longitude?.toDouble() ?: 0.0
                                    )
                                )
                            }
                        },
                        event2 = { viewModel.showBookingForm() },
                        text1 = "CHỈ ĐƯỜNG",
                        text2 = "ĐẶT CHỖ"
                    )
                }
            }

            if (isShowBookingForm) {
                item {
                    BookingForm(
                        licensePlate = licensePlate,
                        onLicensePlateChange = viewModel::onLicensePlateChange,
                        selectedDate = selectedDate,
                        onDateChange = viewModel::onDateChange,
                        selectedTime = selectedTime,
                        onTimeChange = viewModel::onTimeChange,
                        duration = duration,
                        onDurationChange = viewModel::onDurationChange,
                        viewModel = viewModel
                    )
                }
                item {
                    Section(title = stringResource(R.string.section_estimated_cost)) {
                        PriceRow(
                            stringResource(R.string.total_fee),
                            formatCurrency(
                                priceInfo?.get("totalFee")?.toBigDecimal()
                            ) + "đ"
                        )
                        PriceRow(
                            stringResource(R.string.label_deposit),
                            formatCurrency(
                                priceInfo?.get("depositFee")?.toBigDecimal()
                            ) + "đ"
                        )
                    }
                }
                item {
                    ActionButtons(
                        event1 = { viewModel.hideBookingForm() },
                        event2 = { viewModel.onConfirm(detail?.id!!) },
                        text1 = "HỦY",
                        text2 = if (isConfirm) "THANH TOÁN" else "XÁC NHẬN"
                    )
                }
            }


            // Tiện ích
//            item {
//                Section(title = "Tiện ích & Dịch vụ") {
//                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
//                        IconWithLabel(Icons.Default.Videocam, "Giám sát an ninh")
//                        IconWithLabel(Icons.Default.Home, "Có mái che")
//                        IconWithLabel(Icons.Default.QrCode, "Thanh toán QR")
//                    }
//                }
//            }
        }

    }
}

@Composable
private fun ParkingImagesRow() {
    val imageUrls = listOf(
        "https://c.pxhere.com/photos/c9/8f/multi_storey_car_park_parking_park_level_park_alternate_space_parking_level_full_autos-642744.jpg!d",
        "https://c.pxhere.com/photos/c9/8f/multi_storey_car_park_parking_park_level_park_alternate_space_parking_level_full_autos-642744.jpg!d",
        "https://c.pxhere.com/photos/c9/8f/multi_storey_car_park_parking_park_level_park_alternate_space_parking_level_full_autos-642744.jpg!d"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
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

@Composable
private fun RatingAndDistanceRow(
    rate: Double?,
    reviewCount: Long?,
    currentDistance: Double
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300))
        Text(
            "$rate ($reviewCount đánh giá)",
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 4.dp),
            textAlign = TextAlign.Center,
            color = Color.Gray
        )
        Spacer(Modifier.width(8.dp))
        Icon(Icons.Default.Place, contentDescription = null, tint = Color.Gray)
        Text("$currentDistance km", color = Color.Gray)
    }
}

@Composable
private fun AvailableSlotBox(available: Int?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF2DC275), shape = RoundedCornerShape(8.dp))
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "CÒN $available CHỖ TRỐNG",
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PriceSection(
    detail: ParkingLotDetailDto?,
    viewModel: ParkingLotDetailDialogViewModel
) {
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
                Spacer(Modifier.height(6.dp))
                Text(
                    "${formatCurrency(detail?.priceDefault)}đ / giờ",
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Giá theo khung giờ", fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                TimePriceTable(detail, viewModel)
            }
        }
    }
}

@Composable
private fun TimePriceTable(
    detail: ParkingLotDetailDto?,
    viewModel: ParkingLotDetailDialogViewModel
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Column(modifier = Modifier.padding(end = 8.dp)) {
            detail?.priceBlocks?.forEach { block ->
                Text(
                    text = viewModel.formatTimeRange(block.startTime, block.endTime),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }

        VerticalDivider(
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
        )

        Column(
            modifier = Modifier.padding(start = 8.dp),
            horizontalAlignment = Alignment.End
        ) {
            detail?.priceBlocks?.forEach { block ->
                Text(
                    text = "${formatCurrency(block.priceUnit)}đ",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ActionButtons(
    event1: () -> Unit,
    event2: () -> Unit,
    text1: String,
    text2: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedButton(
            onClick = event1,
            modifier = Modifier.weight(1f),
            border = BorderStroke(1.dp, Color(0xFF2696EB)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color(0xFF2696EB)
            )
        ) {
            Text(text1)
        }
        Button(
            onClick = event2,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2696EB),
                contentColor = Color.White
            )
        ) {
            Text(text2)
        }
    }
}

//@Composable
//fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
//    Column {
//        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
//        Spacer(Modifier.height(4.dp))
//        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
//        Spacer(Modifier.height(8.dp))
//        content()
//    }
//}

//@Composable
//fun IconWithLabel(icon: ImageVector, label: String) {
//    Column(horizontalAlignment = Alignment.CenterHorizontally) {
//        Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp))
//        Text(label, fontSize = 12.sp, textAlign = TextAlign.Center)
//    }
//}
