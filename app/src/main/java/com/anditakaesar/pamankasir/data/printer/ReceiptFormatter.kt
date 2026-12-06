package com.anditakaesar.pamankasir.data.printer

import com.anditakaesar.pamankasir.ui.components.formatRupiah
import java.io.ByteArrayOutputStream

data class ReceiptLineItem(
    val name: String,
    val quantity: Int,
    val lineTotalIdr: Int,
    val variantSummary: String? = null,
)

data class ReceiptData(
    val storeName: String,
    val orderDate: String,
    val orderNumber: String,
    val customerName: String? = null,
    val note: String? = null,
    val items: List<ReceiptLineItem>,
    val grandTotalIdr: Int,
)

object ReceiptFormatter {
    const val LINE_WIDTH = 32
    private val SEPARATOR = "-".repeat(LINE_WIDTH)

    private val ESC_INIT = byteArrayOf(0x1B, 0x40)
    private val ESC_ALIGN_LEFT = byteArrayOf(0x1B, 0x61, 0x00)
    private val ESC_ALIGN_CENTER = byteArrayOf(0x1B, 0x61, 0x01)
    private val ESC_BOLD_ON = byteArrayOf(0x1B, 0x45, 0x01)
    private val ESC_BOLD_OFF = byteArrayOf(0x1B, 0x45, 0x00)

    fun formatTwoColumns(left: String, right: String): String {
        val cleanLeft = sanitizeAscii(left)
        val cleanRight = sanitizeAscii(right)
        return if (cleanLeft.length + cleanRight.length + 1 <= LINE_WIDTH) {
            val spaces = LINE_WIDTH - cleanLeft.length - cleanRight.length
            cleanLeft + " ".repeat(spaces) + cleanRight
        } else {
            val rightPadding = (LINE_WIDTH - cleanRight.length).coerceAtLeast(0)
            "$cleanLeft\n${" ".repeat(rightPadding)}$cleanRight"
        }
    }

    fun formatReceiptText(receipt: ReceiptData): String = buildString {
        appendLine(sanitizeAscii(receipt.storeName.trim()))
        appendLine(sanitizeAscii("${receipt.orderDate} | ${receipt.orderNumber}"))
        if (!receipt.customerName.isNullOrBlank()) {
            appendLine(sanitizeAscii("Customer: ${receipt.customerName.trim()}"))
        }
        if (!receipt.note.isNullOrBlank()) {
            appendLine(sanitizeAscii("Note: ${receipt.note.trim()}"))
        }
        appendLine(SEPARATOR)
        receipt.items.forEach { item ->
            appendLine(
                formatTwoColumns(
                    left = "${item.name} x${item.quantity}",
                    right = formatRupiah(item.lineTotalIdr),
                ),
            )
            if (!item.variantSummary.isNullOrBlank()) {
                appendLine(sanitizeAscii("  ${item.variantSummary}"))
            }
        }
        appendLine(SEPARATOR)
        appendLine(
            formatTwoColumns(
                left = "Grand Total:",
                right = formatRupiah(receipt.grandTotalIdr),
            ),
        )
    }

    fun buildEscPosBytes(receipt: ReceiptData): ByteArray {
        val out = ByteArrayOutputStream()
        fun writeLine(text: String) {
            out.write(text.toByteArray(Charsets.US_ASCII))
            out.write('\n'.code)
        }

        out.write(ESC_INIT)

        // Centered bold store name
        out.write(ESC_ALIGN_CENTER)
        out.write(ESC_BOLD_ON)
        writeLine(sanitizeAscii(receipt.storeName.trim()))
        out.write(ESC_BOLD_OFF)

        // Left-aligned order details
        out.write(ESC_ALIGN_LEFT)
        writeLine(sanitizeAscii("${receipt.orderDate} | ${receipt.orderNumber}"))
        if (!receipt.customerName.isNullOrBlank()) {
            writeLine(sanitizeAscii("Customer: ${receipt.customerName.trim()}"))
        }
        if (!receipt.note.isNullOrBlank()) {
            writeLine(sanitizeAscii("Note: ${receipt.note.trim()}"))
        }
        writeLine(SEPARATOR)

        receipt.items.forEach { item ->
            writeLine(
                formatTwoColumns(
                    left = "${item.name} x${item.quantity}",
                    right = formatRupiah(item.lineTotalIdr),
                ),
            )
            if (!item.variantSummary.isNullOrBlank()) {
                writeLine(sanitizeAscii("  ${item.variantSummary}"))
            }
        }

        writeLine(SEPARATOR)
        out.write(ESC_BOLD_ON)
        writeLine(
            formatTwoColumns(
                left = "Grand Total:",
                right = formatRupiah(receipt.grandTotalIdr),
            ),
        )
        out.write(ESC_BOLD_OFF)

        // Feed paper past tear bar
        out.write("\n\n\n\n".toByteArray(Charsets.US_ASCII))
        return out.toByteArray()
    }

    private fun sanitizeAscii(input: String): String =
        input
            .replace("•", ",")
            .replace("×", "x")
            .map { ch -> if (ch.code in 32..126) ch else ' ' }
            .joinToString("")
}
