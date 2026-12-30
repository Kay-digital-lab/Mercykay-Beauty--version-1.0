package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.R

enum class ProductCategory(val label: String) {
    ALL("All"),
    REGULAR("Regular"),
    PRE_STRETCHED("Pre-Stretched"),
    SPECIAL_BRAID("Special Braid"),
    PIPE("Pipe"),
    WET("Wet"),
    LUSH("Lush Hair"),
    BEAUTY("Tools & Beauty"),
}

enum class SortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_LOW("Price: Low–High"),
    PRICE_HIGH("Price: High–Low"),
    TOP_RATED("Top Rated"),
    NAME_AZ("Name: A–Z"),
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

enum class DeliveryMethod(val label: String) {
    DELIVERY("Delivery"),
    PICKUP("Store Pickup"),
}

enum class AppTab(val label: String) {
    SHOP("Shop"),
    SEARCH("Search"),
    CART("Cart"),
    ORDERS("Orders"),
}

@Immutable
@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sku: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val category: String,
    val price: Double,
    val rating: Float,
    val reviewCount: Int,
    val imageKey: String,
    val variantsCsv: String,
    val inStock: Boolean = true,
    val isFeatured: Boolean = false,
) {
    val variants: List<String>
        get() = variantsCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }

    val categoryEnum: ProductCategory
        get() = ProductCategory.entries.firstOrNull { it.name == category } ?: ProductCategory.REGULAR
}

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val cartKey: String,
    val productId: Int,
    val variant: String,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis(),
)

@Immutable
@Entity(tableName = "orders")
data class OrderHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderNumber: String,
    val createdAt: Long,
    val itemCount: Int,
    val totalAmount: Double,
    val currencySymbol: String,
    val buyerName: String,
    val deliveryMethod: String,
    val summaryLine: String,
    val formattedMessage: String,
    val sellerPhone: String,
)

@Immutable
data class CartItemWithProduct(
    val cartKey: String,
    val product: ProductEntity,
    val variant: String,
    val quantity: Int,
) {
    val lineTotal: Double get() = product.price * quantity
}

@Immutable
data class StoreSettings(
    val storeName: String = "Mercykay Hair & Beauty Products",
    val sellerWhatsApp: String = "+2347030051929",
    val currencySymbol: String = "₦",
    val deliveryFee: Double = 1000.0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val recentSearches: List<String> = listOf("7X", "Funky", "Malty", "Super Braid", "Lagos Braid", "Butterfly Locs"),
)

@DrawableRes
fun resolveProductImage(imageKey: String): Int = when (imageKey) {
    "super_braid" -> R.drawable.img_item_super_braid
    "lagos_braid" -> R.drawable.img_item_lagos_braid
    "ultra_braid" -> R.drawable.img_item_ultra_braid
    "wow_braid" -> R.drawable.img_item_wow_braid
    "kinky_twist" -> R.drawable.img_item_kinky_twist
    "butterfly_locs" -> R.drawable.img_item_butterfly_locs
    "french_curl" -> R.drawable.img_item_french_curl
    "water_curl" -> R.drawable.img_item_water_curl
    "funky_curl" -> R.drawable.img_item_funky_curl
    "bone_straight" -> R.drawable.img_item_bone_straight
    "body_wave" -> R.drawable.img_item_body_wave
    "shampoo" -> R.drawable.img_item_shampoo
    "hair_oil" -> R.drawable.img_item_hair_oil
    "dryer" -> R.drawable.img_item_dryer
    "brush" -> R.drawable.img_item_brush
    "serum" -> R.drawable.img_item_serum
    "cream" -> R.drawable.img_item_cream
    "lipstick" -> R.drawable.img_item_lipstick
    "foundation" -> R.drawable.img_item_foundation
    "bundle_haircare" -> R.drawable.img_bundle_haircare
    "bundle_styling" -> R.drawable.img_bundle_styling
    "bundle_wellness" -> R.drawable.img_bundle_wellness
    "bundle_makeup" -> R.drawable.img_bundle_makeup
    else -> R.drawable.img_item_lagos_braid
}

fun availableImageKeys(): List<Pair<String, String>> = listOf(
    "super_braid" to "Super Braid",
    "lagos_braid" to "Lagos Braid",
    "ultra_braid" to "Ultra / 7X",
    "wow_braid" to "Ombre Braid",
    "kinky_twist" to "Kinky / Malty",
    "butterfly_locs" to "Butterfly Locs",
    "french_curl" to "French Curl",
    "water_curl" to "Boho Wave",
    "funky_curl" to "Funky Curl",
    "bone_straight" to "Bone Straight",
    "body_wave" to "Body Wave",
    "shampoo" to "Shampoo",
    "hair_oil" to "Hair Oil",
    "dryer" to "Hair Dryer",
    "brush" to "Paddle Brush",
    "serum" to "Face Serum",
    "cream" to "Moisturizer",
    "lipstick" to "Lipstick",
    "foundation" to "Foundation",
)

val supportedCurrencies = listOf("₦", "$", "£", "€", "₹", "R", "KSh")
