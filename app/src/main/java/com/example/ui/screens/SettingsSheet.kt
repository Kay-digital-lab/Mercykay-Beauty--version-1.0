package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OrderFormatter
import com.example.data.ProductCategory
import com.example.data.ProductEntity
import com.example.data.StoreSettings
import com.example.data.ThemeMode
import com.example.data.availableImageKeys
import com.example.data.supportedCurrencies
import com.example.ui.components.ProductImage
import com.example.ui.theme.SwiftTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: StoreSettings,
    products: List<ProductEntity>,
    onDismiss: () -> Unit,
    onSaveSettings: (
        storeName: String,
        sellerWhatsApp: String,
        currencySymbol: String,
        deliveryFee: Double,
        themeMode: ThemeMode,
    ) -> Unit,
    onAddProduct: (
        name: String,
        subtitle: String,
        description: String,
        category: ProductCategory,
        price: Double,
        imageKey: String,
        variantsRaw: String,
    ) -> Unit,
    onToggleStock: (ProductEntity) -> Unit,
    onDeleteProduct: (Int) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeSection by remember { mutableIntStateOf(0) }

    // Store config fields
    var storeName by remember(settings.storeName) { mutableStateOf(settings.storeName) }
    var sellerPhone by remember(settings.sellerWhatsApp) { mutableStateOf(settings.sellerWhatsApp) }
    var currency by remember(settings.currencySymbol) { mutableStateOf(settings.currencySymbol) }
    var deliveryFeeText by remember(settings.deliveryFee) {
        mutableStateOf(
            if (settings.deliveryFee % 1.0 == 0.0) settings.deliveryFee.toLong().toString()
            else settings.deliveryFee.toString()
        )
    }
    var themeMode by remember(settings.themeMode) { mutableStateOf(settings.themeMode) }

    // Add product fields
    var newName by remember { mutableStateOf("") }
    var newSubtitle by remember { mutableStateOf("") }
    var newPrice by remember { mutableStateOf("") }
    var newVariants by remember { mutableStateOf("Standard, Large") }
    var newCategory by remember { mutableStateOf(ProductCategory.REGULAR) }
    var newImageKey by remember { mutableStateOf("super_braid") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "settings_header", contentType = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Store Settings",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_settings_sheet")) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close_sheet),
                            )
                        }
                    }

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val tabs = listOf("WhatsApp & Theme", "Manage Catalog")
                        tabs.forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = activeSection == idx,
                                onClick = { activeSection = idx },
                                shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                                icon = {
                                    Icon(
                                        imageVector = if (idx == 0) Icons.Rounded.Storefront else Icons.Rounded.Inventory2,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                modifier = Modifier.testTag("settings_tab_$idx"),
                            ) {
                                Text(label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            if (activeSection == 0) {
                item(key = "settings_form", contentType = "form") {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = storeName,
                    onValueChange = { storeName = it },
                    label = { Text("Store name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_store_name"),
                )
                OutlinedTextField(
                    value = sellerPhone,
                    onValueChange = { sellerPhone = it },
                    label = { Text("Seller WhatsApp number (with country code)") },
                    placeholder = { Text("+2347030051929") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_whatsapp_phone"),
                )
                OutlinedTextField(
                    value = deliveryFeeText,
                    onValueChange = { deliveryFeeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Delivery fee ($currency)") },
                    placeholder = { Text("1000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_delivery_fee"),
                )

                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { idx, mode ->
                        SegmentedButton(
                            selected = themeMode == mode,
                            onClick = { themeMode = mode },
                            shape = SegmentedButtonDefaults.itemShape(idx, ThemeMode.entries.size),
                            modifier = Modifier.testTag("theme_mode_${mode.name}"),
                        ) {
                            Text(mode.label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = {
                        val parsedFee = deliveryFeeText.toDoubleOrNull() ?: 0.0
                        onSaveSettings(storeName, sellerPhone, currency, parsedFee, themeMode)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_settings_button"),
                ) {
                    Text(stringResource(R.string.action_save), style = MaterialTheme.typography.labelLarge)
                }
                    }
                }
            } else {
                // Add New Hair & Beauty Product Form
                item(key = "add_product_form", contentType = "add_form") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, SwiftTheme.extended.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Add new product",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text("Product name") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("new_product_name"),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newSubtitle,
                                onValueChange = { newSubtitle = it },
                                label = { Text("Inch · Gramm · Ctns") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.3f),
                            )
                            OutlinedTextField(
                                value = newPrice,
                                onValueChange = { newPrice = it },
                                label = { Text("Price ($currency)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        OutlinedTextField(
                            value = newVariants,
                            onValueChange = { newVariants = it },
                            label = { Text("Options / shades (comma separated)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ProductCategory.entries.filter { it != ProductCategory.ALL }.forEach { cat ->
                                FilterChip(
                                    selected = newCategory == cat,
                                    onClick = { newCategory = cat },
                                    label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            availableImageKeys().forEach { (key, label) ->
                                FilterChip(
                                    selected = newImageKey == key,
                                    onClick = { newImageKey = key },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (newName.isNotBlank()) {
                                    onAddProduct(
                                        newName,
                                        newSubtitle,
                                        "",
                                        newCategory,
                                        newPrice.toDoubleOrNull() ?: 0.0,
                                        newImageKey,
                                        newVariants,
                                    )
                                    newName = ""
                                    newSubtitle = ""
                                    newPrice = ""
                                }
                            },
                            enabled = newName.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("add_custom_product_button"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add to catalog", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                }

                item(key = "catalog_divider_header", contentType = "section_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalDivider(color = SwiftTheme.extended.cardBorder)

                        Text(
                            text = "Existing catalog (${products.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(
                    items = products,
                    key = { it.id },
                    contentType = { "catalog_row" },
                ) { prod ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, SwiftTheme.extended.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ProductImage(
                                imageKey = prod.imageKey,
                                contentDescription = prod.name,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prod.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (prod.price > 0.0) {
                                        "${OrderFormatter.formatMoney(prod.price, currency)} · ${if (prod.inStock) "In stock" else "Out of stock"}"
                                    } else {
                                        "Ask on WhatsApp · ${if (prod.inStock) "In stock" else "Out of stock"}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = prod.inStock,
                                onCheckedChange = { onToggleStock(prod) },
                            )
                            IconButton(onClick = { onDeleteProduct(prod.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete ${prod.name}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
