package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.data.model.Product
import com.example.data.model.ProductType
import com.example.data.model.ShopCatalogConstants
import com.example.data.model.StoreSettings
import com.example.ui.components.NaveenSearchBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.UiState
import com.example.util.ExternalIntents
import com.example.util.ShopProductImage
import com.example.util.formatInr

@Composable
fun CategoriesScreen(
    productsState: UiState<List<Product>>,
    storeSettings: StoreSettings,
    initialType: ProductType,
    initialCategory: String?,
    wishlistIds: List<String>,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onToggleWishlist: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedType by remember(initialType) { mutableStateOf(initialType) }
    var selectedCategory by remember(initialCategory, initialType) { mutableStateOf(initialCategory) }
    var selectedCondition by remember { mutableStateOf<String?>(null) }
    var maxPriceFilter by remember { mutableStateOf<Long?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val categoryOptions = when (selectedType) {
        ProductType.NEW_PHONE -> ShopCatalogConstants.NEW_PHONE_BRANDS
        ProductType.USED_PHONE -> ShopCatalogConstants.NEW_PHONE_BRANDS
        ProductType.ACCESSORY -> ShopCatalogConstants.ACCESSORY_CATEGORIES
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ProductType.entries.forEachIndexed { idx, type ->
                        SegmentedButton(
                            selected = selectedType == type,
                            onClick = {
                                selectedType = type
                                selectedCategory = null
                                selectedCondition = null
                            },
                            shape = SegmentedButtonDefaults.itemShape(idx, ProductType.entries.size),
                            modifier = Modifier.testTag("category_tab_${type.name}")
                        ) {
                            Text(type.label, maxLines = 1)
                        }
                    }
                }

                NaveenSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Filter ${selectedType.label.lowercase()}..."
                )
            }
        }

        // Brand / Accessory Category Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCobalt,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
                items(categoryOptions) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCobalt,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }
        }

        // Second-hand Condition & Price Filters
        if (selectedType == ProductType.USED_PHONE) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(ShopCatalogConstants.USED_PHONE_CONDITIONS) { cond ->
                            FilterChip(
                                selected = selectedCondition == cond,
                                onClick = { selectedCondition = if (selectedCondition == cond) null else cond },
                                label = { Text(cond) }
                            )
                        }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val priceBuckets = listOf(
                            "Under ₹25k" to 25000L,
                            "Under ₹50k" to 50000L,
                            "Under ₹75k" to 75000L
                        )
                        items(priceBuckets) { (label, cap) ->
                            FilterChip(
                                selected = maxPriceFilter == cap,
                                onClick = { maxPriceFilter = if (maxPriceFilter == cap) null else cap },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        when (productsState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Text(
                        text = productsState.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            is UiState.Success -> {
                val filtered = productsState.data.filter { product ->
                    val typeMatch = product.parsedType == selectedType
                    val catMatch = selectedCategory == null ||
                        product.category.equals(selectedCategory, ignoreCase = true) ||
                        product.brand.equals(selectedCategory, ignoreCase = true)
                    val condMatch = selectedType != ProductType.USED_PHONE ||
                        selectedCondition == null ||
                        product.condition.equals(selectedCondition, ignoreCase = true)
                    val priceMatch = selectedType != ProductType.USED_PHONE ||
                        maxPriceFilter == null ||
                        product.sellingPrice <= (maxPriceFilter ?: Long.MAX_VALUE)
                    val q = searchQuery.trim()
                    val queryMatch = q.isEmpty() ||
                        product.name.contains(q, ignoreCase = true) ||
                        product.brand.contains(q, ignoreCase = true) ||
                        product.model.contains(q, ignoreCase = true)
                    typeMatch && catMatch && condMatch && priceMatch && queryMatch
                }

                if (filtered.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "No ${selectedType.label} items match your filters",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Try clearing filters or message Naveen Mobiles on WhatsApp for live availability.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        ExternalIntents.openWhatsApp(
                                            context,
                                            storeSettings.whatsappNumber,
                                            "Hi ${storeSettings.shopName}, I'm looking for ${selectedCategory ?: selectedType.label}."
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite)
                                ) {
                                    Icon(Icons.Outlined.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ask on WhatsApp")
                                }
                            }
                        }
                    }
                } else if (selectedType == ProductType.USED_PHONE) {
                    items(filtered, key = { it.id }) { usedPhone ->
                        UsedPhoneListingCard(
                            product = usedPhone,
                            onCardClick = { onProductClick(usedPhone) },
                            onOrderNow = { onAddToCart(usedPhone) },
                            onWhatsApp = {
                                ExternalIntents.openWhatsApp(
                                    context,
                                    storeSettings.whatsappNumber,
                                    "Hi ${storeSettings.shopName}, I'm interested in the pre-owned ${usedPhone.brand} ${usedPhone.name} (${usedPhone.ram}/${usedPhone.storage}, ${usedPhone.condition}) priced at ${formatInr(usedPhone.sellingPrice)}."
                                )
                            }
                        )
                    }
                } else {
                    items(filtered.chunked(2)) { pair ->
                        ProductTwoColumnRow(
                            pair = pair,
                            wishlistIds = wishlistIds,
                            onProductClick = onProductClick,
                            onAddToCart = onAddToCart,
                            onToggleWishlist = onToggleWishlist
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UsedPhoneListingCard(
    product: Product,
    onCardClick: () -> Unit,
    onOrderNow: () -> Unit,
    onWhatsApp: () -> Unit
) {
    Surface(
        onClick = onCardClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ShopProductImage(
                    imageSource = product.primaryImage,
                    contentDescription = product.name,
                    fallbackKey = "res:banner_exchange",
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = product.brand.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCobalt
                        )
                        StatusPill(
                            label = product.condition.ifBlank { "Good" },
                            containerColor = ObsidianBlack
                        )
                    }
                    Text(product.name, style = MaterialTheme.typography.titleMedium)
                    val specText = listOf(product.ram, product.storage, product.colour)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                    if (specText.isNotBlank()) {
                        Text(
                            text = specText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatInr(product.sellingPrice),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (product.batteryHealth.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.BatteryChargingFull,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(product.batteryHealth, style = MaterialTheme.typography.labelMedium)
                    }
                }
                if (product.warrantyInfo.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = ElectricCobalt,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(product.warrantyInfo, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onWhatsApp,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Outlined.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp")
                }
                Button(
                    onClick = onOrderNow,
                    enabled = product.stock > 0,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = PureWhite),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(if (product.stock > 0) "Order Now" else "Sold Out")
                }
            }
        }
    }
}
