package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ShopCatalogConstants
import com.example.data.model.TradeInStatus
import com.example.data.model.UsedPhoneRequest
import com.example.data.model.UserProfile
import com.example.ui.components.MultiPhotoPickerGrid
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.UiState
import com.example.util.formatInr
import com.example.util.formatTimestamp

@Composable
fun SellPhoneScreen(
    userProfile: UserProfile?,
    requestsState: UiState<List<UsedPhoneRequest>>,
    isBusy: Boolean,
    onSubmitRequest: (
        customerName: String,
        mobileNumber: String,
        brand: String,
        model: String,
        ram: String,
        storage: String,
        colour: String,
        phoneCondition: String,
        screenCondition: String,
        batteryCondition: String,
        expectedPrice: Long,
        images: List<String>,
        imeiNumber: String,
        onSubmitted: () -> Unit
    ) -> Unit,
    onMessage: (String) -> Unit
) {
    var selectedSegment by remember { mutableIntStateOf(0) } // 0 = Form, 1 = My Requests
    var customerName by remember(userProfile) { mutableStateOf(userProfile?.displayName.orEmpty()) }
    var mobileNumber by remember(userProfile) { mutableStateOf(userProfile?.phone.orEmpty()) }
    var brand by remember { mutableStateOf("Apple") }
    var model by remember { mutableStateOf("") }
    var ram by remember { mutableStateOf("8 GB") }
    var storage by remember { mutableStateOf("128 GB") }
    var colour by remember { mutableStateOf("") }
    var phoneCondition by remember { mutableStateOf("Excellent") }
    var screenCondition by remember { mutableStateOf("Scratchless") }
    var batteryCondition by remember { mutableStateOf("85% - 94%") }
    var expectedPrice by remember { mutableStateOf("") }
    var imeiNumber by remember { mutableStateOf("") }
    var images by remember { mutableStateOf<List<String>>(emptyList()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Sell Your Old Phone", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Get a verified buyback quote from Naveen Mobiles. Your IMEI stays strictly private for admin verification.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedSegment == 0,
                        onClick = { selectedSegment = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("Submit Phone") }
                    SegmentedButton(
                        selected = selectedSegment == 1,
                        onClick = { selectedSegment = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("sell_history_tab")
                    ) { Text("My Requests") }
                }
            }
        }

        if (selectedSegment == 0) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text("Customer Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("sell_name_input")
                        )
                        OutlinedTextField(
                            value = mobileNumber,
                            onValueChange = { mobileNumber = it },
                            label = { Text("Mobile Number *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("sell_phone_input")
                        )

                        Text("Phone Brand *", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ShopCatalogConstants.NEW_PHONE_BRANDS) { b ->
                                FilterChip(
                                    selected = brand == b,
                                    onClick = { brand = b },
                                    label = { Text(b) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = model,
                            onValueChange = { model = it },
                            label = { Text("Phone Model * (e.g., iPhone 14 Pro)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("sell_model_input")
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = ram,
                                onValueChange = { ram = it },
                                label = { Text("RAM") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = storage,
                                onValueChange = { storage = it },
                                label = { Text("Storage") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = colour,
                                onValueChange = { colour = it },
                                label = { Text("Colour") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = expectedPrice,
                                onValueChange = { expectedPrice = it.filter(Char::isDigit) },
                                label = { Text("Expected Price (₹) *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("sell_price_input")
                            )
                        }

                        Text("Phone Condition", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ShopCatalogConstants.USED_PHONE_CONDITIONS) { cond ->
                                FilterChip(
                                    selected = phoneCondition == cond,
                                    onClick = { phoneCondition = cond },
                                    label = { Text(cond) }
                                )
                            }
                        }

                        Text("Screen Condition", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ShopCatalogConstants.SCREEN_CONDITIONS) { sc ->
                                FilterChip(
                                    selected = screenCondition == sc,
                                    onClick = { screenCondition = sc },
                                    label = { Text(sc) }
                                )
                            }
                        }

                        Text("Battery Condition", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ShopCatalogConstants.BATTERY_CONDITIONS) { bat ->
                                FilterChip(
                                    selected = batteryCondition == bat,
                                    onClick = { batteryCondition = bat },
                                    label = { Text(bat) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = imeiNumber,
                            onValueChange = { imeiNumber = it.filter(Char::isLetterOrDigit).take(20) },
                            label = { Text("IMEI Number * (15 digits - Private)") },
                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = ElectricCobalt) },
                            supportingText = {
                                Text("Strictly encrypted & visible only to authorized Naveen Mobiles admins.")
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("sell_imei_input")
                        )

                        Text("Upload Phone Photos (Camera or Gallery)", style = MaterialTheme.typography.labelLarge)
                        MultiPhotoPickerGrid(
                            images = images,
                            maxImages = 4,
                            onImagesChanged = { list, _ -> images = list },
                            onStatusMessage = onMessage
                        )

                        Button(
                            onClick = {
                                val priceVal = expectedPrice.toLongOrNull() ?: 0L
                                if (customerName.isBlank() || mobileNumber.length < 7 || model.isBlank() || priceVal <= 0 || imeiNumber.length < 10) {
                                    onMessage("Please fill all required fields and a valid 15-digit IMEI.")
                                    return@Button
                                }
                                onSubmitRequest(
                                    customerName,
                                    mobileNumber,
                                    brand,
                                    model,
                                    ram,
                                    storage,
                                    colour,
                                    phoneCondition,
                                    screenCondition,
                                    batteryCondition,
                                    priceVal,
                                    images,
                                    imeiNumber
                                ) {
                                    model = ""
                                    colour = ""
                                    expectedPrice = ""
                                    imeiNumber = ""
                                    images = emptyList()
                                    selectedSegment = 1
                                }
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = PureWhite),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("sell_submit_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PureWhite, strokeWidth = 2.dp)
                            } else {
                                Text("Submit Phone for Quote", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        } else {
            when (requestsState) {
                is UiState.Loading -> {
                    item {
                        CircularProgressIndicator(modifier = Modifier.padding(24.dp))
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(requestsState.message, color = MaterialTheme.colorScheme.error)
                    }
                }
                is UiState.Success -> {
                    val list = requestsState.data
                    if (list.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "You haven't submitted any phones for sale yet.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    } else {
                        items(list, key = { it.id }) { req ->
                            TradeInStatusCard(req)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TradeInStatusCard(req: UsedPhoneRequest) {
    val badgeColor = when (req.parsedStatus) {
        TradeInStatus.PENDING -> AmberWarning
        TradeInStatus.APPROVED -> EmeraldSuccess
        TradeInStatus.REJECTED -> CrimsonError
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${req.brand} ${req.model}", style = MaterialTheme.typography.titleMedium)
                StatusPill(label = req.parsedStatus.label, containerColor = badgeColor)
            }
            Text(
                text = "${req.ram} / ${req.storage} • ${req.phoneCondition} • Screen: ${req.screenCondition} • Battery: ${req.batteryCondition}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Expected: ${formatInr(req.expectedPrice)}", style = MaterialTheme.typography.labelLarge)
                if (req.offerPrice > 0L) {
                    Text(
                        text = "Final Offer: ${formatInr(req.offerPrice)}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldSuccess
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = ElectricCobalt, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "IMEI verified privately (hidden from public view)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (req.customerNotified && req.parsedStatus != TradeInStatus.PENDING) {
                Surface(
                    color = if (req.parsedStatus == TradeInStatus.APPROVED) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.NotificationsActive,
                            contentDescription = null,
                            tint = ObsidianBlack,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = req.adminNotes.ifBlank {
                                if (req.parsedStatus == TradeInStatus.APPROVED) {
                                    "Admin approved your device with an offer of ${formatInr(req.offerPrice)}."
                                } else {
                                    "Admin reviewed and declined this request."
                                }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ObsidianBlack
                        )
                    }
                }
            }
            Text(
                text = "Submitted: ${formatTimestamp(req.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
