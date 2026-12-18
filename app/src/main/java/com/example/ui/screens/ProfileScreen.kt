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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Product
import com.example.data.model.StoreSettings
import com.example.data.model.UserProfile
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WhatsAppGreen
import com.example.util.ExternalIntents
import com.example.util.formatInr

@Composable
fun ProfileScreen(
    userProfile: UserProfile?,
    allProducts: List<Product>,
    storeSettings: StoreSettings,
    isAdmin: Boolean,
    onSaveProfile: (String, String, List<String>) -> Unit,
    onProductClick: (Product) -> Unit,
    onOpenSellPhone: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var nameInput by remember(userProfile) { mutableStateOf(userProfile?.displayName.orEmpty()) }
    var phoneInput by remember(userProfile) { mutableStateOf(userProfile?.phone.orEmpty()) }
    var newAddressInput by remember { mutableStateOf("") }
    var addresses by remember(userProfile) { mutableStateOf(userProfile?.savedAddresses.orEmpty()) }
    var policyDialogTitle by remember { mutableStateOf<String?>(null) }
    var policyDialogBody by remember { mutableStateOf("") }

    val wishlistProducts = remember(userProfile, allProducts) {
        val ids = userProfile?.wishlistProductIds.orEmpty().toSet()
        allProducts.filter { ids.contains(it.id) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Account Banner
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianBlack,
                contentColor = PureWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ElectricCobalt,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = (userProfile?.displayName?.firstOrNull() ?: 'N').uppercase(),
                                style = MaterialTheme.typography.headlineSmall,
                                color = PureWhite
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(userProfile?.displayName ?: "Customer", style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        Text(userProfile?.email.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = Color(0xFF93C5FD))
                        if (isAdmin) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Authorized Shop Admin", style = MaterialTheme.typography.labelSmall, color = Color(0xFF38BDF8))
                        }
                    }
                }
            }
        }

        // Admin Portal Entry (Role-Based)
        if (isAdmin) {
            item {
                Button(
                    onClick = onOpenAdminDashboard,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = PureWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("open_admin_dashboard_button")
                ) {
                    Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Admin Dashboard", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        // Editable Details & Saved Addresses
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Account & Saved Addresses", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Mobile Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    addresses.forEachIndexed { idx, addr ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(addr, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            IconButton(onClick = { addresses = addresses.filterIndexed { i, _ -> i != idx } }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove address")
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newAddressInput,
                            onValueChange = { newAddressInput = it },
                            label = { Text("Add Delivery Address") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                if (newAddressInput.isNotBlank()) {
                                    addresses = (addresses + newAddressInput.trim()).take(10)
                                    newAddressInput = ""
                                }
                            },
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("Add")
                        }
                    }
                    Button(
                        onClick = { onSaveProfile(nameInput, phoneInput, addresses) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Save Account Details")
                    }
                }
            }
        }

        // Wishlist Section
        item {
            Text("Wishlist (${wishlistProducts.size})", style = MaterialTheme.typography.titleLarge)
        }
        if (wishlistProducts.isEmpty()) {
            item {
                Text(
                    text = "Tap the heart icon on any product to save it to your wishlist.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(wishlistProducts, key = { it.id }) { prod ->
                Surface(
                    onClick = { onProductClick(prod) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Favorite, contentDescription = null, tint = Color(0xFFF43F5E))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(prod.name, style = MaterialTheme.typography.titleSmall)
                                Text(prod.brand, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(formatInr(prod.sellingPrice), style = MaterialTheme.typography.titleSmall, color = ElectricCobalt)
                    }
                }
            }
        }

        // Shortcuts, Shop Info, Terms, Logout
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenSellPhone,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Sell, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sell Phone Request History")
                    }
                    OutlinedButton(
                        onClick = {
                            ExternalIntents.openWhatsApp(
                                context,
                                storeSettings.whatsappNumber,
                                "Hi ${storeSettings.shopName}, I need help with my account."
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Contact Shop on WhatsApp (${storeSettings.contactNumber})")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                policyDialogTitle = "Terms & Conditions"
                                policyDialogBody = storeSettings.termsText
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Outlined.Policy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Terms")
                        }
                        OutlinedButton(
                            onClick = {
                                policyDialogTitle = "Privacy Policy"
                                policyDialogBody = storeSettings.privacyText
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Outlined.Policy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Privacy")
                        }
                    }
                    Button(
                        onClick = onSignOut,
                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianBlack, contentColor = PureWhite),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("profile_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Logout")
                    }
                }
            }
        }
    }

    if (policyDialogTitle != null) {
        AlertDialog(
            onDismissRequest = { policyDialogTitle = null },
            title = { Text(policyDialogTitle ?: "") },
            text = { Text(policyDialogBody) },
            confirmButton = {
                TextButton(onClick = { policyDialogTitle = null }) { Text("Close") }
            }
        )
    }
}
