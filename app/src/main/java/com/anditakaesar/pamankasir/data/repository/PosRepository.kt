package com.anditakaesar.pamankasir.data.repository

import com.anditakaesar.pamankasir.data.dao.CatalogDao
import com.anditakaesar.pamankasir.data.dao.OrderDao
import com.anditakaesar.pamankasir.data.dao.StoreDao
import com.anditakaesar.pamankasir.data.db.PamanKasirDbHelper
import com.anditakaesar.pamankasir.data.model.AdditionalChargeEntity
import com.anditakaesar.pamankasir.data.model.CategoryEntity
import com.anditakaesar.pamankasir.data.model.DbChargeType
import com.anditakaesar.pamankasir.data.model.DbOrderType
import com.anditakaesar.pamankasir.data.model.DbPaymentMethod
import com.anditakaesar.pamankasir.data.model.DraftOrderWithItems
import com.anditakaesar.pamankasir.data.model.MenuWithVariants
import com.anditakaesar.pamankasir.data.model.OrderHistorySummary
import com.anditakaesar.pamankasir.data.model.StoreEntity
import com.anditakaesar.pamankasir.data.model.VariantGroupWithOptions
import com.anditakaesar.pamankasir.data.model.VariantOptionEntity
import com.anditakaesar.pamankasir.data.printer.ReceiptData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class PosRepository(dbHelper: PamanKasirDbHelper) {
    private val storeDao = StoreDao(dbHelper)
    private val catalogDao = CatalogDao(dbHelper)
    private val orderDao = OrderDao(dbHelper)

    private val _store = MutableStateFlow<StoreEntity?>(null)
    val store: StateFlow<StoreEntity?> = _store.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoryEntity>>(emptyList())
    val categories: StateFlow<List<CategoryEntity>> = _categories.asStateFlow()

    private val _menus = MutableStateFlow<List<MenuWithVariants>>(emptyList())
    val menus: StateFlow<List<MenuWithVariants>> = _menus.asStateFlow()

    private val _variantGroups = MutableStateFlow<List<VariantGroupWithOptions>>(emptyList())
    val variantGroups: StateFlow<List<VariantGroupWithOptions>> = _variantGroups.asStateFlow()

    private val _additionalCharges = MutableStateFlow<List<AdditionalChargeEntity>>(emptyList())
    val additionalCharges: StateFlow<List<AdditionalChargeEntity>> = _additionalCharges.asStateFlow()

    private val _draftOrder = MutableStateFlow<DraftOrderWithItems?>(null)
    val draftOrder: StateFlow<DraftOrderWithItems?> = _draftOrder.asStateFlow()

    private val _paidOrders = MutableStateFlow<List<OrderHistorySummary>>(emptyList())
    val paidOrders: StateFlow<List<OrderHistorySummary>> = _paidOrders.asStateFlow()

    suspend fun loadAll() = withContext(Dispatchers.IO) {
        val currentStore = storeDao.getStore()
        _store.value = currentStore
        _categories.value = catalogDao.getCategories(currentStore.id)
        _variantGroups.value = catalogDao.getVariantGroupsWithOptions(currentStore.id)
        _additionalCharges.value = catalogDao.getAdditionalCharges(currentStore.id)
        _menus.value = catalogDao.getMenusWithVariants(currentStore.id)
        _draftOrder.value = orderDao.getDraftOrderWithItems(currentStore.id)
        _paidOrders.value = orderDao.getPaidOrders(currentStore.id)
    }

    suspend fun updateStore(name: String, address: String, phone: String) = withContext(Dispatchers.IO) {
        val currentStore = _store.value ?: storeDao.getStore()
        storeDao.updateStore(currentStore.id, name, address, phone)
        _store.value = storeDao.getStore()
    }

    suspend fun setMenuActive(menuId: Long, isActive: Boolean) = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        catalogDao.setMenuActive(menuId, isActive)
        _menus.value = catalogDao.getMenusWithVariants(storeId)
    }

    suspend fun saveMenu(
        menuId: Long?,
        name: String,
        priceIdr: Int,
        categoryId: Long?,
        imageUri: String?,
        isActive: Boolean,
        variantGroupIds: List<Long>,
    ) = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        catalogDao.upsertMenu(
            storeId = storeId,
            menuId = menuId,
            name = name,
            priceIdr = priceIdr,
            categoryId = categoryId,
            imageUri = imageUri,
            isActive = isActive,
            variantGroupIds = variantGroupIds,
        )
        _variantGroups.value = catalogDao.getVariantGroupsWithOptions(storeId)
        _menus.value = catalogDao.getMenusWithVariants(storeId)
    }

    suspend fun deleteMenu(menuId: Long) = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        catalogDao.deleteMenu(menuId)
        _variantGroups.value = catalogDao.getVariantGroupsWithOptions(storeId)
        _menus.value = catalogDao.getMenusWithVariants(storeId)
        _draftOrder.value = orderDao.getDraftOrderWithItems(storeId)
    }

    suspend fun saveVariantGroup(
        groupId: Long?,
        name: String,
        minSelect: Int,
        maxSelect: Int?,
        options: List<Pair<String, Int>>,
    ) = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        catalogDao.upsertVariantGroupWithOptions(storeId, groupId, name, minSelect, maxSelect, options)
        _variantGroups.value = catalogDao.getVariantGroupsWithOptions(storeId)
        _menus.value = catalogDao.getMenusWithVariants(storeId)
    }

    suspend fun deleteVariantGroup(groupId: Long) = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        catalogDao.deleteVariantGroup(groupId)
        _variantGroups.value = catalogDao.getVariantGroupsWithOptions(storeId)
        _menus.value = catalogDao.getMenusWithVariants(storeId)
    }

    suspend fun saveCategory(
        categoryId: Long?,
        name: String,
        sortOrder: Int,
    ) = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        catalogDao.upsertCategory(storeId, categoryId, name, sortOrder)
        _categories.value = catalogDao.getCategories(storeId)
        _menus.value = catalogDao.getMenusWithVariants(storeId)
        _draftOrder.value = orderDao.getDraftOrderWithItems(storeId)
    }

    suspend fun deleteCategory(categoryId: Long) = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        catalogDao.deleteCategory(categoryId)
        _categories.value = catalogDao.getCategories(storeId)
        _menus.value = catalogDao.getMenusWithVariants(storeId)
        _draftOrder.value = orderDao.getDraftOrderWithItems(storeId)
    }

    suspend fun saveAdditionalCharge(
        chargeId: Long?,
        name: String,
        chargeType: DbChargeType,
        amountValue: Int,
        isActive: Boolean,
        isDefaultApplied: Boolean,
        sortOrder: Int,
    ) = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        catalogDao.upsertAdditionalCharge(
            storeId = storeId,
            chargeId = chargeId,
            name = name,
            chargeType = chargeType,
            amountValue = amountValue,
            isActive = isActive,
            isDefaultApplied = isDefaultApplied,
            sortOrder = sortOrder,
        )
        _additionalCharges.value = catalogDao.getAdditionalCharges(storeId)
    }

    suspend fun deleteAdditionalCharge(chargeId: Long) = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        catalogDao.deleteAdditionalCharge(chargeId)
        _additionalCharges.value = catalogDao.getAdditionalCharges(storeId)
        _draftOrder.value = orderDao.getDraftOrderWithItems(storeId)
    }

    suspend fun addCartItem(
        menu: MenuWithVariants,
        selectedOptions: List<Pair<String, VariantOptionEntity>>,
        quantity: Int,
        note: String? = null,
    ) = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        orderDao.addOrIncrementCartItem(storeId, menu, selectedOptions, quantity, note)
        _draftOrder.value = orderDao.getDraftOrderWithItems(storeId)
    }

    suspend fun decrementMenuInCart(menuId: Long) = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        orderDao.decrementMenuOrderItem(storeId, menuId)
        _draftOrder.value = orderDao.getDraftOrderWithItems(storeId)
    }

    suspend fun updateCartItemQuantity(orderItemId: Long, newQuantity: Int) = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        orderDao.updateCartItemQuantity(storeId, orderItemId, newQuantity)
        _draftOrder.value = orderDao.getDraftOrderWithItems(storeId)
    }

    suspend fun updateDraftOrderMeta(
        orderId: Long,
        type: DbOrderType,
        customerName: String,
        note: String,
        discountIdr: Int = 0,
    ) = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        orderDao.updateDraftOrderMeta(storeId, orderId, type, customerName, note, discountIdr)
        _draftOrder.value = orderDao.getDraftOrderWithItems(storeId)
    }

    suspend fun toggleDraftOrderCharge(
        orderId: Long,
        charge: AdditionalChargeEntity,
        enabled: Boolean,
        customAmountIdr: Int? = null,
    ) = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        orderDao.toggleDraftOrderCharge(storeId, orderId, charge, enabled, customAmountIdr)
        _draftOrder.value = orderDao.getDraftOrderWithItems(storeId)
    }

    suspend fun clearDraftOrder() = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        val draft = _draftOrder.value ?: orderDao.getDraftOrderWithItems(storeId)
        orderDao.clearDraftOrder(storeId, draft.order.id)
        _draftOrder.value = orderDao.getDraftOrderWithItems(storeId)
    }

    suspend fun completePayment(
        method: DbPaymentMethod,
        cashReceivedIdr: Int?,
    ): Long? = withContext(Dispatchers.IO) {
        val storeId = currentStoreId()
        val draft = _draftOrder.value ?: orderDao.getDraftOrderWithItems(storeId)
        val completedOrderId = if (draft.items.isNotEmpty()) {
            orderDao.completePayment(storeId, draft.order.id, method, cashReceivedIdr)
            draft.order.id
        } else {
            null
        }
        _draftOrder.value = orderDao.getDraftOrderWithItems(storeId)
        _paidOrders.value = orderDao.getPaidOrders(storeId)
        completedOrderId
    }

    suspend fun getReceiptData(orderId: Long): ReceiptData? = withContext(Dispatchers.IO) {
        orderDao.getReceiptDataForOrder(orderId)
    }

    private fun currentStoreId(): Long = _store.value?.id ?: storeDao.getStore().id
}
