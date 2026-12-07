package com.anditakaesar.pamankasir.ui.components

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.ui.theme.BakeryThumbAccent
import com.anditakaesar.pamankasir.ui.theme.BakeryThumbBg
import com.anditakaesar.pamankasir.ui.theme.ChipOutlineBorder
import com.anditakaesar.pamankasir.ui.theme.CoffeeThumbAccent
import com.anditakaesar.pamankasir.ui.theme.CoffeeThumbBg
import com.anditakaesar.pamankasir.ui.theme.NavBarSurface
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryWhite
import com.anditakaesar.pamankasir.ui.theme.OnSecondaryContainerTeal
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.SecondaryContainerMint
import com.anditakaesar.pamankasir.ui.theme.SurfaceVariantLight
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TeaThumbAccent
import com.anditakaesar.pamankasir.ui.theme.TeaThumbBg
import com.anditakaesar.pamankasir.ui.theme.TextMuted
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class PosBottomDestination(
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int,
) {
    SALES(R.string.nav_sales, R.drawable.point_of_sale),
    ORDERS(R.string.nav_orders, R.drawable.receipt_long),
    EDIT_MENU(R.string.nav_edit_menu, R.drawable.restaurant_menu),
    MORE(R.string.nav_more, R.drawable.more_horiz),
}

@Composable
fun PamanKasirBottomBar(
    selectedDestination: PosBottomDestination,
    onSelectDestination: (PosBottomDestination) -> Unit,
) {
    Column {
        HorizontalDivider(thickness = 1.dp, color = OutlineBorder)
        NavigationBar(
            containerColor = NavBarSurface,
            windowInsets = NavigationBarDefaults.windowInsets,
        ) {
            PosBottomDestination.entries.forEach { destination ->
                val selected = destination == selectedDestination
                val label = stringResource(destination.labelRes)
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectDestination(destination) },
                    icon = {
                        Icon(
                            painter = painterResource(destination.iconRes),
                            contentDescription = label,
                            modifier = Modifier.size(22.dp),
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OnSecondaryContainerTeal,
                        selectedTextColor = TextPrimary,
                        indicatorColor = SecondaryContainerMint,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                    ),
                )
            }
        }
    }
}

@Composable
fun PamanKasirSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = SurfaceVariantLight,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = stringResource(R.string.action_search),
                tint = TextSecondary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = TextMuted,
                        fontSize = 14.sp,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = TextPrimary,
                        fontSize = 14.sp,
                    ),
                    cursorBrush = SolidColor(PrimaryTeal),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun PamanKasirFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        label = {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            )
        },
        leadingIcon = if (selected) {
            {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        } else {
            null
        },
        shape = RoundedCornerShape(10.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = SurfaceWhite,
            labelColor = TextSecondary,
            selectedContainerColor = SecondaryContainerMint,
            selectedLabelColor = OnSecondaryContainerTeal,
            selectedLeadingIconColor = OnSecondaryContainerTeal,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = ChipOutlineBorder,
            selectedBorderColor = Color.Transparent,
        ),
    )
}

@Composable
fun PamanKasirBackTopBar(
    title: String,
    onBackClick: () -> Unit,
    trailingContent: @Composable (RowScope.() -> Unit)? = null,
) {
    Surface(color = SurfaceWhite) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.action_back),
                        tint = TextPrimary,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable(onClick = onBackClick),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = title,
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (trailingContent != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        content = trailingContent,
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = OutlineBorder)
        }
    }
}

@Composable
fun PamanKasirLabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    @DrawableRes leadingIconRes: Int? = null,
    prefix: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, ChipOutlineBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIconRes != null) {
                    Icon(
                        painter = painterResource(leadingIconRes),
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                if (prefix != null) {
                    Text(
                        text = prefix,
                        color = TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            color = TextMuted,
                            fontSize = 14.sp,
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        keyboardOptions = keyboardOptions,
                        textStyle = TextStyle(
                            color = TextPrimary,
                            fontSize = 14.sp,
                        ),
                        cursorBrush = SolidColor(PrimaryTeal),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun PamanKasirFormBottomActions(
    saveLabel: String,
    onCancelClick: () -> Unit,
    onSaveClick: () -> Unit,
    cancelLabel: String = stringResource(R.string.action_cancel),
) {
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
                OutlinedButton(
                    onClick = onCancelClick,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ChipOutlineBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SurfaceWhite,
                        contentColor = PrimaryTeal,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Text(
                        text = cancelLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Button(
                    onClick = onSaveClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryTeal,
                        contentColor = OnPrimaryWhite,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = saveLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

fun formatRupiah(amount: Int): String {
    val digits = amount.toString()
    val formatted = buildString {
        digits.forEachIndexed { index, ch ->
            if (index > 0 && (digits.length - index) % 3 == 0) {
                append('.')
            }
            append(ch)
        }
    }
    return "Rp $formatted"
}

data class CategoryThumbStyle(
    val backgroundColor: Color,
    val accentColor: Color,
    @param:DrawableRes val iconRes: Int,
)

fun categoryThumbStyle(categoryName: String): CategoryThumbStyle = when {
    categoryName.equals("Tea", ignoreCase = true) -> CategoryThumbStyle(
        backgroundColor = TeaThumbBg,
        accentColor = TeaThumbAccent,
        iconRes = R.drawable.ic_eco,
    )
    categoryName.equals("Bakery", ignoreCase = true) -> CategoryThumbStyle(
        backgroundColor = BakeryThumbBg,
        accentColor = BakeryThumbAccent,
        iconRes = R.drawable.ic_cake,
    )
    else -> CategoryThumbStyle(
        backgroundColor = CoffeeThumbBg,
        accentColor = CoffeeThumbAccent,
        iconRes = R.drawable.ic_local_cafe,
    )
}

@Composable
fun LocalMenuImage(
    imagePath: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    fallbackContent: @Composable () -> Unit,
) {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = imagePath) {
        value = if (imagePath.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                BitmapFactory.decodeFile(imagePath)?.asImageBitmap()
            }
        }
    }

    val loaded = bitmap
    if (loaded != null) {
        Image(
            bitmap = loaded,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        fallbackContent()
    }
}
