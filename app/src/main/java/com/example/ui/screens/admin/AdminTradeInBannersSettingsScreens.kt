package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Banner
import com.example.data.model.BannerType
import com.example.data.model.Coupon
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentStatus
import com.example.data.model.StoreSettings
import com.example.data.model.TradeInStatus
import com.example.data.model.UsedPhoneRequest
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.UiState
import com.example.util.ShopProductImage
import com.example.util.formatInr

@Composable
fun AdminUsedPhoneRequestsScreen(
    requestsState: UiState<List<UsedPhoneRequest>>,
    onFetchImei: (String, (String) -> Unit) -> Unit,
    onReviewRequest: (String, TradeInStatus, Long, String, () -> Unit) -> Unit,
    onMessage: (String) -> Unit
) {
    val revealedImeis = remember { mutableStateMapOf<String, String>() }
    val offerInputs = remember { mutableStateMapOf<String, String>() }
    val noteInputs = remember { mutableStateMapOf<String, String>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Used Phone Trade-In Requests", style = MaterialTheme.typography.headlineSmall) }
        when (requestsState) {
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(requestsState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (requestsState.data.isEmpty()) {
                    item { Text("No trade-in submissions yet.") }
                } else {
                    items(requestsState.data, key = { it.id }) { req ->
                        val offerText = offerInputs[req.id] ?: req.offerPrice.takeIf { it > 0 }?.toString()
                            ?: req.expectedPrice.toString()
                        val noteText = noteInputs[req.id] ?: req.adminNotes

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${req.brand} ${req.model}", style = MaterialTheme.typography.titleMedium)
                                    StatusPill(
                                        label = req.parsedStatus.label,
                                        containerColor = when (req.parsedStatus) {
                                            TradeInStatus.APPROVED -> EmeraldSuccess
                                            TradeInStatus.REJECTED -> CrimsonError
                                            TradeInStatus.PENDING -> AmberWarning
                                        }
                                    )
                                }
                                Text("${req.customerName} • ${req.mobileNumber}", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = "${req.ram}/${req.storage} • ${req.colour} • Condition: ${req.phoneCondition} • Screen: ${req.screenCondition} • Battery: ${req.batteryCondition}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text("Expected Price: ${formatInr(req.expectedPrice)}", style = MaterialTheme.typography.labelLarge)

                                if (req.images.isNotEmpty()) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(req.images) { img ->
                                            ShopProductImage(
                                                imageSource = img,
                                                contentDescription = "Customer phone photo",
                                                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(10.dp))
                                            )
                                        }
                                    }
                                }

                                val imei = revealedImeis[req.id]
                                if (imei != null) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Private IMEI: $imei",
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onFetchImei(req.id) { revealedImeis[req.id] = it } },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Decrypt Private IMEI (Admin Only)")
                                    }
                                }

                                OutlinedTextField(
                                    value = offerText,
                                    onValueChange = { offerInputs[req.id] = it.filter(Char::isDigit) },
                                    label = { Text("Final Offer Price (₹)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = noteText,
                                    onValueChange = { noteInputs[req.id] = it },
                                    label = { Text("Decision Note to Customer") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = {
                                            onReviewRequest(
                                                req.id,
                                                TradeInStatus.REJECTED,
                                                0L,
                                                noteText.ifBlank { "Device did not meet inspection criteria." }
                                            ) {}
                                        },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonError),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text("Reject")
                                    }
                                    Button(
                                        onClick = {
                                            val finalOffer = offerText.toLongOrNull() ?: 0L
                                            if (finalOffer <= 0L) {
                                                onMessage("Enter a valid final offer price before approving.")
                                                return@Button
                                            }
                                            onReviewRequest(
                                                req.id,
                                                TradeInStatus.APPROVED,
                                                finalOffer,
                                                noteText.ifBlank { "Approved! Visit Naveen Mobiles with your device & ID." }
                                            ) {}
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = PureWhite),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text("Approve & Notify")
                                    }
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
fun AdminBannersCouponsScreen(
    bannersState: UiState<List<Banner>>,
    couponsState: UiState<List<Coupon>>,
    onSaveBanner: (Banner, () -> Unit) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveCoupon: (Coupon, () -> Unit) -> Unit,
    onDeleteCoupon: (String) -> Unit,
    onMessage: (String) -> Unit
) {
    var bannerTitle by remember { mutableStateOf("") }
    var bannerSubtitle by remember { mutableStateOf("") }
    var bannerBadge by remember { mutableStateOf("SPECIAL OFFER") }
    var bannerCode by remember { mutableStateOf("") }
    var bannerType by remember { mutableStateOf(BannerType.OFFER) }

    var couponCode by remember { mutableStateOf("") }
    var couponPercent by remember { mutableStateOf("10") }
    var couponMinOrder by remember { mutableStateOf("2000") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Text("Banners & Discount Coupons", style = MaterialTheme.typography.headlineSmall) }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Create Home Offer Banner", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = bannerTitle,
                        onValueChange = { bannerTitle = it },
                        label = { Text("Banner Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bannerSubtitle,
                        onValueChange = { bannerSubtitle = it },
                        label = { Text("Subtitle") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = bannerBadge,
                            onValueChange = { bannerBadge = it },
                            label = { Text("Badge") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bannerCode,
                            onValueChange = { bannerCode = it.uppercase() },
                            label = { Text("Promo Code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(BannerType.entries) { bt ->
                            FilterChip(
                                selected = bannerType == bt,
                                onClick = { bannerType = bt },
                                label = { Text(bt.label) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (bannerTitle.isBlank()) {
                                onMessage("Enter a banner title.")
                                return@Button
                            }
                            val imgKey = when (bannerType) {
                                BannerType.EXCHANGE -> "res:banner_exchange"
                                BannerType.ACCESSORY -> "res:banner_accessories"
                                else -> "res:hero_flagship"
                            }
                            onSaveBanner(
                                Banner(
                                    title = bannerTitle,
                                    subtitle = bannerSubtitle,
                                    badgeText = bannerBadge,
                                    discountCode = bannerCode,
                                    imageUrl = imgKey,
                                    bannerType = bannerType.name,
                                    active = true
                                )
                            ) {
                                bannerTitle = ""
                                bannerSubtitle = ""
                                bannerCode = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = PureWhite),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Publish Banner")
                    }
                }
            }
        }

        if (bannersState is UiState.Success) {
            items(bannersState.data, key = { it.id }) { b ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(b.title, style = MaterialTheme.typography.titleSmall)
                            Text("${b.badgeText} • ${b.discountCode}", style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(onClick = { onDeleteBanner(b.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete banner", tint = CrimsonError)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Create Checkout Coupon", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = couponCode,
                            onValueChange = { couponCode = it.uppercase() },
                            label = { Text("Code *") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = couponPercent,
                            onValueChange = { couponPercent = it.filter(Char::isDigit).take(2) },
                            label = { Text("% Off") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.6f)
                        )
                        OutlinedTextField(
                            value = couponMinOrder,
                            onValueChange = { couponMinOrder = it.filter(Char::isDigit) },
                            label = { Text("Min ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    Button(
                        onClick = {
                            val pct = couponPercent.toIntOrNull() ?: 0
                            if (couponCode.length < 2 || pct !in 1..90) {
                                onMessage("Enter a valid coupon code and percentage (1-90%).")
                                return@Button
                            }
                            onSaveCoupon(
                                Coupon(
                                    code = couponCode,
                                    discountPercent = pct,
                                    minOrderAmount = couponMinOrder.toLongOrNull() ?: 0L,
                                    maxDiscount = 5000L,
                                    active = true
                                )
                            ) {
                                couponCode = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Save Coupon")
                    }
                }
            }
        }

        if (couponsState is UiState.Success) {
            items(couponsState.data, key = { it.id }) { c ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${c.code} • ${c.discountPercent}% OFF (Min ${formatInr(c.minOrderAmount)})", style = MaterialTheme.typography.titleSmall)
                        IconButton(onClick = { onDeleteCoupon(c.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete coupon", tint = CrimsonError)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPaymentsScreen(
    paymentsState: UiState<List<PaymentRecord>>,
    onUpdatePaymentStatus: (String, PaymentStatus) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("Payments & Verification", style = MaterialTheme.typography.headlineSmall) }
        when (paymentsState) {
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(paymentsState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (paymentsState.data.isEmpty()) {
                    item { Text("No payment records yet.") }
                } else {
                    items(paymentsState.data, key = { it.id }) { pay ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${pay.customerName} • ${formatInr(pay.amount)}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    StatusPill(
                                        label = pay.status,
                                        containerColor = if (pay.status == PaymentStatus.VERIFIED.name || pay.status == PaymentStatus.PAID.name) EmeraldSuccess else AmberWarning
                                    )
                                }
                                Text("Order #${pay.orderId.take(8).uppercase()} • ${pay.method}${if (pay.transactionRef.isNotBlank()) " • Ref: ${pay.transactionRef}" else ""}", style = MaterialTheme.typography.bodyMedium)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(PaymentStatus.entries) { st ->
                                        FilterChip(
                                            selected = pay.status == st.name,
                                            onClick = { onUpdatePaymentStatus(pay.id, st) },
                                            label = { Text(st.label) }
                                        )
                                    }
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
fun AdminSettingsScreen(
    settings: StoreSettings,
    isBusy: Boolean,
    onSaveSettings: (StoreSettings) -> Unit
) {
    var shopName by remember(settings) { mutableStateOf(settings.shopName) }
    var tagline by remember(settings) { mutableStateOf(settings.tagline) }
    var address by remember(settings) { mutableStateOf(settings.shopAddress) }
    var whatsapp by remember(settings) { mutableStateOf(settings.whatsappNumber) }
    var contact by remember(settings) { mutableStateOf(settings.contactNumber) }
    var deliveryCharge by remember(settings) { mutableStateOf(settings.deliveryCharge.toString()) }
    var freeAbove by remember(settings) { mutableStateOf(settings.freeDeliveryAbove.toString()) }
    var upiId by remember(settings) { mutableStateOf(settings.upiId) }
    var upiPayee by remember(settings) { mutableStateOf(settings.upiPayeeName) }
    var codEnabled by remember(settings) { mutableStateOf(settings.codEnabled) }
    var onlineEnabled by remember(settings) { mutableStateOf(settings.onlinePayEnabled) }
    var termsText by remember(settings) { mutableStateOf(settings.termsText) }
    var privacyText by remember(settings) { mutableStateOf(settings.privacyText) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("Store & App Settings", style = MaterialTheme.typography.headlineSmall) }
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("Shop Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Shop Address") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("WhatsApp Number (with country code)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Contact Number") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = deliveryCharge,
                            onValueChange = { deliveryCharge = it.filter(Char::isDigit) },
                            label = { Text("Delivery ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = freeAbove,
                            onValueChange = { freeAbove = it.filter(Char::isDigit) },
                            label = { Text("Free Above ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(value = upiId, onValueChange = { upiId = it }, label = { Text("Shop UPI ID") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = upiPayee, onValueChange = { upiPayee = it }, label = { Text("UPI Payee Name") }, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Cash on Delivery Enabled")
                        Switch(checked = codEnabled, onCheckedChange = { codEnabled = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("UPI / Online Payment Enabled")
                        Switch(checked = onlineEnabled, onCheckedChange = { onlineEnabled = it })
                    }
                    OutlinedTextField(value = termsText, onValueChange = { termsText = it }, label = { Text("Terms & Conditions") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = privacyText, onValueChange = { privacyText = it }, label = { Text("Privacy Policy") }, minLines = 2, modifier = Modifier.fillMaxWidth())

                    Button(
                        onClick = {
                            onSaveSettings(
                                StoreSettings(
                                    shopName = shopName.ifBlank { "NAVEEN MOBILES" },
                                    tagline = tagline,
                                    shopAddress = address,
                                    whatsappNumber = whatsapp.ifBlank { "919876543210" },
                                    contactNumber = contact,
                                    deliveryCharge = deliveryCharge.toLongOrNull() ?: 99L,
                                    freeDeliveryAbove = freeAbove.toLongOrNull() ?: 2000L,
                                    upiId = upiId,
                                    upiPayeeName = upiPayee,
                                    codEnabled = codEnabled,
                                    onlinePayEnabled = onlineEnabled,
                                    termsText = termsText,
                                    privacyText = privacyText
                                )
                            )
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = PureWhite),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Save Store Settings")
                    }
                }
            }
        }
    }
}
