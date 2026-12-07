package com.anditakaesar.pamankasir.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.printer.ReceiptData
import com.anditakaesar.pamankasir.data.printer.ReceiptFormatter
import com.anditakaesar.pamankasir.data.printer.ReceiptLabels
import com.anditakaesar.pamankasir.ui.theme.ErrorRed
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryWhite
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.StatusGreen
import com.anditakaesar.pamankasir.ui.theme.SurfaceVariantLight
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun PrintPreviewDialog(
    receipt: ReceiptData,
    onDismiss: () -> Unit,
    onPrintReceipt: suspend (ReceiptData) -> Result<Unit>,
) {
    val context = LocalContext.current
    val shareViaWhatsApp = rememberWhatsAppShareAction()
    val scope = rememberCoroutineScope()
    var printStatus by remember(receipt) { mutableStateOf<String?>(null) }
    var isPrintError by remember(receipt) { mutableStateOf(false) }
    var isPrinting by remember(receipt) { mutableStateOf(false) }

    val titleSuffix = if (!receipt.statusLabel.isNullOrBlank()) {
        " (${receipt.statusLabel})"
    } else {
        ""
    }
    val receiptLabels = ReceiptLabels.fromContext(context)

    AlertDialog(
        onDismissRequest = { if (!isPrinting) onDismiss() },
        containerColor = SurfaceWhite,
        title = {
            Text(
                text = stringResource(R.string.print_preview_title, receipt.orderNumber, titleSuffix),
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
                        text = ReceiptFormatter.formatReceiptText(receipt, receiptLabels),
                        color = TextPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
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
                OutlinedButton(
                    onClick = { shareViaWhatsApp(receipt) },
                    enabled = !isPrinting,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryTeal),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_share),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.whatsapp_share_via_title))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isPrinting = true
                    printStatus = context.getString(R.string.printer_printing)
                    isPrintError = false
                    scope.launch {
                        onPrintReceipt(receipt)
                            .onSuccess {
                                printStatus = context.getString(R.string.print_preview_print_success)
                                isPrintError = false
                            }
                            .onFailure { err ->
                                printStatus = err.message ?: context.getString(R.string.print_preview_print_failed)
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
                Text(
                    if (isPrinting) {
                        stringResource(R.string.printer_printing)
                    } else {
                        stringResource(R.string.print_preview_print_button)
                    },
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isPrinting,
            ) {
                Text(stringResource(R.string.action_close), color = TextSecondary)
            }
        },
    )
}
