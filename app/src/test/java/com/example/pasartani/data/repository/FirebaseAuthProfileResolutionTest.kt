package com.example.pasartani.data.repository

import com.example.pasartani.domain.model.AdminProfile
import com.example.pasartani.domain.model.DistributorProfile
import com.example.pasartani.domain.model.UserModel
import com.example.pasartani.domain.model.UserRole
import com.example.pasartani.domain.model.VerificationStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

class FirebaseAuthProfileResolutionTest {

    @Test
    fun existingAdminProfile_returnsOriginalRoleWithoutOverwriting() = runBlocking {
        var createCalls = 0
        val storedAdmin = UserModel(
            uid = "old-doc-id",
            email = "auditor@example.invalid",
            fullName = "Auditor Escrow Bengkalis",
            role = UserRole.ADMIN,
            verificationStatus = VerificationStatus.VERIFIED,
            adminProfile = AdminProfile(agencyDepartment = "Dinas Pertanian Bengkalis")
        )

        val result = resolveUserProfileOnSignIn(
            uid = "uid-admin-1",
            email = "auditor@example.invalid",
            displayName = "Auditor",
            fetchProfile = { UserProfileFetchResult.Found(storedAdmin) },
            createDefaultProfile = { createCalls++ }
        )

        assertTrue(result.isSuccess)
        val user = result.getOrThrow()
        assertEquals("uid-admin-1", user.uid)
        assertEquals(UserRole.ADMIN, user.role)
        assertEquals(VerificationStatus.VERIFIED, user.verificationStatus)
        assertEquals("Dinas Pertanian Bengkalis", user.adminProfile?.agencyDepartment)
        assertEquals(0, createCalls)
    }

    @Test
    fun existingDistributorProfile_returnsOriginalRoleWithoutOverwriting() = runBlocking {
        var createCalls = 0
        val storedDistributor = UserModel(
            uid = "uid-dist-1",
            email = "distributor@example.invalid",
            fullName = "CV Agro Bengkalis",
            role = UserRole.DISTRIBUTOR,
            distributorProfile = DistributorProfile(companyName = "CV Agro Bengkalis")
        )

        val result = resolveUserProfileOnSignIn(
            uid = "uid-dist-1",
            email = "distributor@example.invalid",
            displayName = null,
            fetchProfile = { UserProfileFetchResult.Found(storedDistributor) },
            createDefaultProfile = { createCalls++ }
        )

        assertTrue(result.isSuccess)
        val user = result.getOrThrow()
        assertEquals(UserRole.DISTRIBUTOR, user.role)
        assertEquals("CV Agro Bengkalis", user.distributorProfile?.companyName)
        assertEquals(0, createCalls)
    }

    @Test
    fun missingProfileDocument_createsDefaultPetaniProfileOnce() = runBlocking {
        val createdProfiles = mutableListOf<UserModel>()

        val result = resolveUserProfileOnSignIn(
            uid = "uid-new-1",
            email = "petani.baru@example.invalid",
            displayName = "Budi Petani",
            fetchProfile = { UserProfileFetchResult.NotFound },
            createDefaultProfile = { createdProfiles.add(it) }
        )

        assertTrue(result.isSuccess)
        val user = result.getOrThrow()
        assertEquals("uid-new-1", user.uid)
        assertEquals("petani.baru@example.invalid", user.email)
        assertEquals("Budi Petani", user.fullName)
        assertEquals(UserRole.PETANI, user.role)
        assertEquals(1, createdProfiles.size)
        assertEquals(user, createdProfiles.single())
    }

    @Test
    fun networkFailureDuringProfileFetch_returnsFailureAndDoesNotOverwriteProfile() = runBlocking {
        var createCalls = 0
        val networkError = IOException("Firestore UNAVAILABLE: network timeout")

        val result = resolveUserProfileOnSignIn(
            uid = "uid-admin-1",
            email = "auditor@example.invalid",
            displayName = "Auditor",
            fetchProfile = { throw networkError },
            createDefaultProfile = { createCalls++ }
        )

        assertTrue(result.isFailure)
        val error = result.exceptionOrNull()
        assertNotNull(error)
        assertTrue(error?.message?.contains("Gagal memuat profil pengguna", ignoreCase = true) == true)
        assertEquals(networkError, error?.cause)
        assertEquals(0, createCalls)
    }

    @Test
    fun cancellationExceptionDuringProfileFetch_isRethrownWithoutOverwriting() = runBlocking {
        var createCalls = 0

        try {
            resolveUserProfileOnSignIn(
                uid = "uid-admin-1",
                email = "auditor@example.invalid",
                displayName = "Auditor",
                fetchProfile = { throw CancellationException("Coroutine dibatalkan") },
                createDefaultProfile = { createCalls++ }
            )
            fail("Seharusnya melempar ulang CancellationException")
        } catch (expected: CancellationException) {
            assertEquals("Coroutine dibatalkan", expected.message)
        }

        assertEquals(0, createCalls)
    }

    @Test
    fun unparseableExistingDocument_returnsFailureWithoutOverwriting() = runBlocking {
        var createCalls = 0

        val result = resolveUserProfileOnSignIn(
            uid = "uid-corrupt-1",
            email = "user@example.invalid",
            displayName = "User",
            fetchProfile = { UserProfileFetchResult.Found(null) },
            createDefaultProfile = { createCalls++ }
        )

        assertTrue(result.isFailure)
        assertEquals(0, createCalls)
    }
}
