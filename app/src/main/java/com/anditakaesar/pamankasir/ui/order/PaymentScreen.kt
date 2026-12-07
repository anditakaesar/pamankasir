package com.anditakaesar.pamankasir.ui.order

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.model.DbOrderStatus
import com.anditakaesar.pamankasir.data.model.DbOrderType
import com.anditakaesar.pamankasir.data.model.DbPaymentMethod
import com.anditakaesar.pamankasir.data.model.DraftOrderWithItems
import com.anditakaesar.pamankasir.data.model.OrderEntity
import com.anditakaesar.pamankasir.data.model.StoreEntity
import com.anditakaesar.pamankasir.data.printer.ReceiptData
import com.anditakaesar.pamankasir.data.printer.toReceiptData
import com.anditakaesar.pamankasir.ui.components.PamanKasirBackTopBar
import com.anditakaesar.pamankasir.ui.components.PamanKasirFilterChip
import com.anditakaesar.pamankasir.ui.components.PamanKasirLabeledField
import com.anditakaesar.pamankasir.ui.components.PrintPreviewDialog
import com.anditakaesar.pamankasir.ui.components.formatRupiah
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryContainerTeal
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryWhite
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PamanKasirTheme
import com.anditakaesar.pamankasir.ui.theme.PrimaryContainerMint
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.StatusGreen
import com.anditakaesar.pamankasir.ui.theme.SurfaceBackground
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary

@Composable
fun PaymentScreen(
    draftOrder: DraftOrderWithItems?,
    store: StoreEntity? = null,
    onBackClick: () -> Unit = {},
    onPrintReceipt: suspend (ReceiptData) -> Result<Unit> = { Result.success(Unit) },
    onConfirmPaymentClick: (method: DbPaymentMethod, cashReceivedIdr: Int?) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val order = draftOrder?.order
    val totalDue = order?.totalIdr ?: 0
    val customerLabel = order?.customerName?.takeIf { it.isNotBlank() } ?: stringResource(R.string.payment_walk_in)
    val orderTypeLabel = stringResource((order?.type ?: DbOrderType.DINE_IN).labelRes)

    var selectedMethod by remember { mutableStateOf(DbPaymentMethod.CASH) }
    var cashInput by remember(totalDue) {
        val suggested = when {
            totalDue <= 100_000 -> 100_000
            totalDue <= 150_000 -> 150_000
            else -> totalDue
        }
        mutableStateOf(suggested.toString())
    }
    val exactLabel = stringResource(R.string.payment_exact)
    val quickOptions = remember(totalDue, exactLabel) {
        listOf(
            exactLabel to totalDue,
            "Rp 150.000" to 150_000,
            "Rp 200.000" to 200_000,
        )
    }

    val cashReceived = cashInput.filter { it.isDigit() }.toIntOrNull() ?: 0
    val changeDue = (cashReceived - totalDue).coerceAtLeast(0)
    val canConfirm = totalDue > 0 && (selectedMethod != DbPaymentMethod.CASH || cashReceived >= totalDue)
    val canPreview = draftOrder != null && draftOrder.items.isNotEmpty()
    var previewReceipt by remember { mutableStateOf<ReceiptData?>(null) }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            PamanKasirBackTopBar(
                title = stringResource(R.string.payment_title),
                onBackClick = onBackClick,
            )
        },
        bottomBar = {
            Surface(color = SurfaceWhite) {
                Column {
                    HorizontalDivider(thickness = 1.dp, color = OutlineBorder)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (draftOrder != null) {
                                    previewReceipt = draftOrder.toReceiptData(
                                        store = store,
                                        statusLabel = context.getString(R.string.order_status_unsettled),
                                    )
                                }
                            },
                            enabled = canPreview,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, OutlineBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = PrimaryTeal,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_print),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.payment_print_preview),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Button(
                            onClick = {
                                onConfirmPaymentClick(
                                    selectedMethod,
                                    if (selectedMethod == DbPaymentMethod.CASH) cashReceived else null,
                                )
                            },
                            enabled = canConfirm,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryTeal,
                                contentColor = OnPrimaryWhite,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_check_circle),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.payment_confirm_button, formatRupiah(totalDue)),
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Surface(
                color = PrimaryContainerMint,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.payment_total_due_header, customerLabel, orderTypeLabel),
                        color = OnPrimaryContainerTeal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = formatRupiah(totalDue),
                        color = OnPrimaryContainerTeal,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.payment_method_title),
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DbPaymentMethod.entries.forEach { method ->
                        val selected = method == selectedMethod
                        val methodLabel = stringResource(method.labelRes)
                        Surface(
                            color = if (selected) PrimaryContainerMint else SurfaceWhite,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) PrimaryTeal else OutlineBorder,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(72.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedMethod = method },
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    painter = painterResource(paymentMethodIcon(method)),
                                    contentDescription = methodLabel,
                                    tint = if (selected) OnPrimaryContainerTeal else TextPrimary,
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = methodLabel,
                                    color = if (selected) OnPrimaryContainerTeal else TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            if (selectedMethod == DbPaymentMethod.CASH) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.payment_quick_cash),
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
                        quickOptions.forEach { (label, amount) ->
                            PamanKasirFilterChip(
                                label = label,
                                selected = cashReceived == amount,
                                onClick = { cashInput = amount.toString() },
                            )
                        }
                    }
                    PamanKasirLabeledField(
                        label = stringResource(R.string.payment_cash_received),
                        value = cashInput,
                        onValueChange = { newValue ->
                            cashInput = newValue.filter { it.isDigit() }
                        },
                        prefix = stringResource(R.string.label_currency_rp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }

                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OutlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.payment_change_due),
                            color = TextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = formatRupiah(changeDue),
                            color = StatusGreen,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }

    previewReceipt?.let { receipt ->
        PrintPreviewDialog(
            receipt = receipt,
            onDismiss = { previewReceipt = null },
            onPrintReceipt = onPrintReceipt,
        )
    }
}

@DrawableRes
private fun paymentMethodIcon(method: DbPaymentMethod): Int = when (method) {
    DbPaymentMethod.CASH -> R.drawable.ic_payments
    DbPaymentMethod.QRIS -> R.drawable.ic_qr_code_2
    DbPaymentMethod.CARD -> R.drawable.ic_credit_card
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun PaymentScreenPreview() {
    PamanKasirTheme {
        PaymentScreen(
            draftOrder = DraftOrderWithItems(
                order = OrderEntity(1, 1, "#ORD-001", DbOrderType.DINE_IN, "Alex", null, 102_000, 0, 102_000, DbOrderStatus.DRAFT, ""),
                items = emptyList(),
            ),
        )
    }
}
