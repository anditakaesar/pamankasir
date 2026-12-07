package com.anditakaesar.pamankasir.ui.more

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.printer.BluetoothPrinterManager
import com.anditakaesar.pamankasir.data.printer.PairedPrinterDevice
import com.anditakaesar.pamankasir.data.printer.ReceiptData
import com.anditakaesar.pamankasir.data.printer.ReceiptLineItem
import com.anditakaesar.pamankasir.ui.components.PamanKasirBackTopBar
import com.anditakaesar.pamankasir.ui.theme.ChipOutlineBorder
import com.anditakaesar.pamankasir.ui.theme.ErrorRed
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryContainerTeal
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryWhite
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PrimaryContainerMint
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.StatusGreen
import com.anditakaesar.pamankasir.ui.theme.SurfaceBackground
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TextMuted
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun PrinterSettingsScreen(
    storeName: String,
    printerManager: BluetoothPrinterManager,
    onBackClick: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    var hasPermission by remember { mutableStateOf(printerManager.hasBluetoothPermission()) }
    val context = LocalContext.current
    var savedPrinter by remember { mutableStateOf(printerManager.getSavedPrinter()) }
    var pairedDevices by remember { mutableStateOf<List<PairedPrinterDevice>>(emptyList()) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }
    var isPrinting by remember { mutableStateOf(false) }

    fun refreshDevices() {
        printerManager.getPairedDevices()
            .onSuccess { devices ->
                pairedDevices = devices
                if (devices.isEmpty()) {
                    statusMessage = context.getString(R.string.printer_no_paired_devices)
                    isErrorStatus = false
                } else {
                    statusMessage = null
                }
            }
            .onFailure { err ->
                pairedDevices = emptyList()
                statusMessage = err.message
                isErrorStatus = true
            }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        if (granted) {
            refreshDevices()
        } else {
            statusMessage = context.getString(R.string.printer_permission_required)
            isErrorStatus = true
        }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            refreshDevices()
        }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            PamanKasirBackTopBar(
                title = stringResource(R.string.printer_title),
                onBackClick = onBackClick,
                trailingContent = {
                    Text(
                        text = stringResource(R.string.printer_refresh_cd),
                        color = PrimaryTeal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable {
                            if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                permissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                            } else {
                                refreshDevices()
                            }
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
                    ) {
                        if (savedPrinter != null) {
                            OutlinedButton(
                                onClick = {
                                    printerManager.clearSavedPrinter()
                                    savedPrinter = null
                                    statusMessage = context.getString(R.string.printer_cleared)
                                    isErrorStatus = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ChipOutlineBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = SurfaceWhite,
                                    contentColor = ErrorRed,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Text(
                                    stringResource(R.string.printer_disconnect),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }

                        Button(
                            onClick = {
                                isPrinting = true
                                statusMessage = context.getString(R.string.printer_sending_test)
                                isErrorStatus = false
                                scope.launch {
                                    val testReceipt = ReceiptData(
                                        storeName = storeName,
                                        orderDate = "2026-12-06 06:50",
                                        orderNumber = "#TEST-001",
                                        customerName = context.getString(R.string.printer_test_customer),
                                        note = context.getString(R.string.printer_test_note),
                                        items = listOf(
                                            ReceiptLineItem("Iced Oat Latte", 2, 70_000, "Regular, Oat Milk"),
                                            ReceiptLineItem("Matcha Latte", 1, 32_000, "Less Sugar"),
                                        ),
                                        grandTotalIdr = 102_000,
                                    )
                                    printerManager.printReceipt(testReceipt)
                                        .onSuccess {
                                            statusMessage = context.getString(R.string.printer_test_success)
                                            isErrorStatus = false
                                        }
                                        .onFailure { err ->
                                            statusMessage = err.message ?: context.getString(R.string.printer_failed)
                                            isErrorStatus = true
                                        }
                                    isPrinting = false
                                }
                            },
                            enabled = savedPrinter != null && !isPrinting,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryTeal,
                                contentColor = OnPrimaryWhite,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_print),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (isPrinting) R.string.printer_printing else R.string.printer_test_print,
                                ),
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                color = PrimaryContainerMint,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (savedPrinter != null) {
                            stringResource(R.string.printer_selected_name, savedPrinter!!.name)
                        } else {
                            stringResource(R.string.printer_none_selected)
                        },
                        color = OnPrimaryContainerTeal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = savedPrinter?.address
                            ?: stringResource(R.string.printer_pair_hint),
                        color = OnPrimaryContainerTeal,
                        fontSize = 12.sp,
                    )
                }
            }

            if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryTeal,
                        contentColor = OnPrimaryWhite,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        stringResource(R.string.printer_grant_permission),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            statusMessage?.let { msg ->
                Text(
                    text = msg,
                    color = if (isErrorStatus) ErrorRed else StatusGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            Text(
                text = stringResource(R.string.printer_paired_devices_title),
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(pairedDevices, key = { it.address }) { device ->
                    val isSelected = savedPrinter?.address == device.address
                    Surface(
                        color = if (isSelected) PrimaryContainerMint else SurfaceWhite,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) PrimaryTeal else OutlineBorder,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                printerManager.savePrinter(device)
                                savedPrinter = device
                                statusMessage = context.getString(R.string.printer_saved_default, device.name)
                                isErrorStatus = false
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_print),
                                    contentDescription = null,
                                    tint = if (isSelected) OnPrimaryContainerTeal else TextPrimary,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = device.name,
                                        color = TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = device.address,
                                        color = TextMuted,
                                        fontSize = 12.sp,
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_check),
                                    contentDescription = stringResource(R.string.label_selected),
                                    tint = PrimaryTeal,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
