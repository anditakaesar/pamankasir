package com.anditakaesar.pamankasir.ui.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.model.DbOrderType
import com.anditakaesar.pamankasir.data.model.DbPaymentMethod
import com.anditakaesar.pamankasir.data.model.OrderHistorySummary
import com.anditakaesar.pamankasir.data.printer.ReceiptData
import com.anditakaesar.pamankasir.data.printer.ReceiptFormatter
import com.anditakaesar.pamankasir.ui.components.PamanKasirBottomBar
import com.anditakaesar.pamankasir.ui.components.PamanKasirFilterChip
import com.anditakaesar.pamankasir.ui.components.PamanKasirSearchBar
import com.anditakaesar.pamankasir.ui.components.PosBottomDestination
import com.anditakaesar.pamankasir.ui.components.formatRupiah
import com.anditakaesar.pamankasir.ui.theme.ErrorRed
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryWhite
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PamanKasirTheme
import com.anditakaesar.pamankasir.ui.theme.PrimaryContainerMint
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.StatusGreen
import com.anditakaesar.pamankasir.ui.theme.SurfaceBackground
import com.anditakaesar.pamankasir.ui.theme.SurfaceVariantLight
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TeaThumbBg
import com.anditakaesar.pamankasir.ui.theme.TextMuted
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary
import kotlinx.coroutines.launch

enum class OrderFilter(val label: String) {
    ALL("All"),
    DINE_IN("Dine In"),
    TAKEAWAY("Takeaway"),
}

@Composable
fun OrdersScreen(
    orders: List<OrderHistorySummary>,
    initialReceiptOrderId: Long? = null,
    onConsumeInitialReceipt: () -> Unit = {},
    onLoadReceiptData: suspend (Long) -> ReceiptData? = { null },
    onPrintReceipt: suspend (ReceiptData) -> Result<Unit> = { Result.success(Unit) },
    onSelectTab: (PosBottomDestination) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(OrderFilter.ALL) }
    var activeReceipt by remember { mutableStateOf<ReceiptData?>(null) }
    var printStatus by remember { mutableStateOf<String?>(null) }
    var isPrintError by remember { mutableStateOf(false) }
    var isPrinting by remember { mutableStateOf(false) }

    LaunchedEffect(initialReceiptOrderId) {
        if (initialReceiptOrderId != null) {
            activeReceipt = onLoadReceiptData(initialReceiptOrderId)
            printStatus = null
            onConsumeInitialReceipt()
        }
    }

    val filteredOrders = remember(orders, searchQuery, selectedFilter) {
        orders.filter { order ->
            val matchesFilter = when (selectedFilter) {
                OrderFilter.ALL -> true
                OrderFilter.DINE_IN -> order.type == DbOrderType.DINE_IN
                OrderFilter.TAKEAWAY -> order.type == DbOrderType.TAKEAWAY
            }
            val matchesQuery = searchQuery.isBlank() ||
                order.orderNumber.contains(searchQuery.trim(), ignoreCase = true) ||
                order.customerName.contains(searchQuery.trim(), ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            Surface(color = SurfaceWhite) {
                Column {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = "Orders",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${orders.size} completed sales",
                            color = StatusGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = OutlineBorder)
                }
            }
        },
        bottomBar = {
            PamanKasirBottomBar(
                selectedDestination = PosBottomDestination.ORDERS,
                onSelectDestination = onSelectTab,
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            PamanKasirSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search order # or customer...",
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OrderFilter.entries.forEach { filter ->
                    PamanKasirFilterChip(
                        label = filter.label,
                        selected = filter == selectedFilter,
                        onClick = { selectedFilter = filter },
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (filteredOrders.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No completed orders yet",
                        color = TextMuted,
                        fontSize = 14.sp,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(filteredOrders, key = { it.orderId }) { order ->
                        OrderHistoryCard(
                            order = order,
                            onClick = {
                                scope.launch {
                                    activeReceipt = onLoadReceiptData(order.orderId)
                                    printStatus = null
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    activeReceipt?.let { receipt ->
        AlertDialog(
            onDismissRequest = { if (!isPrinting) activeReceipt = null },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Receipt ${receipt.orderNumber}",
                    color = TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = SurfaceVariantLight,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = ReceiptFormatter.formatReceiptText(receipt),
                            color = TextPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    printStatus?.let { status ->
                        Text(
                            text = status,
                            color = if (isPrintError) ErrorRed else StatusGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isPrinting = true
                        printStatus = "Printing..."
                        isPrintError = false
                        scope.launch {
                            onPrintReceipt(receipt)
                                .onSuccess {
                                    printStatus = "Printed successfully!"
                                    isPrintError = false
                                }
                                .onFailure { err ->
                                    printStatus = err.message ?: "Print failed"
                                    isPrintError = true
                                }
                            isPrinting = false
                        }
                    },
                    enabled = !isPrinting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryTeal,
                        contentColor = OnPrimaryWhite,
                    ),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_print),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPrinting) "Printing..." else "Print Receipt")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { activeReceipt = null },
                    enabled = !isPrinting,
                ) {
                    Text("Close", color = TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun OrderHistoryCard(
    order: OrderHistorySummary,
    onClick: () -> Unit,
) {
    val timeLabel = remember(order.paidAt) {
        order.paidAt.substringAfter(' ', order.paidAt).take(5)
    }
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, OutlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(PrimaryContainerMint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.receipt_long),
                    contentDescription = null,
                    tint = PrimaryTeal,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${order.orderNumber} • ${order.customerName}",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$timeLabel • ${order.type.label} • ${order.paymentMethod.label}",
                    color = TextSecondary,
                    fontSize = 12.sp,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = TeaThumbBg,
                    shape = RoundedCornerShape(6.dp),
                ) {
                    val itemText = if (order.itemCount == 1) "1 item" else "${order.itemCount} items"
                    Text(
                        text = "Paid • $itemText",
                        color = StatusGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = formatRupiah(order.totalIdr),
                color = PrimaryTeal,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun OrdersScreenPreview() {
    PamanKasirTheme {
        OrdersScreen(
            orders = listOf(
                OrderHistorySummary(1, "#ORD-018", "Alex", DbOrderType.DINE_IN, DbPaymentMethod.CASH, 3, 102_000, "2026-12-06 22:30:00"),
            ),
        )
    }
}
