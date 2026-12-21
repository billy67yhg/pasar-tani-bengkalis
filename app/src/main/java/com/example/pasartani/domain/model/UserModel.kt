package com.example.pasartani.domain.model

/**
 * Data Model Akun Pengguna (Firestore Collection: `users`)
 */
data class UserModel(
    val uid: String = "",
    val email: String = "",
    val fullName: String = "",
    val phoneNumber: String = "",
    val role: UserRole = UserRole.PETANI,
    val profileImageUrl: String = "",
    val verificationStatus: VerificationStatus = VerificationStatus.PENDING,
    val poktanProfile: PoktanProfile? = null,
    val distributorProfile: DistributorProfile? = null,
    val adminProfile: AdminProfile? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Profil Spesifik Kelompok Tani (Kabupaten Bengkalis)
 */
data class PoktanProfile(
    val poktanName: String = "",            // Nama Kelompok Tani (misal: Poktan Berkah Mandiri)
    val simluhtanNumber: String = "",       // Nomor Registrasi SIMLUHTAN Kementan
    val leaderName: String = "",            // Nama Ketua Poktan
    val kecamatan: String = "",             // Contoh: Bengkalis, Bantan, Siak Kecil, Bukit Batu, Mandau, Rupat
    val desaKelurahan: String = "",         // Contoh: Desa Selat Baru, Desa Sungai Alam, dll
    val landAreaHectares: Double = 0.0,     // Total luas lahan garapan kelompok (Hektar)
    val primaryCommodities: List<String> = emptyList(), // Sawit, Kelapa, Pinang, Nenas, dll
    val bankAccount: BankAccount = BankAccount()
)

/**
 * Profil Spesifik Distributor / Eksportir Luar Daerah
 */
data class DistributorProfile(
    val companyName: String = "",           // CV / PT / Firma Dagang
    val nib: String = "",                   // Nomor Induk Berusaha (OSS)
    val npwp: String = "",                  // NPWP Badan / Usaha
    val cityOrigin: String = "",            // Asal kota: Pekanbaru, Dumai, Medan, Batam, dll
    val officeAddress: String = "",
    val warehouseCapacityTon: Double = 0.0
)

/**
 * Profil Spesifik Administrator Platform / Dinas Perdagangan & Pertanian Bengkalis
 */
data class AdminProfile(
    val nipOrEmployeeId: String = "",
    val agencyDepartment: String = "",      // Contoh: Dinas Tanaman Pangan, Hortikultura & Peternakan Kab. Bengkalis
    val escrowPermissionLevel: String = "FULL_ACCESS"
)

data class BankAccount(
    val bankName: String = "",              // Contoh: Bank Riau Kepri Syariah, BRI, Mandiri
    val accountNumber: String = "",
    val accountHolderName: String = ""
)
