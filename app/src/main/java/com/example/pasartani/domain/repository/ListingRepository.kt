package com.example.pasartani.domain.repository

import com.example.pasartani.domain.model.HarvestListing
import kotlinx.coroutines.flow.Flow

/**
 * Interface Repository untuk Pengelolaan Kapasitas Panen Komoditas Bengkalis
 * Firestore Collection: `harvest_listings`
 */
interface ListingRepository {
    suspend fun getActiveListings(): Result<List<HarvestListing>>
    fun observeActiveListings(): Flow<List<HarvestListing>>
    suspend fun getListingById(listingId: String): Result<HarvestListing>
    suspend fun saveListing(listing: HarvestListing): Result<String>
    suspend fun seedInitialListingsIfEmpty(): Result<Unit>
}
