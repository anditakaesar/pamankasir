package com.anditakaesar.pamankasir.ui.menu

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.model.CategoryEntity
import com.anditakaesar.pamankasir.data.model.MenuWithVariants
import com.anditakaesar.pamankasir.data.model.VariantGroupWithOptions
import com.anditakaesar.pamankasir.data.storage.MenuImageStorage
import com.anditakaesar.pamankasir.ui.components.LocalMenuImage
import com.anditakaesar.pamankasir.ui.components.PamanKasirBackTopBar
import com.anditakaesar.pamankasir.ui.components.PamanKasirFilterChip
import com.anditakaesar.pamankasir.ui.components.PamanKasirFormBottomActions
import com.anditakaesar.pamankasir.ui.components.PamanKasirLabeledField
import com.anditakaesar.pamankasir.ui.components.categoryThumbStyle
import com.anditakaesar.pamankasir.ui.theme.ChipOutlineBorder
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryWhite
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PamanKasirTheme
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.SurfaceBackground
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TextMuted
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun EditMenuItemScreen(
    existingMenu: MenuWithVariants?,
    categories: List<CategoryEntity>,
    allVariantGroups: List<VariantGroupWithOptions>,
    onBackClick: () -> Unit = {},
    onManageVariantsClick: () -> Unit = {},
    onDeleteClick: (menuId: Long) -> Unit = {},
    onSaveClick: (
        menuId: Long?,
        name: String,
        priceIdr: Int,
        categoryId: Long?,
        imageUri: String?,
        isActive: Boolean,
        variantGroupIds: List<Long>,
    ) -> Unit = { _, _, _, _, _, _, _ -> },
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var menuName by remember(existingMenu?.id) { mutableStateOf(existingMenu?.name.orEmpty()) }
    var priceInput by remember(existingMenu?.id) {
        mutableStateOf(existingMenu?.priceIdr?.toString().orEmpty())
    }
    var selectedCategoryId by remember(existingMenu?.id, categories) {
        mutableStateOf(existingMenu?.categoryId ?: categories.firstOrNull()?.id)
    }
    var imageUri by remember(existingMenu?.id) { mutableStateOf(existingMenu?.imageUri) }
    var isProcessingImage by remember { mutableStateOf(false) }
    val attachedGroupIds = remember(existingMenu?.id) {
        mutableStateListOf<Long>().apply {
            existingMenu?.variantGroups?.forEach { add(it.id) }
        }
    }
    var isActive by remember(existingMenu?.id) { mutableStateOf(existingMenu?.isActive ?: true) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { pickedUri ->
        if (pickedUri != null) {
            isProcessingImage = true
            scope.launch {
                val savedPath = MenuImageStorage.saveMinimizedImage(context, pickedUri)
                if (savedPath != null) {
                    val previous = imageUri
                    if (previous != null && previous != existingMenu?.imageUri) {
                        MenuImageStorage.deleteOwnedImage(context, previous)
                    }
                    imageUri = savedPath
                }
                isProcessingImage = false
            }
        }
    }

    fun handleCancel() {
        if (imageUri != existingMenu?.imageUri) {
            MenuImageStorage.deleteOwnedImage(context, imageUri)
        }
        onBackClick()
    }

    val selectedCategoryName = categories.firstOrNull { it.id == selectedCategoryId }?.name ?: "Coffee"
    val thumbStyle = categoryThumbStyle(selectedCategoryName)

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            PamanKasirBackTopBar(
                title = stringResource(
                    if (existingMenu == null) R.string.edit_menu_item_add_title else R.string.edit_menu_item_edit_title,
                ),
                onBackClick = ::handleCancel,
                trailingContent = {
                    if (existingMenu != null) {
                        Icon(
                            painter = painterResource(R.drawable.ic_delete_outline),
                            contentDescription = stringResource(R.string.edit_menu_item_delete_cd),
                            tint = TextSecondary,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable {
                                    MenuImageStorage.deleteOwnedImage(context, existingMenu.imageUri)
                                    if (imageUri != existingMenu.imageUri) {
                                        MenuImageStorage.deleteOwnedImage(context, imageUri)
                                    }
                                    onDeleteClick(existingMenu.id)
                                },
                        )
                    }
                },
            )
        },
        bottomBar = {
            PamanKasirFormBottomActions(
                saveLabel = stringResource(R.string.edit_menu_item_save),
                onCancelClick = ::handleCancel,
                onSaveClick = {
                    val parsedPrice = priceInput.filter { it.isDigit() }.toIntOrNull() ?: 0
                    if (menuName.isNotBlank()) {
                        if (existingMenu?.imageUri != null && existingMenu.imageUri != imageUri) {
                            MenuImageStorage.deleteOwnedImage(context, existingMenu.imageUri)
                        }
                        onSaveClick(
                            existingMenu?.id,
                            menuName,
                            parsedPrice,
                            selectedCategoryId,
                            imageUri,
                            isActive,
                            attachedGroupIds.toList(),
                        )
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
                color = thumbStyle.backgroundColor,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ChipOutlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = !isProcessingImage) {
                        imagePickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    LocalMenuImage(
                        imagePath = imageUri,
                        contentDescription = menuName.ifBlank { stringResource(R.string.edit_menu_item_image_cd) },
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceWhite),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_add_photo_alternate),
                                    contentDescription = null,
                                    tint = thumbStyle.accentColor,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(
                                    if (isProcessingImage) {
                                        R.string.edit_menu_item_optimizing_image
                                    } else {
                                        R.string.edit_menu_item_tap_add_image
                                    },
                                ),
                                color = thumbStyle.accentColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }

                    if (!imageUri.isNullOrBlank()) {
                        Surface(
                            color = Color(0x99000000),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp),
                        ) {
                            Text(
                                text = stringResource(
                                    if (isProcessingImage) {
                                        R.string.edit_menu_item_optimizing
                                    } else {
                                        R.string.edit_menu_item_tap_change
                                    },
                                ),
                                color = OnPrimaryWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            color = SurfaceWhite,
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable {
                                    if (imageUri != existingMenu?.imageUri) {
                                        MenuImageStorage.deleteOwnedImage(context, imageUri)
                                    }
                                    imageUri = null
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_close),
                                    contentDescription = stringResource(R.string.edit_menu_item_remove_image),
                                    tint = TextPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }

            PamanKasirLabeledField(
                label = stringResource(R.string.edit_menu_item_name_label),
                value = menuName,
                onValueChange = { menuName = it },
                placeholder = stringResource(R.string.edit_menu_item_name_placeholder),
            )

            PamanKasirLabeledField(
                label = stringResource(R.string.edit_menu_item_price_label),
                value = priceInput,
                onValueChange = { newVal -> priceInput = newVal.filter { it.isDigit() } },
                placeholder = "35000",
                prefix = stringResource(R.string.label_currency_rp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.edit_menu_item_category_label),
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEach { category ->
                        PamanKasirFilterChip(
                            label = category.name,
                            selected = category.id == selectedCategoryId,
                            onClick = { selectedCategoryId = category.id },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.edit_menu_item_attach_variants),
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = stringResource(R.string.edit_menu_item_manage_variants),
                        color = PrimaryTeal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onManageVariantsClick),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    allVariantGroups.forEach { group ->
                        val selected = group.id in attachedGroupIds
                        PamanKasirFilterChip(
                            label = group.name,
                            selected = selected,
                            onClick = {
                                if (selected) {
                                    attachedGroupIds.remove(group.id)
                                } else {
                                    attachedGroupIds.add(group.id)
                                }
                            },
                        )
                    }
                }
            }

            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, OutlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.edit_menu_item_active_title),
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = stringResource(R.string.edit_menu_item_active_subtitle),
                            color = TextSecondary,
                            fontSize = 12.sp,
                        )
                    }
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnPrimaryWhite,
                            checkedTrackColor = PrimaryTeal,
                            uncheckedThumbColor = OnPrimaryWhite,
                            uncheckedTrackColor = TextMuted,
                        ),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun EditMenuItemScreenPreview() {
    PamanKasirTheme {
        EditMenuItemScreen(
            existingMenu = null,
            categories = listOf(CategoryEntity(1, 1, "Coffee", 1)),
            allVariantGroups = emptyList(),
        )
    }
}
