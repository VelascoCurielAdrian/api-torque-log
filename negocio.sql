-- ============================================================================
-- 1. USUARIOS
-- ============================================================================

CREATE TABLE usuarios (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre_completo VARCHAR(120) NOT NULL,
    correo VARCHAR(150) UNIQUE NOT NULL,
    hash_contrasena TEXT NOT NULL,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ============================================================================
-- 2. VEHÍCULOS
-- ============================================================================

CREATE TABLE vehiculos (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id BIGINT REFERENCES usuarios(id) ON DELETE CASCADE,
    alias VARCHAR(80),                          -- Ejemplo: "La Ranger", "Vehículo diario"
    marca VARCHAR(60) NOT NULL,                 -- Ejemplo: Ford, Nissan, etc.
    modelo VARCHAR(60) NOT NULL,                -- Ejemplo: Ranger, Versa, etc.
    anio SMALLINT NOT NULL,
    especificacion_motor VARCHAR(100),          -- Ejemplo: "2.3 L 4 cilindros Duratec"
    transmision VARCHAR(40),                    -- Ejemplo: "Automática", "Estándar de 5 velocidades"
    vin VARCHAR(30),                            -- Número de serie
    placa VARCHAR(20),
    unidad_odometro VARCHAR(5) NOT NULL DEFAULT 'km' CHECK (unidad_odometro IN ('km', 'mi')),
    odometro_actual INTEGER NOT NULL DEFAULT 0 CHECK (odometro_actual >= 0),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ============================================================================
-- 3. HISTORIAL DE LECTURAS DEL ODÓMETRO
-- Permite calcular el promedio semanal de kilómetros y proyectar fechas futuras
-- ============================================================================

CREATE TABLE lecturas_odometro (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehiculo_id BIGINT NOT NULL REFERENCES vehiculos(id) ON DELETE CASCADE,
    lectura INTEGER NOT NULL CHECK (lectura >= 0),
    registrada_el DATE NOT NULL DEFAULT CURRENT_DATE,
    notas VARCHAR(255),
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_lecturas_odometro_vehiculo_fecha ON lecturas_odometro (vehiculo_id, registrada_el DESC);

-- ============================================================================
-- 4. CATÁLOGO DE SISTEMAS Y CATEGORÍAS
-- ============================================================================

CREATE TABLE categorias_mantenimiento (
    id SMALLINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(60) UNIQUE NOT NULL,
    nombre_icono VARCHAR(40)
);

-- ============================================================================
-- 5. REGLAS DE MANTENIMIENTO PREVENTIVO
-- Motor de generación de alertas
-- ============================================================================

CREATE TABLE reglas_mantenimiento (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehiculo_id BIGINT NOT NULL REFERENCES vehiculos(id) ON DELETE CASCADE,
    categoria_id SMALLINT REFERENCES categorias_mantenimiento(id),
    nombre_tarea VARCHAR(120) NOT NULL,
    descripcion TEXT,

    -- Tipo de regla: recurrente (cada cierta distancia o cantidad de meses)
    -- o única (por ejemplo, asentamiento inicial a los 1,000 km)
    tipo_regla VARCHAR(15) NOT NULL DEFAULT 'RECURRENTE' CHECK (tipo_regla IN ('RECURRENTE', 'UNICA')),

    -- Intervalos para reglas recurrentes
    intervalo_distancia INTEGER CHECK (intervalo_distancia > 0),
    intervalo_meses SMALLINT CHECK (intervalo_meses > 0),

    -- Umbral de aviso previo al vencimiento
    distancia_aviso INTEGER NOT NULL DEFAULT 1000,
    dias_aviso SMALLINT NOT NULL DEFAULT 30,

    -- Control del último servicio o objetivo único
    ultimo_servicio_odometro INTEGER,
    ultima_fecha_servicio DATE,
    odometro_objetivo INTEGER,
    fecha_objetivo DATE,

    prioridad VARCHAR(15) NOT NULL DEFAULT 'NORMAL'
        CHECK (prioridad IN ('BAJA', 'NORMAL', 'CRITICA')),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_reglas_mantenimiento_vehiculo
    ON reglas_mantenimiento (vehiculo_id)
    WHERE activo = TRUE;

-- ============================================================================
-- 6. BITÁCORA DE SERVICIOS Y REPARACIONES REALIZADAS
-- ============================================================================

CREATE TABLE registros_servicio (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehiculo_id BIGINT NOT NULL REFERENCES vehiculos(id) ON DELETE CASCADE,
    regla_id BIGINT REFERENCES reglas_mantenimiento(id) ON DELETE SET NULL,
    categoria_id SMALLINT REFERENCES categorias_mantenimiento(id),
    titulo VARCHAR(150) NOT NULL,
    odometro_en_servicio INTEGER NOT NULL CHECK (odometro_en_servicio >= 0),
    fecha_servicio DATE NOT NULL DEFAULT CURRENT_DATE,
    realizado_por VARCHAR(20) NOT NULL DEFAULT 'PROPIO' CHECK (realizado_por IN ('PROPIO', 'TALLER')),
    nombre_taller VARCHAR(120),
    refacciones_usadas TEXT,
    costo_refacciones NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    costo_mano_obra NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    costo_total NUMERIC(10, 2) GENERATED ALWAYS AS (costo_refacciones + costo_mano_obra) STORED,
    notas TEXT,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_registros_servicio_vehiculo_fecha ON registros_servicio (vehiculo_id, fecha_servicio DESC);

-- ============================================================================
-- 7. FICHA TÉCNICA DE REFACCIONES Y ESPECIFICACIONES
-- ============================================================================

CREATE TABLE especificaciones_vehiculo (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehiculo_id BIGINT NOT NULL REFERENCES vehiculos(id) ON DELETE CASCADE,
    grupo_especificacion VARCHAR(60) NOT NULL,
    clave_especificacion VARCHAR(80) NOT NULL,
    valor_especificacion VARCHAR(150) NOT NULL,
    notas VARCHAR(255)
);
