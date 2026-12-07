package com.anditakaesar.pamankasir.ui.more

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.BuildConfig
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.model.StoreEntity
import com.anditakaesar.pamankasir.data.printer.WhatsAppApp
import com.anditakaesar.pamankasir.data.printer.loadPreferredWhatsAppApp
import com.anditakaesar.pamankasir.data.printer.loadWhatsAppTemplate
import com.anditakaesar.pamankasir.ui.components.PamanKasirBottomBar
import com.anditakaesar.pamankasir.ui.components.PosBottomDestination
import com.anditakaesar.pamankasir.ui.state.AppLanguage
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryContainerTeal
import com.anditakaesar.pamankasir.ui.theme.OnSecondaryContainerTeal
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PamanKasirTheme
import com.anditakaesar.pamankasir.ui.theme.PrimaryContainerMint
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.SecondaryContainerMint
import com.anditakaesar.pamankasir.ui.theme.SurfaceBackground
import com.anditakaesar.pamankasir.ui.theme.SurfaceVariantLight
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TextMuted
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary

@Composable
fun MoreScreen(
    store: StoreEntity?,
    categoryCount: Int = 0,
    variantGroupCount: Int,
    additionalChargeCount: Int = 0,
    savedPrinterName: String? = null,
    currentLanguage: AppLanguage = AppLanguage.INDONESIAN,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onSelectTab: (PosBottomDestination) -> Unit = {},
    onStoreDetailClick: () -> Unit = {},
    onCategoriesClick: () -> Unit = {},
    onMenuVariantsClick: () -> Unit = {},
    onPrinterSettingsClick: () -> Unit = {},
    onWhatsAppTemplateClick: () -> Unit = {},
    onAdditionalChargesClick: () -> Unit = {},
    onLicenseClick: () -> Unit = {},
    onEulaClick: () -> Unit = {},
) {
    val context = LocalContext.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    val hasWhatsAppTemplate = loadWhatsAppTemplate(context).isNotBlank()
    val preferredWhatsAppApp = loadPreferredWhatsAppApp(context)
    val whatsAppSubtitle = buildList {
        if (preferredWhatsAppApp != WhatsAppApp.ASK) {
            add(preferredWhatsAppApp.localizedLabel(context))
        }
        add(
            if (hasWhatsAppTemplate) {
                stringResource(R.string.more_whatsapp_configured)
            } else {
                stringResource(R.string.more_whatsapp_empty)
            },
        )
    }.joinToString(" • ")
    val storeSubtitle = if (store != null) {
        "${store.name} • ${store.address}"
    } else {
        stringResource(R.string.more_store_detail_empty)
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            Surface(color = SurfaceWhite) {
                Column {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.more_title),
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.more_subtitle),
                            color = TextSecondary,
                            fontSize = 12.sp,
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = OutlineBorder)
                }
            }
        },
        bottomBar = {
            PamanKasirBottomBar(
                selectedDestination = PosBottomDestination.MORE,
                onSelectDestination = onSelectTab,
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MoreMenuItemCard(
                title = stringResource(R.string.more_language_title),
                subtitle = currentLanguage.displayName,
                iconRes = R.drawable.ic_tune,
                iconBg = PrimaryContainerMint,
                iconTint = OnPrimaryContainerTeal,
                onClick = { showLanguageDialog = true },
            )
            MoreMenuItemCard(
                title = stringResource(R.string.more_store_detail_title),
                subtitle = storeSubtitle,
                iconRes = R.drawable.ic_storefront,
                iconBg = PrimaryContainerMint,
                iconTint = OnPrimaryContainerTeal,
                onClick = onStoreDetailClick,
            )
            MoreMenuItemCard(
                title = stringResource(R.string.more_categories_title),
                subtitle = stringResource(R.string.more_categories_subtitle, categoryCount),
                iconRes = R.drawable.restaurant_menu,
                iconBg = SecondaryContainerMint,
                iconTint = OnSecondaryContainerTeal,
                onClick = onCategoriesClick,
            )
            MoreMenuItemCard(
                title = stringResource(R.string.more_variants_title),
                subtitle = stringResource(R.string.more_variants_subtitle, variantGroupCount),
                iconRes = R.drawable.ic_tune,
                iconBg = SecondaryContainerMint,
                iconTint = OnSecondaryContainerTeal,
                onClick = onMenuVariantsClick,
            )
            MoreMenuItemCard(
                title = stringResource(R.string.more_printer_title),
                subtitle = savedPrinterName ?: stringResource(R.string.more_printer_not_configured),
                iconRes = R.drawable.ic_print,
                iconBg = PrimaryContainerMint,
                iconTint = OnPrimaryContainerTeal,
                onClick = onPrinterSettingsClick,
            )
            MoreMenuItemCard(
                title = stringResource(R.string.more_whatsapp_title),
                subtitle = whatsAppSubtitle,
                iconRes = R.drawable.ic_share,
                iconBg = PrimaryContainerMint,
                iconTint = OnPrimaryContainerTeal,
                onClick = onWhatsAppTemplateClick,
            )
            MoreMenuItemCard(
                title = stringResource(R.string.more_charges_title),
                subtitle = stringResource(R.string.more_charges_subtitle, additionalChargeCount),
                iconRes = R.drawable.receipt_long,
                iconBg = SurfaceVariantLight,
                iconTint = TextPrimary,
                onClick = onAdditionalChargesClick,
            )
            MoreMenuItemCard(
                title = stringResource(R.string.more_license_title),
                subtitle = stringResource(R.string.more_license_subtitle),
                iconRes = R.drawable.ic_edit_note,
                iconBg = SurfaceVariantLight,
                iconTint = TextPrimary,
                onClick = onLicenseClick,
            )
            MoreMenuItemCard(
                title = stringResource(R.string.more_eula_title),
                subtitle = stringResource(R.string.more_eula_subtitle),
                iconRes = R.drawable.ic_edit_note,
                iconBg = SurfaceVariantLight,
                iconTint = TextPrimary,
                onClick = onEulaClick,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(
                    R.string.more_version_footer,
                    BuildConfig.VERSION_NAME,
                    BuildConfig.VERSION_CODE,
                    BuildConfig.BUILD_TIME,
                ),
                color = TextMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = stringResource(R.string.more_language_dialog_title),
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AppLanguage.entries.forEach { language ->
                        val selected = language == currentLanguage
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onSelectLanguage(language)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = {
                                    onSelectLanguage(language)
                                    showLanguageDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = PrimaryTeal),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = language.displayName,
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(
                        text = stringResource(R.string.action_close),
                        color = PrimaryTeal,
                    )
                }
            },
        )
    }
}

@Composable
private fun MoreMenuItemCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, OutlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = TextSecondary,
                    fontSize = 12.sp,
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun MoreScreenPreview() {
    PamanKasirTheme {
        MoreScreen(
            store = StoreEntity(1, "Kopi & Co.", "Jl. Senopati No. 45", "+62 812-3456-7890", "IDR", 0),
            variantGroupCount = 3,
        )
    }
}
