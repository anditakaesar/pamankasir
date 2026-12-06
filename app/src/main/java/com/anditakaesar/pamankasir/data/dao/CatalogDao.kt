package com.anditakaesar.pamankasir.data.dao

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.anditakaesar.pamankasir.data.db.PamanKasirDbHelper
import com.anditakaesar.pamankasir.data.model.AdditionalChargeEntity
import com.anditakaesar.pamankasir.data.model.CategoryEntity
import com.anditakaesar.pamankasir.data.model.DbChargeType
import com.anditakaesar.pamankasir.data.model.MenuWithVariants
import com.anditakaesar.pamankasir.data.model.VariantGroupWithOptions
import com.anditakaesar.pamankasir.data.model.VariantOptionEntity

class CatalogDao(private val dbHelper: PamanKasirDbHelper) {

    fun getCategories(storeId: Long): List<CategoryEntity> {
        val db = dbHelper.readableDatabase
        val result = mutableListOf<CategoryEntity>()
        db.rawQuery(
            "SELECT id, store_id, name, sort_order FROM categories WHERE store_id = ? ORDER BY sort_order ASC, id ASC",
            arrayOf(storeId.toString()),
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    CategoryEntity(
                        id = cursor.getLong(0),
                        storeId = cursor.getLong(1),
                        name = cursor.getString(2),
                        sortOrder = cursor.getInt(3),
                    ),
                )
            }
        }
        return result
    }

    fun getVariantGroupsWithOptions(storeId: Long): List<VariantGroupWithOptions> {
        val db = dbHelper.readableDatabase
        val optionsByGroup = loadOptionsByGroup(db)
        val attachedCounts = loadAttachedMenuCounts(db)

        val groups = mutableListOf<VariantGroupWithOptions>()
        db.rawQuery(
            "SELECT id, store_id, name, min_select, max_select FROM variant_groups WHERE store_id = ? ORDER BY id ASC",
            arrayOf(storeId.toString()),
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getLong(0)
                groups.add(
                    VariantGroupWithOptions(
                        id = id,
                        storeId = cursor.getLong(1),
                        name = cursor.getString(2),
                        minSelect = cursor.getInt(3),
                        maxSelect = if (cursor.isNull(4)) null else cursor.getInt(4),
                        options = optionsByGroup[id].orEmpty(),
                        attachedMenuCount = attachedCounts[id] ?: 0,
                    ),
                )
            }
        }
        return groups
    }

    fun getMenusWithVariants(storeId: Long): List<MenuWithVariants> {
        val db = dbHelper.readableDatabase
        val groupsMap = getVariantGroupsWithOptions(storeId).associateBy { it.id }
        val attachedGroupsByMenu = mutableMapOf<Long, MutableList<VariantGroupWithOptions>>()

        db.rawQuery(
            "SELECT menu_id, variant_group_id FROM menu_variant_groups ORDER BY variant_group_id ASC",
            null,
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val menuId = cursor.getLong(0)
                val groupId = cursor.getLong(1)
                val group = groupsMap[groupId] ?: continue
                attachedGroupsByMenu.getOrPut(menuId) { mutableListOf() }.add(group)
            }
        }

        val menus = mutableListOf<MenuWithVariants>()
        db.rawQuery(
            """
            SELECT m.id, m.store_id, m.category_id, COALESCE(c.name, 'Uncategorized'),
                   m.name, m.price_idr, m.image_uri, m.is_active
            FROM menus m
            LEFT JOIN categories c ON c.id = m.category_id
            WHERE m.store_id = ?
            ORDER BY m.id ASC
            """.trimIndent(),
            arrayOf(storeId.toString()),
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val menuId = cursor.getLong(0)
                menus.add(
                    MenuWithVariants(
                        id = menuId,
                        storeId = cursor.getLong(1),
                        categoryId = if (cursor.isNull(2)) null else cursor.getLong(2),
                        categoryName = cursor.getString(3),
                        name = cursor.getString(4),
                        priceIdr = cursor.getInt(5),
                        imageUri = cursor.getString(6),
                        isActive = cursor.getInt(7) == 1,
                        variantGroups = attachedGroupsByMenu[menuId].orEmpty(),
                    ),
                )
            }
        }
        return menus
    }

    fun setMenuActive(menuId: Long, isActive: Boolean) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("is_active", if (isActive) 1 else 0)
        }
        db.update("menus", values, "id = ?", arrayOf(menuId.toString()))
    }

    fun upsertMenu(
        storeId: Long,
        menuId: Long?,
        name: String,
        priceIdr: Int,
        categoryId: Long?,
        imageUri: String?,
        isActive: Boolean,
        variantGroupIds: List<Long>,
    ): Long {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val values = ContentValues().apply {
                put("store_id", storeId)
                if (categoryId != null) {
                    put("category_id", categoryId)
                } else {
                    putNull("category_id")
                }
                put("name", name.trim())
                put("price_idr", priceIdr)
                if (imageUri != null) {
                    put("image_uri", imageUri)
                } else {
                    putNull("image_uri")
                }
                put("is_active", if (isActive) 1 else 0)
            }

            val targetMenuId = if (menuId == null) {
                db.insertOrThrow("menus", null, values)
            } else {
                db.update("menus", values, "id = ?", arrayOf(menuId.toString()))
                db.delete("menu_variant_groups", "menu_id = ?", arrayOf(menuId.toString()))
                menuId
            }

            variantGroupIds.distinct().forEach { groupId ->
                db.insert(
                    "menu_variant_groups",
                    null,
                    ContentValues().apply {
                        put("menu_id", targetMenuId)
                        put("variant_group_id", groupId)
                    },
                )
            }

            db.setTransactionSuccessful()
            return targetMenuId
        } finally {
            db.endTransaction()
        }
    }

    fun deleteMenu(menuId: Long) {
        val db = dbHelper.writableDatabase
        db.delete("menus", "id = ?", arrayOf(menuId.toString()))
    }

    fun upsertVariantGroupWithOptions(
        storeId: Long,
        groupId: Long?,
        name: String,
        minSelect: Int = 0,
        maxSelect: Int? = 1,
        options: List<Pair<String, Int>>,
    ): Long {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val values = ContentValues().apply {
                put("store_id", storeId)
                put("name", name.trim())
                put("is_required", if (minSelect > 0) 1 else 0)
                put("allow_multiple", if (maxSelect == null || maxSelect > 1) 1 else 0)
                put("min_select", minSelect)
                if (maxSelect != null) {
                    put("max_select", maxSelect)
                } else {
                    putNull("max_select")
                }
            }

            val targetGroupId = if (groupId == null) {
                db.insertOrThrow("variant_groups", null, values)
            } else {
                db.update("variant_groups", values, "id = ?", arrayOf(groupId.toString()))
                db.delete("variant_options", "variant_group_id = ?", arrayOf(groupId.toString()))
                groupId
            }

            options.forEachIndexed { index, (optionName, additionalPrice) ->
                if (optionName.isNotBlank()) {
                    db.insert(
                        "variant_options",
                        null,
                        ContentValues().apply {
                            put("variant_group_id", targetGroupId)
                            put("name", optionName.trim())
                            put("additional_price_idr", additionalPrice)
                            put("sort_order", index + 1)
                        },
                    )
                }
            }

            db.setTransactionSuccessful()
            return targetGroupId
        } finally {
            db.endTransaction()
        }
    }

    fun deleteVariantGroup(groupId: Long) {
        val db = dbHelper.writableDatabase
        db.delete("variant_groups", "id = ?", arrayOf(groupId.toString()))
    }

    fun upsertCategory(
        storeId: Long,
        categoryId: Long?,
        name: String,
        sortOrder: Int,
    ): Long {
        val cleanName = name.trim()
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("store_id", storeId)
            put("name", cleanName)
            put("sort_order", sortOrder)
        }
        return if (categoryId == null) {
            db.insertOrThrow("categories", null, values)
        } else {
            db.execSQL(
                "UPDATE categories SET name = ?, sort_order = ?, updated_at = datetime('now', 'localtime') WHERE id = ?",
                arrayOf(cleanName, sortOrder, categoryId),
            )
            categoryId
        }
    }

    fun deleteCategory(categoryId: Long) {
        val db = dbHelper.writableDatabase
        db.delete("categories", "id = ?", arrayOf(categoryId.toString()))
    }

    fun getAdditionalCharges(storeId: Long): List<AdditionalChargeEntity> {
        val db = dbHelper.readableDatabase
        val result = mutableListOf<AdditionalChargeEntity>()
        db.rawQuery(
            """
            SELECT id, store_id, name, charge_type, amount_value, is_active, is_default_applied, sort_order
            FROM additional_charges
            WHERE store_id = ?
            ORDER BY sort_order ASC, id ASC
            """.trimIndent(),
            arrayOf(storeId.toString()),
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    AdditionalChargeEntity(
                        id = cursor.getLong(0),
                        storeId = cursor.getLong(1),
                        name = cursor.getString(2),
                        chargeType = DbChargeType.fromDb(cursor.getString(3)),
                        amountValue = cursor.getInt(4),
                        isActive = cursor.getInt(5) == 1,
                        isDefaultApplied = cursor.getInt(6) == 1,
                        sortOrder = cursor.getInt(7),
                    ),
                )
            }
        }
        return result
    }

    fun upsertAdditionalCharge(
        storeId: Long,
        chargeId: Long?,
        name: String,
        chargeType: DbChargeType,
        amountValue: Int,
        isActive: Boolean,
        isDefaultApplied: Boolean,
        sortOrder: Int,
    ): Long {
        val cleanName = name.trim()
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("store_id", storeId)
            put("name", cleanName)
            put("charge_type", chargeType.dbValue)
            put("amount_value", amountValue.coerceAtLeast(0))
            put("is_active", if (isActive) 1 else 0)
            put("is_default_applied", if (isDefaultApplied) 1 else 0)
            put("sort_order", sortOrder)
        }
        return if (chargeId == null) {
            db.insertOrThrow("additional_charges", null, values)
        } else {
            db.execSQL(
                """
                UPDATE additional_charges
                SET name = ?, charge_type = ?, amount_value = ?, is_active = ?,
                    is_default_applied = ?, sort_order = ?, updated_at = datetime('now', 'localtime')
                WHERE id = ?
                """.trimIndent(),
                arrayOf(
                    cleanName,
                    chargeType.dbValue,
                    amountValue.coerceAtLeast(0),
                    if (isActive) 1 else 0,
                    if (isDefaultApplied) 1 else 0,
                    sortOrder,
                    chargeId,
                ),
            )
            chargeId
        }
    }

    fun deleteAdditionalCharge(chargeId: Long) {
        val db = dbHelper.writableDatabase
        db.delete("additional_charges", "id = ?", arrayOf(chargeId.toString()))
    }

    private fun loadOptionsByGroup(db: SQLiteDatabase): Map<Long, List<VariantOptionEntity>> {
        val map = mutableMapOf<Long, MutableList<VariantOptionEntity>>()
        db.rawQuery(
            "SELECT id, variant_group_id, name, additional_price_idr, sort_order FROM variant_options ORDER BY sort_order ASC, id ASC",
            null,
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val groupId = cursor.getLong(1)
                map.getOrPut(groupId) { mutableListOf() }.add(
                    VariantOptionEntity(
                        id = cursor.getLong(0),
                        variantGroupId = groupId,
                        name = cursor.getString(2),
                        additionalPriceIdr = cursor.getInt(3),
                        sortOrder = cursor.getInt(4),
                    ),
                )
            }
        }
        return map
    }

    private fun loadAttachedMenuCounts(db: SQLiteDatabase): Map<Long, Int> {
        val counts = mutableMapOf<Long, Int>()
        db.rawQuery(
            "SELECT variant_group_id, COUNT(*) FROM menu_variant_groups GROUP BY variant_group_id",
            null,
        ).use { cursor ->
            while (cursor.moveToNext()) {
                counts[cursor.getLong(0)] = cursor.getInt(1)
            }
        }
        return counts
    }
}
