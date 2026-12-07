package com.anditakaesar.pamankasir.ui.more

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.model.StoreEntity
import com.anditakaesar.pamankasir.ui.components.PamanKasirBackTopBar
import com.anditakaesar.pamankasir.ui.components.PamanKasirFormBottomActions
import com.anditakaesar.pamankasir.ui.components.PamanKasirLabeledField
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryContainerTeal
import com.anditakaesar.pamankasir.ui.theme.PamanKasirTheme
import com.anditakaesar.pamankasir.ui.theme.PrimaryContainerMint
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.SurfaceBackground
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite

@Composable
fun StoreDetailScreen(
    store: StoreEntity?,
    onBackClick: () -> Unit = {},
    onSaveClick: (name: String, address: String, phone: String) -> Unit = { _, _, _ -> },
) {
    var storeName by remember(store?.id) { mutableStateOf(store?.name.orEmpty()) }
    var storeAddress by remember(store?.id) { mutableStateOf(store?.address.orEmpty()) }
    var storePhone by remember(store?.id) { mutableStateOf(store?.phone.orEmpty()) }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            PamanKasirBackTopBar(
                title = stringResource(R.string.store_detail_title),
                onBackClick = onBackClick,
                trailingContent = {
                    Icon(
                        painter = painterResource(R.drawable.ic_storefront),
                        contentDescription = null,
                        tint = PrimaryTeal,
                        modifier = Modifier.size(24.dp),
                    )
                },
            )
        },
        bottomBar = {
            PamanKasirFormBottomActions(
                saveLabel = stringResource(R.string.store_detail_save),
                onCancelClick = onBackClick,
                onSaveClick = {
                    if (storeName.isNotBlank()) {
                        onSaveClick(storeName, storeAddress, storePhone)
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
            Surface(
                color = PrimaryContainerMint,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SurfaceWhite),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_storefront),
                            contentDescription = null,
                            tint = OnPrimaryContainerTeal,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.store_detail_profile),
                            color = OnPrimaryContainerTeal,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.store_detail_profile_subtitle),
                            color = OnPrimaryContainerTeal,
                            fontSize = 12.sp,
                        )
                    }
                }
            }

            PamanKasirLabeledField(
                label = stringResource(R.string.store_detail_name_label),
                value = storeName,
                onValueChange = { storeName = it },
                leadingIconRes = R.drawable.ic_storefront,
            )

            PamanKasirLabeledField(
                label = stringResource(R.string.store_detail_address_label),
                value = storeAddress,
                onValueChange = { storeAddress = it },
                leadingIconRes = R.drawable.ic_location_on,
            )

            PamanKasirLabeledField(
                label = stringResource(R.string.store_detail_phone_label),
                value = storePhone,
                onValueChange = { storePhone = it },
                leadingIconRes = R.drawable.ic_phone,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun StoreDetailScreenPreview() {
    PamanKasirTheme {
        StoreDetailScreen(
            store = StoreEntity(1, "Kopi & Co.", "Jl. Senopati No. 45, Jakarta Selatan", "+62 812-3456-7890", "IDR", 0),
        )
    }
}
