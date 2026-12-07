package com.anditakaesar.pamankasir.ui.menu

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.model.CategoryEntity
import com.anditakaesar.pamankasir.data.model.MenuWithVariants
import com.anditakaesar.pamankasir.ui.components.LocalMenuImage
import com.anditakaesar.pamankasir.ui.components.PamanKasirBottomBar
import com.anditakaesar.pamankasir.ui.components.PamanKasirFilterChip
import com.anditakaesar.pamankasir.ui.components.PamanKasirSearchBar
import com.anditakaesar.pamankasir.ui.components.PosBottomDestination
import com.anditakaesar.pamankasir.ui.components.categoryThumbStyle
import com.anditakaesar.pamankasir.ui.components.formatRupiah
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryContainerTeal
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryWhite
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PamanKasirTheme
import com.anditakaesar.pamankasir.ui.theme.PrimaryContainerMint
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.StatusGreen
import com.anditakaesar.pamankasir.ui.theme.SurfaceBackground
import com.anditakaesar.pamankasir.ui.theme.SurfaceVariantLight
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TeaThumbBg
import com.anditakaesar.pamankasir.ui.theme.TextMuted
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary

@Composable
fun EditMenuScreen(
    categories: List<CategoryEntity>,
    menus: List<MenuWithVariants>,
    onSelectTab: (PosBottomDestination) -> Unit = {},
    onToggleMenuActive: (menuId: Long, isActive: Boolean) -> Unit = { _, _ -> },
    onVariantsClick: () -> Unit = {},
    onAddItemClick: () -> Unit = {},
    onEditItemClick: (MenuWithVariants) -> Unit = {},
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }

    val activeCount = menus.count { it.isActive }
    val filteredMenus = remember(menus, searchQuery, selectedCategoryId) {
        menus.filter { menu ->
            (selectedCategoryId == null || menu.categoryId == selectedCategoryId) &&
                (searchQuery.isBlank() || menu.name.contains(searchQuery.trim(), ignoreCase = true))
        }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            Surface(color = SurfaceWhite) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.edit_menu_title),
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.edit_menu_subtitle, menus.size, activeCount),
                                color = TextSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = SurfaceVariantLight,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onVariantsClick),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_tune),
                                        contentDescription = null,
                                        tint = TextPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.edit_menu_variants),
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            Surface(
                                color = PrimaryContainerMint,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onAddItemClick),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_add),
                                        contentDescription = null,
                                        tint = OnPrimaryContainerTeal,
                                        modifier = Modifier.size(17.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.edit_menu_add_item),
                                        color = OnPrimaryContainerTeal,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = OutlineBorder)
                }
            }
        },
        bottomBar = {
            PamanKasirBottomBar(
                selectedDestination = PosBottomDestination.EDIT_MENU,
                onSelectDestination = onSelectTab,
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            PamanKasirSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(R.string.edit_menu_filter_placeholder),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PamanKasirFilterChip(
                    label = stringResource(R.string.label_all),
                    selected = selectedCategoryId == null,
                    onClick = { selectedCategoryId = null },
                )
                categories.forEach { category ->
                    PamanKasirFilterChip(
                        label = category.name,
                        selected = selectedCategoryId == category.id,
                        onClick = { selectedCategoryId = category.id },
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(filteredMenus, key = { it.id }) { menu ->
                    MenuManagementRowCard(
                        menu = menu,
                        onToggleActive = { checked -> onToggleMenuActive(menu.id, checked) },
                        onEditClick = { onEditItemClick(menu) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuManagementRowCard(
    menu: MenuWithVariants,
    onToggleActive: (Boolean) -> Unit,
    onEditClick: () -> Unit,
) {
    val thumbStyle = categoryThumbStyle(menu.categoryName)

    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, OutlineBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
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
                    modifier = Modifier.fillMaxSize(),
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

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = menu.name,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                val varSuffix = if (menu.variantGroups.isNotEmpty()) {
                    stringResource(R.string.edit_menu_var_count_suffix, menu.variantGroups.size)
                } else {
                    ""
                }
                val meta = "${menu.categoryName} • ${formatRupiah(menu.priceIdr)}$varSuffix"
                Text(
                    text = meta,
                    color = TextSecondary,
                    fontSize = 12.sp,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = if (menu.isActive) TeaThumbBg else SurfaceVariantLight,
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = stringResource(if (menu.isActive) R.string.label_active else R.string.label_inactive),
                        color = if (menu.isActive) StatusGreen else TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Switch(
                    checked = menu.isActive,
                    onCheckedChange = onToggleActive,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OnPrimaryWhite,
                        checkedTrackColor = PrimaryTeal,
                        uncheckedThumbColor = OnPrimaryWhite,
                        uncheckedTrackColor = TextMuted,
                    ),
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceVariantLight)
                        .clickable(onClick = onEditClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_edit),
                        contentDescription = stringResource(R.string.edit_menu_item_cd, menu.name),
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun EditMenuScreenPreview() {
    PamanKasirTheme {
        EditMenuScreen(
            categories = listOf(CategoryEntity(1, 1, "Coffee", 1)),
            menus = listOf(
                MenuWithVariants(1, 1, 1, "Coffee", "Iced Oat Latte", 35_000, null, true, emptyList()),
            ),
        )
    }
}
