package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.friendlyMessage
import com.example.data.model.Banner
import com.example.data.model.CartItem
import com.example.data.model.Coupon
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentStatus
import com.example.data.model.Product
import com.example.data.model.StoreSettings
import com.example.data.model.TradeInStatus
import com.example.data.model.UsedPhoneRequest
import com.example.data.model.UserProfile
import com.example.data.repository.ShopRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class AdminDashboardStats(
    val totalProducts: Int = 0,
    val totalOrders: Int = 0,
    val totalCustomers: Int = 0,
    val totalSales: Long = 0L,
    val pendingOrders: Int = 0,
    val pendingUsedPhoneRequests: Int = 0,
    val lowStockProducts: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class ShopViewModel(
    private val repository: ShopRepository,
    val currentUserId: String
) : ViewModel() {

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _buyNowItem = MutableStateFlow<CartItem?>(null)
    val buyNowItem: StateFlow<CartItem?> = _buyNowItem.asStateFlow()

    private val _isAdminMode = MutableStateFlow(false)
    val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

    private val _editingProduct = MutableStateFlow<Product?>(null)
    val editingProduct: StateFlow<Product?> = _editingProduct.asStateFlow()

    init {
        Firebase.auth.currentUser?.let { user ->
            if (user.uid == currentUserId) {
                viewModelScope.launch {
                    repository.ensureUserProfile(user)
                }
            }
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.friendlyMessage("Failed to load $label")))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val isAdmin: StateFlow<Boolean> = repository.observeIsAdmin(currentUserId)
        .catch { error ->
            if (error is CancellationException) throw error
            emit(false)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), false)

    val productsState: StateFlow<UiState<List<Product>>> =
        repository.observeActiveProducts(currentUserId).toUiState("products")

    val bannersState: StateFlow<UiState<List<Banner>>> =
        repository.observeActiveBanners(currentUserId).toUiState("banners")

    val couponsState: StateFlow<UiState<List<Coupon>>> =
        repository.observeActiveCoupons(currentUserId).toUiState("coupons")

    val storeSettings: StateFlow<StoreSettings> =
        repository.observeStoreSettings(currentUserId)
            .catch { error ->
                if (error is CancellationException) throw error
                emit(StoreSettings())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), StoreSettings())

    val userProfile: StateFlow<UserProfile?> =
        repository.observeUserProfile(currentUserId)
            .catch { error ->
                if (error is CancellationException) throw error
                emit(null)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val cartItems: StateFlow<List<CartItem>> =
        repository.observeCart(currentUserId)
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val userOrdersState: StateFlow<UiState<List<Order>>> =
        repository.observeUserOrders(currentUserId).toUiState("orders")

    val userUsedPhoneRequestsState: StateFlow<UiState<List<UsedPhoneRequest>>> =
        repository.observeUserUsedPhoneRequests(currentUserId).toUiState("trade-in requests")

    // --- ADMIN STREAMS (ONLY ATTACHED WHEN isAdmin == true) ---
    val adminProductsState: StateFlow<UiState<List<Product>>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllProducts(currentUserId) else flowOf(emptyList())
        }
        .toUiState("admin products")

    val adminOrdersState: StateFlow<UiState<List<Order>>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllOrders(currentUserId) else flowOf(emptyList())
        }
        .toUiState("admin orders")

    val adminCustomersState: StateFlow<UiState<List<UserProfile>>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllUsers(currentUserId) else flowOf(emptyList())
        }
        .toUiState("customers")

    val adminPaymentsState: StateFlow<UiState<List<PaymentRecord>>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllPayments(currentUserId) else flowOf(emptyList())
        }
        .toUiState("payments")

    val adminUsedPhoneRequestsState: StateFlow<UiState<List<UsedPhoneRequest>>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllUsedPhoneRequests(currentUserId) else flowOf(emptyList())
        }
        .toUiState("used phone requests")

    val adminBannersState: StateFlow<UiState<List<Banner>>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllBanners(currentUserId) else flowOf(emptyList())
        }
        .toUiState("admin banners")

    val adminCouponsState: StateFlow<UiState<List<Coupon>>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllCoupons(currentUserId) else flowOf(emptyList())
        }
        .toUiState("admin coupons")

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun setAdminMode(enabled: Boolean) {
        _isAdminMode.value = enabled && isAdmin.value
    }

    fun startEditingProduct(product: Product?) {
        _editingProduct.value = product
    }

    fun setBuyNowProduct(product: Product) {
        _buyNowItem.value = CartItem(
            id = "",
            productId = product.id,
            productName = product.name,
            brand = product.brand,
            productType = product.productType,
            imageUrl = product.primaryImage,
            unitPrice = product.sellingPrice,
            quantity = 1
        )
    }

    fun clearBuyNow() {
        _buyNowItem.value = null
    }

    // --- CUSTOMER ACTIONS ---
    fun addToCart(product: Product) {
        runAction("Added ${product.name} to cart") {
            repository.addToCart(product, 1)
        }
    }

    fun updateCartQty(cartItemId: String, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItemId, quantity)
                .onFailure { _toastMessage.value = it.friendlyMessage("Could not update cart") }
        }
    }

    fun removeFromCart(cartItemId: String) {
        viewModelScope.launch {
            repository.removeFromCart(cartItemId)
                .onSuccess { _toastMessage.value = "Removed from cart" }
                .onFailure { _toastMessage.value = it.friendlyMessage("Could not remove item") }
        }
    }

    fun toggleWishlist(productId: String) {
        val current = userProfile.value?.wishlistProductIds ?: emptyList()
        val added = !current.contains(productId)
        viewModelScope.launch {
            repository.toggleWishlist(current, productId)
                .onSuccess {
                    _toastMessage.value = if (added) "Saved to wishlist" else "Removed from wishlist"
                }
                .onFailure { _toastMessage.value = it.friendlyMessage("Wishlist update failed") }
        }
    }

    fun updateProfile(displayName: String, phone: String, addresses: List<String>, onDone: () -> Unit = {}) {
        runAction("Profile updated", onSuccess = { onDone() }) {
            repository.updateUserProfile(displayName, phone, addresses)
        }
    }

    fun placeOrder(
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        items: List<CartItem>,
        subtotal: Long,
        discountAmount: Long,
        couponCode: String,
        shippingCharge: Long,
        totalAmount: Long,
        paymentMethod: PaymentMethod,
        paymentRef: String,
        isBuyNow: Boolean,
        onOrderPlaced: (String) -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            repository.placeOrder(
                customerName = customerName,
                customerPhone = customerPhone,
                deliveryAddress = deliveryAddress,
                cartItems = items,
                subtotal = subtotal,
                discountAmount = discountAmount,
                couponCode = couponCode,
                shippingCharge = shippingCharge,
                totalAmount = totalAmount,
                paymentMethod = paymentMethod,
                paymentRef = paymentRef,
                clearCart = !isBuyNow
            ).onSuccess { orderId ->
                if (isBuyNow) _buyNowItem.value = null
                _toastMessage.value = "Order placed successfully!"
                onOrderPlaced(orderId)
            }.onFailure { err ->
                _toastMessage.value = err.friendlyMessage("Failed to place order")
            }
            _busy.value = false
        }
    }

    fun cancelOrder(orderId: String) {
        runAction("Order cancelled") {
            repository.cancelOrder(orderId)
        }
    }

    fun submitUsedPhoneRequest(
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
    ) {
        viewModelScope.launch {
            _busy.value = true
            repository.submitUsedPhoneRequest(
                customerName = customerName,
                mobileNumber = mobileNumber,
                brand = brand,
                model = model,
                ram = ram,
                storage = storage,
                colour = colour,
                phoneCondition = phoneCondition,
                screenCondition = screenCondition,
                batteryCondition = batteryCondition,
                expectedPrice = expectedPrice,
                images = images,
                imeiNumber = imeiNumber
            ).onSuccess {
                _toastMessage.value = "Trade-in request submitted! Status: Pending Approval."
                onSubmitted()
            }.onFailure { err ->
                _toastMessage.value = err.friendlyMessage("Failed to submit phone request")
            }
            _busy.value = false
        }
    }

    // --- ADMIN ACTIONS ---
    fun saveProduct(product: Product, onSaved: () -> Unit) {
        viewModelScope.launch {
            _busy.value = true
            repository.saveProduct(product)
                .onSuccess {
                    _editingProduct.value = null
                    _toastMessage.value = if (product.id.isBlank()) "Product published to store" else "Product updated"
                    onSaved()
                }
                .onFailure { _toastMessage.value = it.friendlyMessage("Failed to save product") }
            _busy.value = false
        }
    }

    fun deleteProduct(productId: String) {
        runAction("Product deleted") {
            repository.deleteProduct(productId)
        }
    }

    fun updateProductFlags(
        product: Product,
        active: Boolean = product.active,
        featured: Boolean = product.featured,
        bestSeller: Boolean = product.bestSeller,
        newArrival: Boolean = product.newArrival
    ) {
        runAction("Product flags updated") {
            repository.updateProductFlags(product.id, active, featured, bestSeller, newArrival)
        }
    }

    fun updateOrderStatusAdmin(orderId: String, orderStatus: OrderStatus, paymentStatus: PaymentStatus) {
        runAction("Order updated to ${orderStatus.label}") {
            repository.updateOrderStatusAdmin(orderId, orderStatus, paymentStatus)
        }
    }

    fun updatePaymentStatusAdmin(paymentId: String, status: PaymentStatus) {
        runAction("Payment marked ${status.label}") {
            repository.updatePaymentStatusAdmin(paymentId, status)
        }
    }

    fun fetchPrivateImei(requestId: String, onLoaded: (String) -> Unit) {
        viewModelScope.launch {
            repository.getPrivateImeiForAdmin(requestId)
                .onSuccess(onLoaded)
                .onFailure { _toastMessage.value = it.friendlyMessage("Could not load IMEI") }
        }
    }

    fun reviewUsedPhoneRequest(
        requestId: String,
        status: TradeInStatus,
        offerPrice: Long,
        adminNotes: String,
        onDone: () -> Unit = {}
    ) {
        runAction("Trade-in ${status.label.lowercase()}", onSuccess = { onDone() }) {
            repository.reviewUsedPhoneRequestAdmin(requestId, status, offerPrice, adminNotes)
        }
    }

    fun saveBanner(banner: Banner, onDone: () -> Unit = {}) {
        runAction("Banner saved", onSuccess = { onDone() }) {
            repository.saveBanner(banner)
        }
    }

    fun deleteBanner(bannerId: String) {
        runAction("Banner removed") {
            repository.deleteBanner(bannerId)
        }
    }

    fun saveCoupon(coupon: Coupon, onDone: () -> Unit = {}) {
        runAction("Coupon saved", onSuccess = { onDone() }) {
            repository.saveCoupon(coupon)
        }
    }

    fun deleteCoupon(couponId: String) {
        runAction("Coupon removed") {
            repository.deleteCoupon(couponId)
        }
    }

    fun saveStoreSettings(settings: StoreSettings) {
        runAction("Store settings saved") {
            repository.saveStoreSettings(settings)
        }
    }

    fun seedStarterCatalog() {
        runAction("Starter catalog loaded into Firestore") {
            repository.seedStarterCatalog()
        }
    }

    private fun runAction(
        successMessage: String,
        onSuccess: () -> Unit = {},
        block: suspend () -> Result<Unit>
    ) {
        viewModelScope.launch {
            _busy.value = true
            block()
                .onSuccess {
                    _toastMessage.value = successMessage
                    onSuccess()
                }
                .onFailure { err ->
                    _toastMessage.value = err.friendlyMessage("Action failed")
                }
            _busy.value = false
        }
    }

    companion object {
        private const val TAG = "ShopViewModel"
        private const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
