package com.anditakaesar.pamankasir.ui.order

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.model.DbOrderStatus
import com.anditakaesar.pamankasir.data.model.DbOrderType
import com.anditakaesar.pamankasir.data.model.DraftOrderWithItems
import com.anditakaesar.pamankasir.data.model.OrderEntity
import com.anditakaesar.pamankasir.data.model.OrderItemEntity
import com.anditakaesar.pamankasir.ui.components.PamanKasirBackTopBar
import com.anditakaesar.pamankasir.ui.components.PamanKasirFilterChip
import com.anditakaesar.pamankasir.ui.components.PamanKasirLabeledField
import com.anditakaesar.pamankasir.ui.components.categoryThumbStyle
import com.anditakaesar.pamankasir.ui.components.formatRupiah
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryWhite
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PamanKasirTheme
import com.anditakaesar.pamankasir.ui.theme.PrimaryContainerMint
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.SurfaceBackground
import com.anditakaesar.pamankasir.ui.theme.SurfaceVariantLight
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TextMuted
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary

@Composable
fun OrderDetailScreen(
    draftOrder: DraftOrderWithItems?,
    onBackClick: () -> Unit = {},
    onUpdateItemQuantity: (orderItemId: Long, newQuantity: Int) -> Unit = { _, _ -> },
    onClearCart: () -> Unit = {},
    onUpdateMeta: (orderId: Long, type: DbOrderType, customerName: String, note: String) -> Unit = { _, _, _, _ -> },
    onProceedToPaymentClick: () -> Unit = {},
) {
    val order = draftOrder?.order
    val lineItems = draftOrder?.items.orEmpty()

    var selectedOrderType by remember(order?.id, order?.type) {
        mutableStateOf(order?.type ?: DbOrderType.DINE_IN)
    }
    var customerName by remember(order?.id) {
        mutableStateOf(order?.customerName.orEmpty())
    }
    var orderNote by remember(order?.id) {
        mutableStateOf(order?.note.orEmpty())
    }

    val totalCount = draftOrder?.totalItemCount ?: 0
    val subtotal = order?.subtotalIdr ?: 0
    val tax = order?.taxIdr ?: 0
    val total = order?.totalIdr ?: 0

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            PamanKasirBackTopBar(
                title = "Order Detail",
                onBackClick = {
                    if (order != null) {
                        onUpdateMeta(order.id, selectedOrderType, customerName, orderNote)
                    }
                    onBackClick()
                },
                trailingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_delete_outline),
                        contentDescription = "Clear order",
                        tint = TextSecondary,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable {
                                onClearCart()
                                onBackClick()
                            },
                    )
                },
            )
        },
        bottomBar = {
            Surface(color = SurfaceWhite) {
                Column {
                    HorizontalDivider(thickness = 1.dp, color = OutlineBorder)
                    Button(
                        onClick = {
                            if (order != null) {
                                onUpdateMeta(order.id, selectedOrderType, customerName, orderNote)
                            }
                            onProceedToPaymentClick()
                        },
                        enabled = lineItems.isNotEmpty(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryTeal,
                            contentColor = OnPrimaryWhite,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .height(50.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_payments),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Proceed to Payment • ${formatRupiah(total)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DbOrderType.entries.forEach { type ->
                    PamanKasirFilterChip(
                        label = type.label,
                        selected = type == selectedOrderType,
                        onClick = {
                            selectedOrderType = type
                            if (order != null) {
                                onUpdateMeta(order.id, type, customerName, orderNote)
                            }
                        },
                    )
                }
            }

            PamanKasirLabeledField(
                label = "Customer Name (Optional)",
                value = customerName,
                onValueChange = { customerName = it },
                placeholder = "e.g. Alex — used for order callout",
                leadingIconRes = R.drawable.ic_person_outline,
            )

            PamanKasirLabeledField(
                label = "Note (Optional)",
                value = orderNote,
                onValueChange = { orderNote = it },
                placeholder = "e.g. Less ice, extra shot...",
                leadingIconRes = R.drawable.ic_edit_note,
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Order Items ($totalCount)",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "+ Add more",
                        color = PrimaryTeal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onBackClick),
                    )
                }

                lineItems.forEach { item ->
                    OrderLineItemCard(
                        item = item,
                        onIncrement = { onUpdateItemQuantity(item.id, item.quantity + 1) },
                        onDecrement = { onUpdateItemQuantity(item.id, item.quantity - 1) },
                    )
                }
            }

            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, OutlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SummaryLineRow(
                        label = "Subtotal ($totalCount items)",
                        value = formatRupiah(subtotal),
                        valueColor = TextPrimary,
                    )
                    SummaryLineRow(
                        label = "Tax",
                        value = formatRupiah(tax),
                        valueColor = TextSecondary,
                    )
                    HorizontalDivider(thickness = 1.dp, color = OutlineBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Total",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = formatRupiah(total),
                            color = PrimaryTeal,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderLineItemCard(
    item: OrderItemEntity,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    val thumbStyle = categoryThumbStyle(item.categoryName)
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, OutlineBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(thumbStyle.backgroundColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(thumbStyle.iconRes),
                    contentDescription = null,
                    tint = thumbStyle.accentColor,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.menuNameSnapshot,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                if (!item.variantSummary.isNullOrBlank()) {
                    Text(
                        text = item.variantSummary,
                        color = TextMuted,
                        fontSize = 11.sp,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${formatRupiah(item.unitPriceIdr)} each",
                    color = TextSecondary,
                    fontSize = 12.sp,
                )
                Text(
                    text = formatRupiah(item.lineTotalIdr),
                    color = PrimaryTeal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Surface(
                color = SurfaceVariantLight,
                shape = RoundedCornerShape(10.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(SurfaceWhite)
                            .clickable(onClick = onDecrement),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_remove),
                            contentDescription = "Decrease",
                            tint = TextPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = item.quantity.toString(),
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(PrimaryContainerMint)
                            .clickable(onClick = onIncrement),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = "Increase",
                            tint = TextPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryLineRow(
    label: String,
    value: String,
    valueColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 13.sp,
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun OrderDetailScreenPreview() {
    PamanKasirTheme {
        OrderDetailScreen(
            draftOrder = DraftOrderWithItems(
                order = OrderEntity(1, 1, "#ORD-001", DbOrderType.DINE_IN, "Alex", null, 70_000, 0, 70_000, DbOrderStatus.DRAFT, ""),
                items = listOf(
                    OrderItemEntity(1, 1, 1, "Coffee", "Iced Oat Latte", "Regular • Whole Milk", "1,3", 35_000, 2, 70_000),
                ),
            ),
        )
    }
}
