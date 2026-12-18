package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object ShopCatalogConstants {
    val NEW_PHONE_BRANDS = listOf(
        "Apple", "Samsung", "Vivo", "Oppo", "Realme",
        "Redmi", "Poco", "OnePlus", "Motorola", "Nothing"
    )

    val USED_PHONE_CONDITIONS = listOf(
        "Like New", "Excellent", "Good", "Average"
    )

    val ACCESSORY_CATEGORIES = listOf(
        "Back Covers",
        "Tempered Glass",
        "D+ Glass",
        "UV Glass",
        "Chargers",
        "USB Cables",
        "Earphones",
        "Headphones",
        "Power Banks",
        "Mobile Holders",
        "Speakers"
    )

    val PHONE_CONDITIONS_ALL = listOf("Brand New") + USED_PHONE_CONDITIONS
    val SCREEN_CONDITIONS = listOf("Scratchless", "Minor Micro-Scratches", "Visible Scratches", "Cracked")
    val BATTERY_CONDITIONS = listOf("95% - 100%", "85% - 94%", "75% - 84%", "Below 75%")
}

enum class ProductType(val label: String) {
    NEW_PHONE("New Phone"),
    USED_PHONE("Second-Hand"),
    ACCESSORY("Accessory");

    companion object {
        fun fromRaw(raw: String?): ProductType =
            entries.firstOrNull { it.name == raw } ?: NEW_PHONE
    }
}

enum class BannerType(val label: String) {
    OFFER("Special Offer"),
    NEW_ARRIVAL("New Arrival"),
    EXCHANGE("Second-Hand Deal"),
    ACCESSORY("Accessories");

    companion object {
        fun fromRaw(raw: String?): BannerType =
            entries.firstOrNull { it.name == raw } ?: OFFER
    }
}

enum class OrderStatus(val label: String) {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    PROCESSING("Processing"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    companion object {
        fun fromRaw(raw: String?): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class PaymentMethod(val label: String) {
    UPI("UPI Instant Pay"),
    ONLINE("Online Payment Gateway"),
    COD("Cash on Delivery");

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: COD
    }
}

enum class PaymentStatus(val label: String) {
    PENDING("Pending"),
    PAID("Paid"),
    VERIFIED("Verified"),
    FAILED("Failed"),
    REFUNDED("Refunded");

    companion object {
        fun fromRaw(raw: String?): PaymentStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class TradeInStatus(val label: String) {
    PENDING("Pending Approval"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    companion object {
        fun fromRaw(raw: String?): TradeInStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val name: String = "",
    val brand: String = "",
    val model: String = "",
    val productType: String = ProductType.NEW_PHONE.name,
    val category: String = "",
    val ram: String = "",
    val storage: String = "",
    val colour: String = "",
    val battery: String = "",
    val display: String = "",
    val processor: String = "",
    val condition: String = "Brand New",
    val batteryHealth: String = "",
    val warrantyInfo: String = "",
    val purchasePrice: Long = 0L,
    val originalPrice: Long = 0L,
    val sellingPrice: Long = 0L,
    val discountPercent: Int = 0,
    val stock: Int = 0,
    val description: String = "",
    val images: List<String> = emptyList(),
    val mainImageIndex: Int = 0,
    val featured: Boolean = false,
    val bestSeller: Boolean = false,
    val newArrival: Boolean = false,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val primaryImage: String
        get() = images.getOrNull(mainImageIndex.coerceIn(0, (images.size - 1).coerceAtLeast(0)))
            ?: images.firstOrNull().orEmpty()

    val parsedType: ProductType
        get() = ProductType.fromRaw(productType)

    fun toWriteMap(isCreate: Boolean): Map<String, Any> {
        val base = mutableMapOf<String, Any>(
            "name" to name.trim().take(120),
            "brand" to brand.trim().take(60),
            "model" to model.trim().take(80),
            "productType" to productType,
            "category" to category.trim().take(60),
            "ram" to ram.trim().take(30),
            "storage" to storage.trim().take(30),
            "colour" to colour.trim().take(40),
            "battery" to battery.trim().take(60),
            "display" to display.trim().take(80),
            "processor" to processor.trim().take(80),
            "condition" to condition.trim().take(40),
            "batteryHealth" to batteryHealth.trim().take(40),
            "warrantyInfo" to warrantyInfo.trim().take(120),
            "purchasePrice" to purchasePrice.coerceAtLeast(0L),
            "originalPrice" to originalPrice.coerceAtLeast(0L),
            "sellingPrice" to sellingPrice.coerceAtLeast(0L),
            "discountPercent" to discountPercent.coerceIn(0, 99),
            "stock" to stock.coerceAtLeast(0),
            "description" to description.trim().take(1200),
            "images" to images.take(5),
            "mainImageIndex" to mainImageIndex.coerceIn(0, 4),
            "featured" to featured,
            "bestSeller" to bestSeller,
            "newArrival" to newArrival,
            "active" to active,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            base["createdAt"] = FieldValue.serverTimestamp()
        }
        return base
    }
}

@Keep
@IgnoreExtraProperties
data class Banner(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val badgeText: String = "",
    val discountCode: String = "",
    val discountPercent: Int = 0,
    val imageUrl: String = "",
    val bannerType: String = BannerType.OFFER.name,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toWriteMap(isCreate: Boolean): Map<String, Any> {
        val base = mutableMapOf<String, Any>(
            "title" to title.trim().take(80),
            "subtitle" to subtitle.trim().take(160),
            "badgeText" to badgeText.trim().take(40),
            "discountCode" to discountCode.trim().take(30),
            "discountPercent" to discountPercent.coerceIn(0, 99),
            "imageUrl" to imageUrl.trim(),
            "bannerType" to bannerType,
            "active" to active,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            base["createdAt"] = FieldValue.serverTimestamp()
        }
        return base
    }
}

@Keep
@IgnoreExtraProperties
data class Coupon(
    @DocumentId val id: String = "",
    val code: String = "",
    val discountPercent: Int = 10,
    val minOrderAmount: Long = 0L,
    val maxDiscount: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toWriteMap(isCreate: Boolean): Map<String, Any> {
        val base = mutableMapOf<String, Any>(
            "code" to code.trim().uppercase().take(24),
            "discountPercent" to discountPercent.coerceIn(1, 90),
            "minOrderAmount" to minOrderAmount.coerceAtLeast(0L),
            "maxDiscount" to maxDiscount.coerceAtLeast(0L),
            "active" to active,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            base["createdAt"] = FieldValue.serverTimestamp()
        }
        return base
    }
}

@Keep
@IgnoreExtraProperties
data class StoreSettings(
    @DocumentId val id: String = "store",
    val shopName: String = "NAVEEN MOBILES",
    val tagline: String = "Flagship Phones, Certified Pre-Owned & Pro Accessories",
    val shopAddress: String = "Shop 12, Tech Plaza, Main Road, Hyderabad 500001",
    val whatsappNumber: String = "919876543210",
    val contactNumber: String = "+91 98765 43210",
    val deliveryCharge: Long = 99L,
    val freeDeliveryAbove: Long = 2000L,
    val upiId: String = "naveenmobiles@upi",
    val upiPayeeName: String = "Naveen Mobiles",
    val codEnabled: Boolean = true,
    val onlinePayEnabled: Boolean = true,
    val termsText: String = "All new smartphones include manufacturer warranty. Certified second-hand devices include Naveen Mobiles store inspection warranty as specified on the product card.",
    val privacyText: String = "Customer phone numbers, delivery addresses, and trade-in IMEI numbers are encrypted in transit and strictly isolated to your account and authorized shop administrators.",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toWriteMap(): Map<String, Any> = mapOf(
        "shopName" to shopName.trim().take(80),
        "tagline" to tagline.trim().take(120),
        "shopAddress" to shopAddress.trim().take(300),
        "whatsappNumber" to whatsappNumber.trim().take(20),
        "contactNumber" to contactNumber.trim().take(20),
        "deliveryCharge" to deliveryCharge.coerceAtLeast(0L),
        "freeDeliveryAbove" to freeDeliveryAbove.coerceAtLeast(0L),
        "upiId" to upiId.trim().take(80),
        "upiPayeeName" to upiPayeeName.trim().take(80),
        "codEnabled" to codEnabled,
        "onlinePayEnabled" to onlinePayEnabled,
        "termsText" to termsText.trim().take(2000),
        "privacyText" to privacyText.trim().take(2000),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val savedAddresses: List<String> = emptyList(),
    val wishlistProductIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val brand: String = "",
    val productType: String = ProductType.NEW_PHONE.name,
    val imageUrl: String = "",
    val unitPrice: Long = 0L,
    val quantity: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderLineItem(
    val productId: String = "",
    val name: String = "",
    val brand: String = "",
    val unitPrice: Long = 0L,
    val quantity: Int = 1
) {
    fun toMap(): Map<String, Any> = mapOf(
        "productId" to productId,
        "name" to name.take(120),
        "brand" to brand.take(60),
        "unitPrice" to unitPrice.coerceAtLeast(0L),
        "quantity" to quantity.coerceIn(1, 20)
    )
}

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val deliveryAddress: String = "",
    val items: List<OrderLineItem> = emptyList(),
    val subtotal: Long = 0L,
    val discountAmount: Long = 0L,
    val couponCode: String = "",
    val shippingCharge: Long = 0L,
    val totalAmount: Long = 0L,
    val paymentMethod: String = PaymentMethod.COD.name,
    val paymentStatus: String = PaymentStatus.PENDING.name,
    val paymentRef: String = "",
    val orderStatus: String = OrderStatus.PENDING.name,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedOrderStatus: OrderStatus get() = OrderStatus.fromRaw(orderStatus)
    val parsedPaymentMethod: PaymentMethod get() = PaymentMethod.fromRaw(paymentMethod)
    val parsedPaymentStatus: PaymentStatus get() = PaymentStatus.fromRaw(paymentStatus)
}

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val orderId: String = "",
    val userId: String = "",
    val customerName: String = "",
    val amount: Long = 0L,
    val method: String = PaymentMethod.COD.name,
    val status: String = PaymentStatus.PENDING.name,
    val transactionRef: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UsedPhoneRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val mobileNumber: String = "",
    val brand: String = "",
    val model: String = "",
    val ram: String = "",
    val storage: String = "",
    val colour: String = "",
    val phoneCondition: String = "Good",
    val screenCondition: String = "Scratchless",
    val batteryCondition: String = "85% - 94%",
    val expectedPrice: Long = 0L,
    val offerPrice: Long = 0L,
    val images: List<String> = emptyList(),
    val status: String = TradeInStatus.PENDING.name,
    val adminNotes: String = "",
    val customerNotified: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: TradeInStatus get() = TradeInStatus.fromRaw(status)
}
