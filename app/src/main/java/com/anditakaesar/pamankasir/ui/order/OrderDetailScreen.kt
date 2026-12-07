package com.anditakaesar.pamankasir.ui.order

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.model.AdditionalChargeEntity
import com.anditakaesar.pamankasir.data.model.DbChargeType
import com.anditakaesar.pamankasir.data.model.DbOrderStatus
import com.anditakaesar.pamankasir.data.model.DbOrderType
import com.anditakaesar.pamankasir.data.model.DraftOrderWithItems
import com.anditakaesar.pamankasir.data.model.OrderEntity
import com.anditakaesar.pamankasir.data.model.OrderItemEntity
import com.anditakaesar.pamankasir.data.model.StoreEntity
import com.anditakaesar.pamankasir.data.printer.toReceiptData
import com.anditakaesar.pamankasir.ui.components.PamanKasirBackTopBar
import com.anditakaesar.pamankasir.ui.components.PamanKasirFilterChip
import com.anditakaesar.pamankasir.ui.components.PamanKasirLabeledField
import com.anditakaesar.pamankasir.ui.components.categoryThumbStyle
import com.anditakaesar.pamankasir.ui.components.formatRupiah
import com.anditakaesar.pamankasir.ui.components.rememberWhatsAppShareAction
import com.anditakaesar.pamankasir.ui.theme.ErrorRed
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
    store: StoreEntity? = null,
    additionalCharges: List<AdditionalChargeEntity> = emptyList(),
    onBackClick: () -> Unit = {},
    onUpdateItemQuantity: (orderItemId: Long, newQuantity: Int) -> Unit = { _, _ -> },
    onClearCart: () -> Unit = {},
    onUpdateMeta: (orderId: Long, type: DbOrderType, customerName: String, note: String, discountIdr: Int) -> Unit = { _, _, _, _, _ -> },
    onToggleOrderCharge: (orderId: Long, charge: AdditionalChargeEntity, enabled: Boolean, customAmountIdr: Int?) -> Unit = { _, _, _, _ -> },
    onProceedToPaymentClick: () -> Unit = {},
) {
    val shareViaWhatsApp = rememberWhatsAppShareAction()
    val order = draftOrder?.order
    val lineItems = draftOrder?.items.orEmpty()
    val appliedCharges = draftOrder?.charges.orEmpty()
    var editingVariableCharge by remember { mutableStateOf<AdditionalChargeEntity?>(null) }
    var variableAmountInput by remember { mutableStateOf("") }

    var selectedOrderType by remember(order?.id, order?.type) {
        mutableStateOf(order?.type ?: DbOrderType.DINE_IN)
    }
    var customerName by remember(order?.id) {
        mutableStateOf(order?.customerName.orEmpty())
    }
    var orderNote by remember(order?.id) {
        mutableStateOf(order?.note.orEmpty())
    }
    var discountInput by remember(order?.id, order?.discountIdr) {
        mutableStateOf(if ((order?.discountIdr ?: 0) > 0) order!!.discountIdr.toString() else "")
    }

    val totalCount = draftOrder?.totalItemCount ?: 0
    val subtotal = order?.subtotalIdr ?: 0
    val liveDiscount = discountInput.filter { it.isDigit() }.toIntOrNull() ?: 0
    val tax = order?.taxIdr ?: 0
    val context = LocalContext.current
    val chargesTotal = appliedCharges.sumOf { it.computedAmountIdr }
    val total = (subtotal - liveDiscount).coerceAtLeast(0) + tax + chargesTotal

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            PamanKasirBackTopBar(
                title = stringResource(R.string.order_detail_title),
                onBackClick = {
                    if (order != null) {
                        onUpdateMeta(order.id, selectedOrderType, customerName, orderNote, liveDiscount)
                    }
                    onBackClick()
                },
                trailingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_delete_outline),
                        contentDescription = stringResource(R.string.order_detail_clear_order),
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (draftOrder != null && order != null) {
                                    onUpdateMeta(order.id, selectedOrderType, customerName, orderNote, liveDiscount)
                                    val liveDraft = draftOrder.copy(
                                        order = order.copy(
                                            type = selectedOrderType,
                                            customerName = customerName.trim().takeIf { it.isNotEmpty() },
                                            note = orderNote.trim().takeIf { it.isNotEmpty() },
                                            discountIdr = liveDiscount,
                                            totalIdr = total,
                                        ),
                                    )
                                    shareViaWhatsApp(
                                        liveDraft.toReceiptData(
                                            store,
                                            statusLabel = context.getString(R.string.order_status_unsettled),
                                        ),
                                    )
                                }
                            },
                            enabled = lineItems.isNotEmpty(),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, OutlineBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryTeal),
                            modifier = Modifier.height(50.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_share),
                                contentDescription = stringResource(R.string.order_detail_share_whatsapp_cd),
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.order_detail_whatsapp),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Button(
                            onClick = {
                                if (order != null) {
                                    onUpdateMeta(order.id, selectedOrderType, customerName, orderNote, liveDiscount)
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
                                .weight(1f)
                                .height(50.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_payments),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.order_detail_pay_button, formatRupiah(total)),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .consumeWindowInsets(contentPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DbOrderType.entries.forEach { type ->
                    PamanKasirFilterChip(
                        label = stringResource(type.labelRes),
                        selected = type == selectedOrderType,
                        onClick = {
                            selectedOrderType = type
                            if (order != null) {
                                onUpdateMeta(order.id, type, customerName, orderNote, liveDiscount)
                            }
                        },
                    )
                }
            }

            PamanKasirLabeledField(
                label = stringResource(R.string.order_detail_customer_label),
                value = customerName,
                onValueChange = { customerName = it },
                placeholder = stringResource(R.string.order_detail_customer_placeholder),
                leadingIconRes = R.drawable.ic_person_outline,
            )

            PamanKasirLabeledField(
                label = stringResource(R.string.order_detail_note_label),
                value = orderNote,
                onValueChange = { orderNote = it },
                placeholder = stringResource(R.string.order_detail_note_placeholder),
                leadingIconRes = R.drawable.ic_edit_note,
            )

            PamanKasirLabeledField(
                label = stringResource(R.string.order_detail_discount_label),
                value = discountInput,
                onValueChange = { input -> discountInput = input.filter { it.isDigit() } },
                placeholder = "0",
                prefix = stringResource(R.string.label_currency_rp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )

            val activeCharges = remember(additionalCharges) { additionalCharges.filter { it.isActive } }
            if (activeCharges.isNotEmpty() && order != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.order_detail_additional_charges),
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        activeCharges.forEach { charge ->
                            val applied = appliedCharges.firstOrNull { it.chargeId == charge.id }
                            val isApplied = applied != null
                            val rateHint = when (charge.chargeType) {
                                DbChargeType.FIXED -> formatRupiah(charge.amountValue)
                                DbChargeType.PERCENTAGE -> {
                                    val pct = charge.amountValue / 100.0
                                    if (charge.amountValue % 100 == 0) "${pct.toInt()}%" else "$pct%"
                                }
                                DbChargeType.VARIABLE -> if (applied != null) {
                                    formatRupiah(applied.computedAmountIdr)
                                } else {
                                    stringResource(R.string.order_detail_enter_rp)
                                }
                            }
                            PamanKasirFilterChip(
                                label = "${charge.name} ($rateHint)",
                                selected = isApplied,
                                onClick = {
                                    if (charge.chargeType == DbChargeType.VARIABLE) {
                                        variableAmountInput = when {
                                            applied != null -> applied.amountValueSnapshot.toString()
                                            charge.amountValue > 0 -> charge.amountValue.toString()
                                            else -> ""
                                        }
                                        editingVariableCharge = charge
                                    } else {
                                        onToggleOrderCharge(order.id, charge, !isApplied, null)
                                    }
                                },
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.order_detail_order_items, totalCount),
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(R.string.order_detail_add_more),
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
                        label = stringResource(R.string.order_detail_subtotal_items, totalCount),
                        value = formatRupiah(subtotal),
                        valueColor = TextPrimary,
                    )
                    if (liveDiscount > 0) {
                        SummaryLineRow(
                            label = stringResource(R.string.order_detail_discount),
                            value = "-${formatRupiah(liveDiscount)}",
                            valueColor = ErrorRed,
                        )
                    }
                    appliedCharges.forEach { charge ->
                        val label = when (charge.chargeTypeSnapshot) {
                            DbChargeType.FIXED, DbChargeType.VARIABLE -> charge.nameSnapshot
                            DbChargeType.PERCENTAGE -> {
                                val pct = charge.amountValueSnapshot / 100.0
                                val pctText = if (charge.amountValueSnapshot % 100 == 0) "${pct.toInt()}%" else "$pct%"
                                "${charge.nameSnapshot} ($pctText)"
                            }
                        }
                        SummaryLineRow(
                            label = label,
                            value = formatRupiah(charge.computedAmountIdr),
                            valueColor = TextSecondary,
                        )
                    }
                    if (tax > 0) {
                        SummaryLineRow(
                            label = stringResource(R.string.order_detail_tax),
                            value = formatRupiah(tax),
                            valueColor = TextSecondary,
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = OutlineBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.order_detail_total),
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

    val targetVariableCharge = editingVariableCharge
    if (targetVariableCharge != null && order != null) {
        val existingApplied = appliedCharges.firstOrNull { it.chargeId == targetVariableCharge.id }
        val parsedAmount = variableAmountInput.filter { it.isDigit() }.toIntOrNull()
        AlertDialog(
            onDismissRequest = { editingVariableCharge = null },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = targetVariableCharge.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                PamanKasirLabeledField(
                    label = stringResource(R.string.order_detail_charge_amount_label),
                    value = variableAmountInput,
                    onValueChange = { input -> variableAmountInput = input.filter { it.isDigit() } },
                    placeholder = stringResource(R.string.order_detail_charge_amount_placeholder),
                    prefix = stringResource(R.string.label_currency_rp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (parsedAmount != null) {
                            onToggleOrderCharge(order.id, targetVariableCharge, true, parsedAmount)
                            editingVariableCharge = null
                        }
                    },
                    enabled = parsedAmount != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryTeal,
                        contentColor = OnPrimaryWhite,
                    ),
                ) {
                    Text(
                        stringResource(
                            if (existingApplied != null) R.string.action_update else R.string.action_apply,
                        ),
                    )
                }
            },
            dismissButton = {
                if (existingApplied != null) {
                    TextButton(
                        onClick = {
                            onToggleOrderCharge(order.id, targetVariableCharge, false, null)
                            editingVariableCharge = null
                        },
                    ) {
                        Text(stringResource(R.string.action_remove), color = ErrorRed)
                    }
                } else {
                    TextButton(onClick = { editingVariableCharge = null }) {
                        Text(stringResource(R.string.action_cancel), color = TextSecondary)
                    }
                }
            },
        )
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
                if (!item.note.isNullOrBlank()) {
                    Text(
                        text = stringResource(R.string.cart_item_note, item.note),
                        color = TextMuted,
                        fontSize = 11.sp,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.order_detail_unit_price_each, formatRupiah(item.unitPriceIdr)),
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
                            contentDescription = stringResource(R.string.action_decrease),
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
                            contentDescription = stringResource(R.string.action_increase),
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
