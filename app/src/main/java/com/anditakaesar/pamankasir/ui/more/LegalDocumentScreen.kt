package com.anditakaesar.pamankasir.ui.more

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.ui.components.PamanKasirBackTopBar
import com.anditakaesar.pamankasir.ui.theme.OutlineBorder
import com.anditakaesar.pamankasir.ui.theme.SurfaceBackground
import com.anditakaesar.pamankasir.ui.theme.SurfaceWhite
import com.anditakaesar.pamankasir.ui.theme.TextPrimary

private sealed interface LegalBlock {
    data class Heading(val text: String) : LegalBlock
    data class Paragraph(val text: String) : LegalBlock
    data class ListItem(val marker: String, val text: String) : LegalBlock
}

private val LIST_ITEM_LINE_REGEX = Regex("^\\s*([a-z]\\)|[-*•])\\s+(.*)$")
private val NUMBERED_HEADING_REGEX = Regex("^\\d+\\.\\s+.+$")
private val KNOWN_HEADINGS = setOf(
    "GNU AFFERO GENERAL PUBLIC LICENSE",
    "Version 3, 19 November 2007",
    "Preamble",
    "TERMS AND CONDITIONS",
    "END OF TERMS AND CONDITIONS",
    "How to Apply These Terms to Your New Programs",
    "End User License Agreement (EULA)",
)

private fun parseLegalDocument(raw: String): List<LegalBlock> {
    val normalized = raw.replace("\r\n", "\n").trim()
    if (normalized.isEmpty()) return emptyList()

    val blocks = mutableListOf<LegalBlock>()
    val rawParagraphs = normalized.split(Regex("\n\\s*\n"))

    for (rawParagraph in rawParagraphs) {
        val lines = rawParagraph.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) continue

        val hasListItems = lines.any { LIST_ITEM_LINE_REGEX.matches(it) }
        if (hasListItems) {
            var currentMarker: String? = null
            val currentText = StringBuilder()

            fun flushListItem() {
                val text = currentText.toString().replace(Regex("\\s+"), " ").trim()
                val marker = currentMarker
                if (marker != null) {
                    blocks += LegalBlock.ListItem(marker = marker, text = text)
                } else if (text.isNotEmpty()) {
                    blocks += LegalBlock.Paragraph(text = text)
                }
                currentMarker = null
                currentText.clear()
            }

            for (line in lines) {
                val match = LIST_ITEM_LINE_REGEX.matchEntire(line)
                if (match != null) {
                    flushListItem()
                    val rawMarker = match.groupValues[1]
                    currentMarker = if (rawMarker in setOf("-", "*", "•")) "•" else rawMarker
                    currentText.append(match.groupValues[2].trim())
                } else {
                    if (currentText.isNotEmpty()) currentText.append(' ')
                    currentText.append(line.trim())
                }
            }
            flushListItem()
            continue
        }

        val joined = lines.joinToString(" ") { it.trim() }.replace(Regex("\\s+"), " ")
        val isSingleLineHeading = lines.size == 1 && (
            joined in KNOWN_HEADINGS ||
                NUMBERED_HEADING_REGEX.matches(joined)
            )
        val isMultiLineTitle = lines.size == 2 && lines.all { it.trim() in KNOWN_HEADINGS }

        if (isMultiLineTitle) {
            lines.forEach { blocks += LegalBlock.Heading(it.trim()) }
        } else if (isSingleLineHeading) {
            blocks += LegalBlock.Heading(joined)
        } else {
            blocks += LegalBlock.Paragraph(joined)
        }
    }

    return blocks
}

@Composable
fun LegalDocumentScreen(
    title: String,
    assetName: String,
    onBackClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val blocks = remember(assetName) {
        val content = runCatching {
            context.assets.open(assetName).bufferedReader().use { it.readText() }
        }.getOrElse { context.getString(R.string.legal_load_error, assetName) }
        parseLegalDocument(content)
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            PamanKasirBackTopBar(
                title = title,
                onBackClick = onBackClick,
            )
        },
    ) { contentPadding ->
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, OutlineBorder),
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(16.dp),
        ) {
            SelectionContainer {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(blocks) { block ->
                        when (block) {
                            is LegalBlock.Heading -> Text(
                                text = block.text,
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 20.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                            )

                            is LegalBlock.Paragraph -> Text(
                                text = block.text,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.fillMaxWidth(),
                            )

                            is LegalBlock.ListItem -> Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 6.dp),
                            ) {
                                Text(
                                    text = block.marker,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                    modifier = Modifier.widthIn(min = 20.dp),
                                )
                                Text(
                                    text = block.text,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
