package com.example.pasartani.data.repository

import com.example.pasartani.domain.model.HarvestListing
import com.example.pasartani.domain.repository.ListingRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseListingRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ListingRepository {

    private val listingsCollection = firestore.collection("harvest_listings")

    override suspend fun getActiveListings(): Result<List<HarvestListing>> {
        return try {
            val snapshot = listingsCollection
                .whereEqualTo("isActive", true)
                .get()
                .await()

            val listings = snapshot.documents.mapNotNull { doc ->
                doc.toObject(HarvestListing::class.java)?.copy(listingId = doc.id)
            }
            Result.success(listings)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeActiveListings(): Flow<List<HarvestListing>> = callbackFlow {
        val listenerRegistration = listingsCollection
            .whereEqualTo("isActive", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val listings = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(HarvestListing::class.java)?.copy(listingId = doc.id)
                } ?: emptyList()
                trySend(listings)
            }

        awaitClose {
            listenerRegistration.remove()
        }
    }

    override suspend fun getListingById(listingId: String): Result<HarvestListing> {
        return try {
            val doc = listingsCollection.document(listingId).get().await()
            val listing = doc.toObject(HarvestListing::class.java)?.copy(listingId = doc.id)
            if (listing != null) {
                Result.success(listing)
            } else {
                Result.failure(NoSuchElementException("Komoditas tidak ditemukan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveListing(listing: HarvestListing): Result<String> {
        return try {
            val docRef = if (listing.listingId.isNotBlank()) {
                listingsCollection.document(listing.listingId)
            } else {
                listingsCollection.document()
            }
            val finalListing = listing.copy(listingId = docRef.id)
            docRef.set(finalListing).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun seedInitialListingsIfEmpty(): Result<Unit> {
        return try {
            val currentListings = listingsCollection.limit(1).get().await()
            if (currentListings.isEmpty) {
                val seedData = listOf(
                    HarvestListing(
                        listingId = "LIST-BKS-0929",
                        farmerId = "usr_poktan_bantan_01",
                        farmerName = "H. Ahmad Fauzi",
                        poktanName = "Poktan Berkah Tani Makmur",
                        commodityName = "Kelapa Bulat Kupas Kering (Kualitas Ekspor)",
                        commodityCategory = "Perkebunan Rakyat",
                        estimatedTonnageAvailable = 25.0,
                        minimumOrderTonnage = 5.0,
                        pricePerTon = 3500000L,
                        harvestDateEstimate = System.currentTimeMillis() + 86400000L * 7,
                        kecamatan = "Bantan",
                        desa = "Resam Lapis",
                        isVerifiedByPPL = true,
                        isActive = true
                    ),
                    HarvestListing(
                        listingId = "LIST-BKS-PINANG-01",
                        farmerId = "usr_poktan_bukitbatu_02",
                        farmerName = "M. Syukri",
                        poktanName = "Poktan Maju Bersama",
                        commodityName = "Pinang Betara Kering Super (Grade A)",
                        commodityCategory = "Komoditas Ekspor",
                        estimatedTonnageAvailable = 15.0,
                        minimumOrderTonnage = 2.0,
                        pricePerTon = 14000000L,
                        harvestDateEstimate = System.currentTimeMillis() + 86400000L * 10,
                        kecamatan = "Bukit Batu",
                        desa = "Sepahat",
                        isVerifiedByPPL = true,
                        isActive = true
                    ),
                    HarvestListing(
                        listingId = "LIST-BKS-NENAS-01",
                        farmerId = "usr_poktan_siakkecil_03",
                        farmerName = "Suparman",
                        poktanName = "Gapoktan Buah Lestari",
                        commodityName = "Nenas Madu Siak Kecil (Manis Segar)",
                        commodityCategory = "Hortikultura Unggulan",
                        estimatedTonnageAvailable = 30.0,
                        minimumOrderTonnage = 3.0,
                        pricePerTon = 4500000L,
                        harvestDateEstimate = System.currentTimeMillis() + 86400000L * 5,
                        kecamatan = "Siak Kecil",
                        desa = "Lubuk Muda",
                        isVerifiedByPPL = true,
                        isActive = true
                    )
                )

                val batch = firestore.batch()
                for (item in seedData) {
                    val ref = listingsCollection.document(item.listingId)
                    batch.set(ref, item)
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
