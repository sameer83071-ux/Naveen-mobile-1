package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.data.model.Product
import com.example.data.model.ProductType
import com.example.data.model.ShopCatalogConstants
import com.example.data.model.UserProfile
import com.example.ui.components.NaveenSearchBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.UiState
import com.example.util.ShopProductImage
import com.example.util.formatInr
import com.example.util.formatTimestamp

@Composable
fun AdminManageProductsScreen(
    productsState: UiState<List<Product>>,
    onAddClick: () -> Unit,
    onEditProduct: (Product) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateFlags: (Product, Boolean, Boolean, Boolean, Boolean) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf<ProductType?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Manage Inventory", style = MaterialTheme.typography.headlineSmall)
                Button(
                    onClick = onAddClick,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = PureWhite)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New")
                }
            }
        }
        item {
            NaveenSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search products by name, brand, or category..."
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = typeFilter == null,
                        onClick = { typeFilter = null },
                        label = { Text("All") }
                    )
                }
                items(ProductType.entries) { pt ->
                    FilterChip(
                        selected = typeFilter == pt,
                        onClick = { typeFilter = pt },
                        label = { Text(pt.label) }
                    )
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
            is UiState.Error -> item { Text(productsState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                val filtered = productsState.data.filter { p ->
                    val typeOk = typeFilter == null || p.parsedType == typeFilter
                    val q = searchQuery.trim()
                    val qOk = q.isEmpty() || p.name.contains(q, true) || p.brand.contains(q, true) || p.category.contains(q, true)
                    typeOk && qOk
                }
                if (filtered.isEmpty()) {
                    item { Text("No products found.", style = MaterialTheme.typography.bodyLarge) }
                } else {
                    items(filtered, key = { it.id }) { prod ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ShopProductImage(
                                        imageSource = prod.primaryImage,
                                        contentDescription = prod.name,
                                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(prod.name, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${prod.brand} • ${prod.category} • Stock: ${prod.stock}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = formatInr(prod.sellingPrice),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = ElectricCobalt
                                        )
                                    }
                                    IconButton(onClick = { onEditProduct(prod) }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "Edit product")
                                    }
                                    IconButton(onClick = { onDeleteProduct(prod.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete product", tint = CrimsonError)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (prod.active) "Active (Visible)" else "Hidden", style = MaterialTheme.typography.labelMedium)
                                    Switch(
                                        checked = prod.active,
                                        onCheckedChange = { nextActive ->
                                            onUpdateFlags(prod, nextActive, prod.featured, prod.bestSeller, prod.newArrival)
                                        }
                                    )
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        FilterChip(
                                            selected = prod.bestSeller,
                                            onClick = { onUpdateFlags(prod, prod.active, prod.featured, !prod.bestSeller, prod.newArrival) },
                                            label = { Text("Best Seller") }
                                        )
                                    }
                                    item {
                                        FilterChip(
                                            selected = prod.newArrival,
                                            onClick = { onUpdateFlags(prod, prod.active, prod.featured, prod.bestSeller, !prod.newArrival) },
                                            label = { Text("New Arrival") }
                                        )
                                    }
                                    item {
                                        FilterChip(
                                            selected = prod.featured,
                                            onClick = { onUpdateFlags(prod, prod.active, !prod.featured, prod.bestSeller, prod.newArrival) },
                                            label = { Text("Featured") }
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
fun AdminCategoriesScreen(products: List<Product>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Mobile Brands", style = MaterialTheme.typography.titleLarge)
        }
        items(ShopCatalogConstants.NEW_PHONE_BRANDS) { brand ->
            val count = products.count { it.brand.equals(brand, true) && it.parsedType != ProductType.ACCESSORY }
            CategoryCountRow(title = brand, count = count)
        }
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Accessory Categories", style = MaterialTheme.typography.titleLarge)
        }
        items(ShopCatalogConstants.ACCESSORY_CATEGORIES) { cat ->
            val count = products.count { it.category.equals(cat, true) && it.parsedType == ProductType.ACCESSORY }
            CategoryCountRow(title = cat, count = count)
        }
    }
}

@Composable
private fun CategoryCountRow(title: String, count: Int) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            StatusPill(
                label = "$count items",
                containerColor = if (count > 0) ElectricCobalt else ObsidianBlack
            )
        }
    }
}

@Composable
fun AdminOrdersScreen(
    ordersState: UiState<List<Order>>,
    onUpdateOrderStatus: (String, OrderStatus, PaymentStatus) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Order Management", style = MaterialTheme.typography.headlineSmall) }
        when (ordersState) {
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(ordersState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (ordersState.data.isEmpty()) {
                    item { Text("No orders received yet.") }
                } else {
                    items(ordersState.data, key = { it.id }) { order ->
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
                                    Text("Order #${order.id.take(8).uppercase()}", style = MaterialTheme.typography.titleMedium)
                                    StatusPill(
                                        label = order.parsedOrderStatus.label,
                                        containerColor = when (order.parsedOrderStatus) {
                                            OrderStatus.DELIVERED -> EmeraldSuccess
                                            OrderStatus.CANCELLED -> CrimsonError
                                            OrderStatus.PENDING -> AmberWarning
                                            else -> ElectricCobalt
                                        }
                                    )
                                }
                                Text("${order.customerName} • ${order.customerPhone}", style = MaterialTheme.typography.bodyMedium)
                                Text(order.deliveryAddress, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${order.items.sumOf { it.quantity }} item(s) • Total ${formatInr(order.totalAmount)} • ${order.parsedPaymentMethod.label} (${order.parsedPaymentStatus.label})",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(formatTimestamp(order.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                Text("Update Order Status", style = MaterialTheme.typography.labelMedium)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(OrderStatus.entries) { status ->
                                        FilterChip(
                                            selected = order.parsedOrderStatus == status,
                                            onClick = {
                                                val nextPay = if (status == OrderStatus.DELIVERED) PaymentStatus.VERIFIED else order.parsedPaymentStatus
                                                onUpdateOrderStatus(order.id, status, nextPay)
                                            },
                                            label = { Text(status.label) }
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
fun AdminCustomersScreen(customersState: UiState<List<UserProfile>>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("Registered Customers", style = MaterialTheme.typography.headlineSmall) }
        when (customersState) {
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(customersState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (customersState.data.isEmpty()) {
                    item { Text("No customers registered yet.") }
                } else {
                    items(customersState.data, key = { it.id }) { user ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(user.displayName, style = MaterialTheme.typography.titleMedium)
                                Text(user.email, style = MaterialTheme.typography.bodyMedium, color = ElectricCobalt)
                                if (user.phone.isNotBlank()) {
                                    Text("Phone: ${user.phone}", style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    text = "${user.savedAddresses.size} saved address(es) • ${user.wishlistProductIds.size} wishlist item(s)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
