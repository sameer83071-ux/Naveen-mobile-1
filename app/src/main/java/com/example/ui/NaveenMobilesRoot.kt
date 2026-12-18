package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.firebase.signOutUser
import com.example.data.model.Product
import com.example.data.model.ProductType
import com.example.data.repository.ShopRepository
import com.example.ui.components.NaveenBrandHeader
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SellPhoneScreen
import com.example.ui.screens.admin.AdminShellScreen
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.ShopViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.firestore.FirebaseFirestore

enum class CustomerTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    CATEGORIES("Categories", Icons.Filled.Category, Icons.Outlined.Category),
    SELL_PHONE("Sell Phone", Icons.Filled.Sell, Icons.Outlined.Sell),
    ORDERS("Orders", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun NaveenMobilesRoot(currentUserId: String) {
    val viewModel: ShopViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                ShopViewModel(ShopRepository(db), currentUserId)
            }
        }
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isAdminMode by viewModel.isAdminMode.collectAsStateWithLifecycle()
    val productsState by viewModel.productsState.collectAsStateWithLifecycle()
    val bannersState by viewModel.bannersState.collectAsStateWithLifecycle()
    val couponsState by viewModel.couponsState.collectAsStateWithLifecycle()
    val storeSettings by viewModel.storeSettings.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val buyNowItem by viewModel.buyNowItem.collectAsStateWithLifecycle()
    val ordersState by viewModel.userOrdersState.collectAsStateWithLifecycle()
    val usedRequestsState by viewModel.userUsedPhoneRequestsState.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    // Admin collected states
    val adminProductsState by viewModel.adminProductsState.collectAsStateWithLifecycle()
    val adminOrdersState by viewModel.adminOrdersState.collectAsStateWithLifecycle()
    val adminCustomersState by viewModel.adminCustomersState.collectAsStateWithLifecycle()
    val adminUsedRequestsState by viewModel.adminUsedPhoneRequestsState.collectAsStateWithLifecycle()
    val adminBannersState by viewModel.adminBannersState.collectAsStateWithLifecycle()
    val adminCouponsState by viewModel.adminCouponsState.collectAsStateWithLifecycle()
    val adminPaymentsState by viewModel.adminPaymentsState.collectAsStateWithLifecycle()
    val editingProduct by viewModel.editingProduct.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(CustomerTab.HOME) }
    var categoryInitialType by remember { mutableStateOf(ProductType.NEW_PHONE) }
    var categoryInitialBrand by remember { mutableStateOf<String?>(null) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var showCartCheckout by remember { mutableStateOf(false) }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val performLogout: () -> Unit = {
        viewModel.setAdminMode(false)
        signOutUser(credentialManager, scope)
    }

    val wishlistIds = userProfile?.wishlistProductIds.orEmpty()
    val allActiveProducts = (productsState as? UiState.Success)?.data.orEmpty()
    val coupons = (couponsState as? UiState.Success)?.data.orEmpty()
    val cartCount = cartItems.sumOf { it.quantity }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { outerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding)
        ) {
            when {
                isAdminMode && isAdmin -> {
                    AdminShellScreen(
                        productsState = adminProductsState,
                        ordersState = adminOrdersState,
                        customersState = adminCustomersState,
                        usedPhoneRequestsState = adminUsedRequestsState,
                        bannersState = adminBannersState,
                        couponsState = adminCouponsState,
                        paymentsState = adminPaymentsState,
                        storeSettings = storeSettings,
                        editingProduct = editingProduct,
                        isBusy = busy,
                        onStartEditProduct = viewModel::startEditingProduct,
                        onSaveProduct = viewModel::saveProduct,
                        onDeleteProduct = viewModel::deleteProduct,
                        onUpdateProductFlags = { prod, active, featured, best, newArr ->
                            viewModel.updateProductFlags(prod, active, featured, best, newArr)
                        },
                        onUpdateOrderStatus = viewModel::updateOrderStatusAdmin,
                        onUpdatePaymentStatus = viewModel::updatePaymentStatusAdmin,
                        onFetchPrivateImei = viewModel::fetchPrivateImei,
                        onReviewUsedPhoneRequest = viewModel::reviewUsedPhoneRequest,
                        onSaveBanner = viewModel::saveBanner,
                        onDeleteBanner = viewModel::deleteBanner,
                        onSaveCoupon = viewModel::saveCoupon,
                        onDeleteCoupon = viewModel::deleteCoupon,
                        onSaveStoreSettings = viewModel::saveStoreSettings,
                        onSeedCatalog = viewModel::seedStarterCatalog,
                        onSwitchToStorefront = { viewModel.setAdminMode(false) },
                        onLogout = performLogout,
                        onMessage = viewModel::showMessage
                    )
                }

                showCartCheckout -> {
                    CartCheckoutScreen(
                        cartItems = cartItems,
                        buyNowItem = buyNowItem,
                        coupons = coupons,
                        storeSettings = storeSettings,
                        userProfile = userProfile,
                        isBusy = busy,
                        onBack = { showCartCheckout = false },
                        onUpdateQty = viewModel::updateCartQty,
                        onRemoveItem = viewModel::removeFromCart,
                        onClearBuyNow = viewModel::clearBuyNow,
                        onPlaceOrder = { name, phone, addr, items, sub, disc, code, ship, total, method, ref, isBuyNow ->
                            viewModel.placeOrder(
                                customerName = name,
                                customerPhone = phone,
                                deliveryAddress = addr,
                                items = items,
                                subtotal = sub,
                                discountAmount = disc,
                                couponCode = code,
                                shippingCharge = ship,
                                totalAmount = total,
                                paymentMethod = method,
                                paymentRef = ref,
                                isBuyNow = isBuyNow,
                                onOrderPlaced = {
                                    showCartCheckout = false
                                    selectedProduct = null
                                    currentTab = CustomerTab.ORDERS
                                }
                            )
                        },
                        onMessage = viewModel::showMessage
                    )
                }

                selectedProduct != null -> {
                    val product = selectedProduct!!
                    ProductDetailScreen(
                        product = product,
                        isWishlisted = wishlistIds.contains(product.id),
                        storeSettings = storeSettings,
                        onBack = { selectedProduct = null },
                        onAddToCart = { viewModel.addToCart(product) },
                        onBuyNow = {
                            viewModel.setBuyNowProduct(product)
                            showCartCheckout = true
                        },
                        onToggleWishlist = { viewModel.toggleWishlist(product.id) }
                    )
                }

                else -> {
                    if (currentTab != CustomerTab.HOME) {
                        BackHandler { currentTab = CustomerTab.HOME }
                    }
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 840.dp
                        Scaffold(
                            topBar = {
                                NaveenBrandHeader(
                                    shopName = storeSettings.shopName,
                                    cartCount = cartCount,
                                    onCartClick = {
                                        viewModel.clearBuyNow()
                                        showCartCheckout = true
                                    },
                                    onProfileClick = { currentTab = CustomerTab.PROFILE },
                                    isAdmin = isAdmin,
                                    onAdminBadgeClick = { viewModel.setAdminMode(true) }
                                )
                            },
                            bottomBar = {
                                if (!useRail) {
                                    NavigationBar(
                                        containerColor = ObsidianBlack,
                                        contentColor = PureWhite,
                                        windowInsets = WindowInsets.navigationBars
                                    ) {
                                        CustomerTab.entries.forEach { tab ->
                                            val selected = currentTab == tab
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { currentTab = tab },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.label
                                                    )
                                                },
                                                label = { Text(tab.label, maxLines = 1) },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = PureWhite,
                                                    selectedTextColor = PureWhite,
                                                    indicatorColor = ElectricCobalt,
                                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                ),
                                                modifier = Modifier.testTag("bottom_tab_${tab.name}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { tabPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(tabPadding)
                            ) {
                                if (useRail) {
                                    NavigationRail(
                                        containerColor = ObsidianBlack,
                                        contentColor = PureWhite,
                                        modifier = Modifier.fillMaxHeight()
                                    ) {
                                        CustomerTab.entries.forEach { tab ->
                                            val selected = currentTab == tab
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { currentTab = tab },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.label
                                                    )
                                                },
                                                label = { Text(tab.label) }
                                            )
                                        }
                                    }
                                }

                                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                                    when (currentTab) {
                                        CustomerTab.HOME -> HomeScreen(
                                            productsState = productsState,
                                            bannersState = bannersState,
                                            storeSettings = storeSettings,
                                            wishlistIds = wishlistIds,
                                            isAdmin = isAdmin,
                                            onProductClick = { selectedProduct = it },
                                            onAddToCart = viewModel::addToCart,
                                            onToggleWishlist = viewModel::toggleWishlist,
                                            onOpenCategories = { type, brand ->
                                                categoryInitialType = type
                                                categoryInitialBrand = brand
                                                currentTab = CustomerTab.CATEGORIES
                                            },
                                            onOpenSellPhone = { currentTab = CustomerTab.SELL_PHONE },
                                            onSeedCatalog = viewModel::seedStarterCatalog,
                                            onOpenAdminDashboard = { viewModel.setAdminMode(true) }
                                        )
                                        CustomerTab.CATEGORIES -> CategoriesScreen(
                                            productsState = productsState,
                                            storeSettings = storeSettings,
                                            initialType = categoryInitialType,
                                            initialCategory = categoryInitialBrand,
                                            wishlistIds = wishlistIds,
                                            onProductClick = { selectedProduct = it },
                                            onAddToCart = viewModel::addToCart,
                                            onToggleWishlist = viewModel::toggleWishlist
                                        )
                                        CustomerTab.SELL_PHONE -> SellPhoneScreen(
                                            userProfile = userProfile,
                                            requestsState = usedRequestsState,
                                            isBusy = busy,
                                            onSubmitRequest = viewModel::submitUsedPhoneRequest,
                                            onMessage = viewModel::showMessage
                                        )
                                        CustomerTab.ORDERS -> OrdersScreen(
                                            ordersState = ordersState,
                                            storeSettings = storeSettings,
                                            onCancelOrder = viewModel::cancelOrder
                                        )
                                        CustomerTab.PROFILE -> ProfileScreen(
                                            userProfile = userProfile,
                                            allProducts = allActiveProducts,
                                            storeSettings = storeSettings,
                                            isAdmin = isAdmin,
                                            onSaveProfile = { name, phone, addrs ->
                                                viewModel.updateProfile(name, phone, addrs)
                                            },
                                            onProductClick = { selectedProduct = it },
                                            onOpenSellPhone = { currentTab = CustomerTab.SELL_PHONE },
                                            onOpenAdminDashboard = { viewModel.setAdminMode(true) },
                                            onSignOut = performLogout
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
