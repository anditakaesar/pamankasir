package com.anditakaesar.pamankasir.data.printer

import android.content.Context
import com.anditakaesar.pamankasir.R
import com.anditakaesar.pamankasir.data.model.DbChargeType
import com.anditakaesar.pamankasir.data.model.DraftOrderWithItems
import com.anditakaesar.pamankasir.data.model.StoreEntity
import com.anditakaesar.pamankasir.ui.components.formatRupiah
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ReceiptLabels(
    val customer: String = "Customer",
    val note: String = "Note",
    val subtotal: String = "Subtotal",
    val discount: String = "Discount",
    val grandTotal: String = "Grand Total",
    val total: String = "Total",
    val orderPrefix: String = "Order",
    val thankYou: String = "Thank you!",
    val footerBrand: String = "by PamanKasir",
) {
    companion object {
        fun fromContext(context: Context): ReceiptLabels = ReceiptLabels(
            customer = context.getString(R.string.receipt_customer),
            note = context.getString(R.string.receipt_note),
            subtotal = context.getString(R.string.receipt_subtotal),
            discount = context.getString(R.string.receipt_discount),
            grandTotal = context.getString(R.string.receipt_grand_total),
            total = context.getString(R.string.receipt_total),
            orderPrefix = context.getString(R.string.receipt_order_prefix),
            thankYou = context.getString(R.string.receipt_thank_you),
            footerBrand = context.getString(R.string.receipt_footer_brand),
        )
    }
}

data class ReceiptLineItem(
    val name: String,
    val quantity: Int,
    val lineTotalIdr: Int,
    val variantSummary: String? = null,
    val note: String? = null,
)

data class ReceiptChargeLine(
    val name: String,
    val amountIdr: Int,
)

data class ReceiptData(
    val storeName: String,
    val storeAddress: String? = null,
    val storePhone: String? = null,
    val orderDate: String,
    val orderNumber: String,
    val customerName: String? = null,
    val note: String? = null,
    val statusLabel: String? = null,
    val subtotalIdr: Int = 0,
    val discountIdr: Int = 0,
    val charges: List<ReceiptChargeLine> = emptyList(),
    val items: List<ReceiptLineItem>,
    val grandTotalIdr: Int,
)

fun DraftOrderWithItems.toReceiptData(
    store: StoreEntity?,
    statusLabel: String? = "UNSETTLED",
): ReceiptData {
    val formattedDate = order.createdAt.take(16).ifBlank {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
    }
    return ReceiptData(
        storeName = store?.name ?: "Paman Kasir",
        storeAddress = store?.address,
        storePhone = store?.phone,
        orderDate = formattedDate,
        orderNumber = order.orderNumber,
        customerName = order.customerName,
        note = order.note,
        statusLabel = statusLabel,
        subtotalIdr = order.subtotalIdr,
        discountIdr = order.discountIdr,
        charges = charges.map { c ->
            val label = when (c.chargeTypeSnapshot) {
                DbChargeType.FIXED, DbChargeType.VARIABLE -> c.nameSnapshot
                DbChargeType.PERCENTAGE -> {
                    val pct = c.amountValueSnapshot / 100.0
                    val pctText = if (c.amountValueSnapshot % 100 == 0) "${pct.toInt()}%" else "$pct%"
                    "${c.nameSnapshot} ($pctText)"
                }
            }
            ReceiptChargeLine(label, c.computedAmountIdr)
        },
        items = items.map { item ->
            ReceiptLineItem(
                name = item.menuNameSnapshot,
                quantity = item.quantity,
                lineTotalIdr = item.lineTotalIdr,
                variantSummary = item.variantSummary,
                note = item.note,
            )
        },
        grandTotalIdr = order.totalIdr,
    )
}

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
        if (cleanLeft.length + cleanRight.length + 1 <= LINE_WIDTH) {
            val spaces = LINE_WIDTH - cleanLeft.length - cleanRight.length
            return cleanLeft + " ".repeat(spaces) + cleanRight
        }
        val wrappedLeft = wrapLines(cleanLeft, LINE_WIDTH).ifEmpty { listOf("") }
        val lastLine = wrappedLeft.last()
        return if (lastLine.length + cleanRight.length + 1 <= LINE_WIDTH) {
            val spaces = LINE_WIDTH - lastLine.length - cleanRight.length
            val prefix = wrappedLeft.dropLast(1)
            (prefix + (lastLine + " ".repeat(spaces) + cleanRight)).joinToString("\n")
        } else {
            val rightPadding = (LINE_WIDTH - cleanRight.length).coerceAtLeast(0)
            wrappedLeft.joinToString("\n") + "\n${" ".repeat(rightPadding)}$cleanRight"
        }
    }

    private fun formatReceiptItemLines(
        item: ReceiptLineItem,
        labels: ReceiptLabels = ReceiptLabels(),
    ): List<String> = buildList {
        wrapLines(item.name, LINE_WIDTH).forEach { add(it) }
        add(
            formatTwoColumns(
                left = "  x${item.quantity}",
                right = formatRupiah(item.lineTotalIdr),
            ),
        )
        if (!item.variantSummary.isNullOrBlank()) {
            wrapLines(item.variantSummary, LINE_WIDTH - 2).forEach { add("  $it") }
        }
        if (!item.note.isNullOrBlank()) {
            wrapLines("${labels.note}: ${item.note.trim()}", LINE_WIDTH - 2).forEach { add("  $it") }
        }
    }

    fun formatReceiptText(
        receipt: ReceiptData,
        labels: ReceiptLabels = ReceiptLabels(),
    ): String = buildString {
        centerLines(receipt.storeName).forEach { appendLine(it) }
        if (!receipt.storeAddress.isNullOrBlank()) {
            centerLines(receipt.storeAddress).forEach { appendLine(it) }
        }
        if (!receipt.storePhone.isNullOrBlank()) {
            centerLines(receipt.storePhone).forEach { appendLine(it) }
        }
        if (!receipt.statusLabel.isNullOrBlank()) {
            centerLines("*** ${receipt.statusLabel.trim()} ***").forEach { appendLine(it) }
        }
        appendLine(sanitizeAscii("${receipt.orderDate} | ${receipt.orderNumber}"))
        if (!receipt.customerName.isNullOrBlank()) {
            appendLine(sanitizeAscii("${labels.customer}: ${receipt.customerName.trim()}"))
        }
        if (!receipt.note.isNullOrBlank()) {
            appendLine(sanitizeAscii("${labels.note}: ${receipt.note.trim()}"))
        }
        appendLine(SEPARATOR)
        receipt.items.forEach { item ->
            formatReceiptItemLines(item, labels).forEach { appendLine(it) }
        }
        appendLine(SEPARATOR)
        if (receipt.discountIdr > 0 || receipt.charges.isNotEmpty()) {
            val sub = if (receipt.subtotalIdr > 0) receipt.subtotalIdr else receipt.items.sumOf { it.lineTotalIdr }
            appendLine(formatTwoColumns("${labels.subtotal}:", formatRupiah(sub)))
            if (receipt.discountIdr > 0) {
                appendLine(formatTwoColumns("${labels.discount}:", "-${formatRupiah(receipt.discountIdr)}"))
            }
            receipt.charges.forEach { charge ->
                appendLine(formatTwoColumns("${charge.name}:", formatRupiah(charge.amountIdr)))
            }
        }
        appendLine(
            formatTwoColumns(
                left = "${labels.grandTotal}:",
                right = formatRupiah(receipt.grandTotalIdr),
            ),
        )
        appendLine()
        centerLines(labels.thankYou).forEach { appendLine(it) }
        centerLines(labels.footerBrand).forEach { appendLine(it) }
    }

    fun formatWhatsAppText(
        receipt: ReceiptData,
        extraInfo: String? = null,
        labels: ReceiptLabels = ReceiptLabels(),
    ): String = buildString {
        appendLine("*${receipt.storeName.trim()}*")
        if (!receipt.storeAddress.isNullOrBlank()) {
            appendLine(receipt.storeAddress.trim())
        }
        if (!receipt.storePhone.isNullOrBlank()) {
            appendLine(receipt.storePhone.trim())
        }
        appendLine()

        val statusSuffix = if (!receipt.statusLabel.isNullOrBlank()) {
            " (${receipt.statusLabel.trim()})"
        } else {
            ""
        }
        appendLine("*${labels.orderPrefix} ${receipt.orderNumber}*$statusSuffix")
        appendLine(receipt.orderDate)
        if (!receipt.customerName.isNullOrBlank()) {
            appendLine("${labels.customer}: ${receipt.customerName.trim()}")
        }
        if (!receipt.note.isNullOrBlank()) {
            appendLine("${labels.note}: ${receipt.note.trim()}")
        }
        appendLine()

        receipt.items.forEach { item ->
            appendLine("• ${item.quantity}x ${item.name} — ${formatRupiah(item.lineTotalIdr)}")
            if (!item.variantSummary.isNullOrBlank()) {
                appendLine("  _${item.variantSummary.trim()}_")
            }
            if (!item.note.isNullOrBlank()) {
                appendLine("  _${labels.note}: ${item.note.trim()}_")
            }
        }
        appendLine()

        if (receipt.discountIdr > 0 || receipt.charges.isNotEmpty()) {
            val sub = if (receipt.subtotalIdr > 0) receipt.subtotalIdr else receipt.items.sumOf { it.lineTotalIdr }
            appendLine("${labels.subtotal}: ${formatRupiah(sub)}")
            if (receipt.discountIdr > 0) {
                appendLine("${labels.discount}: -${formatRupiah(receipt.discountIdr)}")
            }
            receipt.charges.forEach { charge ->
                appendLine("${charge.name}: ${formatRupiah(charge.amountIdr)}")
            }
        }
        appendLine("*${labels.total}: ${formatRupiah(receipt.grandTotalIdr)}*")
        val cleanExtra = extraInfo?.trim().orEmpty()
        if (cleanExtra.isNotEmpty()) {
            appendLine()
            appendLine(cleanExtra)
        }
        appendLine()
        append(labels.thankYou)
    }

    fun buildEscPosBytes(
        receipt: ReceiptData,
        labels: ReceiptLabels = ReceiptLabels(),
    ): ByteArray {
        val out = ByteArrayOutputStream()
        fun writeLine(text: String) {
            out.write(text.toByteArray(Charsets.US_ASCII))
            out.write('\n'.code)
        }

        out.write(ESC_INIT)

        // Centered header
        out.write(ESC_ALIGN_CENTER)
        out.write(ESC_BOLD_ON)
        wrapLines(receipt.storeName).forEach { writeLine(it) }
        out.write(ESC_BOLD_OFF)
        if (!receipt.storeAddress.isNullOrBlank()) {
            wrapLines(receipt.storeAddress).forEach { writeLine(it) }
        }
        if (!receipt.storePhone.isNullOrBlank()) {
            wrapLines(receipt.storePhone).forEach { writeLine(it) }
        }
        if (!receipt.statusLabel.isNullOrBlank()) {
            out.write(ESC_BOLD_ON)
            writeLine(sanitizeAscii("*** ${receipt.statusLabel.trim()} ***"))
            out.write(ESC_BOLD_OFF)
        }

        // Left-aligned order details
        out.write(ESC_ALIGN_LEFT)
        writeLine(sanitizeAscii("${receipt.orderDate} | ${receipt.orderNumber}"))
        if (!receipt.customerName.isNullOrBlank()) {
            writeLine(sanitizeAscii("${labels.customer}: ${receipt.customerName.trim()}"))
        }
        if (!receipt.note.isNullOrBlank()) {
            writeLine(sanitizeAscii("${labels.note}: ${receipt.note.trim()}"))
        }
        writeLine(SEPARATOR)

        receipt.items.forEach { item ->
            formatReceiptItemLines(item, labels).forEach { writeLine(it) }
        }

        writeLine(SEPARATOR)
        if (receipt.discountIdr > 0 || receipt.charges.isNotEmpty()) {
            val sub = if (receipt.subtotalIdr > 0) receipt.subtotalIdr else receipt.items.sumOf { it.lineTotalIdr }
            writeLine(formatTwoColumns("${labels.subtotal}:", formatRupiah(sub)))
            if (receipt.discountIdr > 0) {
                writeLine(formatTwoColumns("${labels.discount}:", "-${formatRupiah(receipt.discountIdr)}"))
            }
            receipt.charges.forEach { charge ->
                writeLine(formatTwoColumns("${charge.name}:", formatRupiah(charge.amountIdr)))
            }
        }
        out.write(ESC_BOLD_ON)
        writeLine(
            formatTwoColumns(
                left = "${labels.grandTotal}:",
                right = formatRupiah(receipt.grandTotalIdr),
            ),
        )
        out.write(ESC_BOLD_OFF)

        // Centered footer
        out.write(ESC_ALIGN_CENTER)
        writeLine("")
        writeLine(labels.thankYou)
        writeLine(labels.footerBrand)

        // Feed paper past tear bar
        out.write("\n\n\n\n".toByteArray(Charsets.US_ASCII))
        return out.toByteArray()
    }

    private fun centerLines(input: String): List<String> =
        wrapLines(input).map { line ->
            val leftPad = ((LINE_WIDTH - line.length) / 2).coerceAtLeast(0)
            " ".repeat(leftPad) + line
        }

    private fun wrapLines(input: String, maxWidth: Int = LINE_WIDTH): List<String> {
        val clean = sanitizeAscii(input.trim())
        if (clean.isEmpty()) return emptyList()
        if (clean.length <= maxWidth) return listOf(clean)
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        clean.split(Regex("\\s+")).forEach { word ->
            if (current.isEmpty()) {
                if (word.length <= maxWidth) {
                    current.append(word)
                } else {
                    word.chunked(maxWidth).forEach { chunk ->
                        if (chunk.length == maxWidth) lines.add(chunk) else current = StringBuilder(chunk)
                    }
                }
            } else if (current.length + 1 + word.length <= maxWidth) {
                current.append(' ').append(word)
            } else {
                lines.add(current.toString())
                if (word.length <= maxWidth) {
                    current = StringBuilder(word)
                } else {
                    current = StringBuilder()
                    word.chunked(maxWidth).forEach { chunk ->
                        if (chunk.length == maxWidth) lines.add(chunk) else current = StringBuilder(chunk)
                    }
                }
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    private fun sanitizeAscii(input: String): String =
        input
            .replace("•", ",")
            .replace("×", "x")
            .map { ch -> if (ch.code in 32..126) ch else ' ' }
            .joinToString("")
}
