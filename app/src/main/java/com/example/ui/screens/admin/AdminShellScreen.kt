package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Banner
import com.example.data.model.Coupon
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentStatus
import com.example.data.model.Product
import com.example.data.model.StoreSettings
import com.example.data.model.TradeInStatus
import com.example.data.model.UsedPhoneRequest
import com.example.data.model.UserProfile
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.AdminDashboardStats
import com.example.ui.viewmodel.UiState
import com.example.util.formatInr
import kotlinx.coroutines.launch

enum class AdminNavItem(val label: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Outlined.Dashboard),
    ADD_PRODUCT("Add Product", Icons.Outlined.AddBox),
    MANAGE_PRODUCTS("Manage Products", Icons.Outlined.Inventory2),
    CATEGORIES("Categories", Icons.Outlined.Category),
    ORDERS("Orders", Icons.Outlined.ReceiptLong),
    CUSTOMERS("Customers", Icons.Outlined.Group),
    USED_PHONES("Used Phone Requests", Icons.Outlined.PhoneAndroid),
    BANNERS_OFFERS("Banners and Offers", Icons.Outlined.Campaign),
    PAYMENTS("Payments", Icons.Outlined.Payments),
    SETTINGS("Settings", Icons.Outlined.Settings),
    LOGOUT("Logout", Icons.AutoMirrored.Outlined.ExitToApp)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminShellScreen(
    productsState: UiState<List<Product>>,
    ordersState: UiState<List<Order>>,
    customersState: UiState<List<UserProfile>>,
    usedPhoneRequestsState: UiState<List<UsedPhoneRequest>>,
    bannersState: UiState<List<Banner>>,
    couponsState: UiState<List<Coupon>>,
    paymentsState: UiState<List<PaymentRecord>>,
    storeSettings: StoreSettings,
    editingProduct: Product?,
    isBusy: Boolean,
    onStartEditProduct: (Product?) -> Unit,
    onSaveProduct: (Product, () -> Unit) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateProductFlags: (Product, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus, PaymentStatus) -> Unit,
    onUpdatePaymentStatus: (String, PaymentStatus) -> Unit,
    onFetchPrivateImei: (String, (String) -> Unit) -> Unit,
    onReviewUsedPhoneRequest: (String, TradeInStatus, Long, String, () -> Unit) -> Unit,
    onSaveBanner: (Banner, () -> Unit) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveCoupon: (Coupon, () -> Unit) -> Unit,
    onDeleteCoupon: (String) -> Unit,
    onSaveStoreSettings: (StoreSettings) -> Unit,
    onSeedCatalog: () -> Unit,
    onSwitchToStorefront: () -> Unit,
    onLogout: () -> Unit,
    onMessage: (String) -> Unit
) {
    BackHandler { onSwitchToStorefront() }
    var currentSection by remember { mutableStateOf(AdminNavItem.DASHBOARD) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val products = (productsState as? UiState.Success)?.data.orEmpty()
    val orders = (ordersState as? UiState.Success)?.data.orEmpty()
    val customers = (customersState as? UiState.Success)?.data.orEmpty()
    val usedRequests = (usedPhoneRequestsState as? UiState.Success)?.data.orEmpty()

    val stats = remember(products, orders, customers, usedRequests) {
        AdminDashboardStats(
            totalProducts = products.size,
            totalOrders = orders.size,
            totalCustomers = customers.size,
            totalSales = orders.filter { it.parsedOrderStatus != OrderStatus.CANCELLED }.sumOf { it.totalAmount },
            pendingOrders = orders.count { it.parsedOrderStatus == OrderStatus.PENDING },
            pendingUsedPhoneRequests = usedRequests.count { it.parsedStatus == TradeInStatus.PENDING },
            lowStockProducts = products.count { it.stock <= 3 }
        )
    }

    val onSelectNav: (AdminNavItem) -> Unit = { item ->
        scope.launch { drawerState.close() }
        when (item) {
            AdminNavItem.LOGOUT -> onLogout()
            AdminNavItem.ADD_PRODUCT -> {
                onStartEditProduct(null)
                currentSection = AdminNavItem.ADD_PRODUCT
            }
            else -> currentSection = item
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        val mainContent: @Composable () -> Unit = {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text(currentSection.label, style = MaterialTheme.typography.titleLarge)
                                Text("Naveen Mobiles Admin", style = MaterialTheme.typography.labelSmall, color = Color(0xFF93C5FD))
                            }
                        },
                        navigationIcon = {
                            if (!isExpanded) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("admin_menu_button")
                                ) {
                                    Icon(Icons.Outlined.Menu, contentDescription = "Open admin menu", tint = PureWhite)
                                }
                            }
                        },
                        actions = {
                            OutlinedButton(
                                onClick = onSwitchToStorefront,
                                border = BorderStroke(1.dp, Color(0xFF60A5FA)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .height(38.dp)
                                    .testTag("admin_to_storefront_button")
                            ) {
                                Icon(Icons.Outlined.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Customer App", style = MaterialTheme.typography.labelMedium)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = ObsidianBlack,
                            titleContentColor = PureWhite
                        )
                    )
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    when (currentSection) {
                        AdminNavItem.DASHBOARD -> AdminDashboardOverview(
                            stats = stats,
                            onSeedCatalog = onSeedCatalog,
                            onNavigate = { onSelectNav(it) }
                        )
                        AdminNavItem.ADD_PRODUCT -> AdminProductFormScreen(
                            initialProduct = editingProduct,
                            isBusy = isBusy,
                            onSaveProduct = { prod ->
                                onSaveProduct(prod) {
                                    currentSection = AdminNavItem.MANAGE_PRODUCTS
                                }
                            },
                            onCancel = {
                                onStartEditProduct(null)
                                currentSection = AdminNavItem.MANAGE_PRODUCTS
                            },
                            onMessage = onMessage
                        )
                        AdminNavItem.MANAGE_PRODUCTS -> AdminManageProductsScreen(
                            productsState = productsState,
                            onAddClick = { onSelectNav(AdminNavItem.ADD_PRODUCT) },
                            onEditProduct = { prod ->
                                onStartEditProduct(prod)
                                currentSection = AdminNavItem.ADD_PRODUCT
                            },
                            onDeleteProduct = onDeleteProduct,
                            onUpdateFlags = onUpdateProductFlags
                        )
                        AdminNavItem.CATEGORIES -> AdminCategoriesScreen(products = products)
                        AdminNavItem.ORDERS -> AdminOrdersScreen(
                            ordersState = ordersState,
                            onUpdateOrderStatus = onUpdateOrderStatus
                        )
                        AdminNavItem.CUSTOMERS -> AdminCustomersScreen(customersState = customersState)
                        AdminNavItem.USED_PHONES -> AdminUsedPhoneRequestsScreen(
                            requestsState = usedPhoneRequestsState,
                            onFetchImei = onFetchPrivateImei,
                            onReviewRequest = onReviewUsedPhoneRequest,
                            onMessage = onMessage
                        )
                        AdminNavItem.BANNERS_OFFERS -> AdminBannersCouponsScreen(
                            bannersState = bannersState,
                            couponsState = couponsState,
                            onSaveBanner = onSaveBanner,
                            onDeleteBanner = onDeleteBanner,
                            onSaveCoupon = onSaveCoupon,
                            onDeleteCoupon = onDeleteCoupon,
                            onMessage = onMessage
                        )
                        AdminNavItem.PAYMENTS -> AdminPaymentsScreen(
                            paymentsState = paymentsState,
                            onUpdatePaymentStatus = onUpdatePaymentStatus
                        )
                        AdminNavItem.SETTINGS -> AdminSettingsScreen(
                            settings = storeSettings,
                            isBusy = isBusy,
                            onSaveSettings = onSaveStoreSettings
                        )
                        AdminNavItem.LOGOUT -> {}
                    }
                }
            }
        }

        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = ObsidianBlack,
                    contentColor = PureWhite,
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight()
                ) {
                    AdminSidebarContent(
                        selected = currentSection,
                        onSelect = onSelectNav
                    )
                }
                BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    mainContent()
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = ObsidianBlack,
                        drawerContentColor = PureWhite
                    ) {
                        AdminSidebarContent(
                            selected = currentSection,
                            onSelect = onSelectNav
                        )
                    }
                },
                content = mainContent
            )
        }
    }
}

@Composable
private fun AdminSidebarContent(
    selected: AdminNavItem,
    onSelect: (AdminNavItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Text(
            text = "NAVEEN MOBILES",
            style = MaterialTheme.typography.titleLarge,
            color = PureWhite,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
        Text(
            text = "Admin Console",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF93C5FD),
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = Color(0xFF1E293B))
        Spacer(modifier = Modifier.height(8.dp))

        AdminNavItem.entries.forEach { item ->
            val isSelected = selected == item && item != AdminNavItem.LOGOUT
            NavigationDrawerItem(
                label = { Text(item.label, style = MaterialTheme.typography.labelLarge) },
                icon = { Icon(item.icon, contentDescription = null) },
                selected = isSelected,
                onClick = { onSelect(item) },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = ElectricCobalt,
                    selectedIconColor = PureWhite,
                    selectedTextColor = PureWhite,
                    unselectedContainerColor = Color.Transparent,
                    unselectedIconColor = Color(0xFF94A3B8),
                    unselectedTextColor = Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .testTag("admin_nav_${item.name}")
            )
        }
    }
}

@Composable
private fun AdminDashboardOverview(
    stats: AdminDashboardStats,
    onSeedCatalog: () -> Unit,
    onNavigate: (AdminNavItem) -> Unit
) {
    val kpis = listOf(
        Triple("Total Products", stats.totalProducts.toString(), ElectricCobalt),
        Triple("Total Orders", stats.totalOrders.toString(), ObsidianBlack),
        Triple("Total Customers", stats.totalCustomers.toString(), ElectricCobalt),
        Triple("Total Sales", formatInr(stats.totalSales), EmeraldSuccess),
        Triple("Pending Orders", stats.pendingOrders.toString(), AmberWarning),
        Triple("Pending Used Phones", stats.pendingUsedPhoneRequests.toString(), AmberWarning),
        Triple("Low Stock Products", stats.lowStockProducts.toString(), CrimsonError)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Store Performance Overview", style = MaterialTheme.typography.headlineSmall)
        }

        item {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(155.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(410.dp)
            ) {
                items(kpis) { (label, value, color) ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = value,
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = color
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Quick Actions", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onNavigate(AdminNavItem.ADD_PRODUCT) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = PureWhite),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Add Product")
                        }
                        OutlinedButton(
                            onClick = { onNavigate(AdminNavItem.ORDERS) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("View Orders")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onNavigate(AdminNavItem.USED_PHONES) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Used Requests")
                        }
                        OutlinedButton(
                            onClick = onSeedCatalog,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Seed Catalog")
                        }
                    }
                }
            }
        }
    }
}
