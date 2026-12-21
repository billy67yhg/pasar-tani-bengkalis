# Pasar Tani Bengkalis — Platform Agribisnis B2B & Rekening Bersama (Escrow)

Source code resmi aplikasi Android **Pasar Tani** — platform perdagangan grosir hasil pertanian (B2B) dan sistem Rekening Bersama (*Escrow*) Kabupaten Bengkalis yang menghubungkan **Petani / Kelompok Tani (Poktan)**, **Distributor Grosir**, dan **Auditor Admin Pemkab**.

---

## Fitur Utama Sistem

1. **Multi-Aktor Terintegrasi Real-Time (Firebase Auth & Cloud Firestore)**
   - **Portal Petani / Poktan:** Katalog komoditas hasil panen (mendukung unggah foto galeri ke Cloud & tautan gambar HTTPS), manajemen penawaran negosiasi grosir, dompet saldo hasil panen, serta pemindai QR/PIN serah terima armada.
   - **Portal Distributor Grosir:** Katalog pasar grosir dengan pencarian & filter per kecamatan di Kab. Bengkalis, pengajuan negosiasi partai besar (MOQ), pembayaran Rekening Bersama (*Escrow*) / *Term of Payment*, Tiket QR resmi, serta konfirmasi penerimaan & cek mutu fisik di gudang.
   - **Portal Admin & Auditor Escrow:** Dashboard analitik tonase lintas kecamatan, verifikasi legalitas & KYC pengguna (SIMLUHTAN / NIB), pengaturan persentase komisi platform (PAD), otorisasi pencairan dana *Escrow*, mediasi sengketa (*Dispute Resolution*), dan ekspor laporan pembukuan.

2. **Sistem Tracking Pengiriman & Logistik B2B 7-Tahap**
   - Pelacakan status berurutan secara *real-time* mulai dari:
     `Menunggu Konfirmasi` $\rightarrow$ `Menunggu Pembayaran Escrow` $\rightarrow$ `Diproses (Panen & Kemas)` $\rightarrow$ `Siap Dijemput di Titik Muat` $\rightarrow$ `Dalam Pengantaran (Darat / Kapal Ro-Ro Bengkalis)` $\rightarrow$ `Tiba & Diterima Pembeli` $\rightarrow$ `Selesai & Dana Cair`.
   - Dilengkapi nomor resi otomatis (`RESI-BKS-...`), identitas armada & sopir, serta *timeline* riwayat perjalanan lengkap dengan stempel waktu.

3. **Tiket QR Code Asli & Kamera Scanner Langsung**
   - Pembuatan tiket QR standar ISO/IEC 18004 menggunakan **ZXing** (`PTB_QR_V1`) dengan proteksi validasi silang ID pesanan.
   - Pemindaian kamera langsung menggunakan **AndroidX CameraX** (dilengkapi kontrol senter/flash, pemindaian gambar QR dari galeri/screenshot, dan cadangan PIN 6-digit).

---

## Teknologi & Arsitektur

- **Bahasa & UI:** Kotlin, Jetpack Compose (Material 3)
- **Arsitektur:** Clean Architecture & MVVM (`domain`, `data`, `presentation`, `core`)
- **Backend & Cloud:** Firebase Authentication, Cloud Firestore, Firebase Cloud Storage, Cloud Functions (TypeScript)
- **Kamera & QR:** AndroidX CameraX (`1.4.0`) & ZXing Core (`3.5.3`)
- **Image Loading:** Coil Compose (`2.7.0`)

### Struktur Direktori Utama
```text
pasartani/
├── app/
│   ├── google-services.example.json   # Contoh template konfigurasi Firebase
│   ├── build.gradle.kts               # Konfigurasi modul aplikasi Android
│   └── src/
│       ├── main/java/com/example/pasartani/
│       │   ├── core/                  # DI (FirebaseModule), QR Codec & CameraX Scanner
│       │   ├── data/                  # Implementasi Repository Firebase & Firestore
│       │   ├── domain/                # Model bisnis, Enum, Kalkulator Logistik Ro-Ro & UseCase
│       │   └── presentation/          # Layar Jetpack Compose (Auth, Petani, Distributor, Admin)
│       └── test/                      # Unit Test logika finansial Escrow, Tracking & QR Codec
├── functions/                         # Firebase Cloud Functions (TypeScript)
├── database/ & prisma/                # Skema referensi database relasional B2B Escrow
├── firestore.rules & storage.rules    # Aturan akses keamanan Firebase
└── build.gradle.kts                   # Konfigurasi root Gradle
```

---

## Panduan Menjalankan Source Code (Android Studio)

1. **Prasyarat:**
   - Android Studio terbaru dengan **JDK 17** dan **Android SDK 35 / 36**.
2. **Konfigurasi Firebase Lokal (`google-services.json`):**
   - Demi keamanan kredensial pada repositori publik, file `app/google-services.json` sengaja tidak disertakan di Git (lihat `.gitignore`).
   - Buat atau buka proyek di [Firebase Console](https://console.firebase.google.com/), daftarkan aplikasi Android dengan package name **`com.example.pasartani`**, aktifkan **Authentication (Email/Password)**, **Cloud Firestore**, dan **Storage**.
   - Unduh file `google-services.json` dari Firebase Console lalu letakkan di lokasi `app/google-services.json` (sejajar dengan `app/google-services.example.json`).
3. **Menjalankan Aplikasi & Unit Test:**
   - Buka folder proyek di Android Studio, tunggu proses *Gradle Sync* selesai, lalu tekan **Run (`app`)**.
   - Atau jalankan melalui terminal:
     ```bash
     # Windows (PowerShell / CMD)
     .\gradlew.bat testDebugUnitTest assembleDebug

     # macOS / Linux
     ./gradlew testDebugUnitTest assembleDebug
     ```
