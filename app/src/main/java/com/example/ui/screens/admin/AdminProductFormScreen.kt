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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Product
import com.example.data.model.ProductType
import com.example.data.model.ShopCatalogConstants
import com.example.ui.components.MultiPhotoPickerGrid
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.PureWhite

@Composable
fun AdminProductFormScreen(
    initialProduct: Product?,
    isBusy: Boolean,
    onSaveProduct: (Product) -> Unit,
    onCancel: () -> Unit,
    onMessage: (String) -> Unit
) {
    var name by remember(initialProduct) { mutableStateOf(initialProduct?.name.orEmpty()) }
    var productType by remember(initialProduct) { mutableStateOf(initialProduct?.parsedType ?: ProductType.NEW_PHONE) }
    var brand by remember(initialProduct) { mutableStateOf(initialProduct?.brand?.ifBlank { "Apple" } ?: "Apple") }
    var model by remember(initialProduct) { mutableStateOf(initialProduct?.model.orEmpty()) }
    var category by remember(initialProduct) {
        mutableStateOf(
            initialProduct?.category?.ifBlank {
                if (productType == ProductType.ACCESSORY) ShopCatalogConstants.ACCESSORY_CATEGORIES.first() else "Apple"
            } ?: "Apple"
        )
    }
    var ram by remember(initialProduct) { mutableStateOf(initialProduct?.ram.orEmpty()) }
    var storage by remember(initialProduct) { mutableStateOf(initialProduct?.storage.orEmpty()) }
    var colour by remember(initialProduct) { mutableStateOf(initialProduct?.colour.orEmpty()) }
    var battery by remember(initialProduct) { mutableStateOf(initialProduct?.battery.orEmpty()) }
    var display by remember(initialProduct) { mutableStateOf(initialProduct?.display.orEmpty()) }
    var processor by remember(initialProduct) { mutableStateOf(initialProduct?.processor.orEmpty()) }
    var condition by remember(initialProduct) { mutableStateOf(initialProduct?.condition?.ifBlank { "Brand New" } ?: "Brand New") }
    var batteryHealth by remember(initialProduct) { mutableStateOf(initialProduct?.batteryHealth.orEmpty()) }
    var warrantyInfo by remember(initialProduct) { mutableStateOf(initialProduct?.warrantyInfo.orEmpty()) }
    var purchasePrice by remember(initialProduct) { mutableStateOf(initialProduct?.purchasePrice?.takeIf { it > 0 }?.toString().orEmpty()) }
    var originalPrice by remember(initialProduct) { mutableStateOf(initialProduct?.originalPrice?.takeIf { it > 0 }?.toString().orEmpty()) }
    var sellingPrice by remember(initialProduct) { mutableStateOf(initialProduct?.sellingPrice?.takeIf { it > 0 }?.toString().orEmpty()) }
    var discountPercent by remember(initialProduct) { mutableStateOf(initialProduct?.discountPercent?.toString() ?: "0") }
    var stock by remember(initialProduct) { mutableStateOf(initialProduct?.stock?.toString() ?: "1") }
    var description by remember(initialProduct) { mutableStateOf(initialProduct?.description.orEmpty()) }
    var images by remember(initialProduct) { mutableStateOf(initialProduct?.images.orEmpty()) }
    var mainImageIndex by remember(initialProduct) { mutableIntStateOf(initialProduct?.mainImageIndex ?: 0) }
    var bestSeller by remember(initialProduct) { mutableStateOf(initialProduct?.bestSeller ?: false) }
    var newArrival by remember(initialProduct) { mutableStateOf(initialProduct?.newArrival ?: true) }
    var featured by remember(initialProduct) { mutableStateOf(initialProduct?.featured ?: false) }
    var active by remember(initialProduct) { mutableStateOf(initialProduct?.active ?: true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (initialProduct == null) "Add New Product" else "Edit Product: ${initialProduct.name}",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Product Type", style = MaterialTheme.typography.labelLarge)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ProductType.entries.forEachIndexed { idx, type ->
                            SegmentedButton(
                                selected = productType == type,
                                onClick = {
                                    productType = type
                                    if (type == ProductType.ACCESSORY) {
                                        category = ShopCatalogConstants.ACCESSORY_CATEGORIES.first()
                                        condition = "Brand New"
                                    } else if (type == ProductType.USED_PHONE) {
                                        category = brand
                                        condition = "Excellent"
                                    } else {
                                        category = brand
                                        condition = "Brand New"
                                    }
                                },
                                shape = SegmentedButtonDefaults.itemShape(idx, ProductType.entries.size)
                            ) {
                                Text(type.label, maxLines = 1)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Product Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_product_name_input")
                    )

                    if (productType != ProductType.ACCESSORY) {
                        Text("Brand *", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ShopCatalogConstants.NEW_PHONE_BRANDS) { b ->
                                FilterChip(
                                    selected = brand == b,
                                    onClick = {
                                        brand = b
                                        category = b
                                    },
                                    label = { Text(b) }
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = brand,
                            onValueChange = { brand = it },
                            label = { Text("Brand *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Accessory Category *", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ShopCatalogConstants.ACCESSORY_CATEGORIES) { cat ->
                                FilterChip(
                                    selected = category == cat,
                                    onClick = { category = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = model,
                            onValueChange = { model = it },
                            label = { Text("Model Code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = colour,
                            onValueChange = { colour = it },
                            label = { Text("Colour") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (productType != ProductType.ACCESSORY) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = ram,
                                onValueChange = { ram = it },
                                label = { Text("RAM (e.g. 8 GB)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = storage,
                                onValueChange = { storage = it },
                                label = { Text("Storage (e.g. 256 GB)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = battery,
                                onValueChange = { battery = it },
                                label = { Text("Battery (e.g. 5000 mAh)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = processor,
                                onValueChange = { processor = it },
                                label = { Text("Processor") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = display,
                            onValueChange = { display = it },
                            label = { Text("Display") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text("Condition", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ShopCatalogConstants.PHONE_CONDITIONS_ALL) { cond ->
                            FilterChip(
                                selected = condition == cond,
                                onClick = { condition = cond },
                                label = { Text(cond) }
                            )
                        }
                    }

                    if (productType == ProductType.USED_PHONE) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = batteryHealth,
                                onValueChange = { batteryHealth = it },
                                label = { Text("Battery Health") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = warrantyInfo,
                                onValueChange = { warrantyInfo = it },
                                label = { Text("Warranty Info") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = purchasePrice,
                            onValueChange = { purchasePrice = it.filter(Char::isDigit) },
                            label = { Text("Purchase ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = originalPrice,
                            onValueChange = { originalPrice = it.filter(Char::isDigit) },
                            label = { Text("MRP / Original ₹ *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = sellingPrice,
                            onValueChange = { sellingPrice = it.filter(Char::isDigit) },
                            label = { Text("Selling Price ₹ *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_selling_price_input")
                        )
                        OutlinedTextField(
                            value = discountPercent,
                            onValueChange = { discountPercent = it.filter(Char::isDigit).take(2) },
                            label = { Text("Discount %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.6f)
                        )
                        OutlinedTextField(
                            value = stock,
                            onValueChange = { stock = it.filter(Char::isDigit) },
                            label = { Text("Stock *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.6f)
                        )
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Product Description") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Product Photos (Camera / Gallery • Set Main Image)", style = MaterialTheme.typography.labelLarge)
                    MultiPhotoPickerGrid(
                        images = images,
                        mainImageIndex = mainImageIndex,
                        allowSetMain = true,
                        maxImages = 5,
                        onImagesChanged = { nextImgs, nextMain ->
                            images = nextImgs
                            mainImageIndex = nextMain
                        },
                        onStatusMessage = onMessage
                    )

                    AdminFlagToggle("Active in Customer Storefront", active) { active = it }
                    AdminFlagToggle("Mark as New Arrival", newArrival) { newArrival = it }
                    AdminFlagToggle("Mark as Best Seller", bestSeller) { bestSeller = it }
                    AdminFlagToggle("Mark as Featured Product", featured) { featured = it }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                val sell = sellingPrice.toLongOrNull() ?: 0L
                                val mrp = originalPrice.toLongOrNull() ?: sell
                                val purch = purchasePrice.toLongOrNull() ?: 0L
                                val stk = stock.toIntOrNull() ?: 0
                                val disc = discountPercent.toIntOrNull()
                                    ?: if (mrp > sell && mrp > 0) (((mrp - sell) * 100) / mrp).toInt() else 0

                                if (name.isBlank() || brand.isBlank() || sell <= 0L) {
                                    onMessage("Enter product name, brand, and valid selling price.")
                                    return@Button
                                }

                                val productToSave = Product(
                                    id = initialProduct?.id.orEmpty(),
                                    name = name,
                                    brand = brand,
                                    model = model,
                                    productType = productType.name,
                                    category = category.ifBlank { brand },
                                    ram = ram,
                                    storage = storage,
                                    colour = colour,
                                    battery = battery,
                                    display = display,
                                    processor = processor,
                                    condition = condition,
                                    batteryHealth = batteryHealth,
                                    warrantyInfo = warrantyInfo,
                                    purchasePrice = purch,
                                    originalPrice = maxOf(mrp, sell),
                                    sellingPrice = sell,
                                    discountPercent = disc.coerceIn(0, 99),
                                    stock = stk,
                                    description = description,
                                    images = images,
                                    mainImageIndex = mainImageIndex,
                                    featured = featured,
                                    bestSeller = bestSeller,
                                    newArrival = newArrival,
                                    active = active,
                                    createdAt = initialProduct?.createdAt
                                )
                                onSaveProduct(productToSave)
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = PureWhite),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(50.dp)
                                .testTag("admin_save_product_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PureWhite, strokeWidth = 2.dp)
                            } else {
                                Text("SAVE PRODUCT")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminFlagToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
