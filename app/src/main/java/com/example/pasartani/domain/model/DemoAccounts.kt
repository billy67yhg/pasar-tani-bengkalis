package com.example.pasartani.domain.model

/** Synthetic, non-functional profile examples for development and UI previews. */
object DemoAccounts {
    val PETANI_ACCOUNT = UserModel(
        uid = "synthetic-farmer",
        email = "farmer@example.invalid",
        fullName = "Contoh Petani",
        role = UserRole.PETANI,
        poktanProfile = PoktanProfile(
            poktanName = "Kelompok Tani Contoh",
            leaderName = "Contoh Petani",
            kecamatan = "Contoh",
            desaKelurahan = "Desa Contoh",
            primaryCommodities = listOf("Komoditas Contoh")
        )
    )

    val DISTRIBUTOR_ACCOUNT = UserModel(
        uid = "synthetic-distributor",
        email = "distributor@example.invalid",
        fullName = "Contoh Distributor",
        role = UserRole.DISTRIBUTOR,
        distributorProfile = DistributorProfile(
            companyName = "Perusahaan Contoh",
            cityOrigin = "Kota Contoh"
        )
    )

    val ADMIN_ACCOUNT = UserModel(
        uid = "synthetic-admin",
        email = "admin@example.invalid",
        fullName = "Contoh Administrator",
        role = UserRole.ADMIN,
        adminProfile = AdminProfile(
            agencyDepartment = "Instansi Contoh",
            escrowPermissionLevel = "NONE"
        )
    )

    val ALL_DEMO_ACCOUNTS = listOf(
        PETANI_ACCOUNT,
        DISTRIBUTOR_ACCOUNT,
        ADMIN_ACCOUNT
    )
}
