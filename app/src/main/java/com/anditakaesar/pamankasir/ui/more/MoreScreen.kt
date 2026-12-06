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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalContext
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
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryContainerTeal
import com.anditakaesar.pamankasir.ui.theme.OnSecondaryContainerTeal
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PamanKasirTheme
import com.anditakaesar.pamankasir.ui.theme.PrimaryContainerMint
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
    val hasWhatsAppTemplate = loadWhatsAppTemplate(context).isNotBlank()
    val preferredWhatsAppApp = loadPreferredWhatsAppApp(context)
    val whatsAppSubtitle = buildList {
        if (preferredWhatsAppApp != WhatsAppApp.ASK) {
            add(preferredWhatsAppApp.label)
        }
        add(if (hasWhatsAppTemplate) "Template configured" else "Add bank account / notes")
    }.joinToString(" • ")
    val storeSubtitle = if (store != null) {
        "${store.name} • ${store.address}"
    } else {
        "Configure store profile"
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
                            text = "More",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Store & POS configuration",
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
                title = "Store Detail",
                subtitle = storeSubtitle,
                iconRes = R.drawable.ic_storefront,
                iconBg = PrimaryContainerMint,
                iconTint = OnPrimaryContainerTeal,
                onClick = onStoreDetailClick,
            )
            MoreMenuItemCard(
                title = "Menu Categories",
                subtitle = "$categoryCount categories configured",
                iconRes = R.drawable.restaurant_menu,
                iconBg = SecondaryContainerMint,
                iconTint = OnSecondaryContainerTeal,
                onClick = onCategoriesClick,
            )
            MoreMenuItemCard(
                title = "Menu Variants",
                subtitle = "$variantGroupCount variant groups configured",
                iconRes = R.drawable.ic_tune,
                iconBg = SecondaryContainerMint,
                iconTint = OnSecondaryContainerTeal,
                onClick = onMenuVariantsClick,
            )
            MoreMenuItemCard(
                title = "Thermal Printer (58mm)",
                subtitle = savedPrinterName ?: "Not configured • Tap to select",
                iconRes = R.drawable.ic_print,
                iconBg = PrimaryContainerMint,
                iconTint = OnPrimaryContainerTeal,
                onClick = onPrinterSettingsClick,
            )
            MoreMenuItemCard(
                title = "WhatsApp Template",
                subtitle = whatsAppSubtitle,
                iconRes = R.drawable.ic_share,
                iconBg = PrimaryContainerMint,
                iconTint = OnPrimaryContainerTeal,
                onClick = onWhatsAppTemplateClick,
            )
            MoreMenuItemCard(
                title = "Additional Charges",
                subtitle = "$additionalChargeCount rules configured (Tax, Service, Fees)",
                iconRes = R.drawable.receipt_long,
                iconBg = SurfaceVariantLight,
                iconTint = TextPrimary,
                onClick = onAdditionalChargesClick,
            )
            MoreMenuItemCard(
                title = "License",
                subtitle = "CC BY-ND 4.0 • Software license",
                iconRes = R.drawable.ic_edit_note,
                iconBg = SurfaceVariantLight,
                iconTint = TextPrimary,
                onClick = onLicenseClick,
            )
            MoreMenuItemCard(
                title = "EULA",
                subtitle = "End User License Agreement",
                iconRes = R.drawable.ic_edit_note,
                iconBg = SurfaceVariantLight,
                iconTint = TextPrimary,
                onClick = onEulaClick,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Paman Kasir v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\nBuilt ${BuildConfig.BUILD_TIME}",
                color = TextMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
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
