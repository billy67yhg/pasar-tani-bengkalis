package com.example.pasartani.data.repository

import com.example.pasartani.core.result.Resource
import com.example.pasartani.domain.model.BannerCampaign
import com.example.pasartani.domain.model.Category
import com.example.pasartani.domain.model.CultivationType
import com.example.pasartani.domain.model.Farmer
import com.example.pasartani.domain.model.GeoPointLocation
import com.example.pasartani.domain.model.HarvestStockType
import com.example.pasartani.domain.model.Product
import com.example.pasartani.domain.model.ProductFilter
import com.example.pasartani.domain.model.ProductGrade
import com.example.pasartani.domain.model.ProductSortOption
import com.example.pasartani.domain.model.SubCategory
import com.example.pasartani.domain.model.WholesaleTier
import com.example.pasartani.domain.repository.EnterpriseProductRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class EnterpriseProductRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : EnterpriseProductRepository {

    init {
        // Aktifkan Offline Persistence & Cache Size Maksimal untuk Ketahanan Offline
        try {
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(
                    PersistentCacheSettings.newBuilder()
                        .setSizeBytes(100 * 1024 * 1024L) // 100 MB cache
                        .build()
                )
                .build()
            firestore.firestoreSettings = settings
        } catch (_: Exception) {
            // Abaikan jika Firestore settings sudah diinisialisasi sebelumnya
        }
    }

    private val productsCollection = firestore.collection("products")
    private val categoriesCollection = firestore.collection("categories")
    private val bannersCollection = firestore.collection("banners")
    private val farmersCollection = firestore.collection("farmers")

    override fun getProducts(filter: ProductFilter): Flow<Resource<List<Product>>> = callbackFlow {
        trySend(Resource.Loading("Memuat katalog komoditas..."))

        var query: Query = productsCollection.whereEqualTo("isActive", true)

        if (!filter.categoryId.isNullOrBlank()) {
            query = query.whereEqualTo("categoryId", filter.categoryId)
        }

        if (filter.cultivationType != null) {
            query = query.whereEqualTo("cultivationType", filter.cultivationType.name)
        }

        if (filter.stockType != null) {
            query = query.whereEqualTo("stockType", filter.stockType.name)
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error("Gagal mengambil data dari Firestore: ${error.localizedMessage}", error))
                return@addSnapshotListener
            }

            val products = snapshot?.documents?.mapNotNull { doc ->
                val p = doc.toObject(Product::class.java)
                p?.copy(productId = doc.id)
            } ?: emptyList()

            // Filter Memori untuk Client-side search, radius, price range, dan sorting
            val filteredProducts = products.filter { item ->
                val matchesQuery = filter.searchQuery.isBlank() ||
                        item.name.contains(filter.searchQuery, ignoreCase = true) ||
                        item.description.contains(filter.searchQuery, ignoreCase = true) ||
                        item.farmerName.contains(filter.searchQuery, ignoreCase = true)

                val matchesPriceMin = filter.minPrice == null || item.basePricePerKg >= filter.minPrice
                val matchesPriceMax = filter.maxPrice == null || item.basePricePerKg <= filter.maxPrice
                val matchesRating = filter.minRating == null || item.ratingAverage >= filter.minRating
                val matchesHarvestDate = filter.harvestDateBefore == null ||
                        (item.preOrderHarvestDate != null && item.preOrderHarvestDate <= filter.harvestDateBefore)

                matchesQuery && matchesPriceMin && matchesPriceMax && matchesRating && matchesHarvestDate
            }

            // Sorting algorithm
            val sortedList = when (filter.sortOption) {
                ProductSortOption.TERPOPULER -> filteredProducts.sortedByDescending { it.soldCountKg }
                ProductSortOption.TERMURAH -> filteredProducts.sortedBy { it.basePricePerKg }
                ProductSortOption.TERDEKAT -> filteredProducts.sortedBy { it.distanceKm }
                ProductSortOption.PRE_ORDER_TERCEPAT -> filteredProducts.sortedBy { it.preOrderHarvestDate ?: Long.MAX_VALUE }
                ProductSortOption.RATING_TERTINGGI -> filteredProducts.sortedByDescending { it.ratingAverage }
            }

            trySend(Resource.Success(sortedList))
        }

        awaitClose { listener.remove() }
    }

    override fun getProductById(productId: String): Flow<Resource<Product>> = callbackFlow {
        trySend(Resource.Loading("Memuat detail produk..."))
        val listener = productsCollection.document(productId).addSnapshotListener { doc, error ->
            if (error != null) {
                trySend(Resource.Error("Gagal memuat produk: ${error.localizedMessage}", error))
                return@addSnapshotListener
            }
            if (doc != null && doc.exists()) {
                val prod = doc.toObject(Product::class.java)?.copy(productId = doc.id)
                if (prod != null) {
                    trySend(Resource.Success(prod))
                } else {
                    trySend(Resource.Error("Format produk tidak valid"))
                }
            } else {
                trySend(Resource.Error("Produk tidak ditemukan"))
            }
        }
        awaitClose { listener.remove() }
    }

    override fun getFlashPreOrderDeals(): Flow<Resource<List<Product>>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = productsCollection
            .whereEqualTo("isActive", true)
            .whereEqualTo("stockType", HarvestStockType.PRE_ORDER_HARVEST.name)
            .limit(6)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error("Gagal memuat Pre-Order Panen: ${error.localizedMessage}"))
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Product::class.java)?.copy(productId = doc.id)
                } ?: emptyList()
                trySend(Resource.Success(items))
            }
        awaitClose { listener.remove() }
    }

    override fun getNearbyFarmers(
        latitude: Double,
        longitude: Double,
        radiusKm: Double
    ): Flow<Resource<List<Farmer>>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = farmersCollection.whereEqualTo("isOpen", true).addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error("Gagal memuat mitra tani terdekat: ${error.localizedMessage}"))
                return@addSnapshotListener
            }
            val farmers = snapshot?.documents?.mapNotNull { doc ->
                val f = doc.toObject(Farmer::class.java)?.copy(farmerId = doc.id)
                if (f != null) {
                    val dist = calculateHaversineDistanceKm(
                        latitude, longitude,
                        f.location.latitude, f.location.longitude
                    )
                    f.copy(distanceKm = dist)
                } else null
            }?.filter { it.distanceKm <= radiusKm }
                ?.sortedBy { it.distanceKm } ?: emptyList()

            trySend(Resource.Success(farmers))
        }
        awaitClose { listener.remove() }
    }

    override fun getCategories(): Flow<Resource<List<Category>>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = categoriesCollection.orderBy("orderPriority").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error("Gagal memuat kategori: ${error.localizedMessage}"))
                return@addSnapshotListener
            }
            val categories = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(Category::class.java)?.copy(categoryId = doc.id)
            } ?: emptyList()
            trySend(Resource.Success(categories))
        }
        awaitClose { listener.remove() }
    }

    override fun getBanners(): Flow<Resource<List<BannerCampaign>>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = bannersCollection
            .whereEqualTo("isActive", true)
            .orderBy("displayOrder")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error("Gagal memuat banner: ${error.localizedMessage}"))
                    return@addSnapshotListener
                }
                val banners = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(BannerCampaign::class.java)?.copy(bannerId = doc.id)
                } ?: emptyList()
                trySend(Resource.Success(banners))
            }
        awaitClose { listener.remove() }
    }

    override suspend fun createProduct(product: Product): Result<String> {
        return try {
            val docRef = if (product.productId.isNotBlank()) {
                productsCollection.document(product.productId)
            } else {
                productsCollection.document()
            }
            val payload = product.copy(productId = docRef.id)
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProductStock(productId: String, newStockKg: Double): Result<Unit> {
        return try {
            productsCollection.document(productId).update("stockKgAvailable", newStockKg).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun seedEnterpriseDemoDataIfEmpty(): Result<Unit> {
        return try {
            val existingProducts = productsCollection.limit(1).get().await()
            if (!existingProducts.isEmpty) return Result.success(Unit)

            val batch = firestore.batch()

            // 1. Seed Banners
            val banners = listOf(
                BannerCampaign(
                    bannerId = "banner_01",
                    title = "Panen Raya Nenas Madu Siak Kecil",
                    subtitle = "Pre-Order Langsung dari Kebun Petani - Diskon 15%",
                    imageUrl = "https://images.unsplash.com/photo-1550258987-190a2d41a8ba?w=800",
                    campaignTag = "PANEN_RAYA",
                    displayOrder = 1
                ),
                BannerCampaign(
                    bannerId = "banner_02",
                    title = "Subsidi Ongkir Armada Ro-Ro Bengkalis",
                    subtitle = "Bebas Biaya Penyeberangan untuk Pembelian Grosir di Atas 1 Ton",
                    imageUrl = "https://images.unsplash.com/photo-1586528116311-ad8dd3c8310d?w=800",
                    campaignTag = "SUBSIDI_LOGISTIK",
                    displayOrder = 2
                ),
                BannerCampaign(
                    bannerId = "banner_03",
                    title = "Hortikultura Organik Sertifikasi GAP",
                    subtitle = "Segar, Sehat, Petik Hari Ini & Langsung Antar",
                    imageUrl = "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=800",
                    campaignTag = "GAP_ORGANIK",
                    displayOrder = 3
                )
            )
            for (b in banners) {
                batch.set(bannersCollection.document(b.bannerId), b)
            }

            // 2. Seed Categories
            val categories = listOf(
                Category(
                    categoryId = "cat_horti",
                    name = "Hortikultura & Sayur",
                    iconUrl = "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=100",
                    orderPriority = 1,
                    subCategories = listOf(
                        SubCategory("sub_sayur_daun", "Sayur Daun"),
                        SubCategory("sub_sayur_buah", "Cabai & Terong"),
                        SubCategory("sub_umbi", "Umbi-umbian")
                    )
                ),
                Category(
                    categoryId = "cat_kebun",
                    name = "Perkebunan Rakyat",
                    iconUrl = "https://images.unsplash.com/photo-1525607551316-4a8e16d1f9ba?w=100",
                    orderPriority = 2,
                    subCategories = listOf(
                        SubCategory("sub_kelapa", "Kelapa Kupas"),
                        SubCategory("sub_pinang", "Pinang Betara"),
                        SubCategory("sub_sawit", "TBS Sawit")
                    )
                ),
                Category(
                    categoryId = "cat_buah",
                    name = "Buah Segar Daerah",
                    iconUrl = "https://images.unsplash.com/photo-1619566636858-adf3ef46400b?w=100",
                    orderPriority = 3,
                    subCategories = listOf(
                        SubCategory("sub_nenas", "Nenas Madu"),
                        SubCategory("sub_pisang", "Pisang Barangan")
                    )
                ),
                Category(
                    categoryId = "cat_herbal",
                    name = "Rempah & Herbal",
                    iconUrl = "https://images.unsplash.com/photo-1596040033229-a9821ebd058d?w=100",
                    orderPriority = 4,
                    subCategories = listOf(
                        SubCategory("sub_jahe", "Jahe Merah"),
                        SubCategory("sub_kunyit", "Kunyit Organik")
                    )
                )
            )
            for (c in categories) {
                batch.set(categoriesCollection.document(c.categoryId), c)
            }

            // 3. Seed Farmers
            val farmers = listOf(
                Farmer(
                    farmerId = "farmer_bantan_01",
                    farmName = "Poktan Berkah Tani Makmur",
                    ownerName = "H. Ahmad Fauzi",
                    simluhtanId = "14.03.01.2001.001",
                    location = GeoPointLocation(
                        latitude = 1.5412, longitude = 102.1345,
                        fullAddress = "Desa Resam Lapis, Kec. Bantan", kecamatan = "Bantan"
                    ),
                    totalLandAreaHectares = 45.5,
                    isGapCertified = true,
                    ratingAverage = 4.9,
                    totalReviewsCount = 128,
                    avatarUrl = "https://images.unsplash.com/photo-1544717305-2782549b5136?w=200"
                ),
                Farmer(
                    farmerId = "farmer_siakkecil_02",
                    farmName = "Gapoktan Buah Lestari",
                    ownerName = "Suparman",
                    simluhtanId = "14.03.05.2008.004",
                    location = GeoPointLocation(
                        latitude = 1.3211, longitude = 101.9921,
                        fullAddress = "Desa Lubuk Muda, Kec. Siak Kecil", kecamatan = "Siak Kecil"
                    ),
                    totalLandAreaHectares = 30.0,
                    isGapCertified = true,
                    ratingAverage = 4.8,
                    totalReviewsCount = 94,
                    avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200"
                )
            )
            for (f in farmers) {
                batch.set(farmersCollection.document(f.farmerId), f)
            }

            // 4. Seed Enterprise Products
            val products = listOf(
                Product(
                    productId = "prod_nenas_madu",
                    farmerId = "farmer_siakkecil_02",
                    farmerName = "Gapoktan Buah Lestari",
                    farmerKecamatan = "Siak Kecil",
                    name = "Nenas Madu Siak Kecil (Pre-Order Panen)",
                    description = "Nenas madu kualitas premium, rasa manis legit dan segar. Dipetik langsung pada saat kematangan optimal.",
                    imageUrls = listOf("https://images.unsplash.com/photo-1550258987-190a2d41a8ba?w=600"),
                    categoryId = "cat_buah",
                    categoryName = "Buah Segar Daerah",
                    subCategoryName = "Nenas Madu",
                    cultivationType = CultivationType.ORGANIK,
                    stockType = HarvestStockType.PRE_ORDER_HARVEST,
                    grade = ProductGrade.GRADE_A,
                    basePricePerKg = 4500L,
                    wholesaleTiers = listOf(
                        WholesaleTier(100.0, 4200L),
                        WholesaleTier(500.0, 3800L)
                    ),
                    stockKgAvailable = 5000.0,
                    preOrderHarvestDate = System.currentTimeMillis() + 86400000L * 5,
                    ratingAverage = 4.9,
                    reviewCount = 82,
                    soldCountKg = 12400.0,
                    isFeatured = true
                ),
                Product(
                    productId = "prod_bayam_organik",
                    farmerId = "farmer_bantan_01",
                    farmerName = "Poktan Berkah Tani Makmur",
                    farmerKecamatan = "Bantan",
                    name = "Bayam Hijau Organik Super",
                    description = "Bayam cabut segar dibudidayakan secara organik tanpa pestisida kimia. Sertifikasi GAP Kementan.",
                    imageUrls = listOf("https://images.unsplash.com/photo-1576045057995-568f588f82fb?w=600"),
                    categoryId = "cat_horti",
                    categoryName = "Hortikultura & Sayur",
                    subCategoryName = "Sayur Daun",
                    cultivationType = CultivationType.ORGANIK,
                    stockType = HarvestStockType.READY_STOCK,
                    grade = ProductGrade.GRADE_A,
                    basePricePerKg = 8000L,
                    stockKgAvailable = 150.0,
                    ratingAverage = 4.8,
                    reviewCount = 45,
                    soldCountKg = 620.0,
                    isFeatured = true
                ),
                Product(
                    productId = "prod_cabai_merah",
                    farmerId = "farmer_bantan_01",
                    farmerName = "Poktan Berkah Tani Makmur",
                    farmerKecamatan = "Bantan",
                    name = "Cabai Merah Keriting Segar Kebun",
                    description = "Cabai merah keriting grade A, pedas menyengat, tekstur padat tahan simpan.",
                    imageUrls = listOf("https://images.unsplash.com/photo-1588252303782-cb80119abd6d?w=600"),
                    categoryId = "cat_horti",
                    categoryName = "Hortikultura & Sayur",
                    subCategoryName = "Cabai & Terong",
                    cultivationType = CultivationType.KONVENSIONAL,
                    stockType = HarvestStockType.READY_STOCK,
                    grade = ProductGrade.GRADE_A,
                    basePricePerKg = 38000L,
                    wholesaleTiers = listOf(
                        WholesaleTier(50.0, 35000L),
                        WholesaleTier(200.0, 32000L)
                    ),
                    stockKgAvailable = 800.0,
                    ratingAverage = 4.7,
                    reviewCount = 38,
                    soldCountKg = 3100.0,
                    isFeatured = true
                ),
                Product(
                    productId = "prod_kelapa_kupas",
                    farmerId = "farmer_bantan_01",
                    farmerName = "Poktan Berkah Tani Makmur",
                    farmerKecamatan = "Bantan",
                    name = "Kelapa Bulat Kupas Kering Ekspor",
                    description = "Kelapa bulat kupas batok kering kadar air rendah, spesifikasi standar ekspor Selat Malaka.",
                    imageUrls = listOf("https://images.unsplash.com/photo-1525607551316-4a8e16d1f9ba?w=600"),
                    categoryId = "cat_kebun",
                    categoryName = "Perkebunan Rakyat",
                    subCategoryName = "Kelapa Kupas",
                    cultivationType = CultivationType.KONVENSIONAL,
                    stockType = HarvestStockType.READY_STOCK,
                    grade = ProductGrade.GRADE_A,
                    basePricePerKg = 3500L,
                    stockKgAvailable = 25000.0,
                    ratingAverage = 4.9,
                    reviewCount = 110,
                    soldCountKg = 85000.0,
                    isFeatured = true
                )
            )
            for (p in products) {
                batch.set(productsCollection.document(p.productId), p)
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun calculateHaversineDistanceKm(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        if (lat1 == 0.0 || lon1 == 0.0 || lat2 == 0.0 || lon2 == 0.0) return 0.0
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }
}
