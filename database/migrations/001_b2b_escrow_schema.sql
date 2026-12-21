-- ============================================================================
-- PASAR TANI BENGKALIS - B2B ESCROW & WHOLESALE DATABASE MIGRATION
-- Dialect: PostgreSQL 16+ with PostGIS extension
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "postgis";

-- 1. ENUMERASI
DO $$ BEGIN
    CREATE TYPE user_role AS ENUM ('PETANI', 'DISTRIBUTOR', 'ADMIN');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE kyc_status AS ENUM ('UNVERIFIED', 'PENDING', 'VERIFIED', 'REJECTED');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE bengkalis_district AS ENUM (
        'BENGKALIS', 'BANTAN', 'MANDAU', 'PINGGIR', 'BUKIT_BATU',
        'SIAK_KECIL', 'RUPAT', 'RUPAT_UTARA', 'BANDAR_LAKSAMANA',
        'BATHIN_SOLAPAN', 'TALANG_MUANDAU'
    );
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE harvest_status AS ENUM ('PRA_PANEN', 'SIAP_ANGKUT', 'SELESAI_DIAMBIL');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE negotiation_status AS ENUM ('PENDING', 'COUNTER_OFFER', 'ACCEPTED', 'REJECTED', 'EXPIRED');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE order_status AS ENUM (
        'MENUNGGU_PEMBAYARAN_ESCROW', 'DANA_ESCROW_TERKUNCI', 'MENUNGGU_PENJEMPUTAN',
        'PROSES_TIMBANG_MUAT', 'BARANG_DITERIMA_MUTU_VALID', 'SELESAI_DANA_CAIR',
        'DISENGKETAKAN', 'DIBATALKAN'
    );
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE escrow_status AS ENUM ('HELD', 'RELEASED_TO_SELLER', 'REFUNDED_TO_BUYER', 'PARTIALLY_REFUNDED');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE dispute_status AS ENUM ('OPEN', 'UNDER_REVIEW', 'RESOLVED_FULL_REFUND', 'RESOLVED_SPLIT', 'RESOLVED_RELEASE_SELLER', 'REJECTED');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE pickup_location_type AS ENUM ('KEBUN', 'DERMAGA_RORO', 'GUDANG_POKTAN', 'PINGGIR_JALAN_UTAMA');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- ============================================================================
-- 2. TABEL USERS & KYC
-- ============================================================================
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    phone_number VARCHAR(20) UNIQUE NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role user_role NOT NULL,
    kyc_status kyc_status DEFAULT 'UNVERIFIED',
    district bengkalis_district NOT NULL,
    address TEXT NOT NULL,
    identity_number VARCHAR(30), -- NIK KTP
    ktp_photo_url TEXT,
    poktan_name VARCHAR(150),
    company_name VARCHAR(150),
    is_suspended BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_users_phone ON users(phone_number);
CREATE INDEX IF NOT EXISTS idx_users_role_district ON users(role, district);

-- ============================================================================
-- 3. TABEL TITIK KUMPUL PENJEMPUTAN (PICKUP POINTS)
-- ============================================================================
CREATE TABLE IF NOT EXISTS pickup_points (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(200) NOT NULL,
    type pickup_location_type DEFAULT 'KEBUN',
    district bengkalis_district NOT NULL,
    address_details TEXT NOT NULL,
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    access_notes TEXT,
    location_geom GEOMETRY(Point, 4326),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_pickup_points_district ON pickup_points(district);
CREATE INDEX IF NOT EXISTS idx_pickup_points_geom ON pickup_points USING GIST (location_geom);

-- ============================================================================
-- 4. TABEL PRODUK KOMODITAS GROSIR (PRODUCTS)
-- ============================================================================
CREATE TABLE IF NOT EXISTS products (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    farmer_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    pickup_point_id UUID NOT NULL REFERENCES pickup_points(id) ON DELETE RESTRICT,
    name VARCHAR(200) NOT NULL,
    variety VARCHAR(100),
    description TEXT NOT NULL,
    images TEXT[] DEFAULT ARRAY[]::TEXT[],
    price_per_kg DECIMAL(12, 2) NOT NULL CHECK (price_per_kg > 0),
    min_order_kg INT NOT NULL CHECK (min_order_kg > 0),
    available_stock_kg INT NOT NULL CHECK (available_stock_kg >= 0),
    harvest_status harvest_status DEFAULT 'PRA_PANEN',
    estimated_harvest TIMESTAMP WITH TIME ZONE,
    is_published BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_products_farmer ON products(farmer_id);
CREATE INDEX IF NOT EXISTS idx_products_status ON products(harvest_status, is_published);

-- ============================================================================
-- 5. TABEL PROPOSAL TAWAR-MENAWAR B2B (NEGOTIATIONS)
-- ============================================================================
CREATE TABLE IF NOT EXISTS negotiations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    buyer_id UUID NOT NULL REFERENCES users(id),
    seller_id UUID NOT NULL REFERENCES users(id),
    offered_price_per_kg DECIMAL(12, 2) NOT NULL CHECK (offered_price_per_kg > 0),
    requested_volume_kg INT NOT NULL CHECK (requested_volume_kg > 0),
    last_counter_by user_role NOT NULL,
    status negotiation_status DEFAULT 'PENDING',
    valid_until TIMESTAMP WITH TIME ZONE NOT NULL,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_negotiations_buyer ON negotiations(buyer_id, status);
CREATE INDEX IF NOT EXISTS idx_negotiations_seller ON negotiations(seller_id, status);

-- ============================================================================
-- 6. TABEL PESANAN & POTONGAN PLATFORM FEE (3% - 5%) (ORDERS)
-- ============================================================================
CREATE TABLE IF NOT EXISTS orders (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    order_number VARCHAR(50) UNIQUE NOT NULL,
    buyer_id UUID NOT NULL REFERENCES users(id),
    seller_id UUID NOT NULL REFERENCES users(id),
    product_id UUID NOT NULL REFERENCES products(id),
    negotiation_id UUID UNIQUE REFERENCES negotiations(id),
    quantity_kg INT NOT NULL CHECK (quantity_kg > 0),
    agreed_price_per_kg DECIMAL(12, 2) NOT NULL CHECK (agreed_price_per_kg > 0),
    gross_amount DECIMAL(14, 2) NOT NULL,
    
    -- SKEMA PEMOTONGAN PLATFORM FEE (3.00% - 5.00%)
    platform_fee_percent DECIMAL(4, 2) NOT NULL CHECK (platform_fee_percent >= 3.00 AND platform_fee_percent <= 5.00),
    platform_fee_amount DECIMAL(14, 2) NOT NULL,
    net_farmer_amount DECIMAL(14, 2) NOT NULL,

    status order_status DEFAULT 'MENUNGGU_PEMBAYARAN_ESCROW',
    pickup_qr_code_token VARCHAR(100) UNIQUE NOT NULL DEFAULT uuid_generate_v4()::text,
    pickup_pin_code VARCHAR(10) NOT NULL,
    pickup_schedule_date TIMESTAMP WITH TIME ZONE,
    verified_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_orders_number ON orders(order_number);
CREATE INDEX IF NOT EXISTS idx_orders_buyer ON orders(buyer_id, status);
CREATE INDEX IF NOT EXISTS idx_orders_seller ON orders(seller_id, status);

-- ============================================================================
-- 7. TABEL TRANSAKSI REKENING BERSAMA (ESCROW TRANSACTIONS)
-- ============================================================================
CREATE TABLE IF NOT EXISTS escrow_transactions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    order_id UUID UNIQUE NOT NULL REFERENCES orders(id) ON DELETE RESTRICT,
    payment_gateway_ref VARCHAR(100),
    virtual_account VARCHAR(50),
    total_amount DECIMAL(14, 2) NOT NULL,
    fee_amount_deducted DECIMAL(14, 2) NOT NULL,
    seller_payout_amount DECIMAL(14, 2) NOT NULL,
    status escrow_status DEFAULT 'HELD',
    held_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    released_at TIMESTAMP WITH TIME ZONE,
    refunded_at TIMESTAMP WITH TIME ZONE,
    proof_receipt_url TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_escrow_status ON escrow_transactions(status);

-- ============================================================================
-- 8. TABEL MEDIASI SENGKETA (DISPUTES)
-- ============================================================================
CREATE TABLE IF NOT EXISTS disputes (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    order_id UUID UNIQUE NOT NULL REFERENCES orders(id),
    filed_by_id UUID NOT NULL REFERENCES users(id),
    resolved_by_id UUID REFERENCES users(id),
    reason TEXT NOT NULL,
    evidence_photos TEXT[] DEFAULT ARRAY[]::TEXT[],
    demanded_refund_amt DECIMAL(14, 2),
    admin_resolution dispute_status DEFAULT 'OPEN',
    resolution_note TEXT,
    refund_amount DECIMAL(14, 2),
    released_amount DECIMAL(14, 2),
    resolved_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_disputes_resolution ON disputes(admin_resolution);

-- ============================================================================
-- 9. TABEL DOMPET DIGITAL PETANI & PENCAIRAN (WALLETS & WITHDRAWALS)
-- ============================================================================
CREATE TABLE IF NOT EXISTS wallets (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID UNIQUE NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    active_balance DECIMAL(14, 2) DEFAULT 0.00 NOT NULL,
    bank_name VARCHAR(100) NOT NULL, -- e.g. "Bank Riau Kepri Syariah", "BRI"
    account_number VARCHAR(50) NOT NULL,
    account_holder_name VARCHAR(150) NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS withdrawals (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    wallet_id UUID NOT NULL REFERENCES wallets(id) ON DELETE CASCADE,
    amount DECIMAL(14, 2) NOT NULL CHECK (amount > 0),
    status VARCHAR(30) DEFAULT 'PENDING',
    transfer_receipt_url TEXT,
    requested_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX IF NOT EXISTS idx_withdrawals_status ON withdrawals(status);
