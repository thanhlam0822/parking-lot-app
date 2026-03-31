package com.example.parkinglot.feature.ticket.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.parkinglot.constants.AppConfig
import com.example.parkinglot.dto.response.parking_lot.booking.BookingTicketDto
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private enum class TicketStatusUi {
    Active,
    Completed,
    Cancel
}

private fun String?.toTicketStatusUi(): TicketStatusUi {
    return when (this?.trim()?.lowercase()) {
        "active" -> TicketStatusUi.Active
        "success" -> TicketStatusUi.Active
        "completed", "complete", "done" -> TicketStatusUi.Completed
        "cancel", "canceled", "cancelled" -> TicketStatusUi.Cancel
        else -> TicketStatusUi.Active
    }
}

@Composable
fun BookingTicketCard(ticket: BookingTicketDto, navController: NavController) {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
    val outputFormatter = DateTimeFormatter.ofPattern("HH:mm, dd 'tháng' MM, yyyy")

    fun formatDate(dateStr: String?) = runCatching {
        LocalDateTime.parse(dateStr, formatter).format(outputFormatter)
    }.getOrElse { "--" }

    val start = runCatching { LocalDateTime.parse(ticket.timeStartOrder, formatter) }.getOrNull()
    val formattedStart = formatDate(ticket.timeStartOrder)
    val formattedEnd = formatDate(ticket.timeEndOrder)

    val day = start?.dayOfMonth?.toString()?.padStart(2, '0') ?: "--"
    val month = start?.monthValue?.toString()?.padStart(2, '0') ?: "--"
    val year = start?.year?.toString() ?: "--"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF515158), shape = MaterialTheme.shapes.medium)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DateColumn(day, month, year)
        Spacer(modifier = Modifier.width(8.dp))
        TicketInfoColumn(ticket, formattedStart, formattedEnd, navController)
    }
}

@Composable
private fun DateColumn(day: String, month: String, year: String) {
    Column(
        modifier = Modifier
            .width(80.dp)
            .padding(8.dp)
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            day,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 41.6.sp,
            style = MaterialTheme.typography.headlineMedium
        )
        Text("Tháng $month", color = Color.White, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Text(year, color = Color.White, fontSize = 14.sp)
    }
}

@Composable
private fun TicketInfoColumn(
    ticket: BookingTicketDto,
    formattedStart: String,
    formattedEnd: String,
    navController: NavController
) {
    val statusUi = ticket.status.toTicketStatusUi()
    val statusLabel = when (statusUi) {
        TicketStatusUi.Active -> "Đang hoạt động"
        TicketStatusUi.Completed -> "Hoàn thành"
        TicketStatusUi.Cancel -> "Đã hủy"
    }
    val statusBgColor = when (statusUi) {
        TicketStatusUi.Active -> Color(0xFF2DC275)
        TicketStatusUi.Completed -> Color(0xFFA5C7EC)
        TicketStatusUi.Cancel -> Color(0xFFFF6B6B)
    }
    val statusTextColor = Color.Black

    val showSlotLocation = statusUi == TicketStatusUi.Active

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(ticket.name, color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusTag(statusLabel, statusBgColor, statusTextColor)
            if (showSlotLocation) {
                StatusTag(
                    "Vị trí slot đỗ",
                    Color(0xFFA5C7EC),
                    Color.Black,
                    onClick = {
                        val url =
                            "${AppConfig.WEB_BASE_URL}/parking-graph-editor/${ticket.parkingLotId}?canViewSlotStatus=true"
                        val encodedUrl = URLEncoder.encode(url, StandardCharsets.UTF_8.toString())
                        navController.navigate("webview?url=$encodedUrl")
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        InfoRow(icon = Icons.Default.QrCode, text = "Mã đặt chỗ: ${ticket.txnRef}")
        InfoRowTime(Icons.Default.AccessTime, formattedStart, formattedEnd)
        InfoRow(icon = Icons.Default.LocationOn, text = ticket.address)
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon,
            contentDescription = null,
            tint = Color.LightGray,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text,
            color = Color.LightGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun InfoRowTime(icon: ImageVector, start: String, end: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon,
            contentDescription = null,
            tint = Color.LightGray,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text("Bắt đầu: $start", color = Color.LightGray)
            Text("Kết thúc: $end", color = Color.LightGray)
        }
    }
}

@Composable
fun StatusTag(
    text: String,
    bgColor: Color,
    textColor: Color,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .background(bgColor, shape = MaterialTheme.shapes.large)
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = textColor, style = MaterialTheme.typography.labelSmall)
    }
}
