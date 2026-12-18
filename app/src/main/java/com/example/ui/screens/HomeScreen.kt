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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Banner
import com.example.data.model.Product
import com.example.data.model.ProductType
import com.example.data.model.ShopCatalogConstants
import com.example.data.model.StoreSettings
import com.example.ui.components.GradientOfferBannerCard
import com.example.ui.components.NaveenSearchBar
import com.example.ui.components.ProductShowcaseCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.DeepRoyalBlue
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.UiState
import com.example.util.ExternalIntents

@Composable
fun HomeScreen(
    productsState: UiState<List<Product>>,
    bannersState: UiState<List<Banner>>,
    storeSettings: StoreSettings,
    wishlistIds: List<String>,
    isAdmin: Boolean,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onOpenCategories: (ProductType, String?) -> Unit,
    onOpenSellPhone: () -> Unit,
    onSeedCatalog: () -> Unit,
    onOpenAdminDashboard: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                NaveenSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it }
                )
            }
        }

        // Banners / Special Offers
        item {
            when (bannersState) {
                is UiState.Success -> {
                    val banners = bannersState.data
                    if (banners.isNotEmpty()) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(banners, key = { it.id }) { banner ->
                                GradientOfferBannerCard(
                                    title = banner.title,
                                    subtitle = if (banner.discountCode.isNotBlank()) {
                                        "${banner.subtitle} • Code: ${banner.discountCode}"
                                    } else {
                                        banner.subtitle
                                    },
                                    badge = banner.badgeText.ifBlank { "SPECIAL OFFER" },
                                    imageUrl = banner.imageUrl,
                                    onClick = {
                                        when (banner.bannerType) {
                                            "EXCHANGE" -> onOpenCategories(ProductType.USED_PHONE, null)
                                            "ACCESSORY" -> onOpenCategories(ProductType.ACCESSORY, null)
                                            else -> onOpenCategories(ProductType.NEW_PHONE, null)
                                        }
                                    },
                                    modifier = Modifier.width(320.dp)
                                )
                            }
                        }
                    } else {
                        GradientOfferBannerCard(
                            title = "Welcome to ${storeSettings.shopName}",
                            subtitle = storeSettings.tagline,
                            badge = "FLAGSHIP STORE",
                            imageUrl = "res:hero_flagship",
                            onClick = { onOpenCategories(ProductType.NEW_PHONE, null) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
                is UiState.Loading -> {
                    GradientOfferBannerCard(
                        title = "Loading Offers...",
                        subtitle = storeSettings.tagline,
                        badge = "NAVEEN MOBILES",
                        imageUrl = "res:hero_flagship",
                        onClick = {},
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                is UiState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = bannersState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }

        // Quick Action Strip: Sell Your Phone + WhatsApp Support
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onOpenSellPhone,
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianBlack,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_sell_phone_cta")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Sell,
                            contentDescription = null,
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Sell Old Phone", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                            Text("Instant quote", style = MaterialTheme.typography.labelSmall, color = Color(0xFF93C5FD))
                        }
                    }
                }
                Surface(
                    onClick = {
                        ExternalIntents.openWhatsApp(
                            context,
                            storeSettings.whatsappNumber,
                            "Hi ${storeSettings.shopName}, I would like to inquire about a smartphone."
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = WhatsAppGreen,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("home_whatsapp_cta")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Chat,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("WhatsApp Shop", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                            Text("Live help", style = MaterialTheme.typography.labelSmall, color = Color(0xFFDCFCE7))
                        }
                    }
                }
            }
        }

        // Popular Mobile Brands
        item {
            SectionHeaderRow(
                title = "Popular Mobile Brands",
                actionLabel = "All Brands",
                onActionClick = { onOpenCategories(ProductType.NEW_PHONE, null) }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ShopCatalogConstants.NEW_PHONE_BRANDS) { brand ->
                    Surface(
                        onClick = { onOpenCategories(ProductType.NEW_PHONE, brand) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.Smartphone,
                                contentDescription = null,
                                tint = ElectricCobalt,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(brand, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Product Carousels / Search Results
        when (productsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = productsState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            is UiState.Success -> {
                val allProducts = productsState.data
                val trimmed = searchQuery.trim()
                if (allProducts.isEmpty()) {
                    item {
                        EmptyStorefrontCard(
                            isAdmin = isAdmin,
                            onSeedCatalog = onSeedCatalog,
                            onOpenAdminDashboard = onOpenAdminDashboard,
                            onWhatsAppClick = {
                                ExternalIntents.openWhatsApp(
                                    context,
                                    storeSettings.whatsappNumber,
                                    "Hi ${storeSettings.shopName}, please share your latest stock list."
                                )
                            }
                        )
                    }
                } else if (trimmed.isNotEmpty()) {
                    val filtered = allProducts.filter {
                        it.name.contains(trimmed, ignoreCase = true) ||
                            it.brand.contains(trimmed, ignoreCase = true) ||
                            it.category.contains(trimmed, ignoreCase = true) ||
                            it.ram.contains(trimmed, ignoreCase = true) ||
                            it.storage.contains(trimmed, ignoreCase = true)
                    }
                    item {
                        SectionHeaderRow(title = "Search Results (${filtered.size})")
                    }
                    if (filtered.isEmpty()) {
                        item {
                            Text(
                                text = "No matching products found for \"$trimmed\".",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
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
                } else {
                    val newArrivals = allProducts.filter { it.newArrival || it.featured }
                        .ifEmpty { allProducts.filter { it.parsedType == ProductType.NEW_PHONE } }
                    val bestSellers = allProducts.filter { it.bestSeller }
                        .ifEmpty { allProducts }
                    val usedPhones = allProducts.filter { it.parsedType == ProductType.USED_PHONE }
                    val accessories = allProducts.filter { it.parsedType == ProductType.ACCESSORY }

                    if (newArrivals.isNotEmpty()) {
                        item {
                            SectionHeaderRow(
                                title = "New Arrivals",
                                actionLabel = "View All",
                                onActionClick = { onOpenCategories(ProductType.NEW_PHONE, null) }
                            )
                            HorizontalProductStrip(
                                products = newArrivals,
                                wishlistIds = wishlistIds,
                                onProductClick = onProductClick,
                                onAddToCart = onAddToCart,
                                onToggleWishlist = onToggleWishlist
                            )
                        }
                    }

                    if (bestSellers.isNotEmpty()) {
                        item {
                            SectionHeaderRow(
                                title = "Best-Selling Products",
                                actionLabel = "Explore",
                                onActionClick = { onOpenCategories(ProductType.NEW_PHONE, null) }
                            )
                            HorizontalProductStrip(
                                products = bestSellers,
                                wishlistIds = wishlistIds,
                                onProductClick = onProductClick,
                                onAddToCart = onAddToCart,
                                onToggleWishlist = onToggleWishlist
                            )
                        }
                    }

                    if (usedPhones.isNotEmpty()) {
                        item {
                            SectionHeaderRow(
                                title = "Second-Hand Mobile Deals",
                                actionLabel = "All Used",
                                onActionClick = { onOpenCategories(ProductType.USED_PHONE, null) }
                            )
                            HorizontalProductStrip(
                                products = usedPhones,
                                wishlistIds = wishlistIds,
                                onProductClick = onProductClick,
                                onAddToCart = onAddToCart,
                                onToggleWishlist = onToggleWishlist
                            )
                        }
                    }

                    if (accessories.isNotEmpty()) {
                        item {
                            SectionHeaderRow(
                                title = "Mobile Accessories",
                                actionLabel = "Shop All",
                                onActionClick = { onOpenCategories(ProductType.ACCESSORY, null) }
                            )
                            HorizontalProductStrip(
                                products = accessories,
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
}

@Composable
private fun HorizontalProductStrip(
    products: List<Product>,
    wishlistIds: List<String>,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onToggleWishlist: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(products, key = { it.id }) { product ->
            ProductShowcaseCard(
                product = product,
                isWishlisted = wishlistIds.contains(product.id),
                onCardClick = { onProductClick(product) },
                onAddToCart = { onAddToCart(product) },
                onToggleWishlist = { onToggleWishlist(product.id) },
                modifier = Modifier.width(194.dp)
            )
        }
    }
}

@Composable
fun ProductTwoColumnRow(
    pair: List<Product>,
    wishlistIds: List<String>,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onToggleWishlist: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        pair.forEach { product ->
            ProductShowcaseCard(
                product = product,
                isWishlisted = wishlistIds.contains(product.id),
                onCardClick = { onProductClick(product) },
                onAddToCart = { onAddToCart(product) },
                onToggleWishlist = { onToggleWishlist(product.id) },
                modifier = Modifier.weight(1f)
            )
        }
        if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun EmptyStorefrontCard(
    isAdmin: Boolean,
    onSeedCatalog: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onWhatsAppClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(ObsidianBlack, DeepRoyalBlue.copy(alpha = 0.85f))
                    )
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Storefront Ready for Inventory",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite
                )
            }
            Text(
                text = if (isAdmin) {
                    "Your Firestore database is connected and live. Load the starter catalog (phones, second-hand deals, accessories, banners & coupons) or add your first product directly."
                } else {
                    "Our team is updating live inventory in Naveen Mobiles. Tap below to chat with our store on WhatsApp for immediate stock availability."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFDBEAFE)
            )
            if (isAdmin) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onSeedCatalog,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = PureWhite),
                        modifier = Modifier.testTag("seed_catalog_button")
                    ) {
                        Text("Load Starter Catalog")
                    }
                    OutlinedButton(
                        onClick = onOpenAdminDashboard,
                        border = BorderStroke(1.dp, PureWhite),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
                    ) {
                        Text("Admin Panel")
                    }
                }
            } else {
                Button(
                    onClick = onWhatsAppClick,
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = PureWhite)
                ) {
                    Text("Ask Shop on WhatsApp")
                }
            }
        }
    }
}
