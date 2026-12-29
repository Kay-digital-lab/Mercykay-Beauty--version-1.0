package com.example.data

import kotlinx.coroutines.flow.Flow

class StoreRepository(
    private val productDao: ProductDao,
    private val cartDao: CartDao,
    private val orderDao: OrderDao,
    private val settingsStore: SettingsDataStore,
) {
    val products: Flow<List<ProductEntity>> = productDao.observeProducts()
    val cartEntities: Flow<List<CartItemEntity>> = cartDao.observeCartItems()
    val orders: Flow<List<OrderHistoryEntity>> = orderDao.observeOrders()
    val settings: Flow<StoreSettings> = settingsStore.settingsFlow

    suspend fun ensureSeeded() {
        if (productDao.countProducts() == 0) {
            productDao.insertAll(DefaultSeedProducts)
        }
    }

    suspend fun addProduct(product: ProductEntity) {
        productDao.insert(product)
    }

    suspend fun updateProduct(product: ProductEntity) {
        productDao.update(product)
    }

    suspend fun deleteProduct(productId: Int) {
        productDao.deleteById(productId)
    }

    suspend fun addToCart(productId: Int, variant: String, delta: Int = 1) {
        val cleanVariant = variant.trim()
        val key = "$productId::$cleanVariant"
        val existing = cartDao.findByKey(key)
        val newQty = (existing?.quantity ?: 0) + delta
        if (newQty <= 0) {
            cartDao.deleteByKey(key)
        } else {
            cartDao.upsert(
                CartItemEntity(
                    cartKey = key,
                    productId = productId,
                    variant = cleanVariant,
                    quantity = newQty.coerceAtMost(99),
                    addedAt = existing?.addedAt ?: System.currentTimeMillis(),
                )
            )
        }
    }

    suspend fun setCartQuantity(cartKey: String, newQty: Int) {
        val parts = cartKey.split("::", limit = 2)
        if (newQty <= 0) {
            cartDao.deleteByKey(cartKey)
            return
        }
        val existing = cartDao.findByKey(cartKey)
        if (existing != null) {
            cartDao.upsert(existing.copy(quantity = newQty.coerceAtMost(99)))
        } else if (parts.size == 2) {
            val pid = parts[0].toIntOrNull() ?: return
            cartDao.upsert(
                CartItemEntity(
                    cartKey = cartKey,
                    productId = pid,
                    variant = parts[1],
                    quantity = newQty.coerceAtMost(99),
                )
            )
        }
    }

    suspend fun removeCartItem(cartKey: String) {
        cartDao.deleteByKey(cartKey)
    }

    suspend fun clearCart() {
        cartDao.clearAll()
    }

    suspend fun saveOrder(order: OrderHistoryEntity) {
        orderDao.insert(order)
    }

    suspend fun deleteOrder(orderId: Int) {
        orderDao.deleteById(orderId)
    }

    suspend fun saveStoreSettings(
        storeName: String,
        sellerWhatsApp: String,
        currencySymbol: String,
        deliveryFee: Double,
        themeMode: ThemeMode,
    ) {
        settingsStore.updateStoreSettings(storeName, sellerWhatsApp, currencySymbol, deliveryFee, themeMode)
    }

    suspend fun saveThemeMode(themeMode: ThemeMode) {
        settingsStore.updateThemeMode(themeMode)
    }

    suspend fun addRecentSearch(query: String) {
        settingsStore.addRecentSearch(query)
    }
}
