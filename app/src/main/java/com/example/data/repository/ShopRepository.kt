package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.Banner
import com.example.data.model.CartItem
import com.example.data.model.Coupon
import com.example.data.model.Order
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentRecord
import com.example.data.model.PaymentStatus
import com.example.data.model.Product
import com.example.data.model.StoreSettings
import com.example.data.model.TradeInStatus
import com.example.data.model.UsedPhoneRequest
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ShopRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val BOOTSTRAP_ADMIN_EMAIL = "shaiksameer1924@gmail.com"
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun <T> Flow<T>.logFirestoreErrors(
        operationType: OperationType,
        path: String,
        expectedUid: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- ADMIN ROLE CHECK ---
    fun observeIsAdmin(uid: String): Flow<Boolean> = flow {
        val currentUser = auth.currentUser
        if (currentUser != null && currentUser.uid == uid &&
            currentUser.isEmailVerified && currentUser.email == BOOTSTRAP_ADMIN_EMAIL
        ) {
            emit(true)
            return@flow
        }
        val path = "admins/$uid"
        emitAll(
            db.collection("admins").document(uid)
                .snapshots()
                .map { it.exists() }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(false)
                }
        )
    }

    // --- CATALOG & BANNERS ---
    fun observeActiveProducts(uid: String): Flow<List<Product>> =
        db.collection("products")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Product::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "products", uid)

    fun observeAllProducts(uid: String): Flow<List<Product>> =
        db.collection("products")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Product::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "products", uid)

    fun observeActiveBanners(uid: String): Flow<List<Banner>> =
        db.collection("banners")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Banner::class.java, ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "banners", uid)

    fun observeAllBanners(uid: String): Flow<List<Banner>> =
        db.collection("banners")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Banner::class.java, ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "banners", uid)

    fun observeActiveCoupons(uid: String): Flow<List<Coupon>> =
        db.collection("coupons")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Coupon::class.java, ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "coupons", uid)

    fun observeAllCoupons(uid: String): Flow<List<Coupon>> =
        db.collection("coupons")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Coupon::class.java, ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "coupons", uid)

    fun observeStoreSettings(uid: String): Flow<StoreSettings> =
        db.collection("settings").document("store")
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(StoreSettings::class.java, ServerTimestampBehavior.ESTIMATE)
                        ?: StoreSettings()
                } else {
                    StoreSettings()
                }
            }
            .logFirestoreErrors(OperationType.GET, "settings/store", uid)

    // --- CUSTOMER PROFILE & CART ---
    fun observeUserProfile(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                } else null
            }
            .logFirestoreErrors(OperationType.GET, "users/$uid", uid)

    fun observeAllUsers(uid: String): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "users", uid)

    fun observeCart(uid: String): Flow<List<CartItem>> =
        db.collection("users").document(uid).collection("cart")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CartItem::class.java, ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.LIST, "users/$uid/cart", uid)

    // --- ORDERS, PAYMENTS & USED PHONE REQUESTS ---
    fun observeUserOrders(uid: String): Flow<List<Order>> =
        db.collection("orders")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Order::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "orders", uid)

    fun observeAllOrders(uid: String): Flow<List<Order>> =
        db.collection("orders")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Order::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "orders", uid)

    fun observeAllPayments(uid: String): Flow<List<PaymentRecord>> =
        db.collection("payments")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(PaymentRecord::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "payments", uid)

    fun observeUserUsedPhoneRequests(uid: String): Flow<List<UsedPhoneRequest>> =
        db.collection("used_phone_requests")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(UsedPhoneRequest::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "used_phone_requests", uid)

    fun observeAllUsedPhoneRequests(uid: String): Flow<List<UsedPhoneRequest>> =
        db.collection("used_phone_requests")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(UsedPhoneRequest::class.java, ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "used_phone_requests", uid)

    // --- MUTATIONS: PROFILE ---
    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = user.displayName?.takeIf { it.isNotBlank() }?.take(100) ?: "Shopper"
                val safeEmail = user.email?.takeIf { it.isNotBlank() }?.take(160) ?: "${user.uid}@naveenmobiles.app"
                val payload = mapOf(
                    "userId" to user.uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "phone" to (user.phoneNumber ?: "").take(20),
                    "savedAddresses" to emptyList<String>(),
                    "wishlistProductIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        displayName: String,
        phone: String,
        savedAddresses: List<String>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            require(displayName.trim().isNotEmpty()) { "Display name is required" }
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to displayName.trim().take(100),
                    "phone" to phone.trim().take(20),
                    "savedAddresses" to savedAddresses.map { it.trim().take(300) }.filter { it.isNotEmpty() }.take(10),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleWishlist(currentIds: List<String>, productId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val updated = if (currentIds.contains(productId)) {
                currentIds - productId
            } else {
                (currentIds + productId).take(100)
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "wishlistProductIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- MUTATIONS: CART ---
    suspend fun addToCart(product: Product, quantity: Int = 1): Result<Unit> {
        var path = "users/unknown/cart"
        return try {
            val uid = requireUserId()
            require(product.id.isNotBlank()) { "Product ID missing" }
            require(product.stock > 0) { "Product is currently out of stock" }
            val cartDoc = db.collection("users").document(uid).collection("cart").document(product.id)
            path = cartDoc.path
            val existing = cartDoc.get().await()
            if (existing.exists()) {
                val currentQty = (existing.getLong("quantity") ?: 1L).toInt()
                val newQty = (currentQty + quantity).coerceIn(1, minOf(20, product.stock))
                cartDoc.update(
                    mapOf(
                        "unitPrice" to product.sellingPrice.coerceAtLeast(0L),
                        "quantity" to newQty,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                cartDoc.set(
                    mapOf(
                        "productId" to product.id,
                        "productName" to product.name.trim().take(120),
                        "brand" to product.brand.trim().take(60),
                        "productType" to product.productType,
                        "imageUrl" to product.primaryImage.take(250000),
                        "unitPrice" to product.sellingPrice.coerceAtLeast(0L),
                        "quantity" to quantity.coerceIn(1, minOf(20, product.stock)),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(cartItemId: String, newQuantity: Int): Result<Unit> {
        var path = "users/unknown/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            val cartDoc = db.collection("users").document(uid).collection("cart").document(cartItemId)
            path = cartDoc.path
            if (newQuantity <= 0) {
                cartDoc.delete().await()
            } else {
                cartDoc.update(
                    mapOf(
                        "quantity" to newQuantity.coerceIn(1, 20),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFromCart(cartItemId: String): Result<Unit> {
        var path = "users/unknown/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            val cartDoc = db.collection("users").document(uid).collection("cart").document(cartItemId)
            path = cartDoc.path
            cartDoc.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- MUTATIONS: ORDERS & CHECKOUT ---
    suspend fun placeOrder(
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        cartItems: List<CartItem>,
        subtotal: Long,
        discountAmount: Long,
        couponCode: String,
        shippingCharge: Long,
        totalAmount: Long,
        paymentMethod: PaymentMethod,
        paymentRef: String,
        notes: String = "",
        clearCart: Boolean = true
    ): Result<String> {
        var path = "orders"
        return try {
            val uid = requireUserId()
            require(customerName.trim().isNotEmpty()) { "Customer name is required" }
            require(customerPhone.trim().length in 7..20) { "Enter a valid mobile number (7-20 digits)" }
            require(deliveryAddress.trim().length >= 5) { "Enter a complete delivery address" }
            require(cartItems.isNotEmpty()) { "Cart cannot be empty" }

            val orderRef = db.collection("orders").document()
            path = orderRef.path
            val paymentDocRef = db.collection("payments").document()
            val initialPaymentStatus = if (paymentMethod == PaymentMethod.COD || paymentRef.isBlank()) {
                PaymentStatus.PENDING.name
            } else {
                PaymentStatus.PAID.name
            }

            val lineItems = cartItems.take(20).map {
                OrderLineItem(
                    productId = it.productId,
                    name = it.productName,
                    brand = it.brand,
                    unitPrice = it.unitPrice,
                    quantity = it.quantity
                ).toMap()
            }

            val orderPayload = mapOf(
                "userId" to uid,
                "customerName" to customerName.trim().take(100),
                "customerPhone" to customerPhone.trim().take(20),
                "deliveryAddress" to deliveryAddress.trim().take(300),
                "items" to lineItems,
                "subtotal" to subtotal.coerceAtLeast(0L),
                "discountAmount" to discountAmount.coerceAtLeast(0L),
                "couponCode" to couponCode.trim().uppercase().take(24),
                "shippingCharge" to shippingCharge.coerceAtLeast(0L),
                "totalAmount" to totalAmount.coerceAtLeast(0L),
                "paymentMethod" to paymentMethod.name,
                "paymentStatus" to initialPaymentStatus,
                "paymentRef" to paymentRef.trim().take(120),
                "orderStatus" to OrderStatus.PENDING.name,
                "notes" to notes.trim().take(500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            // Create order first so payment exists() check passes, then create payment & clear cart
            orderRef.set(orderPayload).await()

            val batch = db.batch()
            batch.set(
                paymentDocRef,
                mapOf(
                    "orderId" to orderRef.id,
                    "userId" to uid,
                    "customerName" to customerName.trim().take(100),
                    "amount" to totalAmount.coerceAtLeast(0L),
                    "method" to paymentMethod.name,
                    "status" to initialPaymentStatus,
                    "transactionRef" to paymentRef.trim().take(120),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (clearCart) {
                cartItems.forEach { item ->
                    if (item.id.isNotBlank()) {
                        batch.delete(
                            db.collection("users").document(uid).collection("cart").document(item.id)
                        )
                    }
                }
            }
            batch.commit().await()
            Result.success(orderRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelOrder(orderId: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            db.collection("orders").document(orderId).update(
                mapOf(
                    "orderStatus" to OrderStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- MUTATIONS: SELL YOUR OLD PHONE (PRIVATE IMEI) ---
    suspend fun submitUsedPhoneRequest(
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
        imeiNumber: String
    ): Result<String> {
        var path = "used_phone_requests"
        return try {
            val uid = requireUserId()
            require(customerName.trim().isNotEmpty()) { "Customer name is required" }
            require(mobileNumber.trim().length in 7..20) { "Valid mobile number is required" }
            require(brand.trim().isNotEmpty() && model.trim().isNotEmpty()) { "Phone brand and model are required" }
            val cleanImei = imeiNumber.trim()
            require(cleanImei.length in 10..20) { "Enter a valid 15-digit IMEI number (10-20 chars)" }

            val reqRef = db.collection("used_phone_requests").document()
            path = reqRef.path
            val imeiRef = reqRef.collection("private_verification").document("imei")

            val batch = db.batch()
            batch.set(
                reqRef,
                mapOf(
                    "userId" to uid,
                    "customerName" to customerName.trim().take(100),
                    "mobileNumber" to mobileNumber.trim().take(20),
                    "brand" to brand.trim().take(60),
                    "model" to model.trim().take(80),
                    "ram" to ram.trim().take(30),
                    "storage" to storage.trim().take(30),
                    "colour" to colour.trim().take(40),
                    "phoneCondition" to phoneCondition.trim().take(40),
                    "screenCondition" to screenCondition.trim().take(40),
                    "batteryCondition" to batteryCondition.trim().take(40),
                    "expectedPrice" to expectedPrice.coerceAtLeast(0L),
                    "offerPrice" to 0L,
                    "images" to images.take(4),
                    "status" to TradeInStatus.PENDING.name,
                    "adminNotes" to "",
                    "customerNotified" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                imeiRef,
                mapOf(
                    "userId" to uid,
                    "imeiNumber" to cleanImei,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(reqRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN OPERATIONS ---
    suspend fun saveProduct(product: Product): Result<String> {
        val isCreate = product.id.isBlank()
        val docRef = if (isCreate) {
            db.collection("products").document()
        } else {
            db.collection("products").document(product.id)
        }
        return try {
            requireUserId()
            require(product.name.trim().isNotEmpty()) { "Product name is required" }
            require(product.brand.trim().isNotEmpty()) { "Brand is required" }
            require(product.category.trim().isNotEmpty()) { "Category is required" }
            if (isCreate) {
                docRef.set(product.toWriteMap(isCreate = true)).await()
            } else {
                docRef.update(product.toWriteMap(isCreate = false)).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        val path = "products/$productId"
        return try {
            requireUserId()
            db.collection("products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProductFlags(
        productId: String,
        active: Boolean,
        featured: Boolean,
        bestSeller: Boolean,
        newArrival: Boolean
    ): Result<Unit> {
        val path = "products/$productId"
        return try {
            requireUserId()
            db.collection("products").document(productId).update(
                mapOf(
                    "active" to active,
                    "featured" to featured,
                    "bestSeller" to bestSeller,
                    "newArrival" to newArrival,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatusAdmin(
        orderId: String,
        orderStatus: OrderStatus,
        paymentStatus: PaymentStatus
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            db.collection("orders").document(orderId).update(
                mapOf(
                    "orderStatus" to orderStatus.name,
                    "paymentStatus" to paymentStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePaymentStatusAdmin(paymentId: String, status: PaymentStatus): Result<Unit> {
        val path = "payments/$paymentId"
        return try {
            requireUserId()
            db.collection("payments").document(paymentId).update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun getPrivateImeiForAdmin(requestId: String): Result<String> {
        val path = "used_phone_requests/$requestId/private_verification/imei"
        return try {
            requireUserId()
            val snap = db.collection("used_phone_requests")
                .document(requestId)
                .collection("private_verification")
                .document("imei")
                .get()
                .await()
            Result.success(snap.getString("imeiNumber") ?: "Unavailable")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun reviewUsedPhoneRequestAdmin(
        requestId: String,
        status: TradeInStatus,
        offerPrice: Long,
        adminNotes: String
    ): Result<Unit> {
        val path = "used_phone_requests/$requestId"
        return try {
            requireUserId()
            db.collection("used_phone_requests").document(requestId).update(
                mapOf(
                    "status" to status.name,
                    "offerPrice" to offerPrice.coerceAtLeast(0L),
                    "adminNotes" to adminNotes.trim().take(500),
                    "customerNotified" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveBanner(banner: Banner): Result<Unit> {
        val isCreate = banner.id.isBlank()
        val docRef = if (isCreate) db.collection("banners").document() else db.collection("banners").document(banner.id)
        return try {
            requireUserId()
            if (isCreate) docRef.set(banner.toWriteMap(isCreate = true)).await()
            else docRef.update(banner.toWriteMap(isCreate = false)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteBanner(bannerId: String): Result<Unit> {
        val path = "banners/$bannerId"
        return try {
            requireUserId()
            db.collection("banners").document(bannerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveCoupon(coupon: Coupon): Result<Unit> {
        val isCreate = coupon.id.isBlank()
        val docRef = if (isCreate) db.collection("coupons").document() else db.collection("coupons").document(coupon.id)
        return try {
            requireUserId()
            if (isCreate) docRef.set(coupon.toWriteMap(isCreate = true)).await()
            else docRef.update(coupon.toWriteMap(isCreate = false)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCoupon(couponId: String): Result<Unit> {
        val path = "coupons/$couponId"
        return try {
            requireUserId()
            db.collection("coupons").document(couponId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveStoreSettings(settings: StoreSettings): Result<Unit> {
        val path = "settings/store"
        return try {
            requireUserId()
            db.collection("settings").document("store").set(settings.toWriteMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun seedStarterCatalog(): Result<Unit> {
        return try {
            requireUserId()
            StarterCatalogSeeder.seedIfEmpty(db)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "products")
            Result.failure(e)
        }
    }
}
