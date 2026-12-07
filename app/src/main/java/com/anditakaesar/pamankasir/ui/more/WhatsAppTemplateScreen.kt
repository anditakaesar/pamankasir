package com.anditakaesar.pamankasir.ui.more

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.printer.WhatsAppApp
import com.anditakaesar.pamankasir.data.printer.loadPreferredWhatsAppApp
import com.anditakaesar.pamankasir.data.printer.loadWhatsAppTemplate
import com.anditakaesar.pamankasir.data.printer.savePreferredWhatsAppApp
import com.anditakaesar.pamankasir.data.printer.saveWhatsAppTemplate
import com.anditakaesar.pamankasir.ui.components.PamanKasirBackTopBar
import com.anditakaesar.pamankasir.ui.components.PamanKasirFormBottomActions
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.SurfaceBackground
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TextMuted
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary

@Composable
fun WhatsAppTemplateScreen(
    onBackClick: () -> Unit = {},
) {
    val context = LocalContext.current
    var preferredApp by remember { mutableStateOf(loadPreferredWhatsAppApp(context)) }
    var templateText by remember { mutableStateOf(loadWhatsAppTemplate(context)) }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            PamanKasirBackTopBar(
                title = stringResource(R.string.whatsapp_template_title),
                onBackClick = onBackClick,
            )
        },
        bottomBar = {
            PamanKasirFormBottomActions(
                saveLabel = stringResource(R.string.whatsapp_template_save),
                onCancelClick = onBackClick,
                onSaveClick = {
                    savePreferredWhatsAppApp(context, preferredApp)
                    saveWhatsAppTemplate(context, templateText)
                    onBackClick()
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.whatsapp_preferred_app),
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, OutlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    WhatsAppApp.entries.forEach { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { preferredApp = app }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = preferredApp == app,
                                onClick = { preferredApp = app },
                                colors = RadioButtonDefaults.colors(selectedColor = PrimaryTeal),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(app.labelRes),
                                color = TextPrimary,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            }
            Text(
                text = stringResource(R.string.whatsapp_message_template),
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.whatsapp_message_hint),
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
            OutlinedTextField(
                value = templateText,
                onValueChange = { templateText = it },
                label = { Text(stringResource(R.string.whatsapp_appended_label)) },
                placeholder = {
                    Text(
                        text = stringResource(R.string.whatsapp_appended_placeholder),
                        color = TextMuted,
                        fontSize = 13.sp,
                    )
                },
                minLines = 4,
                maxLines = 10,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedBorderColor = PrimaryTeal,
                    unfocusedBorderColor = OutlineBorder,
                    focusedLabelColor = PrimaryTeal,
                    unfocusedLabelColor = TextSecondary,
                    cursorColor = PrimaryTeal,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
            )
        }
    }
}
