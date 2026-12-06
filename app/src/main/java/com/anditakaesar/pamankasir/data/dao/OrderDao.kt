package com.anditakaesar.pamankasir.data.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.anditakaesar.pamankasir.data.db.PamanKasirDbHelper
import com.anditakaesar.pamankasir.data.model.AdditionalChargeEntity
import com.anditakaesar.pamankasir.data.model.DbChargeType
import com.anditakaesar.pamankasir.data.model.DbOrderStatus
import com.anditakaesar.pamankasir.data.model.DbOrderType
import com.anditakaesar.pamankasir.data.model.DbPaymentMethod
import com.anditakaesar.pamankasir.data.model.DraftOrderWithItems
import com.anditakaesar.pamankasir.data.model.MenuWithVariants
import com.anditakaesar.pamankasir.data.model.OrderChargeEntity
import com.anditakaesar.pamankasir.data.model.OrderEntity
import com.anditakaesar.pamankasir.data.model.OrderHistorySummary
import com.anditakaesar.pamankasir.data.model.OrderItemEntity
import com.anditakaesar.pamankasir.data.model.VariantOptionEntity
import com.anditakaesar.pamankasir.data.printer.ReceiptChargeLine
import com.anditakaesar.pamankasir.data.printer.ReceiptData
import com.anditakaesar.pamankasir.data.printer.ReceiptLineItem

class OrderDao(private val dbHelper: PamanKasirDbHelper) {

    fun getDraftOrderWithItems(storeId: Long): DraftOrderWithItems {
        val db = dbHelper.writableDatabase
        val order = findOrCreateDraftOrder(db, storeId)
        val items = loadOrderItems(db, order.id)
        val charges = loadOrderCharges(db, order.id)
        return DraftOrderWithItems(order = order, items = items, charges = charges)
    }

    fun addOrIncrementCartItem(
        storeId: Long,
        menu: MenuWithVariants,
        selectedOptions: List<Pair<String, VariantOptionEntity>>,
        quantity: Int,
        note: String? = null,
    ) {
        if (quantity <= 0) return
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val order = findOrCreateDraftOrder(db, storeId)
            val sortedOptions = selectedOptions.sortedBy { it.second.id }
            val optionSignature = sortedOptions.joinToString(",") { it.second.id.toString() }
            val normalizedNote = note?.trim()?.takeIf { it.isNotEmpty() }
            val signature = if (normalizedNote == null) {
                optionSignature
            } else {
                "$optionSignature|note:$normalizedNote"
            }
            val summary = if (sortedOptions.isEmpty()) {
                null
            } else {
                sortedOptions.joinToString(" • ") { it.second.name }
            }
            val unitPrice = menu.priceIdr + sortedOptions.sumOf { it.second.additionalPriceIdr }

            var existingItemId: Long? = null
            var existingQty = 0
            db.rawQuery(
                """
                SELECT id, quantity FROM order_items
                WHERE order_id = ? AND menu_id = ? AND variant_signature = ?
                LIMIT 1
                """.trimIndent(),
                arrayOf(order.id.toString(), menu.id.toString(), signature),
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    existingItemId = cursor.getLong(0)
                    existingQty = cursor.getInt(1)
                }
            }

            if (existingItemId != null) {
                val newQty = existingQty + quantity
                db.update(
                    "order_items",
                    ContentValues().apply {
                        put("quantity", newQty)
                        put("line_total_idr", unitPrice * newQty)
                    },
                    "id = ?",
                    arrayOf(existingItemId.toString()),
                )
            } else {
                val itemId = db.insertOrThrow(
                    "order_items",
                    null,
                    ContentValues().apply {
                        put("order_id", order.id)
                        put("menu_id", menu.id)
                        put("menu_name_snapshot", menu.name)
                        if (summary != null) {
                            put("variant_summary", summary)
                        } else {
                            putNull("variant_summary")
                        }
                        put("variant_signature", signature)
                        if (normalizedNote != null) {
                            put("note", normalizedNote)
                        } else {
                            putNull("note")
                        }
                        put("unit_price_idr", unitPrice)
                        put("quantity", quantity)
                        put("line_total_idr", unitPrice * quantity)
                    },
                )

                sortedOptions.forEach { (groupName, option) ->
                    db.insert(
                        "order_item_variants",
                        null,
                        ContentValues().apply {
                            put("order_item_id", itemId)
                            put("variant_option_id", option.id)
                            put("group_name_snapshot", groupName)
                            put("option_name_snapshot", option.name)
                            put("additional_price_idr", option.additionalPriceIdr)
                        },
                    )
                }
            }

            recalculateOrderTotals(db, order.id, storeId)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun decrementMenuOrderItem(storeId: Long, menuId: Long) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val order = findOrCreateDraftOrder(db, storeId)
            var itemId: Long? = null
            var qty = 0
            var unitPrice = 0
            db.rawQuery(
                "SELECT id, quantity, unit_price_idr FROM order_items WHERE order_id = ? AND menu_id = ? ORDER BY id DESC LIMIT 1",
                arrayOf(order.id.toString(), menuId.toString()),
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    itemId = cursor.getLong(0)
                    qty = cursor.getInt(1)
                    unitPrice = cursor.getInt(2)
                }
            }
            if (itemId != null) {
                if (qty <= 1) {
                    db.delete("order_items", "id = ?", arrayOf(itemId.toString()))
                } else {
                    val newQty = qty - 1
                    db.update(
                        "order_items",
                        ContentValues().apply {
                            put("quantity", newQty)
                            put("line_total_idr", unitPrice * newQty)
                        },
                        "id = ?",
                        arrayOf(itemId.toString()),
                    )
                }
                recalculateOrderTotals(db, order.id, storeId)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun updateCartItemQuantity(storeId: Long, orderItemId: Long, newQuantity: Int) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            var orderId: Long? = null
            var unitPrice = 0
            db.rawQuery(
                "SELECT order_id, unit_price_idr FROM order_items WHERE id = ? LIMIT 1",
                arrayOf(orderItemId.toString()),
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    orderId = cursor.getLong(0)
                    unitPrice = cursor.getInt(1)
                }
            }
            val targetOrderId = orderId ?: return

            if (newQuantity <= 0) {
                db.delete("order_items", "id = ?", arrayOf(orderItemId.toString()))
            } else {
                db.update(
                    "order_items",
                    ContentValues().apply {
                        put("quantity", newQuantity)
                        put("line_total_idr", unitPrice * newQuantity)
                    },
                    "id = ?",
                    arrayOf(orderItemId.toString()),
                )
            }
            recalculateOrderTotals(db, targetOrderId, storeId)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun updateDraftOrderMeta(
        storeId: Long,
        orderId: Long,
        type: DbOrderType,
        customerName: String,
        note: String,
        discountIdr: Int = 0,
    ) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            db.update(
                "orders",
                ContentValues().apply {
                    put("type", type.dbValue)
                    if (customerName.isNotBlank()) put("customer_name", customerName.trim()) else putNull("customer_name")
                    if (note.isNotBlank()) put("note", note.trim()) else putNull("note")
                    put("discount_idr", discountIdr.coerceAtLeast(0))
                },
                "id = ?",
                arrayOf(orderId.toString()),
            )
            recalculateOrderTotals(db, orderId, storeId)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun toggleDraftOrderCharge(
        storeId: Long,
        orderId: Long,
        charge: AdditionalChargeEntity,
        enabled: Boolean,
        customAmountIdr: Int? = null,
    ) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            if (enabled) {
                val amountSnapshot = (customAmountIdr ?: charge.amountValue).coerceAtLeast(0)
                db.insertWithOnConflict(
                    "order_charges",
                    null,
                    ContentValues().apply {
                        put("order_id", orderId)
                        put("charge_id", charge.id)
                        put("name_snapshot", charge.name)
                        put("charge_type_snapshot", charge.chargeType.dbValue)
                        put("amount_value_snapshot", amountSnapshot)
                        put("computed_amount_idr", 0)
                    },
                    SQLiteDatabase.CONFLICT_REPLACE,
                )
            } else {
                db.delete(
                    "order_charges",
                    "order_id = ? AND charge_id = ?",
                    arrayOf(orderId.toString(), charge.id.toString()),
                )
            }
            recalculateOrderTotals(db, orderId, storeId)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun clearDraftOrder(storeId: Long, orderId: Long) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            db.delete("order_items", "order_id = ?", arrayOf(orderId.toString()))
            db.delete("order_charges", "order_id = ?", arrayOf(orderId.toString()))
            db.update(
                "orders",
                ContentValues().apply {
                    putNull("customer_name")
                    putNull("note")
                    put("subtotal_idr", 0)
                    put("discount_idr", 0)
                    put("tax_idr", 0)
                    put("charges_idr", 0)
                    put("total_idr", 0)
                },
                "id = ?",
                arrayOf(orderId.toString()),
            )
            insertDefaultOrderCharges(db, storeId, orderId)
            recalculateOrderTotals(db, orderId, storeId)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun completePayment(
        storeId: Long,
        orderId: Long,
        method: DbPaymentMethod,
        cashReceivedIdr: Int?,
    ) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            recalculateOrderTotals(db, orderId, storeId)
            var totalIdr = 0
            db.rawQuery(
                "SELECT total_idr FROM orders WHERE id = ? LIMIT 1",
                arrayOf(orderId.toString()),
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    totalIdr = cursor.getInt(0)
                }
            }

            val changeDue = if (method == DbPaymentMethod.CASH && cashReceivedIdr != null) {
                (cashReceivedIdr - totalIdr).coerceAtLeast(0)
            } else {
                null
            }

            db.insertOrThrow(
                "payments",
                null,
                ContentValues().apply {
                    put("order_id", orderId)
                    put("method", method.dbValue)
                    put("amount_due_idr", totalIdr)
                    if (method == DbPaymentMethod.CASH && cashReceivedIdr != null) {
                        put("cash_received_idr", cashReceivedIdr)
                    } else {
                        putNull("cash_received_idr")
                    }
                    if (changeDue != null) {
                        put("change_due_idr", changeDue)
                    } else {
                        putNull("change_due_idr")
                    }
                },
            )

            db.update(
                "orders",
                ContentValues().apply {
                    put("status", DbOrderStatus.PAID.dbValue)
                },
                "id = ?",
                arrayOf(orderId.toString()),
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getPaidOrders(storeId: Long): List<OrderHistorySummary> {
        val db = dbHelper.readableDatabase
        val result = mutableListOf<OrderHistorySummary>()
        db.rawQuery(
            """
            SELECT o.id, o.order_number, COALESCE(NULLIF(o.customer_name, ''), 'Walk-in'),
                   o.type, p.method, COALESCE(SUM(oi.quantity), 0), o.total_idr, p.paid_at
            FROM orders o
            INNER JOIN payments p ON p.order_id = o.id
            LEFT JOIN order_items oi ON oi.order_id = o.id
            WHERE o.store_id = ? AND o.status = 'paid'
            GROUP BY o.id
            ORDER BY o.id DESC
            """.trimIndent(),
            arrayOf(storeId.toString()),
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    OrderHistorySummary(
                        orderId = cursor.getLong(0),
                        orderNumber = cursor.getString(1),
                        customerName = cursor.getString(2),
                        type = DbOrderType.fromDb(cursor.getString(3)),
                        paymentMethod = DbPaymentMethod.fromDb(cursor.getString(4)),
                        itemCount = cursor.getInt(5),
                        totalIdr = cursor.getInt(6),
                        paidAt = cursor.getString(7),
                    ),
                )
            }
        }
        return result
    }

    fun getReceiptDataForOrder(orderId: Long): ReceiptData? {
        val db = dbHelper.readableDatabase
        var storeName = "Paman Kasir"
        var storeAddress: String? = null
        var storePhone: String? = null
        var orderDate = ""
        var orderNumber = ""
        var customerName: String? = null
        var note: String? = null
        var subtotalIdr = 0
        var discountIdr = 0
        var totalIdr = 0

        db.rawQuery(
            """
            SELECT s.name, s.address, s.phone, COALESCE(p.paid_at, o.created_at), o.order_number,
                   o.customer_name, o.note, o.subtotal_idr, o.discount_idr, o.total_idr
            FROM orders o
            INNER JOIN stores s ON s.id = o.store_id
            LEFT JOIN payments p ON p.order_id = o.id
            WHERE o.id = ?
            LIMIT 1
            """.trimIndent(),
            arrayOf(orderId.toString()),
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            storeName = cursor.getString(0)
            storeAddress = cursor.getString(1)
            storePhone = cursor.getString(2)
            orderDate = cursor.getString(3).take(16)
            orderNumber = cursor.getString(4)
            customerName = cursor.getString(5)
            note = cursor.getString(6)
            subtotalIdr = cursor.getInt(7)
            discountIdr = cursor.getInt(8)
            totalIdr = cursor.getInt(9)
        }

        val items = mutableListOf<ReceiptLineItem>()
        db.rawQuery(
            """
            SELECT menu_name_snapshot, quantity, line_total_idr, variant_summary, note
            FROM order_items
            WHERE order_id = ?
            ORDER BY id ASC
            """.trimIndent(),
            arrayOf(orderId.toString()),
        ).use { cursor ->
            while (cursor.moveToNext()) {
                items.add(
                    ReceiptLineItem(
                        name = cursor.getString(0),
                        quantity = cursor.getInt(1),
                        lineTotalIdr = cursor.getInt(2),
                        variantSummary = cursor.getString(3),
                        note = cursor.getString(4),
                    ),
                )
            }
        }

        val charges = loadOrderCharges(db, orderId).map {
            ReceiptChargeLine(
                name = formatChargeLabel(it.nameSnapshot, it.chargeTypeSnapshot, it.amountValueSnapshot),
                amountIdr = it.computedAmountIdr,
            )
        }

        return ReceiptData(
            storeName = storeName,
            storeAddress = storeAddress,
            storePhone = storePhone,
            orderDate = orderDate,
            orderNumber = orderNumber,
            customerName = customerName,
            note = note,
            subtotalIdr = subtotalIdr,
            discountIdr = discountIdr,
            charges = charges,
            items = items,
            grandTotalIdr = totalIdr,
        )
    }

    private fun findOrCreateDraftOrder(db: SQLiteDatabase, storeId: Long): OrderEntity {
        db.rawQuery(
            """
            SELECT id, store_id, order_number, type, customer_name, note,
                   subtotal_idr, tax_idr, total_idr, status, created_at, discount_idr, charges_idr
            FROM orders
            WHERE store_id = ? AND status = 'draft'
            ORDER BY id DESC LIMIT 1
            """.trimIndent(),
            arrayOf(storeId.toString()),
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                return readOrderEntity(cursor)
            }
        }

        val nextNumber = nextOrderNumber(db)
        val newOrderId = db.insertOrThrow(
            "orders",
            null,
            ContentValues().apply {
                put("store_id", storeId)
                put("order_number", nextNumber)
                put("type", DbOrderType.DINE_IN.dbValue)
                put("status", DbOrderStatus.DRAFT.dbValue)
            },
        )

        insertDefaultOrderCharges(db, storeId, newOrderId)

        db.rawQuery(
            """
            SELECT id, store_id, order_number, type, customer_name, note,
                   subtotal_idr, tax_idr, total_idr, status, created_at, discount_idr, charges_idr
            FROM orders WHERE id = ? LIMIT 1
            """.trimIndent(),
            arrayOf(newOrderId.toString()),
        ).use { cursor ->
            cursor.moveToFirst()
            return readOrderEntity(cursor)
        }
    }

    private fun insertDefaultOrderCharges(db: SQLiteDatabase, storeId: Long, orderId: Long) {
        db.rawQuery(
            """
            SELECT id, name, charge_type, amount_value
            FROM additional_charges
            WHERE store_id = ? AND is_active = 1 AND is_default_applied = 1
            ORDER BY sort_order ASC, id ASC
            """.trimIndent(),
            arrayOf(storeId.toString()),
        ).use { cursor ->
            while (cursor.moveToNext()) {
                db.insert(
                    "order_charges",
                    null,
                    ContentValues().apply {
                        put("order_id", orderId)
                        put("charge_id", cursor.getLong(0))
                        put("name_snapshot", cursor.getString(1))
                        put("charge_type_snapshot", cursor.getString(2))
                        put("amount_value_snapshot", cursor.getInt(3))
                        put("computed_amount_idr", 0)
                    },
                )
            }
        }
    }

    private fun nextOrderNumber(db: SQLiteDatabase): String {
        var maxId = 0L
        db.rawQuery("SELECT COALESCE(MAX(id), 0) FROM orders", null).use { cursor ->
            if (cursor.moveToFirst()) {
                maxId = cursor.getLong(0)
            }
        }
        val num = maxId + 1
        return "#ORD-${num.toString().padStart(3, '0')}"
    }

    private fun readOrderEntity(cursor: android.database.Cursor): OrderEntity = OrderEntity(
        id = cursor.getLong(0),
        storeId = cursor.getLong(1),
        orderNumber = cursor.getString(2),
        type = DbOrderType.fromDb(cursor.getString(3)),
        customerName = cursor.getString(4),
        note = cursor.getString(5),
        subtotalIdr = cursor.getInt(6),
        taxIdr = cursor.getInt(7),
        totalIdr = cursor.getInt(8),
        status = DbOrderStatus.fromDb(cursor.getString(9)),
        createdAt = cursor.getString(10),
        discountIdr = cursor.getInt(11),
        chargesIdr = cursor.getInt(12),
    )

    private fun loadOrderCharges(db: SQLiteDatabase, orderId: Long): List<OrderChargeEntity> {
        val list = mutableListOf<OrderChargeEntity>()
        db.rawQuery(
            """
            SELECT id, order_id, charge_id, name_snapshot, charge_type_snapshot,
                   amount_value_snapshot, computed_amount_idr
            FROM order_charges
            WHERE order_id = ?
            ORDER BY id ASC
            """.trimIndent(),
            arrayOf(orderId.toString()),
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(
                    OrderChargeEntity(
                        id = cursor.getLong(0),
                        orderId = cursor.getLong(1),
                        chargeId = if (cursor.isNull(2)) null else cursor.getLong(2),
                        nameSnapshot = cursor.getString(3),
                        chargeTypeSnapshot = DbChargeType.fromDb(cursor.getString(4)),
                        amountValueSnapshot = cursor.getInt(5),
                        computedAmountIdr = cursor.getInt(6),
                    ),
                )
            }
        }
        return list
    }

    private fun loadOrderItems(db: SQLiteDatabase, orderId: Long): List<OrderItemEntity> {
        val items = mutableListOf<OrderItemEntity>()
        db.rawQuery(
            """
            SELECT oi.id, oi.order_id, oi.menu_id, COALESCE(c.name, 'Coffee'),
                   oi.menu_name_snapshot, oi.variant_summary, oi.variant_signature,
                   oi.unit_price_idr, oi.quantity, oi.line_total_idr, oi.note
            FROM order_items oi
            LEFT JOIN menus m ON m.id = oi.menu_id
            LEFT JOIN categories c ON c.id = m.category_id
            WHERE oi.order_id = ?
            ORDER BY oi.id ASC
            """.trimIndent(),
            arrayOf(orderId.toString()),
        ).use { cursor ->
            while (cursor.moveToNext()) {
                items.add(
                    OrderItemEntity(
                        id = cursor.getLong(0),
                        orderId = cursor.getLong(1),
                        menuId = if (cursor.isNull(2)) null else cursor.getLong(2),
                        categoryName = cursor.getString(3),
                        menuNameSnapshot = cursor.getString(4),
                        variantSummary = cursor.getString(5),
                        variantSignature = cursor.getString(6),
                        note = cursor.getString(10),
                        unitPriceIdr = cursor.getInt(7),
                        quantity = cursor.getInt(8),
                        lineTotalIdr = cursor.getInt(9),
                    ),
                )
            }
        }
        return items
    }

    private fun recalculateOrderTotals(db: SQLiteDatabase, orderId: Long, storeId: Long) {
        var subtotal = 0
        db.rawQuery(
            "SELECT COALESCE(SUM(line_total_idr), 0) FROM order_items WHERE order_id = ?",
            arrayOf(orderId.toString()),
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                subtotal = cursor.getInt(0)
            }
        }

        var taxBps = 0
        db.rawQuery(
            "SELECT tax_rate_bps FROM stores WHERE id = ? LIMIT 1",
            arrayOf(storeId.toString()),
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                taxBps = cursor.getInt(0)
            }
        }

        var discountIdr = 0
        db.rawQuery(
            "SELECT discount_idr FROM orders WHERE id = ? LIMIT 1",
            arrayOf(orderId.toString()),
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                discountIdr = cursor.getInt(0).coerceAtLeast(0)
            }
        }

        val charges = loadOrderCharges(db, orderId)
        var chargesIdr = 0
        charges.forEach { charge ->
            val computed = if (subtotal == 0) {
                0
            } else {
                when (charge.chargeTypeSnapshot) {
                    DbChargeType.FIXED, DbChargeType.VARIABLE -> charge.amountValueSnapshot
                    DbChargeType.PERCENTAGE -> ((subtotal.toLong() * charge.amountValueSnapshot + 5_000L) / 10_000L).toInt()
                }
            }
            chargesIdr += computed
            db.update(
                "order_charges",
                ContentValues().apply { put("computed_amount_idr", computed) },
                "id = ?",
                arrayOf(charge.id.toString()),
            )
        }

        val tax = (subtotal.toLong() * taxBps / 10_000L).toInt()
        val total = (subtotal - discountIdr).coerceAtLeast(0) + tax + chargesIdr

        db.update(
            "orders",
            ContentValues().apply {
                put("subtotal_idr", subtotal)
                put("tax_idr", tax)
                put("charges_idr", chargesIdr)
                put("total_idr", total)
            },
            "id = ?",
            arrayOf(orderId.toString()),
        )
    }

    private fun formatChargeLabel(
        name: String,
        type: DbChargeType,
        amountValue: Int,
    ): String = when (type) {
        DbChargeType.FIXED, DbChargeType.VARIABLE -> name
        DbChargeType.PERCENTAGE -> {
            val pct = amountValue / 100.0
            val pctText = if (amountValue % 100 == 0) "${pct.toInt()}%" else "$pct%"
            "$name ($pctText)"
        }
    }
}
