package com.anditakaesar.pamankasir.data.model

enum class DbOrderType(val dbValue: String, val label: String) {
    DINE_IN("dine_in", "Dine In"),
    TAKEAWAY("takeaway", "Takeaway");

    companion object {
        fun fromDb(value: String): DbOrderType =
            entries.firstOrNull { it.dbValue == value } ?: DINE_IN
    }
}

enum class DbOrderStatus(val dbValue: String) {
    DRAFT("draft"),
    PAID("paid"),
    CANCELLED("cancelled");

    companion object {
        fun fromDb(value: String): DbOrderStatus =
            entries.firstOrNull { it.dbValue == value } ?: DRAFT
    }
}

enum class DbPaymentMethod(val dbValue: String, val label: String) {
    CASH("cash", "Cash"),
    QRIS("qris", "QRIS"),
    CARD("card", "Card");

    companion object {
        fun fromDb(value: String): DbPaymentMethod =
            entries.firstOrNull { it.dbValue == value } ?: CASH
    }
}

enum class DbChargeType(val dbValue: String, val label: String) {
    FIXED("fixed", "Fixed Amount (Rp)"),
    PERCENTAGE("percentage", "Percentage (%)"),
    VARIABLE("variable", "Open Amount (Rp)");

    companion object {
        fun fromDb(value: String): DbChargeType =
            entries.firstOrNull { it.dbValue == value } ?: PERCENTAGE
    }
}

data class AdditionalChargeEntity(
    val id: Long,
    val storeId: Long,
    val name: String,
    val chargeType: DbChargeType,
    val amountValue: Int,
    val isActive: Boolean,
    val isDefaultApplied: Boolean,
    val sortOrder: Int,
)

data class OrderChargeEntity(
    val id: Long,
    val orderId: Long,
    val chargeId: Long?,
    val nameSnapshot: String,
    val chargeTypeSnapshot: DbChargeType,
    val amountValueSnapshot: Int,
    val computedAmountIdr: Int,
)

data class StoreEntity(
    val id: Long,
    val name: String,
    val address: String,
    val phone: String,
    val currencyCode: String,
    val taxRateBps: Int,
)

data class CategoryEntity(
    val id: Long,
    val storeId: Long,
    val name: String,
    val sortOrder: Int,
)

data class VariantOptionEntity(
    val id: Long,
    val variantGroupId: Long,
    val name: String,
    val additionalPriceIdr: Int,
    val sortOrder: Int,
)

data class VariantGroupWithOptions(
    val id: Long,
    val storeId: Long,
    val name: String,
    val minSelect: Int = 0,
    val maxSelect: Int? = 1,
    val options: List<VariantOptionEntity>,
    val attachedMenuCount: Int = 0,
) {
    val isRequired: Boolean get() = minSelect > 0
    val allowMultiple: Boolean get() = maxSelect == null || maxSelect > 1

    fun selectionRuleSummary(): String = when {
        minSelect == 0 && maxSelect == 1 -> "Optional • 0–1"
        minSelect == 1 && maxSelect == 1 -> "Required • 1"
        minSelect == 0 && maxSelect == null -> "Optional • Multiple"
        minSelect > 0 && maxSelect == null -> "Required • Min $minSelect"
        maxSelect != null && minSelect == maxSelect -> "Required • Pick $minSelect"
        maxSelect != null && minSelect == 0 -> "Optional • Up to $maxSelect"
        else -> "Pick $minSelect–$maxSelect"
    }
}

data class MenuWithVariants(
    val id: Long,
    val storeId: Long,
    val categoryId: Long?,
    val categoryName: String,
    val name: String,
    val priceIdr: Int,
    val imageUri: String?,
    val isActive: Boolean,
    val variantGroups: List<VariantGroupWithOptions>,
)

data class OrderItemEntity(
    val id: Long,
    val orderId: Long,
    val menuId: Long?,
    val categoryName: String,
    val menuNameSnapshot: String,
    val variantSummary: String?,
    val variantSignature: String,
    val unitPriceIdr: Int,
    val quantity: Int,
    val lineTotalIdr: Int,
    val note: String? = null,
)

data class OrderEntity(
    val id: Long,
    val storeId: Long,
    val orderNumber: String,
    val type: DbOrderType,
    val customerName: String?,
    val note: String?,
    val subtotalIdr: Int,
    val taxIdr: Int,
    val totalIdr: Int,
    val status: DbOrderStatus,
    val createdAt: String,
    val discountIdr: Int = 0,
    val chargesIdr: Int = 0,
)

data class DraftOrderWithItems(
    val order: OrderEntity,
    val items: List<OrderItemEntity>,
    val charges: List<OrderChargeEntity> = emptyList(),
) {
    val totalItemCount: Int
        get() = items.sumOf { it.quantity }
}

data class OrderHistorySummary(
    val orderId: Long,
    val orderNumber: String,
    val customerName: String,
    val type: DbOrderType,
    val paymentMethod: DbPaymentMethod,
    val itemCount: Int,
    val totalIdr: Int,
    val paidAt: String,
)
