package com.example.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import java.net.URLEncoder
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OrderFormatter {
    private val moneyWholeFormat = DecimalFormat("#,##0")
    private val moneyDecimalFormat = DecimalFormat("#,##0.00")

    fun formatMoney(amount: Double, currencySymbol: String): String {
        val formatted = if (amount % 1.0 == 0.0) {
            moneyWholeFormat.format(amount)
        } else {
            moneyDecimalFormat.format(amount)
        }
        return "$currencySymbol$formatted"
    }

    fun generateOrderNumber(timestamp: Long = System.currentTimeMillis()): String {
        val suffix = (timestamp % 100000L).toString().padStart(5, '0')
        return "MK-$suffix"
    }

    fun formatTimestamp(timestamp: Long): String {
        return SimpleDateFormat("dd MMM yyyy · HH:mm", Locale.getDefault()).format(Date(timestamp))
    }

    fun formatWhatsAppMessage(
        storeName: String,
        orderNumber: String,
        items: List<CartItemWithProduct>,
        currencySymbol: String,
        deliveryMethod: DeliveryMethod,
        deliveryFee: Double,
        buyerName: String,
        buyerAddress: String,
        buyerNotes: String,
        timestamp: Long = System.currentTimeMillis(),
    ): String {
        val totalQty = items.sumOf { it.quantity }
        val pricedItems = items.filter { it.product.price > 0.0 }
        val unpricedCount = items.count { it.product.price <= 0.0 }
        val subtotal = pricedItems.sumOf { it.lineTotal }
        val appliedDelivery = if (deliveryMethod == DeliveryMethod.DELIVERY && pricedItems.isNotEmpty()) deliveryFee else 0.0
        val total = subtotal + appliedDelivery
        val dateStr = formatTimestamp(timestamp)

        return buildString {
            appendLine("*NEW ORDER — ${storeName.uppercase(Locale.getDefault())}*")
            appendLine("Order #: $orderNumber")
            appendLine("Date: $dateStr")
            appendLine("━━━━━━━━━━━━━━")
            appendLine("*Items ($totalQty total):*")
            items.forEachIndexed { idx, item ->
                val variantPart = if (item.variant.isNotBlank()) " (${item.variant})" else ""
                appendLine("${idx + 1}. *${item.product.name}*$variantPart")
                if (item.product.price > 0.0) {
                    appendLine("   ${item.quantity} × ${formatMoney(item.product.price, currencySymbol)} = ${formatMoney(item.lineTotal, currencySymbol)}")
                } else {
                    appendLine("   Qty: ${item.quantity} · Ask for price")
                }
            }
            appendLine("━━━━━━━━━━━━━━")
            if (pricedItems.isNotEmpty()) {
                appendLine("Subtotal: ${formatMoney(subtotal, currencySymbol)}")
                if (deliveryMethod == DeliveryMethod.DELIVERY && appliedDelivery > 0.0) {
                    appendLine("Delivery: ${formatMoney(appliedDelivery, currencySymbol)}")
                } else if (deliveryMethod == DeliveryMethod.PICKUP) {
                    appendLine("Fulfillment: Store Pickup (Free)")
                } else {
                    appendLine("Fulfillment: Delivery")
                }
                val suffix = if (unpricedCount > 0) " (+ $unpricedCount quoted)" else ""
                appendLine("*TOTAL: ${formatMoney(total, currencySymbol)}*$suffix")
            } else {
                appendLine("Fulfillment: ${deliveryMethod.label}")
                appendLine("Price: *To be confirmed on WhatsApp*")
            }
            appendLine("━━━━━━━━━━━━━━")
            if (buyerName.isNotBlank()) {
                appendLine("Customer: ${buyerName.trim()}")
            }
            if (deliveryMethod == DeliveryMethod.DELIVERY && buyerAddress.isNotBlank()) {
                appendLine("Address: ${buyerAddress.trim()}")
            }
            if (buyerNotes.isNotBlank()) {
                appendLine("Note: ${buyerNotes.trim()}")
            }
            if (unpricedCount > 0) {
                appendLine("Please confirm availability, prices for quoted items, and payment details. Thank you!")
            } else {
                appendLine("Please confirm availability & payment details. Thank you!")
            }
            if (deliveryMethod == DeliveryMethod.DELIVERY) {
                if (buyerAddress.isBlank()) {
                    append("📍 Please send your delivery address after this message to aid delivery.")
                } else {
                    append("📍 Kindly confirm or update your delivery address above to aid delivery.")
                }
            }
        }
    }

    fun formatSinglePriceInquiryMessage(
        storeName: String,
        productName: String,
        variant: String,
        qty: Int,
        unitPrice: Double = 0.0,
        currencySymbol: String = "₦",
    ): String {
        val variantPart = if (variant.isNotBlank()) " ($variant)" else ""
        return buildString {
            appendLine("Hello *$storeName*!")
            if (unitPrice > 0.0) {
                appendLine("I would like to order:")
                appendLine("• *$productName*$variantPart")
                appendLine("• Qty: $qty × ${formatMoney(unitPrice, currencySymbol)} = ${formatMoney(unitPrice * qty, currencySymbol)}")
            } else {
                appendLine("I would like to ask for the price & availability of:")
                appendLine("• *$productName*$variantPart")
                appendLine("• Qty: $qty")
            }
            appendLine("Thank you!")
            append("📍 Please send your delivery address after this message to aid delivery.")
        }
    }

    fun formatCartonOrderMessage(
        storeName: String,
        orderNumber: String,
        items: List<CartItemWithProduct>,
        currencySymbol: String,
        deliveryMethod: DeliveryMethod,
        deliveryFee: Double,
        buyerName: String = "",
        buyerAddress: String = "",
        buyerNotes: String = "",
        timestamp: Long = System.currentTimeMillis(),
    ): String {
        val totalCartons = items.sumOf { it.quantity }
        val pricedItems = items.filter { (cartonInfoForSku(it.product.sku)?.cartonPrice ?: 0.0) > 0.0 }
        val unpricedCount = items.count { (cartonInfoForSku(it.product.sku)?.cartonPrice ?: 0.0) <= 0.0 }
        val subtotal = pricedItems.sumOf { (cartonInfoForSku(it.product.sku)?.cartonPrice ?: 0.0) * it.quantity }
        val appliedDelivery = if (deliveryMethod == DeliveryMethod.DELIVERY && pricedItems.isNotEmpty()) deliveryFee else 0.0
        val total = subtotal + appliedDelivery
        val dateStr = formatTimestamp(timestamp)

        return buildString {
            appendLine("*NEW ORDER (CARTONS) — ${storeName.uppercase(Locale.getDefault())}*")
            appendLine("Order #: $orderNumber")
            appendLine("Order Type: *BUYING IN CARTONS*")
            appendLine("Date: $dateStr")
            appendLine("━━━━━━━━━━━━━━")
            appendLine("*Items (${formatCartonCount(totalCartons)} total):*")
            items.forEachIndexed { idx, item ->
                val variantPart = if (item.variant.isNotBlank()) " (${item.variant})" else ""
                val cartonInfo = cartonInfoForSku(item.product.sku)
                val cartonPrice = cartonInfo?.cartonPrice ?: 0.0
                val countLabel = formatCartonCount(item.quantity)
                appendLine("${idx + 1}. *${item.product.name}*$variantPart")
                if (cartonPrice > 0.0) {
                    val lineTotal = cartonPrice * item.quantity
                    appendLine("   $countLabel × ${formatMoney(cartonPrice, currencySymbol)} = ${formatMoney(lineTotal, currencySymbol)}")
                } else {
                    appendLine("   $countLabel · Message seller for carton price")
                }
            }
            appendLine("━━━━━━━━━━━━━━")
            if (pricedItems.isNotEmpty()) {
                appendLine("Subtotal: ${formatMoney(subtotal, currencySymbol)}")
                if (deliveryMethod == DeliveryMethod.DELIVERY && appliedDelivery > 0.0) {
                    appendLine("Delivery: ${formatMoney(appliedDelivery, currencySymbol)}")
                } else if (deliveryMethod == DeliveryMethod.PICKUP) {
                    appendLine("Fulfillment: Store Pickup (Free)")
                } else {
                    appendLine("Fulfillment: Delivery")
                }
                val suffix = if (unpricedCount > 0) " (+ $unpricedCount carton price to confirm)" else ""
                appendLine("*TOTAL: ${formatMoney(total, currencySymbol)}*$suffix")
            } else {
                appendLine("Fulfillment: ${deliveryMethod.label}")
                appendLine("Carton Price: *Message seller for carton price*")
            }
            appendLine("━━━━━━━━━━━━━━")
            if (buyerName.isNotBlank()) {
                appendLine("Customer: ${buyerName.trim()}")
            }
            if (deliveryMethod == DeliveryMethod.DELIVERY && buyerAddress.isNotBlank()) {
                appendLine("Address: ${buyerAddress.trim()}")
            }
            if (buyerNotes.isNotBlank()) {
                appendLine("Note: ${buyerNotes.trim()}")
            }
            if (unpricedCount > 0) {
                appendLine("Please confirm availability, carton prices where needed, and payment details. Thank you!")
            } else {
                appendLine("Please confirm availability & payment details for this CARTON order. Thank you!")
            }
            if (deliveryMethod == DeliveryMethod.DELIVERY) {
                if (buyerAddress.isBlank()) {
                    append("📍 Please send your delivery address after this message to aid delivery.")
                } else {
                    append("📍 Kindly confirm or update your delivery address above to aid delivery.")
                }
            }
        }
    }

    fun formatSingleCartonInquiryMessage(
        storeName: String,
        productName: String,
        variant: String,
        cartonCount: Int,
        cartonPrice: Double = 0.0,
        currencySymbol: String = "₦",
    ): String {
        val variantPart = if (variant.isNotBlank()) " ($variant)" else ""
        val countLabel = formatCartonCount(cartonCount)
        return buildString {
            appendLine("Hello *$storeName*!")
            appendLine("I am buying in *CARTONS*:")
            appendLine("• *$productName*$variantPart")
            if (cartonPrice > 0.0) {
                appendLine("• Quantity: $countLabel × ${formatMoney(cartonPrice, currencySymbol)} = ${formatMoney(cartonPrice * cartonCount, currencySymbol)}")
            } else {
                appendLine("• Quantity: $countLabel")
                appendLine("• Price: Message seller for carton price")
            }
            appendLine("Thank you!")
            append("📍 Please send your delivery address after this message to aid delivery.")
        }
    }

    fun formatMissingItemSearchMessage(
        storeName: String,
        query: String,
    ): String {
        val cleanQuery = query.trim()
        return buildString {
            appendLine("Hello *$storeName*!")
            if (cleanQuery.isNotEmpty()) {
                appendLine("I searched for \"$cleanQuery\" in the app and could not find it.")
            } else {
                appendLine("I am looking for an item not seen in the app.")
            }
            append("Please can I ask for price and availability? Thank you!")
        }
    }

    fun sanitizePhoneDigits(rawPhone: String): String {
        return rawPhone.filter { it.isDigit() }
    }
}

sealed class WhatsAppLaunchResult {
    data object OpenedWhatsApp : WhatsAppLaunchResult()
    data object OpenedBrowserFallback : WhatsAppLaunchResult()
    data object OpenedShareChooser : WhatsAppLaunchResult()
    data object MissingPhone : WhatsAppLaunchResult()
}

object WhatsAppLauncher {
    fun launchOrder(
        context: Context,
        sellerPhone: String,
        message: String,
    ): WhatsAppLaunchResult {
        val digits = OrderFormatter.sanitizePhoneDigits(sellerPhone)
        if (digits.length < 7) {
            return WhatsAppLaunchResult.MissingPhone
        }
        val encoded = URLEncoder.encode(message, "UTF-8")
        val uri = Uri.parse("https://wa.me/$digits?text=$encoded")

        val targetPackages = listOf("com.whatsapp", "com.whatsapp.w4b")
        for (pkg in targetPackages) {
            if (isPackageInstalled(context, pkg)) {
                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                    setPackage(pkg)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (intent.resolveActivity(context.packageManager) != null) {
                    runCatching {
                        context.startActivity(intent)
                        return WhatsAppLaunchResult.OpenedWhatsApp
                    }
                }
            }
        }

        val browserIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (browserIntent.resolveActivity(context.packageManager) != null) {
            runCatching {
                context.startActivity(browserIntent)
                return WhatsAppLaunchResult.OpenedBrowserFallback
            }
        }

        sharePlainText(context, message, "Send order via")
        return WhatsAppLaunchResult.OpenedShareChooser
    }

    fun sharePlainText(context: Context, text: String, title: String = "Share order") {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    private fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }
}
