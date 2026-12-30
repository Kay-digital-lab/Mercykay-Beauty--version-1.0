package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppTab
import com.example.data.CartItemEntity
import com.example.data.CartItemWithProduct
import com.example.data.DeliveryMethod
import com.example.data.OrderFormatter
import com.example.data.OrderHistoryEntity
import com.example.data.ProductCategory
import com.example.data.ProductEntity
import com.example.data.SettingsDataStore
import com.example.data.SortOption
import com.example.data.StoreRepository
import com.example.data.StoreSettings
import com.example.data.ThemeMode
import com.example.data.cartonInfoForSku
import com.example.data.formatCartonCount
import com.example.ui.components.ProductImageLoaderHolder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class FilterState(
    val catalogCategory: ProductCategory = ProductCategory.ALL,
    val catalogSort: SortOption = SortOption.FEATURED,
    val catalogQuickQuery: String = "",
    val searchQuery: String = "",
    val searchCategory: ProductCategory = ProductCategory.ALL,
    val searchSort: SortOption = SortOption.FEATURED,
    val inStockOnly: Boolean = false,
    val maxPrice: Float? = null,
    val cartonsCategory: ProductCategory = ProductCategory.ALL,
    val cartonsSort: SortOption = SortOption.FEATURED,
    val cartonsQuery: String = "",
)

@Immutable
data class CheckoutDraft(
    val buyerName: String = "",
    val buyerAddress: String = "",
    val buyerNotes: String = "",
    val deliveryMethod: DeliveryMethod = DeliveryMethod.DELIVERY,
    val orderNumber: String = OrderFormatter.generateOrderNumber(),
)

@Immutable
data class StoreUiState(
    val products: List<ProductEntity> = emptyList(),
    val catalogProducts: List<ProductEntity> = emptyList(),
    val searchResults: List<ProductEntity> = emptyList(),
    val cartItems: List<CartItemWithProduct> = emptyList(),
    val orders: List<OrderHistoryEntity> = emptyList(),
    val settings: StoreSettings = StoreSettings(),
    val filters: FilterState = FilterState(),
    val checkout: CheckoutDraft = CheckoutDraft(),
    val activeTab: AppTab = AppTab.SHOP,
    val selectedProduct: ProductEntity? = null,
    val isSettingsOpen: Boolean = false,
    val isCartonsPageOpen: Boolean = false,
    val cartonsProducts: List<ProductEntity> = emptyList(),
    val cartonQuantities: Map<String, Pair<ProductEntity, Pair<String, Int>>> = emptyMap(),
    val selectedCartonProduct: ProductEntity? = null,
    val unitQuantitiesByProduct: Map<Int, Int> = emptyMap(),
    val cartonQuantitiesByProduct: Map<Int, Int> = emptyMap(),
    val isLoaded: Boolean = false,
) {
    val totalCartQuantity: Int get() = cartItems.sumOf { it.quantity }
    val cartSubtotal: Double get() = cartItems.sumOf { it.lineTotal }
    val appliedDeliveryFee: Double
        get() = if (checkout.deliveryMethod == DeliveryMethod.DELIVERY && cartItems.isNotEmpty()) {
            settings.deliveryFee
        } else 0.0
    val cartGrandTotal: Double get() = cartSubtotal + appliedDeliveryFee

    val totalCartonsSelected: Int get() = cartonQuantities.values.sumOf { it.second.second }
    val cartonSubtotal: Double
        get() = cartonQuantities.values.sumOf { (product, pair) ->
            val info = cartonInfoForSku(product.sku)
            if (info != null && info.cartonPrice > 0.0) info.cartonPrice * pair.second else 0.0
        }
    val hasPricedCartons: Boolean
        get() = cartonQuantities.values.any { (cartonInfoForSku(it.first.sku)?.cartonPrice ?: 0.0) > 0.0 }
    val unpricedCartonLines: Int
        get() = cartonQuantities.values.count { (cartonInfoForSku(it.first.sku)?.cartonPrice ?: 0.0) <= 0.0 }

    fun cartonCountForProduct(productId: Int): Int {
        return cartonQuantitiesByProduct[productId] ?: 0
    }

    fun quantityForProduct(productId: Int): Int {
        return unitQuantitiesByProduct[productId] ?: 0
    }

    val previewWhatsAppMessage: String
        get() = if (cartItems.isEmpty()) {
            ""
        } else {
            OrderFormatter.formatWhatsAppMessage(
                storeName = settings.storeName,
                orderNumber = checkout.orderNumber,
                items = cartItems,
                currencySymbol = settings.currencySymbol,
                deliveryMethod = checkout.deliveryMethod,
                deliveryFee = settings.deliveryFee,
                buyerName = checkout.buyerName,
                buyerAddress = checkout.buyerAddress,
                buyerNotes = checkout.buyerNotes,
            )
        }
}

private data class NavOverlayState(
    val activeTab: AppTab = AppTab.SHOP,
    val selectedProductId: Int? = null,
    val isSettingsOpen: Boolean = false,
    val isCartonsPageOpen: Boolean = false,
    val selectedCartonProductId: Int? = null,
)

class StoreViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = StoreRepository(
        productDao = db.productDao(),
        cartDao = db.cartDao(),
        orderDao = db.orderDao(),
        settingsStore = SettingsDataStore(application),
    )

    private val filtersFlow = MutableStateFlow(FilterState())
    private val checkoutFlow = MutableStateFlow(CheckoutDraft())
    private val navFlow = MutableStateFlow(NavOverlayState())
    private val cartonCartFlow = MutableStateFlow<Map<String, Triple<Int, String, Int>>>(emptyMap())

    private val baseDataFlow = combine(
        repository.products,
        repository.cartEntities,
        repository.orders,
        repository.settings,
    ) { products, cartEntities, orders, settings ->
        BaseData(products, cartEntities, orders, settings)
    }

    val uiState: StateFlow<StoreUiState> = combine(
        baseDataFlow,
        filtersFlow,
        checkoutFlow,
        navFlow,
        cartonCartFlow,
    ) { base, filters, checkout, nav, cartonMap ->
        val productsById = base.products.associateBy { it.id }
        val cartJoined = base.cartEntities.mapNotNull { ce ->
            val prod = productsById[ce.productId] ?: return@mapNotNull null
            CartItemWithProduct(
                cartKey = ce.cartKey,
                product = prod,
                variant = ce.variant,
                quantity = ce.quantity,
            )
        }

        val catalogFiltered = filterAndSort(
            products = base.products,
            query = filters.catalogQuickQuery,
            category = filters.catalogCategory,
            sort = filters.catalogSort,
            inStockOnly = false,
            maxPrice = null,
        )

        val searchFiltered = filterAndSort(
            products = base.products,
            query = filters.searchQuery,
            category = filters.searchCategory,
            sort = filters.searchSort,
            inStockOnly = filters.inStockOnly,
            maxPrice = filters.maxPrice,
        )

        val cartonsFiltered = filterAndSortCartons(
            products = base.products,
            query = filters.cartonsQuery,
            category = filters.cartonsCategory,
            sort = filters.cartonsSort,
        )

        val joinedCartons = cartonMap.mapNotNull { (key, triple) ->
            val prod = productsById[triple.first] ?: return@mapNotNull null
            key to (prod to (triple.second to triple.third))
        }.toMap()

        val unitQtyByProduct = buildMap<Int, Int> {
            for (item in cartJoined) {
                put(item.product.id, (get(item.product.id) ?: 0) + item.quantity)
            }
        }
        val cartonQtyByProduct = buildMap<Int, Int> {
            for (entry in joinedCartons.values) {
                put(entry.first.id, (get(entry.first.id) ?: 0) + entry.second.second)
            }
        }

        StoreUiState(
            products = base.products,
            catalogProducts = catalogFiltered,
            searchResults = searchFiltered,
            cartItems = cartJoined,
            orders = base.orders,
            settings = base.settings,
            filters = filters,
            checkout = checkout,
            activeTab = nav.activeTab,
            selectedProduct = nav.selectedProductId?.let { productsById[it] },
            isSettingsOpen = nav.isSettingsOpen,
            isCartonsPageOpen = nav.isCartonsPageOpen,
            cartonsProducts = cartonsFiltered,
            cartonQuantities = joinedCartons,
            selectedCartonProduct = nav.selectedCartonProductId?.let { productsById[it] },
            unitQuantitiesByProduct = unitQtyByProduct,
            cartonQuantitiesByProduct = cartonQtyByProduct,
            isLoaded = true,
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StoreUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch(Dispatchers.IO) {
            ProductImageLoaderHolder.preloadAll(getApplication())
        }
    }

    private data class BaseData(
        val products: List<ProductEntity>,
        val cartEntities: List<CartItemEntity>,
        val orders: List<OrderHistoryEntity>,
        val settings: StoreSettings,
    )

    private fun filterAndSort(
        products: List<ProductEntity>,
        query: String,
        category: ProductCategory,
        sort: SortOption,
        inStockOnly: Boolean,
        maxPrice: Float?,
    ): List<ProductEntity> {
        val q = query.trim().lowercase()
        val filtered = products.filter { item ->
            val matchCat = category == ProductCategory.ALL || item.categoryEnum == category
            val matchStock = !inStockOnly || item.inStock
            val matchPrice = maxPrice == null || (item.price > 0.0 && item.price <= maxPrice.toDouble())
            val matchQuery = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q) ||
                item.description.lowercase().contains(q) ||
                item.categoryEnum.label.lowercase().contains(q) ||
                item.sku.lowercase().contains(q)
            matchCat && matchStock && matchPrice && matchQuery
        }
        return when (sort) {
            SortOption.FEATURED -> filtered.sortedWith(compareByDescending<ProductEntity> { it.isFeatured }.thenByDescending { it.price > 0.0 }.thenByDescending { it.inStock }.thenBy { it.id })
            SortOption.PRICE_LOW -> filtered.sortedWith(compareBy<ProductEntity> { it.price <= 0.0 }.thenBy { it.price })
            SortOption.PRICE_HIGH -> filtered.sortedByDescending { it.price }
            SortOption.TOP_RATED -> filtered.sortedWith(compareByDescending<ProductEntity> { it.rating }.thenByDescending { it.reviewCount })
            SortOption.NAME_AZ -> filtered.sortedBy { it.name.lowercase() }
        }
    }

    private fun filterAndSortCartons(
        products: List<ProductEntity>,
        query: String,
        category: ProductCategory,
        sort: SortOption,
    ): List<ProductEntity> {
        val q = query.trim().lowercase()
        val filtered = products.filter { item ->
            val matchCat = category == ProductCategory.ALL || item.categoryEnum == category
            val matchQuery = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q) ||
                item.description.lowercase().contains(q) ||
                item.categoryEnum.label.lowercase().contains(q) ||
                item.sku.lowercase().contains(q)
            matchCat && matchQuery
        }
        return when (sort) {
            SortOption.FEATURED -> filtered.sortedWith(
                compareByDescending<ProductEntity> { it.isFeatured }
                    .thenByDescending { (cartonInfoForSku(it.sku)?.cartonPrice ?: 0.0) > 0.0 }
                    .thenByDescending { it.inStock }
                    .thenBy { it.id }
            )
            SortOption.PRICE_LOW -> filtered.sortedWith(
                compareBy<ProductEntity> { (cartonInfoForSku(it.sku)?.cartonPrice ?: 0.0) <= 0.0 }
                    .thenBy { cartonInfoForSku(it.sku)?.cartonPrice ?: 0.0 }
            )
            SortOption.PRICE_HIGH -> filtered.sortedByDescending { cartonInfoForSku(it.sku)?.cartonPrice ?: 0.0 }
            SortOption.TOP_RATED -> filtered.sortedWith(compareByDescending<ProductEntity> { it.rating }.thenByDescending { it.reviewCount })
            SortOption.NAME_AZ -> filtered.sortedBy { it.name.lowercase() }
        }
    }

    fun selectTab(tab: AppTab) {
        navFlow.update { it.copy(activeTab = tab, isCartonsPageOpen = false) }
    }

    fun openCartonsPage() {
        navFlow.update { it.copy(isCartonsPageOpen = true) }
    }

    fun closeCartonsPage() {
        navFlow.update { it.copy(isCartonsPageOpen = false, selectedCartonProductId = null) }
    }

    fun openCartonDetail(product: ProductEntity) {
        navFlow.update { it.copy(selectedCartonProductId = product.id) }
    }

    fun closeCartonDetail() {
        navFlow.update { it.copy(selectedCartonProductId = null) }
    }

    fun setCartonsCategory(category: ProductCategory) {
        filtersFlow.update { it.copy(cartonsCategory = category) }
    }

    fun setCartonsSort(sort: SortOption) {
        filtersFlow.update { it.copy(cartonsSort = sort) }
    }

    fun setCartonsQuery(query: String) {
        filtersFlow.update { it.copy(cartonsQuery = query) }
    }

    fun addCartons(product: ProductEntity, variant: String = product.variants.firstOrNull().orEmpty(), qty: Int = 1) {
        val cleanVariant = variant.trim()
        val key = "${product.id}::$cleanVariant"
        cartonCartFlow.update { current ->
            val existing = current[key]
            val newQty = ((existing?.third ?: 0) + qty).coerceIn(0, 99)
            if (newQty <= 0) current - key
            else current + (key to Triple(product.id, cleanVariant, newQty))
        }
    }

    fun decrementCartonDefault(product: ProductEntity) {
        cartonCartFlow.update { current ->
            val matchEntry = current.entries.lastOrNull { it.value.first == product.id } ?: return@update current
            val newQty = matchEntry.value.third - 1
            if (newQty <= 0) current - matchEntry.key
            else current + (matchEntry.key to matchEntry.value.copy(third = newQty))
        }
    }

    fun clearCartonsSelection() {
        cartonCartFlow.value = emptyMap()
    }

    fun recordCartonOrder(): OrderHistoryEntity? {
        val state = uiState.value
        val items = state.cartonQuantities.map { (key, value) ->
            CartItemWithProduct(
                cartKey = key,
                product = value.first,
                variant = value.second.first,
                quantity = value.second.second,
            )
        }
        if (items.isEmpty()) return null
        val now = System.currentTimeMillis()
        val orderNumber = "${OrderFormatter.generateOrderNumber(now)}-CTN"
        val message = OrderFormatter.formatCartonOrderMessage(
            storeName = state.settings.storeName,
            orderNumber = orderNumber,
            items = items,
            currencySymbol = state.settings.currencySymbol,
            deliveryMethod = state.checkout.deliveryMethod,
            deliveryFee = state.settings.deliveryFee,
            buyerName = state.checkout.buyerName,
            buyerAddress = state.checkout.buyerAddress,
            buyerNotes = state.checkout.buyerNotes,
            timestamp = now,
        )
        val totalCartons = items.sumOf { it.quantity }
        val subtotal = items.sumOf {
            val info = cartonInfoForSku(it.product.sku)
            if (info != null && info.cartonPrice > 0.0) info.cartonPrice * it.quantity else 0.0
        }
        val delivery = if (subtotal > 0.0 && state.checkout.deliveryMethod == DeliveryMethod.DELIVERY) state.settings.deliveryFee else 0.0
        val summaryLine = items.joinToString(", ") { "${formatCartonCount(it.quantity)} ${it.product.name}" }
        val order = OrderHistoryEntity(
            orderNumber = orderNumber,
            createdAt = now,
            itemCount = totalCartons,
            totalAmount = subtotal + delivery,
            currencySymbol = state.settings.currencySymbol,
            buyerName = state.checkout.buyerName.trim(),
            deliveryMethod = "${state.checkout.deliveryMethod.label} (CARTONS)",
            summaryLine = summaryLine,
            formattedMessage = message,
            sellerPhone = state.settings.sellerWhatsApp,
        )
        viewModelScope.launch {
            repository.saveOrder(order)
        }
        return order
    }

    fun openProductDetail(product: ProductEntity) {
        navFlow.update { it.copy(selectedProductId = product.id) }
    }

    fun closeProductDetail() {
        navFlow.update { it.copy(selectedProductId = null) }
    }

    fun openSettings() {
        navFlow.update { it.copy(isSettingsOpen = true) }
    }

    fun closeSettings() {
        navFlow.update { it.copy(isSettingsOpen = false) }
    }

    fun setCatalogCategory(category: ProductCategory) {
        filtersFlow.update { it.copy(catalogCategory = category) }
    }

    fun setCatalogSort(sort: SortOption) {
        filtersFlow.update { it.copy(catalogSort = sort) }
    }

    fun setCatalogQuickQuery(query: String) {
        filtersFlow.update { it.copy(catalogQuickQuery = query) }
    }

    fun setSearchQuery(query: String) {
        filtersFlow.update { it.copy(searchQuery = query) }
    }

    fun commitRecentSearch(query: String) {
        viewModelScope.launch { repository.addRecentSearch(query) }
    }

    fun setSearchCategory(category: ProductCategory) {
        filtersFlow.update { it.copy(searchCategory = category) }
    }

    fun setSearchSort(sort: SortOption) {
        filtersFlow.update { it.copy(searchSort = sort) }
    }

    fun setInStockOnly(inStockOnly: Boolean) {
        filtersFlow.update { it.copy(inStockOnly = inStockOnly) }
    }

    fun setMaxPrice(maxPrice: Float?) {
        filtersFlow.update { it.copy(maxPrice = maxPrice) }
    }

    fun resetSearchFilters() {
        filtersFlow.update {
            it.copy(
                searchQuery = "",
                searchCategory = ProductCategory.ALL,
                searchSort = SortOption.FEATURED,
                inStockOnly = false,
                maxPrice = null,
            )
        }
    }

    fun addProductToCart(product: ProductEntity, variant: String = product.variants.firstOrNull().orEmpty(), qty: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(product.id, variant, qty)
        }
    }

    fun decrementProductDefault(product: ProductEntity) {
        viewModelScope.launch {
            val matching = uiState.value.cartItems.lastOrNull { it.product.id == product.id } ?: return@launch
            repository.setCartQuantity(matching.cartKey, matching.quantity - 1)
        }
    }

    fun updateCartItemQuantity(cartKey: String, newQty: Int) {
        viewModelScope.launch {
            repository.setCartQuantity(cartKey, newQty)
        }
    }

    fun removeCartItem(cartKey: String) {
        viewModelScope.launch {
            repository.removeCartItem(cartKey)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
            checkoutFlow.update { it.copy(orderNumber = OrderFormatter.generateOrderNumber()) }
        }
    }

    fun updateBuyerName(name: String) {
        checkoutFlow.update { it.copy(buyerName = name) }
    }

    fun updateBuyerAddress(address: String) {
        checkoutFlow.update { it.copy(buyerAddress = address) }
    }

    fun updateBuyerNotes(notes: String) {
        checkoutFlow.update { it.copy(buyerNotes = notes) }
    }

    fun updateDeliveryMethod(method: DeliveryMethod) {
        checkoutFlow.update { it.copy(deliveryMethod = method) }
    }

    fun recordCurrentOrder(): OrderHistoryEntity? {
        val state = uiState.value
        if (state.cartItems.isEmpty()) return null
        val now = System.currentTimeMillis()
        val message = OrderFormatter.formatWhatsAppMessage(
            storeName = state.settings.storeName,
            orderNumber = state.checkout.orderNumber,
            items = state.cartItems,
            currencySymbol = state.settings.currencySymbol,
            deliveryMethod = state.checkout.deliveryMethod,
            deliveryFee = state.settings.deliveryFee,
            buyerName = state.checkout.buyerName,
            buyerAddress = state.checkout.buyerAddress,
            buyerNotes = state.checkout.buyerNotes,
            timestamp = now,
        )
        val summaryLine = state.cartItems.joinToString(", ") { "${it.quantity}× ${it.product.name}" }
        val order = OrderHistoryEntity(
            orderNumber = state.checkout.orderNumber,
            createdAt = now,
            itemCount = state.totalCartQuantity,
            totalAmount = state.cartGrandTotal,
            currencySymbol = state.settings.currencySymbol,
            buyerName = state.checkout.buyerName.trim(),
            deliveryMethod = state.checkout.deliveryMethod.label,
            summaryLine = summaryLine,
            formattedMessage = message,
            sellerPhone = state.settings.sellerWhatsApp,
        )
        viewModelScope.launch {
            repository.saveOrder(order)
            checkoutFlow.update { it.copy(orderNumber = OrderFormatter.generateOrderNumber(now + 1)) }
        }
        return order
    }

    fun deleteOrder(orderId: Int) {
        viewModelScope.launch { repository.deleteOrder(orderId) }
    }

    fun toggleQuickTheme(isCurrentlyDark: Boolean) {
        viewModelScope.launch {
            repository.saveThemeMode(if (isCurrentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
        }
    }

    fun saveStoreSettings(
        storeName: String,
        sellerWhatsApp: String,
        currencySymbol: String,
        deliveryFee: Double,
        themeMode: ThemeMode,
    ) {
        viewModelScope.launch {
            repository.saveStoreSettings(storeName, sellerWhatsApp, currencySymbol, deliveryFee, themeMode)
        }
    }

    fun addCustomProduct(
        name: String,
        subtitle: String,
        description: String,
        category: ProductCategory,
        price: Double = 0.0,
        imageKey: String,
        variantsRaw: String,
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val prefix = category.name.take(3)
        val sku = "$prefix-${(System.currentTimeMillis() % 900) + 100}"
        viewModelScope.launch {
            repository.addProduct(
                ProductEntity(
                    sku = sku,
                    name = cleanName,
                    subtitle = subtitle.trim().ifEmpty { "Boutique beauty essential" },
                    description = description.trim().ifEmpty { "Available at Mercykay Hair & Beauty Products. Ask for price on WhatsApp." },
                    category = if (category == ProductCategory.ALL) {
                        ProductCategory.REGULAR.name
                    } else {
                        category.name
                    },
                    price = price.coerceAtLeast(0.0),
                    rating = 5.0f,
                    reviewCount = 1,
                    imageKey = imageKey,
                    variantsCsv = variantsRaw.trim().replace(",", "|").ifEmpty { "Standard" },
                    inStock = true,
                    isFeatured = false,
                )
            )
        }
    }

    fun toggleProductStock(product: ProductEntity) {
        viewModelScope.launch {
            repository.updateProduct(product.copy(inStock = !product.inStock))
        }
    }

    fun deleteProduct(productId: Int) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
        }
    }
}
