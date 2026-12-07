package com.anditakaesar.pamankasir.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.printer.ReceiptData
import com.anditakaesar.pamankasir.data.printer.WhatsAppApp
import com.anditakaesar.pamankasir.data.printer.getInstalledWhatsAppApps
import com.anditakaesar.pamankasir.data.printer.loadPreferredWhatsAppApp
import com.anditakaesar.pamankasir.data.printer.savePreferredWhatsAppApp
import com.anditakaesar.pamankasir.data.printer.shareReceiptViaWhatsApp
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary

/**
 * Returns a callback that shares [ReceiptData] via WhatsApp or WhatsApp Business.
 * When both apps are installed and no preferred app is saved, displays a chooser dialog.
 */
@Composable
fun rememberWhatsAppShareAction(): (ReceiptData) -> Unit {
    val context = LocalContext.current
    var pendingReceipt by remember { mutableStateOf<ReceiptData?>(null) }

    pendingReceipt?.let { receipt ->
        WhatsAppAppChooserDialog(
            onDismiss = { pendingReceipt = null },
            onSelectApp = { selectedApp, rememberChoice ->
                if (rememberChoice) {
                    savePreferredWhatsAppApp(context, selectedApp)
                }
                pendingReceipt = null
                shareReceiptViaWhatsApp(context, receipt, selectedApp)
            },
        )
    }

    return remember(context) {
        { receipt ->
            val preferred = loadPreferredWhatsAppApp(context)
            if (preferred != WhatsAppApp.ASK) {
                shareReceiptViaWhatsApp(context, receipt, preferred)
            } else {
                val installed = getInstalledWhatsAppApps(context)
                when {
                    installed.size == 1 -> shareReceiptViaWhatsApp(context, receipt, installed.first())
                    installed.size > 1 -> pendingReceipt = receipt
                    else -> shareReceiptViaWhatsApp(context, receipt, WhatsAppApp.ASK)
                }
            }
        }
    }
}

@Composable
private fun WhatsAppAppChooserDialog(
    onDismiss: () -> Unit,
    onSelectApp: (WhatsAppApp, Boolean) -> Unit,
) {
    var rememberChoice by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        title = {
            Text(
                text = stringResource(R.string.whatsapp_share_via_title),
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.whatsapp_choose_app),
                    color = TextSecondary,
                    fontSize = 13.sp,
                )
                listOf(WhatsAppApp.WHATSAPP, WhatsAppApp.WHATSAPP_BUSINESS).forEach { app ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, OutlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectApp(app, rememberChoice) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_share),
                                contentDescription = null,
                                tint = PrimaryTeal,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(app.labelRes),
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { rememberChoice = !rememberChoice },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = rememberChoice,
                        onCheckedChange = { rememberChoice = it },
                        colors = CheckboxDefaults.colors(checkedColor = PrimaryTeal),
                    )
                    Text(
                        text = stringResource(R.string.whatsapp_always_use),
                        color = TextSecondary,
                        fontSize = 13.sp,
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = TextSecondary)
            }
        },
    )
}
