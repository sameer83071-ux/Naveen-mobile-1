package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Payment
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CartItem
import com.example.data.model.Coupon
import com.example.data.model.PaymentMethod
import com.example.data.model.StoreSettings
import com.example.data.model.UserProfile
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.util.ExternalIntents
import com.example.util.ShopProductImage
import com.example.util.formatInr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutScreen(
    cartItems: List<CartItem>,
    buyNowItem: CartItem?,
    coupons: List<Coupon>,
    storeSettings: StoreSettings,
    userProfile: UserProfile?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearBuyNow: () -> Unit,
    onPlaceOrder: (
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        items: List<CartItem>,
        subtotal: Long,
        discountAmount: Long,
        couponCode: String,
        shippingCharge: Long,
        totalAmount: Long,
        paymentMethod: PaymentMethod,
        paymentRef: String,
        isBuyNow: Boolean
    ) -> Unit,
    onMessage: (String) -> Unit
) {
    BackHandler {
        if (buyNowItem != null) onClearBuyNow()
        onBack()
    }
    val context = LocalContext.current
    val isBuyNow = buyNowItem != null
    val activeItems = remember(buyNowItem, cartItems) {
        if (buyNowItem != null) listOf(buyNowItem) else cartItems
    }

    var customerName by remember(userProfile) { mutableStateOf(userProfile?.displayName.orEmpty()) }
    var customerPhone by remember(userProfile) { mutableStateOf(userProfile?.phone.orEmpty()) }
    var deliveryAddress by remember(userProfile) {
        mutableStateOf(userProfile?.savedAddresses?.firstOrNull().orEmpty())
    }
    var couponInput by remember { mutableStateOf("") }
    var appliedCoupon by remember { mutableStateOf<Coupon?>(null) }
    var selectedMethod by remember(storeSettings) {
        mutableStateOf(
            when {
                storeSettings.onlinePayEnabled -> PaymentMethod.UPI
                storeSettings.codEnabled -> PaymentMethod.COD
                else -> PaymentMethod.COD
            }
        )
    }
    var paymentRef by remember { mutableStateOf("") }

    val subtotal = activeItems.sumOf { it.unitPrice * it.quantity }
    val discountAmount = appliedCoupon?.let { c ->
        if (subtotal >= c.minOrderAmount) {
            val pct = (subtotal * c.discountPercent) / 100L
            if (c.maxDiscount > 0L) minOf(pct, c.maxDiscount) else pct
        } else 0L
    } ?: 0L
    val afterDiscount = (subtotal - discountAmount).coerceAtLeast(0L)
    val shippingCharge = if (afterDiscount == 0L || afterDiscount >= storeSettings.freeDeliveryAbove) {
        0L
    } else {
        storeSettings.deliveryCharge
    }
    val totalAmount = afterDiscount + shippingCharge

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isBuyNow) "Express Checkout" else "Shopping Cart & Checkout") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isBuyNow) onClearBuyNow()
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (activeItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Outlined.ShoppingBag, contentDescription = null, tint = ElectricCobalt, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("Your Cart is Empty", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Browse new smartphones, certified pre-owned deals, or accessories.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onBack) { Text("Continue Shopping") }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(activeItems, key = { it.productId + it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ShopProductImage(
                                imageSource = item.imageUrl,
                                contentDescription = item.productName,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.brand, style = MaterialTheme.typography.labelSmall, color = ElectricCobalt)
                                Text(item.productName, style = MaterialTheme.typography.titleSmall)
                                Text(formatInr(item.unitPrice), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            }
                            if (!isBuyNow) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onUpdateQty(item.id, item.quantity - 1) }) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity")
                                    }
                                    Text(item.quantity.toString(), style = MaterialTheme.typography.titleMedium)
                                    IconButton(onClick = { onUpdateQty(item.id, item.quantity + 1) }) {
                                        Icon(Icons.Filled.Add, contentDescription = "Increase quantity")
                                    }
                                    IconButton(onClick = { onRemoveItem(item.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove item", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            } else {
                                Text("Qty: ${item.quantity}", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                // Discount Coupon
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.LocalOffer, contentDescription = null, tint = ElectricCobalt, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Apply Discount Coupon", style = MaterialTheme.typography.titleSmall)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = couponInput,
                                    onValueChange = { couponInput = it.uppercase() },
                                    placeholder = { Text("e.g. NAVEEN10") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        val match = coupons.firstOrNull { it.code.equals(couponInput.trim(), ignoreCase = true) && it.active }
                                        if (match == null) {
                                            onMessage("Invalid or expired coupon code.")
                                        } else if (subtotal < match.minOrderAmount) {
                                            onMessage("Minimum order of ${formatInr(match.minOrderAmount)} required for ${match.code}.")
                                        } else {
                                            appliedCoupon = match
                                            onMessage("Coupon ${match.code} applied!")
                                        }
                                    },
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Text("Apply")
                                }
                            }
                            if (coupons.isNotEmpty()) {
                                Text(
                                    text = "Available codes: ${coupons.joinToString(", ") { "${it.code} (${it.discountPercent}%)" }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // Delivery Details
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Delivery Address & Contact", style = MaterialTheme.typography.titleSmall)
                            OutlinedTextField(
                                value = customerName,
                                onValueChange = { customerName = it },
                                label = { Text("Full Name *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = customerPhone,
                                onValueChange = { customerPhone = it },
                                label = { Text("Mobile Number *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = deliveryAddress,
                                onValueChange = { deliveryAddress = it },
                                label = { Text("Complete Delivery Address *") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (userProfile != null && userProfile.savedAddresses.isNotEmpty()) {
                                userProfile.savedAddresses.forEach { addr ->
                                    OutlinedButton(
                                        onClick = { deliveryAddress = addr },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Use: $addr", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }

                // Payment Methods (Never stores card numbers!)
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Payment, contentDescription = null, tint = ElectricCobalt, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Payment Method", style = MaterialTheme.typography.titleSmall)
                            }
                            PaymentMethod.entries.forEach { method ->
                                val enabled = when (method) {
                                    PaymentMethod.COD -> storeSettings.codEnabled
                                    PaymentMethod.UPI, PaymentMethod.ONLINE -> storeSettings.onlinePayEnabled
                                }
                                if (enabled) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = selectedMethod == method,
                                            onClick = { selectedMethod = method }
                                        )
                                        Text(method.label, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }
                            }
                            if (selectedMethod == PaymentMethod.UPI) {
                                OutlinedButton(
                                    onClick = {
                                        ExternalIntents.openUpiPayment(
                                            context = context,
                                            upiId = storeSettings.upiId,
                                            payeeName = storeSettings.upiPayeeName,
                                            amountRupees = totalAmount,
                                            transactionNote = "Order at ${storeSettings.shopName}"
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("Pay ${formatInr(totalAmount)} via UPI App (${storeSettings.upiId})")
                                }
                                OutlinedTextField(
                                    value = paymentRef,
                                    onValueChange = { paymentRef = it },
                                    label = { Text("UPI Transaction / UTR Reference (optional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else if (selectedMethod == PaymentMethod.ONLINE) {
                                Text(
                                    text = "Online payments are verified through our gateway reference. Card details are never stored on device or database.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = paymentRef,
                                    onValueChange = { paymentRef = it },
                                    label = { Text("Payment Gateway Reference / Token") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Order Summary & Submit
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ObsidianBlack,
                        contentColor = PureWhite
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Order Summary", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                            SummaryLine("Subtotal", formatInr(subtotal))
                            if (discountAmount > 0L) {
                                SummaryLine("Coupon (${appliedCoupon?.code})", "-${formatInr(discountAmount)}", EmeraldSuccess)
                            }
                            SummaryLine(
                                "Shipping",
                                if (shippingCharge == 0L) "FREE" else formatInr(shippingCharge),
                                if (shippingCharge == 0L) EmeraldSuccess else PureWhite
                            )
                            HorizontalDivider(color = PureWhite.copy(alpha = 0.2f))
                            SummaryLine("Total Payable", formatInr(totalAmount))
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    if (customerName.isBlank() || customerPhone.length < 7 || deliveryAddress.length < 5) {
                                        onMessage("Please enter valid name, mobile number, and delivery address.")
                                        return@Button
                                    }
                                    onPlaceOrder(
                                        customerName,
                                        customerPhone,
                                        deliveryAddress,
                                        activeItems,
                                        subtotal,
                                        discountAmount,
                                        appliedCoupon?.code.orEmpty(),
                                        shippingCharge,
                                        totalAmount,
                                        selectedMethod,
                                        paymentRef,
                                        isBuyNow
                                    )
                                },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = PureWhite),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("place_order_button")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PureWhite, strokeWidth = 2.dp)
                                } else {
                                    Text("Place Order • ${formatInr(totalAmount)}", style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = PureWhite
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = PureWhite.copy(alpha = 0.8f))
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = valueColor)
    }
}
