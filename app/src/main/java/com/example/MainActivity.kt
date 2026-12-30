package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.ThemeMode
import com.example.data.WhatsAppLaunchResult
import com.example.data.WhatsAppLauncher
import com.example.ui.components.ProductDetailSheet
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CartonDetailSheet
import com.example.ui.screens.CartonsScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsSheet
import com.example.data.cartonInfoForSku
import com.example.data.formatCartonCount
import com.example.ui.theme.SwiftCartTheme
import com.example.ui.theme.SwiftTheme
import com.example.viewmodel.StoreViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SwiftCartApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwiftCartApp(viewModel: StoreViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDark = when (uiState.settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val catalogGridState = rememberLazyGridState()
    val searchGridState = rememberLazyGridState()
    val cartonsGridState = rememberLazyGridState()
    val cartListState = rememberLazyListState()
    val ordersListState = rememberLazyListState()

    val showToast: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val openMissingItemWhatsApp: (String) -> Unit = { query ->
        val message = com.example.data.OrderFormatter.formatMissingItemSearchMessage(
            storeName = uiState.settings.storeName,
            query = query,
        )
        when (
            WhatsAppLauncher.launchOrder(
                context = context,
                sellerPhone = uiState.settings.sellerWhatsApp,
                message = message,
            )
        ) {
            WhatsAppLaunchResult.OpenedWhatsApp ->
                showToast("Opening WhatsApp to message seller")
            WhatsAppLaunchResult.OpenedBrowserFallback ->
                showToast(context.getString(R.string.msg_whatsapp_missing))
            WhatsAppLaunchResult.OpenedShareChooser ->
                showToast("Choose an app to message the seller")
            WhatsAppLaunchResult.MissingPhone -> {
                showToast(context.getString(R.string.msg_no_phone))
                viewModel.openSettings()
            }
        }
    }

    // Back gesture returns from Cartons page to Shop units, or from secondary tabs to Shop
    BackHandler(enabled = uiState.isCartonsPageOpen || uiState.activeTab != AppTab.SHOP) {
        if (uiState.isCartonsPageOpen) {
            viewModel.closeCartonsPage()
        } else {
            viewModel.selectTab(AppTab.SHOP)
        }
    }

    SwiftCartTheme(darkTheme = isDark) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 840.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    CenterAlignedTopAppBar(
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground,
                        ),
                        navigationIcon = {
                            if (uiState.isCartonsPageOpen) {
                                IconButton(
                                    onClick = { viewModel.closeCartonsPage() },
                                    modifier = Modifier.testTag("cartons_back_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = stringResource(R.string.cd_back_to_units),
                                        tint = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = { viewModel.toggleQuickTheme(isDark) },
                                    modifier = Modifier.testTag("toggle_theme_button"),
                                ) {
                                    AnimatedContent(
                                        targetState = isDark,
                                        transitionSpec = {
                                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.7f))
                                                .togetherWith(fadeOut(tween(180)) + scaleOut(targetScale = 0.7f))
                                        },
                                        label = "theme_icon",
                                    ) { dark ->
                                        Icon(
                                            imageVector = if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                            contentDescription = stringResource(R.string.action_toggle_theme),
                                            tint = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        },
                        title = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                    ) {
                                        Icon(
                                            imageVector = if (uiState.isCartonsPageOpen) Icons.Rounded.Inventory2 else Icons.Rounded.Spa,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .padding(4.dp)
                                                .size(15.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (uiState.isCartonsPageOpen) {
                                            stringResource(R.string.buy_in_cartons)
                                        } else if (uiState.settings.storeName.startsWith("Mercykay", ignoreCase = true)) {
                                            "Mercykay"
                                        } else {
                                            uiState.settings.storeName
                                        },
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = if (uiState.isCartonsPageOpen) {
                                        "Wholesale · Order in cartons"
                                    } else {
                                        stringResource(R.string.tagline_storefront)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.openSettings() },
                                modifier = Modifier.testTag("open_settings_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = stringResource(R.string.action_settings),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        },
                    )
                },
                bottomBar = {
                    if (!useNavRail && !uiState.isCartonsPageOpen) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            tonalElevation = 3.dp,
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = uiState.activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        NavTabIcon(
                                            tab = tab,
                                            selected = selected,
                                            cartCount = uiState.totalCartQuantity,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.name}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useNavRail && !uiState.isCartonsPageOpen) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            AppTab.entries.forEach { tab ->
                                val selected = uiState.activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        NavTabIcon(
                                            tab = tab,
                                            selected = selected,
                                            cartCount = uiState.totalCartQuantity,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        if (uiState.isCartonsPageOpen) {
                            CartonsScreen(
                                uiState = uiState,
                                onCategorySelected = viewModel::setCartonsCategory,
                                onSortSelected = viewModel::setCartonsSort,
                                onQueryChange = viewModel::setCartonsQuery,
                                onProductClick = viewModel::openCartonDetail,
                                onAddCarton = { prod ->
                                    viewModel.addCartons(prod)
                                    showToast("Added 1 carton of ${prod.name}")
                                },
                                onDecrementCarton = viewModel::decrementCartonDefault,
                                onClearCartons = {
                                    viewModel.clearCartonsSelection()
                                    showToast("Cartons selection cleared")
                                },
                                onSendCartonOrderWhatsApp = {
                                    val order = viewModel.recordCartonOrder() ?: return@CartonsScreen
                                    when (
                                        WhatsAppLauncher.launchOrder(
                                            context = context,
                                            sellerPhone = order.sellerPhone,
                                            message = order.formattedMessage,
                                        )
                                    ) {
                                        WhatsAppLaunchResult.OpenedWhatsApp ->
                                            showToast("Carton order #${order.orderNumber} ready in WhatsApp!")
                                        WhatsAppLaunchResult.OpenedBrowserFallback ->
                                            showToast(context.getString(R.string.msg_whatsapp_missing))
                                        WhatsAppLaunchResult.OpenedShareChooser ->
                                            showToast("Choose an app to share order #${order.orderNumber}")
                                        WhatsAppLaunchResult.MissingPhone -> {
                                            showToast(context.getString(R.string.msg_no_phone))
                                            viewModel.openSettings()
                                        }
                                    }
                                },
                                onMessageSellerMissingItem = openMissingItemWhatsApp,
                                gridState = cartonsGridState,
                            )
                        } else {
                            when (uiState.activeTab) {
                                AppTab.SHOP -> CatalogScreen(
                                    uiState = uiState,
                                    onCategorySelected = viewModel::setCatalogCategory,
                                    onSortSelected = viewModel::setCatalogSort,
                                    onQuickQueryChange = viewModel::setCatalogQuickQuery,
                                    onProductClick = viewModel::openProductDetail,
                                    onQuickAdd = { prod ->
                                        viewModel.addProductToCart(prod)
                                        showToast("Added ${prod.name} to cart")
                                    },
                                    onQuickDecrement = viewModel::decrementProductDefault,
                                    onExploreClick = { viewModel.selectTab(AppTab.SEARCH) },
                                    onBuyInCartonsClick = viewModel::openCartonsPage,
                                    onMessageSellerMissingItem = openMissingItemWhatsApp,
                                    gridState = catalogGridState,
                                )

                                AppTab.SEARCH -> SearchScreen(
                                    uiState = uiState,
                                    onQueryChange = viewModel::setSearchQuery,
                                    onSubmitQuery = viewModel::commitRecentSearch,
                                    onCategorySelected = viewModel::setSearchCategory,
                                    onSortSelected = viewModel::setSearchSort,
                                    onInStockToggle = viewModel::setInStockOnly,
                                    onMaxPriceSelected = viewModel::setMaxPrice,
                                    onResetFilters = viewModel::resetSearchFilters,
                                    onProductClick = viewModel::openProductDetail,
                                    onQuickAdd = { prod ->
                                        viewModel.addProductToCart(prod)
                                        showToast("Added ${prod.name} to cart")
                                    },
                                    onQuickDecrement = viewModel::decrementProductDefault,
                                    onMessageSellerMissingItem = openMissingItemWhatsApp,
                                    gridState = searchGridState,
                                )

                                AppTab.CART -> CartScreen(
                                    uiState = uiState,
                                    onQuantityChange = viewModel::updateCartItemQuantity,
                                    onRemoveItem = viewModel::removeCartItem,
                                    onClearCart = {
                                        viewModel.clearCart()
                                        showToast("Cart cleared")
                                    },
                                    onBuyerNameChange = viewModel::updateBuyerName,
                                    onBuyerAddressChange = viewModel::updateBuyerAddress,
                                    onBuyerNotesChange = viewModel::updateBuyerNotes,
                                    onDeliveryMethodChange = viewModel::updateDeliveryMethod,
                                    onSendToWhatsApp = {
                                        val order = viewModel.recordCurrentOrder() ?: return@CartScreen
                                        when (
                                            WhatsAppLauncher.launchOrder(
                                                context = context,
                                                sellerPhone = order.sellerPhone,
                                                message = order.formattedMessage,
                                            )
                                        ) {
                                            WhatsAppLaunchResult.OpenedWhatsApp ->
                                                showToast("Order #${order.orderNumber} ready in WhatsApp!")
                                            WhatsAppLaunchResult.OpenedBrowserFallback ->
                                                showToast(context.getString(R.string.msg_whatsapp_missing))
                                            WhatsAppLaunchResult.OpenedShareChooser ->
                                                showToast("Choose an app to share order #${order.orderNumber}")
                                            WhatsAppLaunchResult.MissingPhone -> {
                                                showToast(context.getString(R.string.msg_no_phone))
                                                viewModel.openSettings()
                                            }
                                        }
                                    },
                                    onCopyMessage = { msg ->
                                        WhatsAppLauncher.copyToClipboard(context, "WhatsApp Order", msg)
                                        showToast(context.getString(R.string.msg_copied))
                                    },
                                    onShareMessage = { msg ->
                                        WhatsAppLauncher.sharePlainText(context, msg, "Share order")
                                    },
                                    onBrowseCatalog = { viewModel.selectTab(AppTab.SHOP) },
                                    listState = cartListState,
                                )

                                AppTab.ORDERS -> OrdersScreen(
                                    uiState = uiState,
                                    onResendOrder = { order ->
                                        when (
                                            WhatsAppLauncher.launchOrder(
                                                context = context,
                                                sellerPhone = uiState.settings.sellerWhatsApp,
                                                message = order.formattedMessage,
                                            )
                                        ) {
                                            WhatsAppLaunchResult.OpenedWhatsApp ->
                                                showToast("Reopened order #${order.orderNumber} in WhatsApp")
                                            WhatsAppLaunchResult.OpenedBrowserFallback ->
                                                showToast(context.getString(R.string.msg_whatsapp_missing))
                                            WhatsAppLaunchResult.OpenedShareChooser ->
                                                showToast("Share order #${order.orderNumber}")
                                            WhatsAppLaunchResult.MissingPhone -> {
                                                showToast(context.getString(R.string.msg_no_phone))
                                                viewModel.openSettings()
                                            }
                                        }
                                    },
                                    onCopyOrder = { order ->
                                        WhatsAppLauncher.copyToClipboard(context, "Order ${order.orderNumber}", order.formattedMessage)
                                        showToast(context.getString(R.string.msg_copied))
                                    },
                                    onDeleteOrder = viewModel::deleteOrder,
                                    onOpenSettings = viewModel::openSettings,
                                    onBrowseCatalog = { viewModel.selectTab(AppTab.SHOP) },
                                    listState = ordersListState,
                                )
                            }
                        }
                    }
                }
            }

            // Product Detail Sheet
            uiState.selectedProduct?.let { product ->
                ProductDetailSheet(
                    product = product,
                    currencySymbol = uiState.settings.currencySymbol,
                    onDismiss = viewModel::closeProductDetail,
                    onAddToCart = { variant, qty ->
                        viewModel.addProductToCart(product, variant, qty)
                        showToast("Added ${qty}× ${product.name}")
                    },
                    onAskPriceOnWhatsApp = { variant, qty ->
                        val inquiry = com.example.data.OrderFormatter.formatSinglePriceInquiryMessage(
                            storeName = uiState.settings.storeName,
                            productName = product.name,
                            variant = variant,
                            qty = qty,
                            unitPrice = product.price,
                            currencySymbol = uiState.settings.currencySymbol,
                        )
                        when (
                            WhatsAppLauncher.launchOrder(
                                context = context,
                                sellerPhone = uiState.settings.sellerWhatsApp,
                                message = inquiry,
                            )
                        ) {
                            WhatsAppLaunchResult.OpenedWhatsApp ->
                                showToast("Asking price for ${product.name} on WhatsApp!")
                            WhatsAppLaunchResult.OpenedBrowserFallback ->
                                showToast(context.getString(R.string.msg_whatsapp_missing))
                            WhatsAppLaunchResult.OpenedShareChooser ->
                                showToast("Share inquiry for ${product.name}")
                            WhatsAppLaunchResult.MissingPhone -> {
                                showToast(context.getString(R.string.msg_no_phone))
                                viewModel.openSettings()
                            }
                        }
                    },
                )
            }

            // Carton Detail Sheet
            uiState.selectedCartonProduct?.let { product ->
                val cartonInfo = cartonInfoForSku(product.sku)
                CartonDetailSheet(
                    product = product,
                    currencySymbol = uiState.settings.currencySymbol,
                    onDismiss = viewModel::closeCartonDetail,
                    onAddCartons = { variant, qty ->
                        viewModel.addCartons(product, variant, qty)
                        showToast("Added ${formatCartonCount(qty)} of ${product.name}")
                    },
                    onMessageSellerCarton = { variant, qty ->
                        val inquiry = com.example.data.OrderFormatter.formatSingleCartonInquiryMessage(
                            storeName = uiState.settings.storeName,
                            productName = product.name,
                            variant = variant,
                            cartonCount = qty,
                            cartonPrice = cartonInfo?.cartonPrice ?: 0.0,
                            currencySymbol = uiState.settings.currencySymbol,
                        )
                        when (
                            WhatsAppLauncher.launchOrder(
                                context = context,
                                sellerPhone = uiState.settings.sellerWhatsApp,
                                message = inquiry,
                            )
                        ) {
                            WhatsAppLaunchResult.OpenedWhatsApp ->
                                showToast("Opening WhatsApp for ${formatCartonCount(qty)} of ${product.name}")
                            WhatsAppLaunchResult.OpenedBrowserFallback ->
                                showToast(context.getString(R.string.msg_whatsapp_missing))
                            WhatsAppLaunchResult.OpenedShareChooser ->
                                showToast("Share carton order for ${product.name}")
                            WhatsAppLaunchResult.MissingPhone -> {
                                showToast(context.getString(R.string.msg_no_phone))
                                viewModel.openSettings()
                            }
                        }
                    },
                )
            }

            // Store Settings & Catalog Manager Sheet
            if (uiState.isSettingsOpen) {
                SettingsSheet(
                    settings = uiState.settings,
                    products = uiState.products,
                    onDismiss = viewModel::closeSettings,
                    onSaveSettings = { name, phone, currency, fee, mode ->
                        viewModel.saveStoreSettings(name, phone, currency, fee, mode)
                        showToast(context.getString(R.string.msg_settings_saved))
                    },
                    onAddProduct = { name, sub, desc, cat, price, imgKey, variants ->
                        viewModel.addCustomProduct(name, sub, desc, cat, price, imgKey, variants)
                        showToast(context.getString(R.string.msg_product_added))
                    },
                    onToggleStock = viewModel::toggleProductStock,
                    onDeleteProduct = viewModel::deleteProduct,
                )
            }
        }
    }
}

@Composable
private fun NavTabIcon(
    tab: AppTab,
    selected: Boolean,
    cartCount: Int,
) {
    val icon: ImageVector = when (tab) {
        AppTab.SHOP -> if (selected) Icons.Rounded.Storefront else Icons.Outlined.Storefront
        AppTab.SEARCH -> if (selected) Icons.Rounded.Search else Icons.Outlined.Search
        AppTab.CART -> if (selected) Icons.Rounded.ShoppingBag else Icons.Outlined.ShoppingBag
        AppTab.ORDERS -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
    }

    if (tab == AppTab.CART && cartCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(
                        text = if (cartCount > 99) "99+" else cartCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}
