package com.anditakaesar.pamankasir.ui.more

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.model.AdditionalChargeEntity
import com.anditakaesar.pamankasir.data.model.DbChargeType
import com.anditakaesar.pamankasir.ui.components.PamanKasirBackTopBar
import com.anditakaesar.pamankasir.ui.components.PamanKasirFilterChip
import com.anditakaesar.pamankasir.ui.components.PamanKasirFormBottomActions
import com.anditakaesar.pamankasir.ui.components.PamanKasirLabeledField
import com.anditakaesar.pamankasir.ui.theme.ErrorRed
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryWhite
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.SurfaceBackground
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary

@Composable
fun EditChargeScreen(
    existingCharge: AdditionalChargeEntity?,
    defaultSortOrder: Int = 1,
    onBackClick: () -> Unit = {},
    onDeleteClick: (Long) -> Unit = {},
    onSaveClick: (
        chargeId: Long?,
        name: String,
        chargeType: DbChargeType,
        amountValue: Int,
        isActive: Boolean,
        isDefaultApplied: Boolean,
        sortOrder: Int,
    ) -> Unit = { _, _, _, _, _, _, _ -> },
) {
    var name by remember(existingCharge) { mutableStateOf(existingCharge?.name.orEmpty()) }
    var chargeType by remember(existingCharge) {
        mutableStateOf(existingCharge?.chargeType ?: DbChargeType.PERCENTAGE)
    }
    var valueText by remember(existingCharge) {
        val initial = when {
            existingCharge == null -> ""
            existingCharge.chargeType == DbChargeType.FIXED -> existingCharge.amountValue.toString()
            existingCharge.chargeType == DbChargeType.VARIABLE -> {
                if (existingCharge.amountValue > 0) existingCharge.amountValue.toString() else ""
            }
            existingCharge.amountValue % 100 == 0 -> (existingCharge.amountValue / 100).toString()
            else -> (existingCharge.amountValue / 100.0).toString()
        }
        mutableStateOf(initial)
    }
    var isActive by remember(existingCharge) { mutableStateOf(existingCharge?.isActive ?: true) }
    var isDefaultApplied by remember(existingCharge) {
        mutableStateOf(existingCharge?.isDefaultApplied ?: true)
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val parsedAmount = when (chargeType) {
        DbChargeType.FIXED -> valueText.filter { it.isDigit() }.toIntOrNull()
        DbChargeType.PERCENTAGE -> valueText.toDoubleOrNull()?.let { (it * 100).toInt() }
        DbChargeType.VARIABLE -> valueText.filter { it.isDigit() }.toIntOrNull() ?: 0
    }
    val canSave = name.isNotBlank() && parsedAmount != null && parsedAmount >= 0

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            PamanKasirBackTopBar(
                title = if (existingCharge == null) "Add Charge" else "Edit Charge",
                onBackClick = onBackClick,
                trailingContent = if (existingCharge != null) {
                    {
                        Icon(
                            painter = painterResource(R.drawable.ic_delete_outline),
                            contentDescription = "Delete charge",
                            tint = ErrorRed,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { showDeleteConfirm = true },
                        )
                    }
                } else null,
            )
        },
        bottomBar = {
            PamanKasirFormBottomActions(
                saveLabel = "Save Charge",
                onCancelClick = onBackClick,
                onSaveClick = {
                    val amount = parsedAmount
                    if (name.isNotBlank() && amount != null && amount >= 0) {
                        onSaveClick(
                            existingCharge?.id,
                            name.trim(),
                            chargeType,
                            amount,
                            isActive,
                            isDefaultApplied,
                            existingCharge?.sortOrder ?: defaultSortOrder,
                        )
                    }
                },
            )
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PamanKasirLabeledField(
                label = "Charge Name",
                value = name,
                onValueChange = { name = it },
                placeholder = "e.g. Tax (PB1), Service Charge",
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Pricing Type",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PamanKasirFilterChip(
                        label = "Percentage (%)",
                        selected = chargeType == DbChargeType.PERCENTAGE,
                        onClick = {
                            if (chargeType != DbChargeType.PERCENTAGE) {
                                chargeType = DbChargeType.PERCENTAGE
                                valueText = ""
                            }
                        },
                    )
                    PamanKasirFilterChip(
                        label = "Fixed Amount (Rp)",
                        selected = chargeType == DbChargeType.FIXED,
                        onClick = {
                            if (chargeType != DbChargeType.FIXED) {
                                chargeType = DbChargeType.FIXED
                                valueText = ""
                            }
                        },
                    )
                    PamanKasirFilterChip(
                        label = "Open Amount (Rp)",
                        selected = chargeType == DbChargeType.VARIABLE,
                        onClick = {
                            if (chargeType != DbChargeType.VARIABLE) {
                                chargeType = DbChargeType.VARIABLE
                                valueText = ""
                                if (existingCharge == null) {
                                    isDefaultApplied = false
                                }
                            }
                        },
                    )
                }
            }

            PamanKasirLabeledField(
                label = when (chargeType) {
                    DbChargeType.PERCENTAGE -> "Percentage (% of item subtotal)"
                    DbChargeType.FIXED -> "Fixed Amount (IDR)"
                    DbChargeType.VARIABLE -> "Default Amount (optional, IDR)"
                },
                value = valueText,
                onValueChange = { input ->
                    valueText = if (chargeType == DbChargeType.PERCENTAGE) {
                        input.filter { it.isDigit() || it == '.' }
                    } else {
                        input.filter { it.isDigit() }
                    }
                },
                placeholder = when (chargeType) {
                    DbChargeType.PERCENTAGE -> "e.g. 10"
                    DbChargeType.FIXED -> "e.g. 2000"
                    DbChargeType.VARIABLE -> "Leave blank to enter per order"
                },
                prefix = if (chargeType == DbChargeType.PERCENTAGE) "%" else "Rp",
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (chargeType == DbChargeType.PERCENTAGE) KeyboardType.Decimal else KeyboardType.Number,
                ),
            )

            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, OutlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Apply automatically",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Include by default on new orders",
                                color = TextSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        Spacer(modifier = Modifier.size(8.dp))
                        Switch(
                            checked = isDefaultApplied,
                            onCheckedChange = { isDefaultApplied = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = PrimaryTeal),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Active",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Available to toggle on Order Detail",
                                color = TextSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        Spacer(modifier = Modifier.size(8.dp))
                        Switch(
                            checked = isActive,
                            onCheckedChange = { isActive = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = PrimaryTeal),
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && existingCharge != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Delete \"${existingCharge.name}\"?",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = "Past completed orders will keep their recorded snapshot.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteClick(existingCharge.id)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorRed,
                        contentColor = OnPrimaryWhite,
                    ),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
        )
    }
}
