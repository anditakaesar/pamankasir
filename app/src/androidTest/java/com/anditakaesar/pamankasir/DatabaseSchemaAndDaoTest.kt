package com.anditakaesar.pamankasir

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.anditakaesar.pamankasir.data.dao.CatalogDao
import com.anditakaesar.pamankasir.data.dao.OrderDao
import com.anditakaesar.pamankasir.data.dao.StoreDao
import com.anditakaesar.pamankasir.data.db.PamanKasirDbHelper
import com.anditakaesar.pamankasir.data.model.DbOrderType
import com.anditakaesar.pamankasir.data.model.DbPaymentMethod
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseSchemaAndDaoTest {

    private lateinit var dbHelper: PamanKasirDbHelper
    private lateinit var storeDao: StoreDao
    private lateinit var catalogDao: CatalogDao
    private lateinit var orderDao: OrderDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("test_paman_kasir.db")
        dbHelper = PamanKasirDbHelper(context, "test_paman_kasir.db")
        storeDao = StoreDao(dbHelper)
        catalogDao = CatalogDao(dbHelper)
        orderDao = OrderDao(dbHelper)
    }

    @After
    fun tearDown() {
        dbHelper.close()
    }

    @Test
    fun seedDataAndCartVariantGroupingAndCheckout() {
        val store = storeDao.getStore()
        assertEquals("Kopi & Co.", store.name)

        val menus = catalogDao.getMenusWithVariants(store.id)
        val latte = menus.first { it.name == "Iced Oat Latte" }
        val cupSizeGroup = latte.variantGroups.first { it.name == "Cup Size" }
        val regular = cupSizeGroup.options.first { it.name == "Regular" }
        val large = cupSizeGroup.options.first { it.name == "Large" }

        // Add Regular twice -> should merge into 1 line item with qty 2
        orderDao.addOrIncrementCartItem(store.id, latte, listOf("Cup Size" to regular), 1)
        orderDao.addOrIncrementCartItem(store.id, latte, listOf("Cup Size" to regular), 1)
        // Add Large once -> should be a separate line item
        orderDao.addOrIncrementCartItem(store.id, latte, listOf("Cup Size" to large), 1)

        val draft = orderDao.getDraftOrderWithItems(store.id)
        assertEquals(2, draft.items.size)
        assertEquals(3, draft.totalItemCount)
        assertEquals(35_000 * 2 + 41_000, draft.order.totalIdr)

        orderDao.updateDraftOrderMeta(store.id, draft.order.id, DbOrderType.TAKEAWAY, "Alex", "Less ice")
        orderDao.completePayment(store.id, draft.order.id, DbPaymentMethod.CASH, 150_000)

        val paidOrders = orderDao.getPaidOrders(store.id)
        assertEquals(1, paidOrders.size)
        assertEquals("Alex", paidOrders.first().customerName)
        assertEquals(DbOrderType.TAKEAWAY, paidOrders.first().type)
        assertEquals(111_000, paidOrders.first().totalIdr)

        // Deleting menu preserves past order item snapshot
        catalogDao.deleteMenu(latte.id)
        val remainingMenus = catalogDao.getMenusWithVariants(store.id)
        assertTrue(remainingMenus.none { it.id == latte.id })
        val postDeletePaid = orderDao.getPaidOrders(store.id)
        assertEquals(1, postDeletePaid.size)

        // Verify menu_id is null on past order_items
        dbHelper.readableDatabase.rawQuery(
            "SELECT menu_id, menu_name_snapshot FROM order_items WHERE order_id = ?",
            arrayOf(draft.order.id.toString()),
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertTrue(cursor.isNull(0))
            assertEquals("Iced Oat Latte", cursor.getString(1))
        }
        assertNull(orderDao.getDraftOrderWithItems(store.id).items.firstOrNull())
    }

    @Test
    fun variantGroupMinMaxRulesAndMultiSelectCartItem() {
        val store = storeDao.getStore()
        val toppingsId = catalogDao.upsertVariantGroupWithOptions(
            storeId = store.id,
            groupId = null,
            name = "Toppings",
            minSelect = 1,
            maxSelect = 2,
            options = listOf(
                "Boba" to 5_000,
                "Jelly" to 4_000,
                "Cheese Foam" to 6_000,
            ),
        )
        val unlimitedId = catalogDao.upsertVariantGroupWithOptions(
            storeId = store.id,
            groupId = null,
            name = "Add-ons",
            minSelect = 0,
            maxSelect = null,
            options = listOf("Extra Shot" to 7_000),
        )

        val groups = catalogDao.getVariantGroupsWithOptions(store.id)
        val toppings = groups.first { it.id == toppingsId }
        assertEquals(1, toppings.minSelect)
        assertEquals(2, toppings.maxSelect)
        assertTrue(toppings.isRequired)
        assertTrue(toppings.allowMultiple)

        val addons = groups.first { it.id == unlimitedId }
        assertEquals(0, addons.minSelect)
        assertNull(addons.maxSelect)
        assertTrue(!addons.isRequired)
        assertTrue(addons.allowMultiple)

        val latte = catalogDao.getMenusWithVariants(store.id).first { it.name == "Iced Oat Latte" }
        val boba = toppings.options.first { it.name == "Boba" }
        val jelly = toppings.options.first { it.name == "Jelly" }
        orderDao.addOrIncrementCartItem(
            storeId = store.id,
            menu = latte,
            selectedOptions = listOf("Toppings" to boba, "Toppings" to jelly),
            quantity = 1,
        )
        val draft = orderDao.getDraftOrderWithItems(store.id)
        assertEquals(1, draft.items.size)
        assertEquals(35_000 + 5_000 + 4_000, draft.items.first().unitPriceIdr)
        assertEquals("Boba • Jelly", draft.items.first().variantSummary)
    }
}
