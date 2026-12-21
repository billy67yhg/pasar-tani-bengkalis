package com.example.pasartani.presentation.actors.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ============================================================================
// 1. TEMA AKTOR 1: PETANI (MODERN EMERALD & DEEP FOREST + SOFT MINT)
// ============================================================================
val PetaniPrimary = Color(0xFF10B981)       // Modern Emerald Green 500
val PetaniDark = Color(0xFF064E3B)          // Deep Forest 900
val PetaniLight = Color(0xFF34D399)         // Emerald 400
val PetaniContainer = Color(0xFFD1FAE5)     // Soft Mint 100
val PetaniSurface = Color(0xFFF8FAFC)       // Soft Off-White (Slate 50)
val PetaniBorder = Color(0xFFE2E8F0)        // Border Halus 1px (Slate 200)

val EmeraldShimmerGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF059669), // Emerald 600
        Color(0xFF047857), // Emerald 700
        Color(0xFF064E3B)  // Deep Forest 900
    )
)

val EmeraldHeroGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF10B981), // Emerald 500
        Color(0xFF0D9488), // Teal 600
        Color(0xFF14B8A6)  // Teal 500
    )
)

// ============================================================================
// 2. TEMA AKTOR 2: DISTRIBUTOR (OBSIDIAN OCEAN & CYBER TEAL + CLEAN SURFACE)
// ============================================================================
val DistributorPrimary = Color(0xFF0D9488)  // Cyber Teal 600
val DistributorDark = Color(0xFF0F172A)     // Obsidian Ocean 900 (Warna Teks & Header)
val DistributorAccent = Color(0xFF14B8A6)   // Teal Terang 500
val DistributorContainer = Color(0xFFCCFBF1)// Ice Blue / Soft Teal
val DistributorSurface = Color(0xFFF0FDFA)  // Soft Teal / Slate 50 Light Background
val DistributorBorder = Color(0xFFE2E8F0)   // Border Halus 1px (Slate 200)

val OceanTealGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF0D9488), // Cyber Teal
        Color(0xFF10B981)  // Emerald
    )
)

// ============================================================================
// 3. TEMA AKTOR 3: ADMIN PLATFORM (MIDNIGHT SLATE & WARM AMBER + CLEAN SURFACE)
// ============================================================================
val AdminPrimary = Color(0xFF1E293B)        // Midnight Slate (Warna Teks & Header)
val AdminDark = Color(0xFF0F172A)           // Obsidian Dark
val AdminAccent = Color(0xFFF59E0B)         // Warm Amber 500
val AdminAccentLight = Color(0xFFFBBF24)    // Amber 400
val AdminSurface = Color(0xFFF8FAFC)        // Clean Light Slate 50
val AdminBorder = Color(0xFFE2E8F0)         // Border Halus 1px (Slate 200)
val AdminContainer = Color(0xFFFEF3C7)      // Warm Amber Pastel
