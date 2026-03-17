package com.example.parkinglot.feature.ticket.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Shape
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.parkinglot.feature.ticket.view_model.BookingTicketViewModel

@Composable
fun BookingTicketScreen(navController: NavController) {
    val viewModel: BookingTicketViewModel = viewModel()
    val currentTab by viewModel.currentTab.collectAsState()
    val bookingTickets by viewModel.bookingTickets.collectAsState()
    val currentPage by viewModel.currentPage.collectAsState()
    val totalPages by viewModel.totalPages.collectAsState()
    val selectedTabIndex = (currentTab - 1).coerceIn(0, 2)

    val activeColor = Color(0xFF2DC275)
    val completedColor = Color(0xFF2F80ED)
    val failedColor = Color(0xFFFF6B6B)
    val tabColors = listOf(activeColor, completedColor, failedColor)
    val selectedColor = tabColors[selectedTabIndex]

    LaunchedEffect(Unit) {
        viewModel.setTab(1)
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(8.dp)) {
        TabRow(
            selectedTabIndex = selectedTabIndex,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = selectedColor
                )
            }
        ) {
            listOf("Active", "Hoàn thành", "Đã huỷ").forEachIndexed { index, title ->
                val color = tabColors[index]
                val selected = selectedTabIndex == index
                Tab(
                    selected = selected,
                    onClick = { viewModel.setTab(index + 1) },
                    selectedContentColor = color,
                    unselectedContentColor = color,
                    text = {
                        Text(
                            title,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = true)
        ) {
            if (bookingTickets.isEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Không có dữ liệu",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    )
                }
            } else {
                items(bookingTickets) { booking ->
                    BookingTicketCard(booking, navController)
                }
            }

            item {
                if (bookingTickets.isNotEmpty() && totalPages > 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                    TicketPagination(
                        currentPage = currentPage,
                        totalPages = totalPages,
                        onPageClick = { viewModel.setPage(it) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun TicketPagination(
    currentPage: Int,
    totalPages: Int,
    onPageClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeTotal = totalPages.coerceAtLeast(1)
    val safeCurrent = currentPage.coerceIn(1, safeTotal)

    val maxVisible = 4
    val start = ((safeCurrent - 2).coerceAtLeast(1)).let { s ->
        if (s + maxVisible - 1 > safeTotal) (safeTotal - maxVisible + 1).coerceAtLeast(1) else s
    }
    val end = (start + maxVisible - 1).coerceAtMost(safeTotal)

    val pageSize: Dp = 52.dp
    val pageShape: Shape = RoundedCornerShape(12.dp)
    val colors = MaterialTheme.colorScheme
    val border = BorderStroke(1.dp, colors.outlineVariant)
    val pageTextStyle = MaterialTheme.typography.labelLarge.merge(TextStyle(fontSize = 18.sp))
    val arrowTextStyle = MaterialTheme.typography.labelLarge.merge(TextStyle(fontSize = 26.sp))

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center
    ) {
        OutlinedButton(
            onClick = { onPageClick((safeCurrent - 1).coerceAtLeast(1)) },
            enabled = safeCurrent > 1,
            modifier = Modifier
                .padding(horizontal = 6.dp)
                .size(pageSize),
            shape = pageShape,
            border = border,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = colors.surface,
                contentColor = colors.onSurface,
                disabledContainerColor = colors.surface,
                disabledContentColor = colors.onSurface.copy(alpha = 0.35f)
            ),
            contentPadding = PaddingValues(0.dp)
        ) {
            Text(
                text = "‹",
                fontWeight = FontWeight.Bold,
                style = arrowTextStyle,
                modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center)
            )
        }

        (start..end).forEach { page ->
            val selected = page == safeCurrent
            if (selected) {
                Button(
                    onClick = { onPageClick(page) },
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .size(pageSize),
                    shape = pageShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = page.toString(),
                        fontWeight = FontWeight.Bold,
                        style = pageTextStyle,
                        modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                OutlinedButton(
                    onClick = { onPageClick(page) },
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .size(pageSize),
                    shape = pageShape,
                    border = border,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.surface,
                        contentColor = colors.onSurface
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = page.toString(),
                        fontWeight = FontWeight.Medium,
                        style = pageTextStyle,
                        modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        OutlinedButton(
            onClick = { onPageClick((safeCurrent + 1).coerceAtMost(safeTotal)) },
            enabled = safeCurrent < safeTotal,
            modifier = Modifier
                .padding(horizontal = 6.dp)
                .size(pageSize),
            shape = pageShape,
            border = border,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = colors.surface,
                contentColor = colors.onSurface,
                disabledContainerColor = colors.surface,
                disabledContentColor = colors.onSurface.copy(alpha = 0.35f)
            ),
            contentPadding = PaddingValues(0.dp)
        ) {
            Text(
                text = "›",
                fontWeight = FontWeight.Bold,
                style = arrowTextStyle,
                modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center)
            )
        }
    }
}
