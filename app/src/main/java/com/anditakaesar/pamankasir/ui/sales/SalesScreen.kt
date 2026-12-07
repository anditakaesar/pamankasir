package com.anditakaesar.pamankasir.ui.sales

import android.content.Context
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.model.CategoryEntity
import com.anditakaesar.pamankasir.data.model.DraftOrderWithItems
import com.anditakaesar.pamankasir.data.model.MenuWithVariants
import com.anditakaesar.pamankasir.data.model.VariantOptionEntity
import com.anditakaesar.pamankasir.ui.components.LocalMenuImage
import com.anditakaesar.pamankasir.ui.components.PamanKasirBottomBar
import com.anditakaesar.pamankasir.ui.components.PamanKasirFilterChip
import com.anditakaesar.pamankasir.ui.components.PamanKasirSearchBar
import com.anditakaesar.pamankasir.ui.components.PosBottomDestination
import com.anditakaesar.pamankasir.ui.components.categoryThumbStyle
import com.anditakaesar.pamankasir.ui.components.formatRupiah
import com.anditakaesar.pamankasir.ui.theme.ErrorRed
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
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary

@Composable
fun SalesScreen(
    storeName: String,
    categories: List<CategoryEntity>,
    menus: List<MenuWithVariants>,
    draftOrder: DraftOrderWithItems?,
    modifier: Modifier = Modifier,
    onSelectTab: (PosBottomDestination) -> Unit = {},
    onAddMenuToCart: (MenuWithVariants, List<Pair<String, VariantOptionEntity>>, Int, String?) -> Unit = { _, _, _, _ -> },
    onDecrementMenu: (Long) -> Unit = {},
    onUpdateItemQuantity: (Long, Int) -> Unit = { _, _ -> },
    onClearCart: () -> Unit = {},
    onOrderDetailClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val salesPrefs = remember(context) {
        context.getSharedPreferences("paman_kasir_sales_prefs", Context.MODE_PRIVATE)
    }
    var isGridView by remember {
        mutableStateOf(salesPrefs.getBoolean("is_grid_view", true))
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var variantSheetMenu by remember { mutableStateOf<MenuWithVariants?>(null) }
    var showCartSheet by remember { mutableStateOf(false) }

    val activeMenus = remember(menus, searchQuery, selectedCategoryId) {
        menus.filter { menu ->
            menu.isActive &&
                (selectedCategoryId == null || menu.categoryId == selectedCategoryId) &&
                (searchQuery.isBlank() || menu.name.contains(searchQuery.trim(), ignoreCase = true))
        }
    }

    val cartQtyByMenuId = remember(draftOrder) {
        draftOrder?.items
            ?.filter { it.menuId != null }
            ?.groupBy { it.menuId!! }
            ?.mapValues { (_, items) -> items.sumOf { it.quantity } }
            ?: emptyMap()
    }

    val totalItemCount = draftOrder?.totalItemCount ?: 0
    val totalPrice = draftOrder?.order?.totalIdr ?: 0
    val summaryText = draftOrder?.items?.joinToString(", ") { "${it.quantity}× ${it.menuNameSnapshot}" }.orEmpty()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SurfaceBackground,
        topBar = {
            SalesTopBar(
                storeName = stringResource(R.string.sales_header_title, storeName),
                registerStatus = stringResource(R.string.sales_header_subtitle),
                itemCount = totalItemCount,
                onCartClick = { showCartSheet = true },
            )
        },
        bottomBar = {
            Column {
                if (totalItemCount > 0) {
                    CheckoutBar(
                        summaryText = summaryText,
                        totalItemCount = totalItemCount,
                        totalPrice = totalPrice,
                        onClearClick = onClearCart,
                        onOrderDetailClick = onOrderDetailClick,
                    )
                }
                PamanKasirBottomBar(
                    selectedDestination = PosBottomDestination.SALES,
                    onSelectDestination = onSelectTab,
                )
            }
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    PamanKasirSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = stringResource(R.string.sales_search_placeholder),
                    )
                }
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, OutlineBorder),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            val next = !isGridView
                            isGridView = next
                            salesPrefs.edit().putBoolean("is_grid_view", next).apply()
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(
                                if (isGridView) R.drawable.ic_view_list else R.drawable.ic_grid_view,
                            ),
                            contentDescription = stringResource(
                                if (isGridView) R.string.sales_switch_to_list else R.string.sales_switch_to_grid,
                            ),
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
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
            if (isGridView) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(activeMenus, key = { it.id }) { menu ->
                        val qty = cartQtyByMenuId[menu.id] ?: 0
                        val onAddOrSelect = {
                            if (menu.variantGroups.isNotEmpty()) {
                                variantSheetMenu = menu
                            } else {
                                onAddMenuToCart(menu, emptyList(), 1, null)
                            }
                        }
                        ProductCard(
                            menu = menu,
                            quantity = qty,
                            onCardClick = onAddOrSelect,
                            onIncrement = onAddOrSelect,
                            onDecrement = { onDecrementMenu(menu.id) },
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(activeMenus, key = { it.id }) { menu ->
                        val qty = cartQtyByMenuId[menu.id] ?: 0
                        val onAddOrSelect = {
                            if (menu.variantGroups.isNotEmpty()) {
                                variantSheetMenu = menu
                            } else {
                                onAddMenuToCart(menu, emptyList(), 1, null)
                            }
                        }
                        ProductListRow(
                            menu = menu,
                            quantity = qty,
                            onRowClick = onAddOrSelect,
                            onIncrement = onAddOrSelect,
                            onDecrement = { onDecrementMenu(menu.id) },
                        )
                    }
                }
            }
        }
    }

    variantSheetMenu?.let { menu ->
        SelectVariantBottomSheet(
            menu = menu,
            onDismiss = { variantSheetMenu = null },
            onConfirmAdd = { selectedOptions, qty, note ->
                onAddMenuToCart(menu, selectedOptions, qty, note)
                variantSheetMenu = null
            },
        )
    }

    if (showCartSheet) {
        CartListBottomSheet(
            draftOrder = draftOrder,
            onDismiss = { showCartSheet = false },
            onUpdateItemQuantity = onUpdateItemQuantity,
            onClearCart = onClearCart,
            onOrderDetailClick = onOrderDetailClick,
        )
    }
}

@Composable
private fun SalesTopBar(
    storeName: String,
    registerStatus: String,
    itemCount: Int,
    onCartClick: () -> Unit,
) {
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = storeName,
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = registerStatus,
                        color = StatusGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Surface(
                    color = PrimaryContainerMint,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onCartClick),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_shopping_bag),
                            contentDescription = null,
                            tint = OnPrimaryContainerTeal,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (itemCount == 1) {
                                stringResource(R.string.label_one_item)
                            } else {
                                stringResource(R.string.label_many_items, itemCount)
                            },
                            color = OnPrimaryContainerTeal,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = OutlineBorder)
        }
    }
}

@Composable
private fun ProductCard(
    menu: MenuWithVariants,
    quantity: Int,
    onCardClick: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    val isInCart = quantity > 0
    val thumbStyle = categoryThumbStyle(menu.categoryName)
    val tagLabel = if (menu.variantGroups.isNotEmpty()) {
        stringResource(R.string.sales_category_var_suffix, menu.categoryName)
    } else {
        menu.categoryName
    }

    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (isInCart) 1.5.dp else 1.dp,
            color = if (isInCart) PrimaryTeal else OutlineBorder,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onCardClick),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(thumbStyle.backgroundColor),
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
                        modifier = Modifier
                            .size(28.dp)
                            .align(Alignment.Center),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                ) {
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.align(Alignment.TopStart),
                    ) {
                        Text(
                            text = tagLabel,
                            color = thumbStyle.accentColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }

                    if (isInCart) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(PrimaryTeal)
                                .align(Alignment.TopEnd),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = quantity.toString(),
                                color = OnPrimaryWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = menu.name,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                minLines = 2,
                maxLines = 2,
                lineHeight = 18.sp,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatRupiah(menu.priceIdr),
                    color = PrimaryTeal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (isInCart) {
                        QtyIconButton(
                            iconRes = R.drawable.ic_remove,
                            contentDescription = stringResource(R.string.sales_decrease_item, menu.name),
                            backgroundColor = SurfaceVariantLight,
                            onClick = onDecrement,
                        )
                    }
                    QtyIconButton(
                        iconRes = R.drawable.ic_add,
                        contentDescription = stringResource(R.string.sales_increase_item, menu.name),
                        backgroundColor = if (isInCart) PrimaryContainerMint else SurfaceVariantLight,
                        onClick = onIncrement,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductListRow(
    menu: MenuWithVariants,
    quantity: Int,
    onRowClick: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    val thumbStyle = categoryThumbStyle(menu.categoryName)
    val isInCart = quantity > 0
    val borderColor = if (isInCart) PrimaryTeal else OutlineBorder
    val borderWidth = if (isInCart) 1.5.dp else 1.dp

    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(borderWidth, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onRowClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(thumbStyle.backgroundColor),
                contentAlignment = Alignment.Center,
            ) {
                LocalMenuImage(
                    imagePath = menu.imageUri,
                    contentDescription = menu.name,
                    modifier = Modifier.matchParentSize(),
                ) {
                    Icon(
                        painter = painterResource(thumbStyle.iconRes),
                        contentDescription = null,
                        tint = thumbStyle.accentColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = menu.name,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    lineHeight = 18.sp,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = formatRupiah(menu.priceIdr),
                        color = PrimaryTeal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    if (menu.variantGroups.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.sales_options_suffix),
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (isInCart) {
                    QtyIconButton(
                        iconRes = R.drawable.ic_remove,
                        contentDescription = stringResource(R.string.sales_decrease_item, menu.name),
                        backgroundColor = SurfaceVariantLight,
                        onClick = onDecrement,
                    )
                    Text(
                        text = quantity.toString(),
                        color = PrimaryTeal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                QtyIconButton(
                    iconRes = R.drawable.ic_add,
                    contentDescription = stringResource(R.string.sales_increase_item, menu.name),
                    backgroundColor = if (isInCart) PrimaryContainerMint else SurfaceVariantLight,
                    onClick = onIncrement,
                )
            }
        }
    }
}

@Composable
private fun QtyIconButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    backgroundColor: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = TextPrimary,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun CheckoutBar(
    summaryText: String,
    totalItemCount: Int,
    totalPrice: Int,
    onClearClick: () -> Unit,
    onOrderDetailClick: () -> Unit,
) {
    Surface(color = SurfaceWhite) {
        Column {
            HorizontalDivider(thickness = 1.dp, color = OutlineBorder)
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = summaryText,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_clear),
                        color = ErrorRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onClearClick),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onOrderDetailClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryTeal,
                        contentColor = OnPrimaryWhite,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.sales_order_detail_button, totalItemCount),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formatRupiah(totalPrice),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_forward),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun SalesScreenPreview() {
    PamanKasirTheme {
        SalesScreen(
            storeName = "Kopi & Co.",
            categories = listOf(
                CategoryEntity(1, 1, "Coffee", 1),
                CategoryEntity(2, 1, "Tea", 2),
                CategoryEntity(3, 1, "Bakery", 3),
            ),
            menus = listOf(
                MenuWithVariants(1, 1, 1, "Coffee", "Iced Oat Latte", 35_000, null, true, emptyList()),
                MenuWithVariants(2, 1, 1, "Coffee", "Espresso", 25_000, null, true, emptyList()),
            ),
            draftOrder = null,
        )
    }
}
