package com.anditakaesar.pamankasir.ui.sales

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.model.DraftOrderWithItems
import com.anditakaesar.pamankasir.data.model.OrderItemEntity
import com.anditakaesar.pamankasir.ui.components.categoryThumbStyle
import com.anditakaesar.pamankasir.ui.components.formatRupiah
import com.anditakaesar.pamankasir.ui.theme.ErrorRed
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryWhite
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.SurfaceBackground
import com.anditakaesar.pamankasir.ui.theme.SurfaceVariantLight
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartListBottomSheet(
    draftOrder: DraftOrderWithItems?,
    onDismiss: () -> Unit,
    onUpdateItemQuantity: (Long, Int) -> Unit,
    onClearCart: () -> Unit,
    onOrderDetailClick: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        CartListSheetContent(
            draftOrder = draftOrder,
            onDismiss = onDismiss,
            onUpdateItemQuantity = onUpdateItemQuantity,
            onClearCart = onClearCart,
            onOrderDetailClick = onOrderDetailClick,
        )
    }
}

@Composable
fun CartListSheetContent(
    draftOrder: DraftOrderWithItems?,
    onDismiss: () -> Unit,
    onUpdateItemQuantity: (Long, Int) -> Unit,
    onClearCart: () -> Unit,
    onOrderDetailClick: () -> Unit,
) {
    val items = draftOrder?.items.orEmpty()
    val totalItemCount = draftOrder?.totalItemCount ?: 0
    val totalPrice = draftOrder?.order?.totalIdr ?: 0
    val itemCountLabel = if (totalItemCount == 1) {
        stringResource(R.string.label_one_item)
    } else {
        stringResource(R.string.label_many_items, totalItemCount)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.cart_current_order),
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (totalItemCount > 0) {
                        stringResource(R.string.cart_summary_with_total, itemCountLabel, formatRupiah(totalPrice))
                    } else {
                        stringResource(R.string.cart_no_items_added)
                    },
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (items.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.action_clear),
                        color = ErrorRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onClearCart()
                                onDismiss()
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.action_close),
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(thickness = 1.dp, color = OutlineBorder)
        Spacer(modifier = Modifier.height(14.dp))

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.cart_empty_message),
                    color = TextSecondary,
                    fontSize = 13.sp,
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items.forEach { item ->
                    CartSheetItemRow(
                        item = item,
                        onDecrement = { onUpdateItemQuantity(item.id, item.quantity - 1) },
                        onIncrement = { onUpdateItemQuantity(item.id, item.quantity + 1) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    onDismiss()
                    onOrderDetailClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryTeal,
                    contentColor = OnPrimaryWhite,
                ),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.sales_order_detail_button, totalItemCount),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatRupiah(totalPrice),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_forward),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartSheetItemRow(
    item: OrderItemEntity,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    val thumbStyle = categoryThumbStyle(item.categoryName)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceBackground,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, OutlineBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(thumbStyle.backgroundColor, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(thumbStyle.iconRes),
                    contentDescription = null,
                    tint = thumbStyle.accentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.menuNameSnapshot,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!item.variantSummary.isNullOrBlank()) {
                    Text(
                        text = item.variantSummary,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!item.note.isNullOrBlank()) {
                    Text(
                        text = stringResource(R.string.cart_item_note, item.note),
                        color = TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatRupiah(item.lineTotalIdr),
                    color = PrimaryTeal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, OutlineBorder),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(SurfaceVariantLight)
                            .clickable(onClick = onDecrement),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_remove),
                            contentDescription = stringResource(R.string.action_decrease_quantity),
                            tint = TextPrimary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Text(
                        text = item.quantity.toString(),
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(PrimaryTeal)
                            .clickable(onClick = onIncrement),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = stringResource(R.string.action_increase_quantity),
                            tint = OnPrimaryWhite,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}
