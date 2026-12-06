package com.anditakaesar.pamankasir.ui.more

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.data.printer.loadWhatsAppTemplate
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
    var templateText by remember { mutableStateOf(loadWhatsAppTemplate(context)) }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            PamanKasirBackTopBar(
                title = "WhatsApp Template",
                onBackClick = onBackClick,
            )
        },
        bottomBar = {
            PamanKasirFormBottomActions(
                saveLabel = "Save Template",
                onCancelClick = onBackClick,
                onSaveClick = {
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
                text = "This text is automatically appended at the bottom of every order shared via WhatsApp (for example, bank account numbers or payment instructions).",
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
            OutlinedTextField(
                value = templateText,
                onValueChange = { templateText = it },
                label = { Text("Appended Message Template") },
                placeholder = {
                    Text(
                        text = "e.g. Transfer BCA 1234567890\na/n Kopi & Co.",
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
