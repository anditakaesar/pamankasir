package com.anditakaesar.pamankasir.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class PamanKasirDbHelper(
    context: Context,
    databaseName: String = DATABASE_NAME,
) : SQLiteOpenHelper(context, databaseName, null, DATABASE_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE stores (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                address TEXT,
                phone TEXT,
                currency_code TEXT NOT NULL DEFAULT 'IDR',
                tax_rate_bps INTEGER NOT NULL DEFAULT 0,
                created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                updated_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE categories (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                store_id INTEGER NOT NULL,
                name TEXT NOT NULL,
                sort_order INTEGER NOT NULL DEFAULT 0,
                created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                updated_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE CASCADE,
                UNIQUE (store_id, name)
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE menus (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                store_id INTEGER NOT NULL,
                category_id INTEGER,
                name TEXT NOT NULL,
                price_idr INTEGER NOT NULL,
                image_uri TEXT,
                is_active INTEGER NOT NULL DEFAULT 1,
                created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                updated_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE CASCADE,
                FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX idx_menus_store_active ON menus(store_id, is_active)")
        db.execSQL("CREATE INDEX idx_menus_category ON menus(category_id)")

        db.execSQL(
            """
            CREATE TABLE variant_groups (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                store_id INTEGER NOT NULL,
                name TEXT NOT NULL,
                is_required INTEGER NOT NULL DEFAULT 0,
                allow_multiple INTEGER NOT NULL DEFAULT 0,
                min_select INTEGER NOT NULL DEFAULT 0,
                max_select INTEGER,
                created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                updated_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE CASCADE,
                UNIQUE (store_id, name)
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE variant_options (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                variant_group_id INTEGER NOT NULL,
                name TEXT NOT NULL,
                additional_price_idr INTEGER NOT NULL DEFAULT 0,
                sort_order INTEGER NOT NULL DEFAULT 0,
                created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                updated_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                FOREIGN KEY (variant_group_id) REFERENCES variant_groups(id) ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX idx_variant_options_group ON variant_options(variant_group_id)")

        db.execSQL(
            """
            CREATE TABLE menu_variant_groups (
                menu_id INTEGER NOT NULL,
                variant_group_id INTEGER NOT NULL,
                PRIMARY KEY (menu_id, variant_group_id),
                FOREIGN KEY (menu_id) REFERENCES menus(id) ON DELETE CASCADE,
                FOREIGN KEY (variant_group_id) REFERENCES variant_groups(id) ON DELETE CASCADE
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE orders (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                store_id INTEGER NOT NULL,
                order_number TEXT NOT NULL UNIQUE,
                type TEXT NOT NULL DEFAULT 'dine_in',
                customer_name TEXT,
                note TEXT,
                subtotal_idr INTEGER NOT NULL DEFAULT 0,
                discount_idr INTEGER NOT NULL DEFAULT 0,
                tax_idr INTEGER NOT NULL DEFAULT 0,
                charges_idr INTEGER NOT NULL DEFAULT 0,
                total_idr INTEGER NOT NULL DEFAULT 0,
                status TEXT NOT NULL DEFAULT 'draft',
                created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                updated_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX idx_orders_store_status_date ON orders(store_id, status, created_at)")
        db.execSQL("CREATE INDEX idx_orders_customer ON orders(customer_name)")

        db.execSQL(
            """
            CREATE TABLE order_items (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                order_id INTEGER NOT NULL,
                menu_id INTEGER,
                menu_name_snapshot TEXT NOT NULL,
                variant_summary TEXT,
                variant_signature TEXT NOT NULL DEFAULT '',
                note TEXT,
                unit_price_idr INTEGER NOT NULL,
                quantity INTEGER NOT NULL DEFAULT 1,
                line_total_idr INTEGER NOT NULL,
                FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
                FOREIGN KEY (menu_id) REFERENCES menus(id) ON DELETE SET NULL,
                UNIQUE (order_id, menu_id, variant_signature)
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX idx_order_items_order ON order_items(order_id)")
        db.execSQL("CREATE INDEX idx_order_items_menu ON order_items(menu_id)")

        db.execSQL(
            """
            CREATE TABLE order_item_variants (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                order_item_id INTEGER NOT NULL,
                variant_option_id INTEGER,
                group_name_snapshot TEXT NOT NULL,
                option_name_snapshot TEXT NOT NULL,
                additional_price_idr INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY (order_item_id) REFERENCES order_items(id) ON DELETE CASCADE,
                FOREIGN KEY (variant_option_id) REFERENCES variant_options(id) ON DELETE SET NULL
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX idx_order_item_variants_item ON order_item_variants(order_item_id)")

        db.execSQL(
            """
            CREATE TABLE payments (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                order_id INTEGER NOT NULL UNIQUE,
                method TEXT NOT NULL DEFAULT 'cash',
                amount_due_idr INTEGER NOT NULL,
                cash_received_idr INTEGER,
                change_due_idr INTEGER,
                paid_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE additional_charges (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                store_id INTEGER NOT NULL,
                name TEXT NOT NULL,
                charge_type TEXT NOT NULL DEFAULT 'percentage',
                amount_value INTEGER NOT NULL,
                is_active INTEGER NOT NULL DEFAULT 1,
                is_default_applied INTEGER NOT NULL DEFAULT 1,
                sort_order INTEGER NOT NULL DEFAULT 0,
                created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                updated_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE CASCADE,
                UNIQUE (store_id, name)
            )
            """.trimIndent(),
        )

        db.execSQL(
            """
            CREATE TABLE order_charges (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                order_id INTEGER NOT NULL,
                charge_id INTEGER,
                name_snapshot TEXT NOT NULL,
                charge_type_snapshot TEXT NOT NULL,
                amount_value_snapshot INTEGER NOT NULL,
                computed_amount_idr INTEGER NOT NULL,
                FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
                FOREIGN KEY (charge_id) REFERENCES additional_charges(id) ON DELETE SET NULL,
                UNIQUE (order_id, charge_id)
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX idx_order_charges_order ON order_charges(order_id)")

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE order_items ADD COLUMN note TEXT")
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE orders ADD COLUMN discount_idr INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE orders ADD COLUMN charges_idr INTEGER NOT NULL DEFAULT 0")
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS additional_charges (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    store_id INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    charge_type TEXT NOT NULL DEFAULT 'percentage',
                    amount_value INTEGER NOT NULL,
                    is_active INTEGER NOT NULL DEFAULT 1,
                    is_default_applied INTEGER NOT NULL DEFAULT 1,
                    sort_order INTEGER NOT NULL DEFAULT 0,
                    created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                    updated_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                    FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE CASCADE,
                    UNIQUE (store_id, name)
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS order_charges (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    order_id INTEGER NOT NULL,
                    charge_id INTEGER,
                    name_snapshot TEXT NOT NULL,
                    charge_type_snapshot TEXT NOT NULL,
                    amount_value_snapshot INTEGER NOT NULL,
                    computed_amount_idr INTEGER NOT NULL,
                    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
                    FOREIGN KEY (charge_id) REFERENCES additional_charges(id) ON DELETE SET NULL,
                    UNIQUE (order_id, charge_id)
                )
                """.trimIndent(),
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_order_charges_order ON order_charges(order_id)")
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE variant_groups ADD COLUMN min_select INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE variant_groups ADD COLUMN max_select INTEGER")
            db.execSQL(
                """
                UPDATE variant_groups
                SET min_select = CASE WHEN is_required = 1 THEN 1 ELSE 0 END,
                    max_select = CASE WHEN allow_multiple = 1 THEN NULL ELSE 1 END
                """.trimIndent(),
            )
        }
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        val storeId = db.insert(
            "stores",
            null,
            ContentValues().apply {
                put("name", "Kopi & Co.")
                put("address", "Jl. Senopati No. 45, Jakarta Selatan")
                put("phone", "+62 812-3456-7890")
                put("currency_code", "IDR")
                put("tax_rate_bps", 0)
            },
        )

        val coffeeId = insertCategory(db, storeId, "Coffee", 1)
        val teaId = insertCategory(db, storeId, "Tea", 2)
        val bakeryId = insertCategory(db, storeId, "Bakery", 3)

        val cupSizeGroupId = insertVariantGroup(db, storeId, "Cup Size", minSelect = 1, maxSelect = 1)
        insertVariantOption(db, cupSizeGroupId, "Regular", 0, 1)
        insertVariantOption(db, cupSizeGroupId, "Large", 6_000, 2)

        val milkGroupId = insertVariantGroup(db, storeId, "Milk Option", minSelect = 0, maxSelect = 1)
        insertVariantOption(db, milkGroupId, "Whole Milk", 0, 1)
        insertVariantOption(db, milkGroupId, "Oat Milk", 5_000, 2)

        val sugarGroupId = insertVariantGroup(db, storeId, "Sugar Level", minSelect = 0, maxSelect = 1)
        insertVariantOption(db, sugarGroupId, "Normal", 0, 1)
        insertVariantOption(db, sugarGroupId, "Less Sugar", 0, 2)
        insertVariantOption(db, sugarGroupId, "No Sugar", 0, 3)

        val icedOatLatteId = insertMenu(db, storeId, coffeeId, "Iced Oat Latte", 35_000, isActive = true)
        attachVariantGroup(db, icedOatLatteId, cupSizeGroupId)
        attachVariantGroup(db, icedOatLatteId, milkGroupId)
        attachVariantGroup(db, icedOatLatteId, sugarGroupId)

        val espressoId = insertMenu(db, storeId, coffeeId, "Espresso", 25_000, isActive = true)
        attachVariantGroup(db, espressoId, cupSizeGroupId)

        val matchaId = insertMenu(db, storeId, teaId, "Matcha Latte", 32_000, isActive = true)
        attachVariantGroup(db, matchaId, cupSizeGroupId)
        attachVariantGroup(db, matchaId, sugarGroupId)

        insertMenu(db, storeId, bakeryId, "Butter Croissant", 28_000, isActive = true)
        insertMenu(db, storeId, coffeeId, "Cold Brew", 30_000, isActive = true)
        insertMenu(db, storeId, bakeryId, "Almond Tart", 38_000, isActive = true)
        insertMenu(db, storeId, bakeryId, "Cinnamon Roll", 30_000, isActive = false)
    }

    private fun insertCategory(db: SQLiteDatabase, storeId: Long, name: String, sortOrder: Int): Long =
        db.insert(
            "categories",
            null,
            ContentValues().apply {
                put("store_id", storeId)
                put("name", name)
                put("sort_order", sortOrder)
            },
        )

    private fun insertVariantGroup(
        db: SQLiteDatabase,
        storeId: Long,
        name: String,
        minSelect: Int,
        maxSelect: Int?,
    ): Long = db.insert(
        "variant_groups",
        null,
        ContentValues().apply {
            put("store_id", storeId)
            put("name", name)
            put("is_required", if (minSelect > 0) 1 else 0)
            put("allow_multiple", if (maxSelect == null || maxSelect > 1) 1 else 0)
            put("min_select", minSelect)
            if (maxSelect != null) {
                put("max_select", maxSelect)
            } else {
                putNull("max_select")
            }
        },
    )

    private fun insertVariantOption(
        db: SQLiteDatabase,
        groupId: Long,
        name: String,
        additionalPriceIdr: Int,
        sortOrder: Int,
    ): Long = db.insert(
        "variant_options",
        null,
        ContentValues().apply {
            put("variant_group_id", groupId)
            put("name", name)
            put("additional_price_idr", additionalPriceIdr)
            put("sort_order", sortOrder)
        },
    )

    private fun insertMenu(
        db: SQLiteDatabase,
        storeId: Long,
        categoryId: Long,
        name: String,
        priceIdr: Int,
        isActive: Boolean,
    ): Long = db.insert(
        "menus",
        null,
        ContentValues().apply {
            put("store_id", storeId)
            put("category_id", categoryId)
            put("name", name)
            put("price_idr", priceIdr)
            put("is_active", if (isActive) 1 else 0)
        },
    )

    private fun attachVariantGroup(db: SQLiteDatabase, menuId: Long, groupId: Long) {
        db.insert(
            "menu_variant_groups",
            null,
            ContentValues().apply {
                put("menu_id", menuId)
                put("variant_group_id", groupId)
            },
        )
    }

    companion object {
        private const val DATABASE_NAME = "paman_kasir.db"
        private const val DATABASE_VERSION = 4
    }
}
