package com.example.data.repository

import com.example.data.model.Banner
import com.example.data.model.BannerType
import com.example.data.model.Coupon
import com.example.data.model.Product
import com.example.data.model.ProductType
import com.example.data.model.StoreSettings
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object StarterCatalogSeeder {

    suspend fun seedIfEmpty(db: FirebaseFirestore) {
        val batch = db.batch()

        val settingsRef = db.collection("settings").document("store")
        if (!settingsRef.get().await().exists()) {
            batch.set(settingsRef, StoreSettings().toWriteMap())
        }

        val existingProducts = db.collection("products").limit(1).get().await()
        if (existingProducts.isEmpty) {
            starterProducts().forEach { product ->
                val ref = db.collection("products").document()
                batch.set(ref, product.toWriteMap(isCreate = true))
            }
        }

        val existingBanners = db.collection("banners").limit(1).get().await()
        if (existingBanners.isEmpty) {
            starterBanners().forEach { banner ->
                val ref = db.collection("banners").document()
                batch.set(ref, banner.toWriteMap(isCreate = true))
            }
        }

        val existingCoupons = db.collection("coupons").limit(1).get().await()
        if (existingCoupons.isEmpty) {
            starterCoupons().forEach { coupon ->
                val ref = db.collection("coupons").document()
                batch.set(ref, coupon.toWriteMap(isCreate = true))
            }
        }

        batch.commit().await()
    }

    private fun starterBanners(): List<Banner> = listOf(
        Banner(
            title = "Flagship Upgrade Fest",
            subtitle = "Instant bank & store savings on iPhone 16 Pro, S25 Ultra & OnePlus 13.",
            badgeText = "UP TO 18% OFF",
            discountCode = "NAVEEN10",
            discountPercent = 10,
            imageUrl = "res:hero_flagship",
            bannerType = BannerType.OFFER.name,
            active = true
        ),
        Banner(
            title = "Certified Second-Hand Deals",
            subtitle = "32-point inspected phones with battery health & store warranty.",
            badgeText = "CERTIFIED",
            discountCode = "PREOWNED5",
            discountPercent = 5,
            imageUrl = "res:banner_exchange",
            bannerType = BannerType.EXCHANGE.name,
            active = true
        ),
        Banner(
            title = "Pro Audio & Fast Charging",
            subtitle = "GaN chargers, UV glass, braided cables & MagSafe covers.",
            badgeText = "NEW STOCK",
            discountCode = "ACC15",
            discountPercent = 15,
            imageUrl = "res:banner_accessories",
            bannerType = BannerType.ACCESSORY.name,
            active = true
        )
    )

    private fun starterCoupons(): List<Coupon> = listOf(
        Coupon(code = "NAVEEN10", discountPercent = 10, minOrderAmount = 5000L, maxDiscount = 5000L, active = true),
        Coupon(code = "PREOWNED5", discountPercent = 5, minOrderAmount = 10000L, maxDiscount = 3000L, active = true),
        Coupon(code = "ACC15", discountPercent = 15, minOrderAmount = 499L, maxDiscount = 1000L, active = true)
    )

    private fun starterProducts(): List<Product> = listOf(
        Product(
            name = "iPhone 16 Pro",
            brand = "Apple",
            model = "MYWV3HN/A",
            productType = ProductType.NEW_PHONE.name,
            category = "Apple",
            ram = "8 GB",
            storage = "256 GB",
            colour = "Desert Titanium",
            battery = "3582 mAh",
            display = "6.3\" Super Retina XDR 120Hz",
            processor = "A18 Pro Bionic",
            condition = "Brand New",
            purchasePrice = 104000L,
            originalPrice = 119900L,
            sellingPrice = 112900L,
            discountPercent = 6,
            stock = 9,
            description = "Grade 5 titanium frame, 48MP Fusion camera with 4K 120fps Dolby Vision, and Camera Control.",
            images = listOf("res:phone_showcase", "res:hero_flagship"),
            featured = true,
            bestSeller = true,
            newArrival = true,
            active = true
        ),
        Product(
            name = "Galaxy S25 Ultra 5G",
            brand = "Samsung",
            model = "SM-S938B",
            productType = ProductType.NEW_PHONE.name,
            category = "Samsung",
            ram = "12 GB",
            storage = "512 GB",
            colour = "Titanium Blue",
            battery = "5000 mAh",
            display = "6.9\" Dynamic AMOLED 2X",
            processor = "Snapdragon 8 Elite",
            condition = "Brand New",
            purchasePrice = 116000L,
            originalPrice = 134999L,
            sellingPrice = 126999L,
            discountPercent = 6,
            stock = 7,
            description = "Integrated S Pen, 200MP ProVisual Engine quad camera, and Gorilla Armor 2 anti-reflective glass.",
            images = listOf("res:hero_flagship", "res:phone_showcase"),
            featured = true,
            bestSeller = true,
            newArrival = true,
            active = true
        ),
        Product(
            name = "OnePlus 13 5G",
            brand = "OnePlus",
            model = "CPH2653",
            productType = ProductType.NEW_PHONE.name,
            category = "OnePlus",
            ram = "12 GB",
            storage = "256 GB",
            colour = "Midnight Ocean",
            battery = "6000 mAh",
            display = "6.82\" 2K ProXDR LTPO",
            processor = "Snapdragon 8 Elite",
            condition = "Brand New",
            purchasePrice = 61000L,
            originalPrice = 69999L,
            sellingPrice = 64999L,
            discountPercent = 7,
            stock = 14,
            description = "Hasselblad triple 50MP cameras, 100W SUPERVOOC fast charging, and IP68/IP69 protection.",
            images = listOf("res:phone_showcase"),
            featured = true,
            bestSeller = true,
            newArrival = true,
            active = true
        ),
        Product(
            name = "Vivo X200 Pro",
            brand = "Vivo",
            model = "V2413",
            productType = ProductType.NEW_PHONE.name,
            category = "Vivo",
            ram = "16 GB",
            storage = "512 GB",
            colour = "Cosmos Black",
            battery = "6000 mAh",
            display = "6.78\" ZEISS Master Color AMOLED",
            processor = "Dimensity 9400",
            condition = "Brand New",
            purchasePrice = 84000L,
            originalPrice = 94999L,
            sellingPrice = 89999L,
            discountPercent = 5,
            stock = 6,
            description = "200MP ZEISS APO telephoto camera with V3+ imaging chip and 90W FlashCharge.",
            images = listOf("res:phone_showcase"),
            newArrival = true,
            active = true
        ),
        Product(
            name = "Nothing Phone (3a) Pro",
            brand = "Nothing",
            model = "A059P",
            productType = ProductType.NEW_PHONE.name,
            category = "Nothing",
            ram = "12 GB",
            storage = "256 GB",
            colour = "Black",
            battery = "5000 mAh",
            display = "6.77\" Flexible AMOLED 120Hz",
            processor = "Snapdragon 7s Gen 3",
            condition = "Brand New",
            purchasePrice = 26500L,
            originalPrice = 31999L,
            sellingPrice = 28999L,
            discountPercent = 9,
            stock = 11,
            description = "Signature Glyph interface, 50MP periscope telephoto, and Nothing OS 3.",
            images = listOf("res:phone_showcase"),
            bestSeller = true,
            newArrival = true,
            active = true
        ),
        Product(
            name = "iPhone 14 Pro (Certified Pre-Owned)",
            brand = "Apple",
            model = "MQ0G3HN/A",
            productType = ProductType.USED_PHONE.name,
            category = "Apple",
            ram = "6 GB",
            storage = "256 GB",
            colour = "Space Black",
            battery = "3200 mAh",
            display = "6.1\" ProMotion OLED",
            processor = "A16 Bionic",
            condition = "Like New",
            batteryHealth = "91% Original Battery",
            warrantyInfo = "6 Months Naveen Mobiles Store Warranty",
            purchasePrice = 52000L,
            originalPrice = 119900L,
            sellingPrice = 61999L,
            discountPercent = 48,
            stock = 3,
            description = "Zero dents, original TrueTone display, Face ID verified, box & USB-C Lightning cable included.",
            images = listOf("res:banner_exchange", "res:phone_showcase"),
            featured = true,
            bestSeller = true,
            active = true
        ),
        Product(
            name = "Samsung Galaxy S23 5G (Pre-Owned)",
            brand = "Samsung",
            model = "SM-S911B",
            productType = ProductType.USED_PHONE.name,
            category = "Samsung",
            ram = "8 GB",
            storage = "256 GB",
            colour = "Phantom Black",
            battery = "3900 mAh",
            display = "6.1\" Dynamic AMOLED 2X",
            processor = "Snapdragon 8 Gen 2",
            condition = "Excellent",
            batteryHealth = "89% Battery Health",
            warrantyInfo = "3 Months Store Warranty",
            purchasePrice = 31000L,
            originalPrice = 79999L,
            sellingPrice = 36999L,
            discountPercent = 54,
            stock = 4,
            description = "Clean frame with crisp camera glass, fully tested 5G bands and fast charging.",
            images = listOf("res:banner_exchange"),
            active = true
        ),
        Product(
            name = "65W GaN Dual-Port Fast Charger",
            brand = "Anker / Naveen Pro",
            model = "NM-GAN65",
            productType = ProductType.ACCESSORY.name,
            category = "Chargers",
            colour = "Matte Black",
            condition = "Brand New",
            purchasePrice = 1200L,
            originalPrice = 2499L,
            sellingPrice = 1799L,
            discountPercent = 28,
            stock = 25,
            description = "Compact 65W PD 3.0 + PPS GaN wall adapter compatible with iPhone, Samsung, OnePlus, and laptops.",
            images = listOf("res:banner_accessories"),
            bestSeller = true,
            newArrival = true,
            active = true
        ),
        Product(
            name = "UV Curved Tempered Glass Pro",
            brand = "Naveen Shield",
            model = "NM-UV9H",
            productType = ProductType.ACCESSORY.name,
            category = "UV Glass",
            colour = "Crystal Clear",
            condition = "Brand New",
            purchasePrice = 180L,
            originalPrice = 799L,
            sellingPrice = 449L,
            discountPercent = 44,
            stock = 40,
            description = "9H full-glue UV tempered glass for curved edge AMOLED screens with ultrasonic fingerprint support.",
            images = listOf("res:banner_accessories"),
            active = true
        ),
        Product(
            name = "Aramid MagSafe Matte Back Cover",
            brand = "Naveen Armor",
            model = "NM-MAG01",
            productType = ProductType.ACCESSORY.name,
            category = "Back Covers",
            colour = "Obsidian Blue",
            condition = "Brand New",
            purchasePrice = 320L,
            originalPrice = 1299L,
            sellingPrice = 699L,
            discountPercent = 46,
            stock = 32,
            description = "Shock-absorbing raised camera bumper with N52 magnetic ring for MagSafe charging.",
            images = listOf("res:banner_accessories"),
            bestSeller = true,
            active = true
        ),
        Product(
            name = "20000mAh 22.5W PD Power Bank",
            brand = "Naveen Power",
            model = "NM-PB20K",
            productType = ProductType.ACCESSORY.name,
            category = "Power Banks",
            colour = "Midnight Black",
            condition = "Brand New",
            purchasePrice = 1100L,
            originalPrice = 2999L,
            sellingPrice = 1899L,
            discountPercent = 37,
            stock = 18,
            description = "Dual USB-A + Type-C PD two-way fast charging with digital LED battery percentage readout.",
            images = listOf("res:banner_accessories"),
            active = true
        )
    )
}
