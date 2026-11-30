-- ============================================================================
-- 1. USUARIOS (Opcional al inicio, pero deja la base lista para crecer)
-- ============================================================================

CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password_hash TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ============================================================================
-- 2. VEHÍCULOS
-- ============================================================================
CREATE TABLE vehicles (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    alias VARCHAR(80),                          -- Ej: "La Ranger", "Carro diario"
    make VARCHAR(60) NOT NULL,                  -- Marca: Ford, Nissan, etc.
    model VARCHAR(60) NOT NULL,                 -- Modelo: Ranger, Versa, etc.
    year SMALLINT NOT NULL,
    engine_spec VARCHAR(100),                   -- Ej: "2.3L 4 Cil Duratec"
    transmission VARCHAR(40),                   -- Ej: "Automática", "Estándar 5 vel"
    vin VARCHAR(30),                            -- Número de serie (útil en refaccionarias)
    license_plate VARCHAR(20),
    odometer_unit VARCHAR(5) NOT NULL DEFAULT 'km' CHECK (odometer_unit IN ('km', 'mi')),
    current_odometer INTEGER NOT NULL DEFAULT 0 CHECK (current_odometer >= 0),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ============================================================================
-- 3. HISTORIAL DE LECTURAS DE ODÓMETRO
-- Permite calcular promedio de km/semana y proyectar fechas próximas
-- ============================================================================
CREATE TABLE odometer_logs (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehicle_id BIGINT NOT NULL REFERENCES vehicles(id) ON DELETE CASCADE,
    reading INTEGER NOT NULL CHECK (reading >= 0),
    recorded_at DATE NOT NULL DEFAULT CURRENT_DATE,
    notes VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_odometer_logs_vehicle_date ON odometer_logs(vehicle_id, recorded_at DESC);

-- ============================================================================
-- 4. CATÁLOGO DE SISTEMAS / CATEGORÍAS
-- ============================================================================
CREATE TABLE maintenance_categories (
    id SMALLINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(60) UNIQUE NOT NULL,           -- Motor, Transmisión, Frenos, Suspensión, Eléctrico, Llantas
    icon_name VARCHAR(40)
);

-- ============================================================================
-- 5. REGLAS DE MANTENIMIENTO PREVENTIVO (El motor de alertas)
-- ============================================================================
CREATE TABLE maintenance_rules (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehicle_id BIGINT NOT NULL REFERENCES vehicles(id) ON DELETE CASCADE,
    category_id SMALLINT REFERENCES maintenance_categories(id),
    task_name VARCHAR(120) NOT NULL,            -- Ej: "Cambio de aceite y filtro"
    description TEXT,
    
    -- Tipo de regla: cíclica (cada X km/meses) o única (ej. asentamiento a los 1,000 km)
    rule_type VARCHAR(15) NOT NULL DEFAULT 'RECURRING' CHECK (rule_type IN ('RECURRING', 'ONE_TIME')),
    
    -- Intervalos para reglas cíclicas
    interval_distance INTEGER CHECK (interval_distance > 0), -- Ej: 5000
    interval_months SMALLINT CHECK (interval_months > 0),    -- Ej: 6
    
    -- Umbral de aviso amarillo antes de vencer
    warning_distance INTEGER NOT NULL DEFAULT 1000,          -- Avisar 1,000 km antes
    warning_days SMALLINT NOT NULL DEFAULT 30,               -- Avisar 30 días antes
    
    -- Control del último servicio o meta única
    last_service_odometer INTEGER,
    last_service_date DATE,
    target_odometer INTEGER,                    -- Usado si rule_type = 'ONE_TIME'
    target_date DATE,                           -- Usado si rule_type = 'ONE_TIME'
    
    priority VARCHAR(15) NOT NULL DEFAULT 'NORMAL' CHECK (priority IN ('LOW', 'NORMAL', 'CRITICAL')),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_maintenance_rules_vehicle ON maintenance_rules(vehicle_id) WHERE is_active = TRUE;

-- ============================================================================
-- 6. BITÁCORA DE SERVICIOS Y REPARACIONES REALIZADAS
-- ============================================================================
CREATE TABLE service_logs (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehicle_id BIGINT NOT NULL REFERENCES vehicles(id) ON DELETE CASCADE,
    rule_id BIGINT REFERENCES maintenance_rules(id) ON DELETE SET NULL, -- Opcional si fue reparación imprevista
    category_id SMALLINT REFERENCES maintenance_categories(id),
    title VARCHAR(150) NOT NULL,
    odometer_at_service INTEGER NOT NULL CHECK (odometer_at_service >= 0),
    service_date DATE NOT NULL DEFAULT CURRENT_DATE,
    performed_by VARCHAR(20) NOT NULL DEFAULT 'DIY' CHECK (performed_by IN ('DIY', 'WORKSHOP')),
    workshop_name VARCHAR(120),
    parts_used TEXT,                            -- Ej: "Aceite mineral 10W-30, Filtro Fram PH3614"
    parts_cost NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    labor_cost NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    total_cost NUMERIC(10, 2) GENERATED ALWAYS AS (parts_cost + labor_cost) STORED,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_service_logs_vehicle_date ON service_logs(vehicle_id, service_date DESC);

-- ============================================================================
-- 7. FICHA TÉCNICA DE REFACCIONES Y ESPECIFICACIONES (Cheat-sheet en refaccionaria)
-- ============================================================================
CREATE TABLE vehicle_specs (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehicle_id BIGINT NOT NULL REFERENCES vehicles(id) ON DELETE CASCADE,
    spec_group VARCHAR(60) NOT NULL,            -- Ej: "Fluidos", "Filtros", "Llantas", "Encendido"
    spec_key VARCHAR(80) NOT NULL,              -- Ej: "Viscosidad aceite motor", "Código filtro aceite", "Presión llantas"
    spec_value VARCHAR(150) NOT NULL,           -- Ej: "10W-30 Mineral (4.3 L)", "PH3614", "32 PSI"
    notes VARCHAR(255)
);