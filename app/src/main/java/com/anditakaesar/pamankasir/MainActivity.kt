package com.anditakaesar.pamankasir

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import com.anditakaesar.pamankasir.data.db.PamanKasirDbHelper
import com.anditakaesar.pamankasir.data.model.AdditionalChargeEntity
import com.anditakaesar.pamankasir.data.model.MenuWithVariants
import com.anditakaesar.pamankasir.data.model.VariantGroupWithOptions
import com.anditakaesar.pamankasir.data.printer.BluetoothPrinterManager
import com.anditakaesar.pamankasir.data.repository.PosRepository
import com.anditakaesar.pamankasir.ui.components.PosBottomDestination
import com.anditakaesar.pamankasir.ui.menu.CategoriesScreen
import com.anditakaesar.pamankasir.ui.menu.EditMenuItemScreen
import com.anditakaesar.pamankasir.ui.menu.EditMenuScreen
import com.anditakaesar.pamankasir.ui.menu.EditVariantScreen
import com.anditakaesar.pamankasir.ui.menu.VariantsScreen
import com.anditakaesar.pamankasir.ui.more.AdditionalChargesScreen
import com.anditakaesar.pamankasir.ui.more.EditChargeScreen
import com.anditakaesar.pamankasir.ui.more.LegalDocumentScreen
import com.anditakaesar.pamankasir.ui.more.MoreScreen
import com.anditakaesar.pamankasir.ui.more.PrinterSettingsScreen
import com.anditakaesar.pamankasir.ui.more.StoreDetailScreen
import com.anditakaesar.pamankasir.ui.more.WhatsAppTemplateScreen
import com.anditakaesar.pamankasir.ui.order.OrderDetailScreen
import com.anditakaesar.pamankasir.ui.order.PaymentScreen
import com.anditakaesar.pamankasir.ui.orders.OrdersScreen
import com.anditakaesar.pamankasir.ui.sales.SalesScreen
import com.anditakaesar.pamankasir.ui.state.PosAppState
import com.anditakaesar.pamankasir.ui.state.loadAppLanguage
import com.anditakaesar.pamankasir.ui.state.saveAppLanguage
import com.anditakaesar.pamankasir.ui.state.withAppLocale
import com.anditakaesar.pamankasir.ui.state.wrapWithAppLocale
import com.anditakaesar.pamankasir.ui.theme.PamanKasirTheme

private enum class AppRoute {
    SALES,
    ORDER_DETAIL,
    PAYMENT,
    ORDERS,
    EDIT_MENU,
    EDIT_MENU_ITEM,
    VARIANTS,
    EDIT_VARIANT,
    CATEGORIES,
    MORE,
    STORE_DETAIL,
    PRINTER_SETTINGS,
    WHATSAPP_TEMPLATE,
    ADDITIONAL_CHARGES,
    EDIT_CHARGE,
    LICENSE,
    EULA,
}

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.withAppLocale(loadAppLanguage(newBase)))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PamanKasirTheme {
                PamanKasirApp()
            }
        }
    }
}

@Composable
private fun PamanKasirApp() {
    val baseContext = LocalContext.current
    val appContext = baseContext.applicationContext
    val activityResultRegistryOwner = LocalActivityResultRegistryOwner.current
    var currentLanguage by remember { mutableStateOf(loadAppLanguage(appContext)) }
    val localizedContext = remember(baseContext, currentLanguage) {
        baseContext.wrapWithAppLocale(currentLanguage)
    }
    val scope = rememberCoroutineScope()
    val printerManager = remember { BluetoothPrinterManager(appContext) }
    val appState = remember {
        val dbHelper = PamanKasirDbHelper(appContext)
        val repository = PosRepository(dbHelper)
        PosAppState(repository, scope)
    }

    val store by appState.store.collectAsState()
    val categories by appState.categories.collectAsState()
    val menus by appState.menus.collectAsState()
    val variantGroups by appState.variantGroups.collectAsState()
    val additionalCharges by appState.additionalCharges.collectAsState()
    val draftOrder by appState.draftOrder.collectAsState()
    val paidOrders by appState.paidOrders.collectAsState()

    val backStack = remember { mutableStateListOf(AppRoute.SALES) }
    val currentRoute = backStack.last()

    var editingMenu by remember { mutableStateOf<MenuWithVariants?>(null) }
    var editingVariantGroup by remember { mutableStateOf<VariantGroupWithOptions?>(null) }
    var editingCharge by remember { mutableStateOf<AdditionalChargeEntity?>(null) }
    var pendingReceiptOrderId by remember { mutableStateOf<Long?>(null) }

    fun navigateToTab(destination: PosBottomDestination) {
        val target = when (destination) {
            PosBottomDestination.SALES -> AppRoute.SALES
            PosBottomDestination.ORDERS -> AppRoute.ORDERS
            PosBottomDestination.EDIT_MENU -> AppRoute.EDIT_MENU
            PosBottomDestination.MORE -> AppRoute.MORE
        }
        backStack.clear()
        backStack.add(target)
    }

    fun push(route: AppRoute) {
        backStack.add(route)
    }

    fun pop() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    BackHandler(enabled = backStack.size > 1) {
        pop()
    }

    val providedValues = buildList {
        add(LocalContext provides localizedContext)
        add(LocalConfiguration provides localizedContext.resources.configuration)
        add(LocalResources provides localizedContext.resources)
        if (activityResultRegistryOwner != null) {
            add(LocalActivityResultRegistryOwner provides activityResultRegistryOwner)
        }
    }.toTypedArray()

    CompositionLocalProvider(*providedValues) {
        when (currentRoute) {
        AppRoute.SALES -> SalesScreen(
            storeName = store?.name ?: "Kopi & Co.",
            categories = categories,
            menus = menus,
            draftOrder = draftOrder,
            onSelectTab = ::navigateToTab,
            onAddMenuToCart = appState::addMenuToCart,
            onDecrementMenu = appState::decrementMenuInCart,
            onUpdateItemQuantity = appState::updateOrderItemQuantity,
            onClearCart = appState::clearCart,
            onOrderDetailClick = { push(AppRoute.ORDER_DETAIL) },
        )
        AppRoute.ORDER_DETAIL -> OrderDetailScreen(
            draftOrder = draftOrder,
            store = store,
            additionalCharges = additionalCharges,
            onBackClick = ::pop,
            onUpdateItemQuantity = appState::updateOrderItemQuantity,
            onClearCart = appState::clearCart,
            onUpdateMeta = appState::updateDraftOrderMeta,
            onToggleOrderCharge = appState::toggleOrderCharge,
            onProceedToPaymentClick = { push(AppRoute.PAYMENT) },
        )
        AppRoute.PAYMENT -> PaymentScreen(
            draftOrder = draftOrder,
            store = store,
            onBackClick = ::pop,
            onPrintReceipt = printerManager::printReceipt,
            onConfirmPaymentClick = { method, cashReceived ->
                appState.completePayment(method, cashReceived) { completedOrderId ->
                    pendingReceiptOrderId = completedOrderId
                    backStack.clear()
                    backStack.add(AppRoute.ORDERS)
                }
            },
        )
        AppRoute.ORDERS -> OrdersScreen(
            orders = paidOrders,
            initialReceiptOrderId = pendingReceiptOrderId,
            onConsumeInitialReceipt = { pendingReceiptOrderId = null },
            onLoadReceiptData = appState::loadReceiptData,
            onPrintReceipt = printerManager::printReceipt,
            onSelectTab = ::navigateToTab,
        )
        AppRoute.EDIT_MENU -> EditMenuScreen(
            categories = categories,
            menus = menus,
            onSelectTab = ::navigateToTab,
            onToggleMenuActive = appState::setMenuActive,
            onVariantsClick = { push(AppRoute.VARIANTS) },
            onAddItemClick = {
                editingMenu = null
                push(AppRoute.EDIT_MENU_ITEM)
            },
            onEditItemClick = { menu ->
                editingMenu = menu
                push(AppRoute.EDIT_MENU_ITEM)
            },
        )
        AppRoute.EDIT_MENU_ITEM -> EditMenuItemScreen(
            existingMenu = editingMenu,
            categories = categories,
            allVariantGroups = variantGroups,
            onBackClick = ::pop,
            onManageVariantsClick = { push(AppRoute.VARIANTS) },
            onDeleteClick = { menuId ->
                appState.deleteMenu(menuId) { pop() }
            },
            onSaveClick = { menuId, name, priceIdr, categoryId, imageUri, isActive, variantGroupIds ->
                appState.saveMenu(menuId, name, priceIdr, categoryId, imageUri, isActive, variantGroupIds) {
                    pop()
                }
            },
        )
        AppRoute.VARIANTS -> VariantsScreen(
            variantGroups = variantGroups,
            onBackClick = ::pop,
            onAddVariantClick = {
                editingVariantGroup = null
                push(AppRoute.EDIT_VARIANT)
            },
            onEditVariantClick = { group ->
                editingVariantGroup = group
                push(AppRoute.EDIT_VARIANT)
            },
        )
        AppRoute.EDIT_VARIANT -> EditVariantScreen(
            existingGroup = editingVariantGroup,
            onBackClick = ::pop,
            onDeleteClick = { groupId ->
                appState.deleteVariantGroup(groupId) { pop() }
            },
            onSaveClick = { groupId, name, minSelect, maxSelect, options ->
                appState.saveVariantGroup(groupId, name, minSelect, maxSelect, options) { pop() }
            },
        )
        AppRoute.CATEGORIES -> CategoriesScreen(
            categories = categories,
            menus = menus,
            onBackClick = ::pop,
            onSaveCategory = { categoryId, name, sortOrder ->
                appState.saveCategory(categoryId, name, sortOrder)
            },
            onDeleteCategory = { categoryId ->
                appState.deleteCategory(categoryId)
            },
        )
        AppRoute.MORE -> MoreScreen(
            store = store,
            categoryCount = categories.size,
            variantGroupCount = variantGroups.size,
            additionalChargeCount = additionalCharges.size,
            savedPrinterName = printerManager.getSavedPrinter()?.name,
            currentLanguage = currentLanguage,
            onSelectLanguage = { selected ->
                saveAppLanguage(appContext, selected)
                currentLanguage = selected
            },
            onSelectTab = ::navigateToTab,
            onStoreDetailClick = { push(AppRoute.STORE_DETAIL) },
            onCategoriesClick = { push(AppRoute.CATEGORIES) },
            onMenuVariantsClick = { push(AppRoute.VARIANTS) },
            onPrinterSettingsClick = { push(AppRoute.PRINTER_SETTINGS) },
            onWhatsAppTemplateClick = { push(AppRoute.WHATSAPP_TEMPLATE) },
            onAdditionalChargesClick = { push(AppRoute.ADDITIONAL_CHARGES) },
            onLicenseClick = { push(AppRoute.LICENSE) },
            onEulaClick = { push(AppRoute.EULA) },
        )
        AppRoute.ADDITIONAL_CHARGES -> AdditionalChargesScreen(
            charges = additionalCharges,
            onBackClick = ::pop,
            onAddChargeClick = {
                editingCharge = null
                push(AppRoute.EDIT_CHARGE)
            },
            onEditChargeClick = { charge ->
                editingCharge = charge
                push(AppRoute.EDIT_CHARGE)
            },
        )
        AppRoute.EDIT_CHARGE -> EditChargeScreen(
            existingCharge = editingCharge,
            defaultSortOrder = (additionalCharges.maxOfOrNull { it.sortOrder } ?: 0) + 1,
            onBackClick = ::pop,
            onDeleteClick = { chargeId ->
                appState.deleteAdditionalCharge(chargeId) { pop() }
            },
            onSaveClick = { chargeId, name, chargeType, amountValue, isActive, isDefaultApplied, sortOrder ->
                appState.saveAdditionalCharge(
                    chargeId = chargeId,
                    name = name,
                    chargeType = chargeType,
                    amountValue = amountValue,
                    isActive = isActive,
                    isDefaultApplied = isDefaultApplied,
                    sortOrder = sortOrder,
                ) { pop() }
            },
        )
        AppRoute.STORE_DETAIL -> StoreDetailScreen(
            store = store,
            onBackClick = ::pop,
            onSaveClick = { name, address, phone ->
                appState.updateStore(name, address, phone) { pop() }
            },
        )
        AppRoute.PRINTER_SETTINGS -> PrinterSettingsScreen(
            storeName = store?.name ?: "Kopi & Co.",
            printerManager = printerManager,
            onBackClick = ::pop,
        )
        AppRoute.WHATSAPP_TEMPLATE -> WhatsAppTemplateScreen(
            onBackClick = ::pop,
        )
        AppRoute.LICENSE -> LegalDocumentScreen(
            title = stringResource(R.string.more_license_title),
            assetName = "LICENSE",
            onBackClick = ::pop,
        )
        AppRoute.EULA -> LegalDocumentScreen(
            title = stringResource(R.string.more_eula_title),
            assetName = "EULA",
            onBackClick = ::pop,
        )
        }
    }
}
