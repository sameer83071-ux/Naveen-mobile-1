package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.Product
import com.example.data.model.ProductType
import com.example.data.model.StoreSettings
import com.example.ui.components.StatusPill
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WhatsAppGreen
import com.example.util.ExternalIntents
import com.example.util.ShopProductImage
import com.example.util.formatInr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    isWishlisted: Boolean,
    storeSettings: StoreSettings,
    onBack: () -> Unit,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit,
    onToggleWishlist: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val gallery = product.images.ifEmpty { listOf(product.primaryImage) }
    val pagerState = rememberPagerState(initialPage = product.mainImageIndex.coerceIn(0, (gallery.size - 1).coerceAtLeast(0))) {
        gallery.size
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(product.brand, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleWishlist, modifier = Modifier.testTag("detail_wishlist_button")) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isWishlisted) Color(0xFFF43F5E) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = {
                            ExternalIntents.openWhatsApp(
                                context,
                                storeSettings.whatsappNumber,
                                "Hi ${storeSettings.shopName}, I have a question about ${product.brand} ${product.name} (${formatInr(product.sellingPrice)})."
                            )
                        },
                        modifier = Modifier.testTag("detail_whatsapp_button")
                    ) {
                        Icon(Icons.Outlined.Chat, contentDescription = "Ask on WhatsApp", tint = WhatsAppGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onAddToCart,
                        enabled = product.stock > 0,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("detail_add_to_cart_button")
                    ) {
                        Icon(Icons.Outlined.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Cart")
                    }
                    Button(
                        onClick = onBuyNow,
                        enabled = product.stock > 0,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = PureWhite),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("detail_buy_now_button")
                    ) {
                        Text(if (product.stock > 0) "Buy Now" else "Out of Stock")
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                        ShopProductImage(
                            imageSource = gallery[page],
                            contentDescription = "${product.name} image ${page + 1}",
                            fallbackKey = when (product.parsedType) {
                                ProductType.USED_PHONE -> "res:banner_exchange"
                                ProductType.ACCESSORY -> "res:banner_accessories"
                                ProductType.NEW_PHONE -> "res:phone_showcase"
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    if (gallery.size > 1) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            repeat(gallery.size) { index ->
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (pagerState.currentPage == index) ElectricCobalt
                                            else PureWhite.copy(alpha = 0.55f)
                                        )
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(label = product.parsedType.label, containerColor = ObsidianBlack)
                        if (product.condition.isNotBlank()) {
                            StatusPill(label = product.condition, containerColor = ElectricCobalt)
                        }
                        if (product.discountPercent > 0) {
                            StatusPill(label = "${product.discountPercent}% OFF", containerColor = EmeraldSuccess)
                        }
                    }

                    Text(product.name, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "${product.brand}${if (product.model.isNotBlank()) " • Model ${product.model}" else ""}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = formatInr(product.sellingPrice),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (product.originalPrice > product.sellingPrice) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = formatInr(product.originalPrice),
                                style = MaterialTheme.typography.titleMedium.copy(textDecoration = TextDecoration.LineThrough),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = if (product.stock > 0) "Available Stock: ${product.stock} units" else "Currently Out of Stock",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (product.stock > 0) EmeraldSuccess else MaterialTheme.colorScheme.error
                    )
                }
            }

            // Specifications Table
            item {
                val specPairs = listOfNotNull(
                    product.ram.takeIf { it.isNotBlank() }?.let { "RAM" to it },
                    product.storage.takeIf { it.isNotBlank() }?.let { "Internal Storage" to it },
                    product.colour.takeIf { it.isNotBlank() }?.let { "Colour" to it },
                    product.display.takeIf { it.isNotBlank() }?.let { "Display" to it },
                    product.processor.takeIf { it.isNotBlank() }?.let { "Processor" to it },
                    product.battery.takeIf { it.isNotBlank() }?.let { "Battery" to it },
                    product.batteryHealth.takeIf { it.isNotBlank() }?.let { "Battery Health" to it },
                    product.warrantyInfo.takeIf { it.isNotBlank() }?.let { "Warranty" to it }
                )
                if (specPairs.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Key Specifications", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(10.dp))
                            specPairs.forEachIndexed { idx, (k, v) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(k, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(v, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                }
                                if (idx < specPairs.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
            }

            if (product.description.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Product Description", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = product.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
