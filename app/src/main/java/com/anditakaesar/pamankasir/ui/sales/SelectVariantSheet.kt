package com.anditakaesar.pamankasir.ui.sales

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.model.MenuWithVariants
import com.anditakaesar.pamankasir.data.model.VariantGroupWithOptions
import com.anditakaesar.pamankasir.data.model.VariantOptionEntity
import com.anditakaesar.pamankasir.ui.components.LocalMenuImage
import com.anditakaesar.pamankasir.ui.components.PamanKasirFilterChip
import com.anditakaesar.pamankasir.ui.components.PamanKasirLabeledField
import com.anditakaesar.pamankasir.ui.components.categoryThumbStyle
import com.anditakaesar.pamankasir.ui.components.formatRupiah
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryWhite
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PamanKasirTheme
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.SurfaceVariantLight
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectVariantBottomSheet(
    menu: MenuWithVariants,
    onDismiss: () -> Unit,
    onConfirmAdd: (selectedOptions: List<Pair<String, VariantOptionEntity>>, quantity: Int, note: String?) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        SelectVariantSheetContent(
            menu = menu,
            onDismiss = onDismiss,
            onConfirmAdd = onConfirmAdd,
        )
    }
}

@Composable
fun SelectVariantSheetContent(
    menu: MenuWithVariants,
    onDismiss: () -> Unit,
    onConfirmAdd: (selectedOptions: List<Pair<String, VariantOptionEntity>>, quantity: Int, note: String?) -> Unit,
) {
    val thumbStyle = categoryThumbStyle(menu.categoryName)
    val selectedByGroup = remember(menu.id) {
        mutableStateMapOf<Long, List<VariantOptionEntity>>()
    }
    var quantity by remember(menu.id) { mutableIntStateOf(1) }

    val selectedPairs = menu.variantGroups.flatMap { group ->
        selectedByGroup[group.id].orEmpty().map { option -> group.name to option }
    }
    val isSelectionValid = menu.variantGroups.all { group ->
        val count = selectedByGroup[group.id].orEmpty().size
        count >= group.minSelect && (group.maxSelect == null || count <= group.maxSelect)
    }
    val unitPrice = menu.priceIdr + selectedPairs.sumOf { it.second.additionalPriceIdr }
    val totalPrice = unitPrice * quantity

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(thumbStyle.backgroundColor),
                    contentAlignment = Alignment.Center,
                ) {
                    LocalMenuImage(
                        imagePath = menu.imageUri,
                        contentDescription = menu.name,
                        modifier = Modifier.matchParentSize(),
                    ) {
                        Icon(
                            painter = painterResource(thumbStyle.iconRes),
                            contentDescription = null,
                            tint = thumbStyle.accentColor,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = menu.name,
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Base price: ${formatRupiah(menu.priceIdr)}",
                        color = TextSecondary,
                        fontSize = 12.sp,
                    )
                }
            }
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = "Close",
                tint = TextSecondary,
                modifier = Modifier
                    .size(24.dp)
                    .clickable(onClick = onDismiss),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(thickness = 1.dp, color = OutlineBorder)
        Spacer(modifier = Modifier.height(14.dp))

        menu.variantGroups.forEachIndexed { index, group ->
            if (index > 0) Spacer(modifier = Modifier.height(12.dp))
            VariantChoiceGroup(
                group = group,
                selectedOptions = selectedByGroup[group.id].orEmpty(),
                onToggleOption = { option ->
                    val current = selectedByGroup[group.id].orEmpty()
                    val isSelected = current.any { it.id == option.id }
                    val updated = if (group.maxSelect == 1) {
                        if (isSelected) {
                            if (group.minSelect == 0) emptyList() else current
                        } else {
                            listOf(option)
                        }
                    } else {
                        if (isSelected) {
                            current.filterNot { it.id == option.id }
                        } else if (group.maxSelect == null || current.size < group.maxSelect) {
                            current + option
                        } else {
                            current
                        }
                    }
                    selectedByGroup[group.id] = updated
                },
            )
        }

        var itemNote by remember(menu.id) { mutableStateOf("") }
        Spacer(modifier = Modifier.height(14.dp))
        PamanKasirLabeledField(
            label = "Item Note (optional)",
            value = itemNote,
            onValueChange = { itemNote = it },
            placeholder = "e.g. Less ice, extra hot...",
            leadingIconRes = R.drawable.ic_edit_note,
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = SurfaceVariantLight,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_remove),
                        contentDescription = "Decrease quantity",
                        tint = TextPrimary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { if (quantity > 1) quantity-- },
                    )
                    Text(
                        text = quantity.toString(),
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = "Increase quantity",
                        tint = TextPrimary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { quantity++ },
                    )
                }
            }

            Button(
                onClick = { onConfirmAdd(selectedPairs, quantity, itemNote.trim().takeIf { it.isNotEmpty() }) },
                enabled = isSelectionValid,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryTeal,
                    contentColor = OnPrimaryWhite,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
            ) {
                Text(
                    text = "Add • ${formatRupiah(totalPrice)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun VariantChoiceGroup(
    group: VariantGroupWithOptions,
    selectedOptions: List<VariantOptionEntity>,
    onToggleOption: (VariantOptionEntity) -> Unit,
) {
    val selectedIds = selectedOptions.map { it.id }.toSet()
    val headerLabel = buildGroupHeaderLabel(group, selectedOptions.size)
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = headerLabel,
            color = TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            group.options.forEach { option ->
                val label = if (option.additionalPriceIdr > 0) {
                    "${option.name} (+${formatRupiah(option.additionalPriceIdr)})"
                } else {
                    option.name
                }
                PamanKasirFilterChip(
                    label = label,
                    selected = option.id in selectedIds,
                    onClick = { onToggleOption(option) },
                )
            }
        }
    }
}

private fun buildGroupHeaderLabel(group: VariantGroupWithOptions, selectedCount: Int): String {
    val suffix = when {
        group.minSelect == 0 && group.maxSelect == 1 -> "Optional"
        group.minSelect == 1 && group.maxSelect == 1 -> "Required"
        group.minSelect == 0 && group.maxSelect == null -> "Optional • Multiple"
        group.minSelect > 0 && group.maxSelect == null -> "Min ${group.minSelect} ($selectedCount selected)"
        group.maxSelect != null && group.minSelect == group.maxSelect ->
            "Pick ${group.minSelect} ($selectedCount/${group.minSelect})"
        group.maxSelect != null && group.minSelect == 0 ->
            "Up to ${group.maxSelect} ($selectedCount/${group.maxSelect})"
        else -> "Pick ${group.minSelect}–${group.maxSelect} ($selectedCount/${group.maxSelect})"
    }
    return "${group.name} • $suffix"
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun SelectVariantSheetContentPreview() {
    PamanKasirTheme {
        Surface(color = SurfaceWhite) {
            SelectVariantSheetContent(
                menu = MenuWithVariants(
                    id = 1,
                    storeId = 1,
                    categoryId = 1,
                    categoryName = "Coffee",
                    name = "Iced Oat Latte",
                    priceIdr = 35_000,
                    imageUri = null,
                    isActive = true,
                    variantGroups = listOf(
                        VariantGroupWithOptions(
                            id = 1,
                            storeId = 1,
                            name = "Cup Size",
                            minSelect = 1,
                            maxSelect = 1,
                            options = listOf(
                                VariantOptionEntity(1, 1, "Regular", 0, 1),
                                VariantOptionEntity(2, 1, "Large", 6_000, 2),
                            ),
                        ),
                    ),
                ),
                onDismiss = {},
                onConfirmAdd = { _, _, _ -> },
            )
        }
    }
}
