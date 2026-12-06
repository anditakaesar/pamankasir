package com.anditakaesar.pamankasir.ui.menu

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.model.VariantGroupWithOptions
import com.anditakaesar.pamankasir.ui.components.PamanKasirBackTopBar
import com.anditakaesar.pamankasir.ui.components.PamanKasirFormBottomActions
import com.anditakaesar.pamankasir.ui.components.PamanKasirLabeledField
import com.anditakaesar.pamankasir.ui.theme.OnPrimaryContainerTeal
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.PamanKasirTheme
import com.anditakaesar.pamankasir.ui.theme.PrimaryContainerMint
import com.anditakaesar.pamankasir.ui.theme.PrimaryTeal
import com.anditakaesar.pamankasir.ui.theme.SurfaceBackground
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TextMuted
import com.anditakaesar.pamankasir.ui.theme.TextPrimary
import com.anditakaesar.pamankasir.ui.theme.TextSecondary

private data class EditableVariantOptionDraft(
    val name: String,
    val additionalPriceInput: String,
)

@Composable
fun EditVariantScreen(
    existingGroup: VariantGroupWithOptions?,
    onBackClick: () -> Unit = {},
    onDeleteClick: (groupId: Long) -> Unit = {},
    onSaveClick: (groupId: Long?, name: String, options: List<Pair<String, Int>>) -> Unit = { _, _, _ -> },
) {
    var groupName by remember(existingGroup?.id) {
        mutableStateOf(existingGroup?.name.orEmpty())
    }
    val options = remember(existingGroup?.id) {
        mutableStateListOf<EditableVariantOptionDraft>().apply {
            if (existingGroup != null) {
                existingGroup.options.forEach {
                    add(EditableVariantOptionDraft(it.name, it.additionalPriceIdr.toString()))
                }
            } else {
                add(EditableVariantOptionDraft("", "0"))
            }
        }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            PamanKasirBackTopBar(
                title = if (existingGroup == null) "Add Variant" else "Edit Variant",
                onBackClick = onBackClick,
                trailingContent = {
                    if (existingGroup != null) {
                        Icon(
                            painter = painterResource(R.drawable.ic_delete_outline),
                            contentDescription = "Delete variant group",
                            tint = TextSecondary,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { onDeleteClick(existingGroup.id) },
                        )
                    }
                },
            )
        },
        bottomBar = {
            PamanKasirFormBottomActions(
                saveLabel = "Save Variant",
                onCancelClick = onBackClick,
                onSaveClick = {
                    if (groupName.isNotBlank()) {
                        val parsedOptions = options.mapNotNull { draft ->
                            if (draft.name.isBlank()) {
                                null
                            } else {
                                draft.name.trim() to (draft.additionalPriceInput.filter { it.isDigit() }.toIntOrNull() ?: 0)
                            }
                        }
                        onSaveClick(existingGroup?.id, groupName, parsedOptions)
                    }
                },
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            PamanKasirLabeledField(
                label = "Variant Group Name",
                value = groupName,
                onValueChange = { groupName = it },
                placeholder = "e.g. Cup Size",
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Variant Options",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )

                options.forEachIndexed { index, option ->
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, OutlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BasicTextField(
                                value = option.name,
                                onValueChange = { options[index] = option.copy(name = it) },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                                cursorBrush = SolidColor(PrimaryTeal),
                                decorationBox = { innerTextField ->
                                    if (option.name.isEmpty()) {
                                        Text("Option name", color = TextMuted, fontSize = 14.sp)
                                    }
                                    innerTextField()
                                },
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "+Rp",
                                color = PrimaryTeal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            BasicTextField(
                                value = option.additionalPriceInput,
                                onValueChange = { newPrice ->
                                    options[index] = option.copy(
                                        additionalPriceInput = newPrice.filter { it.isDigit() },
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = TextStyle(
                                    color = PrimaryTeal,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                cursorBrush = SolidColor(PrimaryTeal),
                                modifier = Modifier.width(64.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                painter = painterResource(R.drawable.ic_delete_outline),
                                contentDescription = "Remove ${option.name}",
                                tint = TextSecondary,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { options.removeAt(index) },
                            )
                        }
                    }
                }

                Surface(
                    color = PrimaryContainerMint,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            options.add(EditableVariantOptionDraft("", "0"))
                        },
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = null,
                            tint = OnPrimaryContainerTeal,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add Option",
                            color = OnPrimaryContainerTeal,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun EditVariantScreenPreview() {
    PamanKasirTheme {
        EditVariantScreen(existingGroup = null)
    }
}
