package com.anditakaesar.pamankasir.data.dao

import android.content.ContentValues
import com.anditakaesar.pamankasir.data.db.PamanKasirDbHelper
import com.anditakaesar.pamankasir.data.model.StoreEntity

class StoreDao(private val dbHelper: PamanKasirDbHelper) {

    fun getStore(): StoreEntity {
        val db = dbHelper.readableDatabase
        db.rawQuery(
            "SELECT id, name, address, phone, currency_code, tax_rate_bps FROM stores ORDER BY id ASC LIMIT 1",
            null,
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                return StoreEntity(
                    id = cursor.getLong(0),
                    name = cursor.getString(1),
                    address = cursor.getString(2).orEmpty(),
                    phone = cursor.getString(3).orEmpty(),
                    currencyCode = cursor.getString(4),
                    taxRateBps = cursor.getInt(5),
                )
            }
        }
        error("Default store row missing from stores table")
    }

    fun updateStore(storeId: Long, name: String, address: String, phone: String) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("name", name.trim())
            put("address", address.trim())
            put("phone", phone.trim())
            put("updated_at", System.currentTimeMillis().toString())
        }
        db.update("stores", values, "id = ?", arrayOf(storeId.toString()))
    }
}
