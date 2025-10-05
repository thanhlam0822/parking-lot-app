package com.example.parkinglot.feature.ticket.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.parkinglot.dto.parking_lot.booking.BookingTicketDto
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun BookingTicketCard(ticket: BookingTicketDto) {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
    val start = runCatching { LocalDateTime.parse(ticket.timeStartOrder, formatter) }.getOrNull()
    val day = start?.dayOfMonth?.toString() ?: "--"
    val month = start?.monthValue?.toString() ?: "--"
    val year = start?.year?.toString() ?: "--"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF515158), shape = MaterialTheme.shapes.medium)
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier
                .width(80.dp)
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                day,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineMedium
            )
            Text("Tháng $month", color = Color.White, style = MaterialTheme.typography.bodySmall)
            Text(year, color = Color.White, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(ticket.name, color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusTag("Thành công", Color(0xFF2DC275), Color.Black)
                StatusTag("Vé điện tử", Color(0xFF38383D), Color(0xFF2DC275))
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("Mã Order: ${ticket.code}", color = Color.LightGray)
            Text("Bắt đầu: ${ticket.timeStartOrder}", color = Color.LightGray)
            Text("Kết thúc: ${ticket.timeEndOrder}", color = Color.LightGray)
            Text(ticket.address, color = Color.LightGray)
        }
    }
}

@Composable
fun StatusTag(text: String, bgColor: Color, textColor: Color) {
    Box(
        modifier = Modifier
            .background(bgColor, shape = MaterialTheme.shapes.large)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = textColor, style = MaterialTheme.typography.labelSmall)
    }
}
