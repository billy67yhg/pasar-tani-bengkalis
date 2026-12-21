package com.example.pasartani.presentation.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.painterResource
import com.example.pasartani.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Yard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasartani.core.di.RepositoryModule
import com.example.pasartani.domain.model.BankAccount
import com.example.pasartani.domain.model.DistributorProfile
import com.example.pasartani.domain.model.PoktanProfile
import com.example.pasartani.domain.model.UserModel
import com.example.pasartani.domain.model.UserRole
import com.example.pasartani.domain.model.VerificationStatus
import com.example.pasartani.presentation.actors.B2BActorRole
import com.example.pasartani.presentation.actors.theme.AdminAccent
import com.example.pasartani.presentation.actors.theme.AdminDark
import com.example.pasartani.presentation.actors.theme.DistributorDark
import com.example.pasartani.presentation.actors.theme.DistributorPrimary
import com.example.pasartani.presentation.actors.theme.PetaniDark
import com.example.pasartani.presentation.actors.theme.PetaniPrimary
import com.example.pasartani.presentation.theme.CardBorder
import com.example.pasartani.presentation.theme.PureWhite
import com.example.pasartani.presentation.theme.SurfaceBackground
import kotlinx.coroutines.launch

/**
 * Halaman Masuk & Pendaftaran Akun Terintegrasi Langsung ke Firebase
 * Pasar Tani Bengkalis (B2B Multi-Aktor)
 * 
 * Mendukung Registrasi Terpisah untuk 2 Aktor Utama:
 * 1. Petani / Kelompok Tani (Kabupaten Bengkalis)
 * 2. Distributor / Pedagang Grosir / Eksportir
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun B2BMultiActorLoginScreen(
    onLoginSuccess: (B2BActorRole) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    // Mode: false = Masuk (Login), true = Daftar (Register)
    var isRegisterMode by remember { mutableStateOf(false) }

    // Tab Aktor Pilihan (Untuk Register & Filter Login)
    var selectedRole by remember { mutableStateOf(B2BActorRole.PETANI) }

    // --- State Form Masuk (Login) ---
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var isLoginPasswordVisible by remember { mutableStateOf(false) }

    // --- State Form Registrasi UMUM ---
    var regFullName by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regConfirmPassword by remember { mutableStateOf("") }
    var isRegPasswordVisible by remember { mutableStateOf(false) }

    // --- State Form Registrasi Spesifik PETANI / POKTAN ---
    var petaniPoktanName by remember { mutableStateOf("") }
    var petaniKecamatan by remember { mutableStateOf("Bantan") }
    var petaniDesa by remember { mutableStateOf("") }
    var petaniCommodities by remember { mutableStateOf("") }
    var petaniBankName by remember { mutableStateOf("Bank Riau Kepri Syariah") }
    var petaniBankAccountNumber by remember { mutableStateOf("") }
    var isKecamatanExpanded by remember { mutableStateOf(false) }

    val bengkalisDistricts = listOf(
        "Bantan",
        "Bengkalis",
        "Bukit Batu",
        "Siak Kecil",
        "Bandar Laksamana",
        "Mandau",
        "Pinggir",
        "Bathin Solapan",
        "Talang Muandau",
        "Rupat",
        "Rupat Utara"
    )

    // --- State Form Registrasi Spesifik DISTRIBUTOR / GROSIR ---
    var distCompanyName by remember { mutableStateOf("") }
    var distNibNpwp by remember { mutableStateOf("") }
    var distCityOrigin by remember { mutableStateOf("Pekanbaru") }
    var distOfficeAddress by remember { mutableStateOf("") }

    // Async State
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successNotification by remember { mutableStateOf<String?>(null) }

    // Tema Warna Dinamis Berdasarkan Aktor yang Dipilih
    val currentThemeColor = when (selectedRole) {
        B2BActorRole.PETANI -> PetaniPrimary
        B2BActorRole.DISTRIBUTOR -> DistributorPrimary
        B2BActorRole.ADMIN -> AdminAccent
    }

    val currentDarkColor = when (selectedRole) {
        B2BActorRole.PETANI -> PetaniDark
        B2BActorRole.DISTRIBUTOR -> DistributorDark
        B2BActorRole.ADMIN -> AdminDark
    }

    val modernInputColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = currentThemeColor,
        unfocusedBorderColor = Color(0xFFE2E8F0),
        focusedContainerColor = PureWhite,
        unfocusedContainerColor = Color(0xFFF8FAFC)
    )

    // Eksekusi Login Firebase
    fun handleFirebaseLogin() {
        val email = loginEmail.trim()
        val pass = loginPassword.trim()

        if (email.isBlank() || pass.isBlank()) {
            errorMessage = "Silakan masukkan email dan kata sandi akun Anda."
            return
        }

        isLoading = true
        errorMessage = null
        successNotification = null

        coroutineScope.launch {
            val result = RepositoryModule.authRepository.signIn(email, pass)
            isLoading = false
            result.onSuccess { user ->
                val destinationRole = when (user.role) {
                    UserRole.PETANI -> B2BActorRole.PETANI
                    UserRole.DISTRIBUTOR -> B2BActorRole.DISTRIBUTOR
                    UserRole.ADMIN -> B2BActorRole.ADMIN
                }
                onLoginSuccess(destinationRole)
            }.onFailure { ex ->
                errorMessage = ex.message ?: "Gagal masuk. Periksa kembali email dan kata sandi Anda."
            }
        }
    }

    // Eksekusi Registrasi Petani Baru ke Firebase
    fun handleRegisterPetani() {
        val fullName = regFullName.trim()
        val poktanName = petaniPoktanName.trim()
        val phone = regPhone.trim()
        val email = regEmail.trim()
        val pass = regPassword.trim()
        val confirmPass = regConfirmPassword.trim()
        val desa = petaniDesa.trim()

        if (fullName.isBlank()) {
            errorMessage = "Nama lengkap / nama ketua wajib diisi."
            return
        }
        if (poktanName.isBlank()) {
            errorMessage = "Nama Kelompok Tani (Poktan) wajib diisi."
            return
        }
        if (phone.isBlank()) {
            errorMessage = "Nomor WhatsApp aktif wajib diisi."
            return
        }
        if (email.isBlank() || !email.contains("@")) {
            errorMessage = "Silakan masukkan alamat email yang valid."
            return
        }
        if (pass.length < 6) {
            errorMessage = "Kata sandi minimal 6 karakter sesuai standar keamanan."
            return
        }
        if (pass != confirmPass) {
            errorMessage = "Konfirmasi kata sandi tidak cocok."
            return
        }

        val parsedCommodities = if (petaniCommodities.isNotBlank()) {
            petaniCommodities.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            listOf("Kelapa Bulat", "Sawit", "Pinang")
        }

        val poktanProfile = PoktanProfile(
            poktanName = poktanName,
            simluhtanNumber = "",
            leaderName = fullName,
            kecamatan = petaniKecamatan,
            desaKelurahan = desa.ifBlank { "Desa Pusat Tani" },
            landAreaHectares = 0.0,
            primaryCommodities = parsedCommodities,
            bankAccount = BankAccount(
                bankName = petaniBankName.ifBlank { "Bank Riau Kepri Syariah" },
                accountNumber = petaniBankAccountNumber.trim(),
                accountHolderName = fullName
            )
        )

        val newUser = UserModel(
            uid = "",
            email = email,
            fullName = fullName,
            phoneNumber = phone,
            role = UserRole.PETANI,
            verificationStatus = VerificationStatus.VERIFIED,
            poktanProfile = poktanProfile
        )

        isLoading = true
        errorMessage = null
        successNotification = null

        coroutineScope.launch {
            val result = RepositoryModule.authRepository.register(newUser, pass)
            isLoading = false
            result.onSuccess {
                onLoginSuccess(B2BActorRole.PETANI)
            }.onFailure { ex ->
                errorMessage = ex.message ?: "Gagal mendaftarkan akun Petani. Silakan coba kembali."
            }
        }
    }

    // Eksekusi Registrasi Distributor Baru ke Firebase
    fun handleRegisterDistributor() {
        val picName = regFullName.trim()
        val companyName = distCompanyName.trim()
        val phone = regPhone.trim()
        val city = distCityOrigin.trim()
        val address = distOfficeAddress.trim()
        val email = regEmail.trim()
        val pass = regPassword.trim()
        val confirmPass = regConfirmPassword.trim()

        if (picName.isBlank()) {
            errorMessage = "Nama penanggung jawab (PIC) wajib diisi."
            return
        }
        if (companyName.isBlank()) {
            errorMessage = "Nama badan usaha / perusahaan wajib diisi."
            return
        }
        if (phone.isBlank()) {
            errorMessage = "Nomor WhatsApp aktif wajib diisi."
            return
        }
        if (email.isBlank() || !email.contains("@")) {
            errorMessage = "Silakan masukkan alamat email yang valid."
            return
        }
        if (pass.length < 6) {
            errorMessage = "Kata sandi minimal 6 karakter."
            return
        }
        if (pass != confirmPass) {
            errorMessage = "Konfirmasi kata sandi tidak cocok."
            return
        }

        val distributorProfile = DistributorProfile(
            companyName = companyName,
            nib = distNibNpwp.trim(),
            npwp = distNibNpwp.trim(),
            cityOrigin = city.ifBlank { "Pekanbaru" },
            officeAddress = address.ifBlank { "Alamat Gudang Penampungan" },
            warehouseCapacityTon = 0.0
        )

        val newUser = UserModel(
            uid = "",
            email = email,
            fullName = picName,
            phoneNumber = phone,
            role = UserRole.DISTRIBUTOR,
            verificationStatus = VerificationStatus.VERIFIED,
            distributorProfile = distributorProfile
        )

        isLoading = true
        errorMessage = null
        successNotification = null

        coroutineScope.launch {
            val result = RepositoryModule.authRepository.register(newUser, pass)
            isLoading = false
            result.onSuccess {
                onLoginSuccess(B2BActorRole.DISTRIBUTOR)
            }.onFailure { ex ->
                errorMessage = ex.message ?: "Gagal mendaftarkan akun Distributor. Silakan coba kembali."
            }
        }
    }

    Scaffold(
        containerColor = SurfaceBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Branding Pasar Tani Bengkalis
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(currentDarkColor, currentThemeColor)
                        )
                    )
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(PureWhite)
                            .border(3.dp, PureWhite, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_app_logo),
                            contentDescription = "Logo Pasar Tani Bengkalis",
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "PASAR TANI BENGKALIS",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        color = PureWhite
                    )

                    Text(
                        text = "Platform Perdagangan Grosir & Rekening Bersama Escrow Bengkalis",
                        fontSize = 12.sp,
                        color = PureWhite.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Badge Koneksi Firebase Aktif
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite.copy(alpha = 0.25f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Sistem Terkoneksi • Pasar Tani Bengkalis",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                        }
                    }
                }
            }

            // Body Konten Form
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Modern Segmented Control Bar (Masuk vs Daftar Baru)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (!isRegisterMode) PureWhite else Color.Transparent,
                            shadowElevation = if (!isRegisterMode) 2.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    isRegisterMode = false
                                    errorMessage = null
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 11.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Login,
                                    contentDescription = null,
                                    tint = if (!isRegisterMode) currentThemeColor else Color.Gray,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Masuk ke Akun",
                                    fontSize = 13.sp,
                                    fontWeight = if (!isRegisterMode) FontWeight.Bold else FontWeight.Medium,
                                    color = if (!isRegisterMode) currentThemeColor else Color.Gray
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isRegisterMode) PureWhite else Color.Transparent,
                            shadowElevation = if (isRegisterMode) 2.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    isRegisterMode = true
                                    errorMessage = null
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 11.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PersonAdd,
                                    contentDescription = null,
                                    tint = if (isRegisterMode) currentThemeColor else Color.Gray,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Pendaftaran Baru",
                                    fontSize = 13.sp,
                                    fontWeight = if (isRegisterMode) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isRegisterMode) currentThemeColor else Color.Gray
                                )
                            }
                        }
                    }
                }

                // Alert Error
                if (errorMessage != null) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = errorMessage ?: "",
                                fontSize = 12.sp,
                                color = Color(0xFFB91C1C),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // ============================================================
                // KONDISI 1: FORMULIR PENDAFTARAN AKUN BARU (REGISTER)
                // ============================================================
                if (isRegisterMode) {
                    // Pilihan Peran untuk Registrasi: PETANI vs DISTRIBUTOR
                    Text(
                        text = "PILIH PERAN YANG INGIN DIDAFTARKAN:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Opsi 1: Petani
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedRole == B2BActorRole.PETANI) Color(0xFFF0FDF4) else PureWhite
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                if (selectedRole == B2BActorRole.PETANI) 2.dp else 1.dp,
                                if (selectedRole == B2BActorRole.PETANI) PetaniPrimary else CardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    selectedRole = B2BActorRole.PETANI
                                    errorMessage = null
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (selectedRole == B2BActorRole.PETANI) PetaniPrimary else Color(0xFFDCFCE7)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Agriculture,
                                        contentDescription = null,
                                        tint = if (selectedRole == B2BActorRole.PETANI) PureWhite else PetaniPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "1. Petani / Poktan",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedRole == B2BActorRole.PETANI) PetaniDark else Color.DarkGray
                                )
                                Text(
                                    text = "Mitra Tani Bengkalis",
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Opsi 2: Distributor
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedRole == B2BActorRole.DISTRIBUTOR) Color(0xFFF0FDFA) else PureWhite
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                if (selectedRole == B2BActorRole.DISTRIBUTOR) 2.dp else 1.dp,
                                if (selectedRole == B2BActorRole.DISTRIBUTOR) DistributorPrimary else CardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    selectedRole = B2BActorRole.DISTRIBUTOR
                                    errorMessage = null
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (selectedRole == B2BActorRole.DISTRIBUTOR) DistributorPrimary else Color(0xFFCCFBF1)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalShipping,
                                        contentDescription = null,
                                        tint = if (selectedRole == B2BActorRole.DISTRIBUTOR) PureWhite else DistributorPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "2. Distributor Grosir",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedRole == B2BActorRole.DISTRIBUTOR) DistributorDark else Color.DarkGray
                                )
                                Text(
                                    text = "Pembeli Borongan & Nego",
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Card Formulir Pendaftaran Sesuai Peran yang Dipilih
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = if (selectedRole == B2BActorRole.PETANI) {
                                    "🌾 Pendaftaran Akun Petani / Kelompok Tani"
                                } else {
                                    "🏢 Pendaftaran Akun Distributor / Grosir"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = currentDarkColor
                            )

                            // 1. FORM REGISTRASI KHUSUS PETANI
                            if (selectedRole == B2BActorRole.PETANI) {
                                OutlinedTextField(
                                    value = regFullName,
                                    onValueChange = { regFullName = it },
                                    label = { Text("Nama Lengkap Ketua / Petani *") },
                                    placeholder = { Text("Contoh: H. Ahmad Fauzi") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = currentThemeColor) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = modernInputColors,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = petaniPoktanName,
                                    onValueChange = { petaniPoktanName = it },
                                    label = { Text("Nama Kelompok Tani (Poktan) *") },
                                    placeholder = { Text("Contoh: Poktan Berkah Tani Makmur") },
                                    leadingIcon = { Icon(Icons.Default.Yard, contentDescription = null, tint = currentThemeColor) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = modernInputColors,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = regPhone,
                                    onValueChange = { regPhone = it },
                                    label = { Text("Nomor WhatsApp Aktif *") },
                                    placeholder = { Text("Contoh: 085271882233") },
                                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = currentThemeColor) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = modernInputColors,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Pilihan Dropdown Kecamatan Bengkalis
                                ExposedDropdownMenuBox(
                                    expanded = isKecamatanExpanded,
                                    onExpandedChange = { isKecamatanExpanded = it }
                                ) {
                                    OutlinedTextField(
                                        value = "Kec. $petaniKecamatan (Kab. Bengkalis)",
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Kecamatan Domisili Kebun *") },
                                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = currentThemeColor) },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isKecamatanExpanded) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = modernInputColors,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable, true)
                                    )
                                    ExposedDropdownMenu(
                                        expanded = isKecamatanExpanded,
                                        onDismissRequest = { isKecamatanExpanded = false }
                                    ) {
                                        bengkalisDistricts.forEach { dist ->
                                            DropdownMenuItem(
                                                text = { Text("Kecamatan $dist") },
                                                onClick = {
                                                    petaniKecamatan = dist
                                                    isKecamatanExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = petaniDesa,
                                    onValueChange = { petaniDesa = it },
                                    label = { Text("Desa / Alamat Lahan Panen") },
                                    placeholder = { Text("Contoh: Desa Selat Baru, Jl. Poros KM 5") },
                                    leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, tint = currentThemeColor) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = modernInputColors,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = petaniCommodities,
                                    onValueChange = { petaniCommodities = it },
                                    label = { Text("Komoditas Utama (Pisahkan koma)") },
                                    placeholder = { Text("Contoh: Kelapa, Pinang, Nanas, Sawit") },
                                    leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null, tint = currentThemeColor) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = modernInputColors,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = petaniBankAccountNumber,
                                    onValueChange = { petaniBankAccountNumber = it },
                                    label = { Text("Nomor Rekening Bank (Untuk Pencairan Dana)") },
                                    placeholder = { Text("Contoh: Bank Riau Kepri / BRI - 101-21-99881") },
                                    leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null, tint = currentThemeColor) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = modernInputColors,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // 2. FORM REGISTRASI KHUSUS DISTRIBUTOR
                            if (selectedRole == B2BActorRole.DISTRIBUTOR) {
                                OutlinedTextField(
                                    value = regFullName,
                                    onValueChange = { regFullName = it },
                                    label = { Text("Nama Penanggung Jawab (PIC) *") },
                                    placeholder = { Text("Contoh: Hendra Kusuma, S.E.") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = currentThemeColor) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = modernInputColors,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = distCompanyName,
                                    onValueChange = { distCompanyName = it },
                                    label = { Text("Nama Usaha / Perusahaan (PT/CV/UD) *") },
                                    placeholder = { Text("Contoh: PT. Agro Selat Malaka Mandiri") },
                                    leadingIcon = { Icon(Icons.Default.Business, contentDescription = null, tint = currentThemeColor) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = modernInputColors,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = regPhone,
                                    onValueChange = { regPhone = it },
                                    label = { Text("Nomor WhatsApp Aktif *") },
                                    placeholder = { Text("Contoh: 081276543210") },
                                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = currentThemeColor) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = modernInputColors,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = distCityOrigin,
                                    onValueChange = { distCityOrigin = it },
                                    label = { Text("Asal Kota / Wilayah Distribusi *") },
                                    placeholder = { Text("Contoh: Pekanbaru / Dumai / Medan") },
                                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = currentThemeColor) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = modernInputColors,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = distOfficeAddress,
                                    onValueChange = { distOfficeAddress = it },
                                    label = { Text("Alamat Kantor / Gudang Penampungan") },
                                    placeholder = { Text("Contoh: Jl. Tuanku Tambusai No. 88") },
                                    leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, tint = currentThemeColor) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = modernInputColors,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = distNibNpwp,
                                    onValueChange = { distNibNpwp = it },
                                    label = { Text("Nomor Induk Berusaha (NIB) / NPWP (Opsional)") },
                                    placeholder = { Text("Contoh: 0220109823145") },
                                    leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = currentThemeColor) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = modernInputColors,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // KREDENSIAL AKUN (Email & Password)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = "KREDENSIAL LOGIN AKUN:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )

                            OutlinedTextField(
                                value = regEmail,
                                onValueChange = { regEmail = it },
                                label = { Text("Email Akun Baru *") },
                                placeholder = { Text("Contoh: nama@domain.com") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = currentThemeColor) },
                                shape = RoundedCornerShape(12.dp),
                                colors = modernInputColors,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = regPassword,
                                onValueChange = { regPassword = it },
                                label = { Text("Kata Sandi (Minimal 6 karakter) *") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = currentThemeColor) },
                                shape = RoundedCornerShape(12.dp),
                                colors = modernInputColors,
                                trailingIcon = {
                                    IconButton(onClick = { isRegPasswordVisible = !isRegPasswordVisible }) {
                                        Icon(
                                            imageVector = if (isRegPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = null
                                        )
                                    }
                                },
                                visualTransformation = if (isRegPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = regConfirmPassword,
                                onValueChange = { regConfirmPassword = it },
                                label = { Text("Ulangi Kata Sandi *") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = currentThemeColor) },
                                shape = RoundedCornerShape(12.dp),
                                colors = modernInputColors,
                                visualTransformation = if (isRegPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Tombol Submit Registrasi
                            Button(
                                onClick = {
                                    if (selectedRole == B2BActorRole.PETANI) {
                                        handleRegisterPetani()
                                    } else {
                                        handleRegisterDistributor()
                                    }
                                },
                                enabled = !isLoading,
                                colors = ButtonDefaults.buttonColors(containerColor = currentThemeColor),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Mendaftarkan Akun...", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                                } else {
                                    Text(
                                        text = if (selectedRole == B2BActorRole.PETANI) "Daftarkan Akun Petani" else "Daftarkan Akun Distributor",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PureWhite
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                // ============================================================
                // KONDISI 2: FORMULIR MASUK AKUN (LOGIN LANGSUNG KE FIREBASE)
                // ============================================================
                } else {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Selamat Datang Kembali",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = "Masuk untuk mengakses portal transaksi hasil panen",
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B),
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }

                            // Input Email Akun
                            OutlinedTextField(
                                value = loginEmail,
                                onValueChange = { loginEmail = it },
                                label = { Text("Email Akun Terdaftar") },
                                placeholder = { Text("contoh: petani@bengkalis.id") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Email,
                                        contentDescription = null,
                                        tint = currentThemeColor
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = currentThemeColor,
                                    unfocusedBorderColor = Color(0xFFE2E8F0),
                                    focusedContainerColor = PureWhite,
                                    unfocusedContainerColor = Color(0xFFF8FAFC)
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Input Kata Sandi
                            OutlinedTextField(
                                value = loginPassword,
                                onValueChange = { loginPassword = it },
                                label = { Text("Kata Sandi") },
                                placeholder = { Text("Masukkan kata sandi akun") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = currentThemeColor
                                    )
                                },
                                trailingIcon = {
                                    IconButton(onClick = { isLoginPasswordVisible = !isLoginPasswordVisible }) {
                                        Icon(
                                            imageVector = if (isLoginPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = "Lihat Sandi",
                                            tint = Color.Gray
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = currentThemeColor,
                                    unfocusedBorderColor = Color(0xFFE2E8F0),
                                    focusedContainerColor = PureWhite,
                                    unfocusedContainerColor = Color(0xFFF8FAFC)
                                ),
                                visualTransformation = if (isLoginPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Tombol Masuk Utama
                            Button(
                                onClick = { handleFirebaseLogin() },
                                enabled = !isLoading,
                                colors = ButtonDefaults.buttonColors(containerColor = currentThemeColor),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 1.dp),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Memverifikasi Akun...", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                                } else {
                                    Text("Masuk ke Pasar Tani Bengkalis", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Ajakan Pendaftaran jika Belum Memiliki Akun
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                isRegisterMode = true
                                errorMessage = null
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Belum punya akun Pasar Tani?",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Text(
                                    text = "Daftar gratis sebagai Petani Lokal atau Distributor Grosir sekarang",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                            Text(
                                text = "Daftar Baru »",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PetaniPrimary
                            )
                        }
                    }
                }

                // Footer Bantuan Posko Pasar Tani Bengkalis
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.HeadsetMic, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Posko Layanan Pasar Tani Bengkalis: 0812-6889-2110 (WhatsApp)",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
