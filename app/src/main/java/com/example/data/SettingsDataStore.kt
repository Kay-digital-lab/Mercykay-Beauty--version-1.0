package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.storeDataStore: DataStore<Preferences> by preferencesDataStore(name = "swiftcart_settings")

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val STORE_NAME = stringPreferencesKey("store_name")
        val SELLER_WHATSAPP = stringPreferencesKey("seller_whatsapp")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val DELIVERY_FEE = doublePreferencesKey("delivery_fee_v2")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
    }

    val settingsFlow: Flow<StoreSettings> = context.storeDataStore.data.map { prefs ->
        val rawTheme = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = ThemeMode.entries.firstOrNull { it.name == rawTheme } ?: ThemeMode.SYSTEM
        val rawSearches = prefs[Keys.RECENT_SEARCHES]
        val searches = if (rawSearches.isNullOrBlank()) {
            listOf("7X", "Funky", "Malty", "Super Braid", "Lagos Braid", "Butterfly Locs")
        } else {
            rawSearches.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        }
        StoreSettings(
            storeName = prefs[Keys.STORE_NAME]?.takeIf { it.isNotBlank() } ?: "Mercykay Hair & Beauty Products",
            sellerWhatsApp = prefs[Keys.SELLER_WHATSAPP]?.takeIf { it.isNotBlank() } ?: "+2347030051929",
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL]?.takeIf { it.isNotBlank() } ?: "₦",
            deliveryFee = prefs[Keys.DELIVERY_FEE] ?: 1000.0,
            themeMode = themeMode,
            recentSearches = searches,
        )
    }

    suspend fun updateStoreSettings(
        storeName: String,
        sellerWhatsApp: String,
        currencySymbol: String,
        deliveryFee: Double,
        themeMode: ThemeMode,
    ) {
        context.storeDataStore.edit { prefs ->
            prefs[Keys.STORE_NAME] = storeName.trim().ifEmpty { "Mercykay Hair & Beauty Products" }
            prefs[Keys.SELLER_WHATSAPP] = sellerWhatsApp.trim()
            prefs[Keys.CURRENCY_SYMBOL] = currencySymbol.trim().ifEmpty { "₦" }
            prefs[Keys.DELIVERY_FEE] = deliveryFee.coerceAtLeast(0.0)
            prefs[Keys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun updateThemeMode(themeMode: ThemeMode) {
        context.storeDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun addRecentSearch(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        context.storeDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCHES]
                ?.split("|")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() && !it.equals(clean, ignoreCase = true) }
                ?: listOf("7X", "Funky", "Malty", "Super Braid")
            val updated = (listOf(clean) + current).take(6)
            prefs[Keys.RECENT_SEARCHES] = updated.joinToString("|")
        }
    }
}
