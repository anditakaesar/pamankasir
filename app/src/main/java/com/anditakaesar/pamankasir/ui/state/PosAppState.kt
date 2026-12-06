package com.anditakaesar.pamankasir.ui.state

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
import com.anditakaesar.pamankasir.data.repository.PosRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PosAppState(
    private val repository: PosRepository,
    private val scope: CoroutineScope,
) {
    val store: StateFlow<StoreEntity?> = repository.store
    val categories: StateFlow<List<CategoryEntity>> = repository.categories
    val menus: StateFlow<List<MenuWithVariants>> = repository.menus
    val variantGroups: StateFlow<List<VariantGroupWithOptions>> = repository.variantGroups
    val additionalCharges: StateFlow<List<AdditionalChargeEntity>> = repository.additionalCharges
    val draftOrder: StateFlow<DraftOrderWithItems?> = repository.draftOrder
    val paidOrders: StateFlow<List<OrderHistorySummary>> = repository.paidOrders

    init {
        scope.launch {
            repository.loadAll()
        }
    }

    fun addMenuToCart(
        menu: MenuWithVariants,
        selectedOptions: List<Pair<String, VariantOptionEntity>> = emptyList(),
        quantity: Int = 1,
        note: String? = null,
    ) {
        scope.launch {
            repository.addCartItem(menu, selectedOptions, quantity, note)
        }
    }

    fun decrementMenuInCart(menuId: Long) {
        scope.launch {
            repository.decrementMenuInCart(menuId)
        }
    }

    fun updateOrderItemQuantity(orderItemId: Long, quantity: Int) {
        scope.launch {
            repository.updateCartItemQuantity(orderItemId, quantity)
        }
    }

    fun updateDraftOrderMeta(
        orderId: Long,
        type: DbOrderType,
        customerName: String,
        note: String,
        discountIdr: Int = 0,
    ) {
        scope.launch {
            repository.updateDraftOrderMeta(orderId, type, customerName, note, discountIdr)
        }
    }

    fun toggleOrderCharge(
        orderId: Long,
        charge: AdditionalChargeEntity,
        enabled: Boolean,
        customAmountIdr: Int? = null,
    ) {
        scope.launch {
            repository.toggleDraftOrderCharge(orderId, charge, enabled, customAmountIdr)
        }
    }

    fun clearCart() {
        scope.launch {
            repository.clearDraftOrder()
        }
    }

    fun completePayment(
        method: DbPaymentMethod,
        cashReceivedIdr: Int?,
        onCompleted: (completedOrderId: Long?) -> Unit,
    ) {
        scope.launch {
            val orderId = repository.completePayment(method, cashReceivedIdr)
            onCompleted(orderId)
        }
    }

    suspend fun loadReceiptData(orderId: Long): ReceiptData? =
        repository.getReceiptData(orderId)

    fun setMenuActive(menuId: Long, isActive: Boolean) {
        scope.launch {
            repository.setMenuActive(menuId, isActive)
        }
    }

    fun saveMenu(
        menuId: Long?,
        name: String,
        priceIdr: Int,
        categoryId: Long?,
        imageUri: String?,
        isActive: Boolean,
        variantGroupIds: List<Long>,
        onSaved: () -> Unit,
    ) {
        scope.launch {
            repository.saveMenu(menuId, name, priceIdr, categoryId, imageUri, isActive, variantGroupIds)
            onSaved()
        }
    }

    fun deleteMenu(menuId: Long, onDeleted: () -> Unit) {
        scope.launch {
            repository.deleteMenu(menuId)
            onDeleted()
        }
    }

    fun saveVariantGroup(
        groupId: Long?,
        name: String,
        minSelect: Int,
        maxSelect: Int?,
        options: List<Pair<String, Int>>,
        onSaved: () -> Unit,
    ) {
        scope.launch {
            repository.saveVariantGroup(groupId, name, minSelect, maxSelect, options)
            onSaved()
        }
    }

    fun deleteVariantGroup(groupId: Long, onDeleted: () -> Unit) {
        scope.launch {
            repository.deleteVariantGroup(groupId)
            onDeleted()
        }
    }

    fun saveCategory(
        categoryId: Long?,
        name: String,
        sortOrder: Int,
        onSaved: () -> Unit = {},
    ) {
        scope.launch {
            repository.saveCategory(categoryId, name, sortOrder)
            onSaved()
        }
    }

    fun deleteCategory(categoryId: Long, onDeleted: () -> Unit = {}) {
        scope.launch {
            repository.deleteCategory(categoryId)
            onDeleted()
        }
    }

    fun saveAdditionalCharge(
        chargeId: Long?,
        name: String,
        chargeType: DbChargeType,
        amountValue: Int,
        isActive: Boolean,
        isDefaultApplied: Boolean,
        sortOrder: Int,
        onSaved: () -> Unit = {},
    ) {
        scope.launch {
            repository.saveAdditionalCharge(
                chargeId = chargeId,
                name = name,
                chargeType = chargeType,
                amountValue = amountValue,
                isActive = isActive,
                isDefaultApplied = isDefaultApplied,
                sortOrder = sortOrder,
            )
            onSaved()
        }
    }

    fun deleteAdditionalCharge(chargeId: Long, onDeleted: () -> Unit = {}) {
        scope.launch {
            repository.deleteAdditionalCharge(chargeId)
            onDeleted()
        }
    }

    fun updateStore(
        name: String,
        address: String,
        phone: String,
        onSaved: () -> Unit,
    ) {
        scope.launch {
            repository.updateStore(name, address, phone)
            onSaved()
        }
    }
}
