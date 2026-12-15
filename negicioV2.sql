-- ============================================================================
-- 0. TIPOS ENUM Y FUNCIONES BASE
-- ============================================================================

-- Clasificación estricta de roles de acceso al sistema
CREATE TYPE rol_usuario AS ENUM ('admin', 'super_admin');

CREATE TYPE tipo_regla_mantenimiento AS ENUM ('RECURRENTE', 'UNICA');

CREATE TYPE prioridad_mantenimiento AS ENUM ('BAJA', 'NORMAL', 'CRITICA');

CREATE TYPE estado_orden_servicio AS ENUM (
    'RECEPCION',
    'DIAGNOSTICO',
    'ESPERANDO_APROBACION',
    'ESPERANDO_REFACCIONES',
    'EN_REPARACION',
    'CONTROL_CALIDAD',
    'LISTO_PARA_ENTREGA',
    'ENTREGADO',
    'CANCELADO'
);

CREATE TYPE estado_pago_orden AS ENUM ('PENDIENTE', 'PARCIAL', 'PAGADO');

CREATE TYPE metodo_pago AS ENUM (
    'EFECTIVO',
    'TRANSFERENCIA',
    'TARJETA_DEBITO',
    'TARJETA_CREDITO',
    'CHEQUE',
    'OTRO'
);

-- Función reutilizable para mantener actualizado el campo actualizado_en
CREATE OR REPLACE FUNCTION fn_actualizar_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.actualizado_en = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;


-- ============================================================================
-- 1. TALLERES / SUCURSALES
-- Permite operar un solo taller o escalar a múltiples sucursales / SaaS
-- ============================================================================

CREATE TABLE talleres (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre_comercial VARCHAR(150) NOT NULL,
    razon_social VARCHAR(180),
    identificacion_fiscal VARCHAR(30),          -- RFC, NIT, RUT, etc.
    telefono VARCHAR(25),
    correo_contacto VARCHAR(150),
    direccion TEXT,
    moneda CHAR(3) NOT NULL DEFAULT 'MXN',
    notas_pie_orden TEXT,                       -- Leyendas legales o condiciones en la hoja de servicio
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_talleres_actualizado
    BEFORE UPDATE ON talleres
    FOR EACH ROW EXECUTE FUNCTION fn_actualizar_timestamp();


-- ============================================================================
-- 2. USUARIOS DEL SISTEMA (LOGIN: DUEÑO Y ADMINISTRADORES)
-- ============================================================================

CREATE TABLE usuarios (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    taller_id BIGINT REFERENCES talleres(id) ON DELETE RESTRICT,
    rol rol_usuario NOT NULL DEFAULT 'admin',
    nombre_completo VARCHAR(120) NOT NULL,
    correo VARCHAR(150) UNIQUE NOT NULL,
    telefono VARCHAR(25),
    hash_contrasena TEXT NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    ultimo_acceso_en TIMESTAMPTZ,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    -- Un 'admin' siempre debe pertenecer a un taller específico;
    -- un 'super_admin' puede pertenecer a un taller o tener alcance global (NULL)
    CONSTRAINT chk_usuario_taller_requerido
        CHECK (rol = 'super_admin' OR taller_id IS NOT NULL)
);

CREATE INDEX idx_usuarios_taller_rol ON usuarios (taller_id, rol) WHERE activo = TRUE;

CREATE TRIGGER trg_usuarios_actualizado
    BEFORE UPDATE ON usuarios
    FOR EACH ROW EXECUTE FUNCTION fn_actualizar_timestamp();


-- ============================================================================
-- 3. MECÁNICOS / PERSONAL TÉCNICO (OPERATIVOS SIN LOGIN)
-- ============================================================================

CREATE TABLE mecanicos (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    taller_id BIGINT NOT NULL REFERENCES talleres(id) ON DELETE CASCADE,
    nombre_completo VARCHAR(120) NOT NULL,
    especialidad VARCHAR(80),                   -- Ejemplo: "Frenos y Suspensión", "Diagnóstico Electrónico"
    telefono VARCHAR(25),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_mecanicos_taller ON mecanicos (taller_id) WHERE activo = TRUE;

CREATE TRIGGER trg_mecanicos_actualizado
    BEFORE UPDATE ON mecanicos
    FOR EACH ROW EXECUTE FUNCTION fn_actualizar_timestamp();


-- ============================================================================
-- 4. CLIENTES (PROPIETARIOS Y FLOTILLAS)
-- ============================================================================

CREATE TABLE clientes (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    taller_id BIGINT NOT NULL REFERENCES talleres(id) ON DELETE CASCADE,
    tipo_cliente VARCHAR(15) NOT NULL DEFAULT 'PARTICULAR'
        CHECK (tipo_cliente IN ('PARTICULAR', 'EMPRESA')),
    nombre_completo VARCHAR(150) NOT NULL,      -- Nombre del dueño o contacto principal
    nombre_empresa VARCHAR(150),
    identificacion_fiscal VARCHAR(30),          -- Datos para facturación
    telefono_principal VARCHAR(25) NOT NULL,    -- Canal principal para avisos/WhatsApp
    telefono_secundario VARCHAR(25),
    correo VARCHAR(150),
    direccion TEXT,
    notas TEXT,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_clientes_taller_nombre ON clientes (taller_id, nombre_completo);
CREATE INDEX idx_clientes_taller_telefono ON clientes (taller_id, telefono_principal);

CREATE TRIGGER trg_clientes_actualizado
    BEFORE UPDATE ON clientes
    FOR EACH ROW EXECUTE FUNCTION fn_actualizar_timestamp();


-- ============================================================================
-- 5. VEHÍCULOS EN PADRÓN DEL TALLER
-- ============================================================================

CREATE TABLE vehiculos (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    taller_id BIGINT NOT NULL REFERENCES talleres(id) ON DELETE CASCADE,
    cliente_id BIGINT NOT NULL REFERENCES clientes(id) ON DELETE RESTRICT,
    numero_economico VARCHAR(40),               -- Identificador de flotilla o referencia ("Unidad 12")
    marca VARCHAR(60) NOT NULL,                 -- Ejemplo: Ford, Nissan, Toyota
    modelo VARCHAR(60) NOT NULL,                -- Ejemplo: Ranger, NP300, Hilux
    anio SMALLINT NOT NULL CHECK (anio BETWEEN 1900 AND 2100),
    color VARCHAR(40),
    tipo_combustible VARCHAR(20) NOT NULL DEFAULT 'GASOLINA'
        CHECK (tipo_combustible IN ('GASOLINA', 'DIESEL', 'HIBRIDO', 'ELECTRICO', 'GAS_LP')),
    especificacion_motor VARCHAR(100),          -- Ejemplo: "2.3 L 4 cilindros Duratec"
    transmision VARCHAR(40),                    -- Ejemplo: "Automática 6 vel", "Estándar 5 vel"
    traccion VARCHAR(20),                       -- Ejemplo: "FWD", "RWD", "4x4", "AWD"
    vin VARCHAR(30),                            -- Número de serie / chasis
    placa VARCHAR(20),
    unidad_odometro VARCHAR(5) NOT NULL DEFAULT 'km'
        CHECK (unidad_odometro IN ('km', 'mi')),
    odometro_actual INTEGER NOT NULL DEFAULT 0
        CHECK (odometro_actual >= 0),
    notas_generales TEXT,                       -- Ejemplo: "Birlo de seguridad en guantera"
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Evita duplicar placas o VIN dentro del mismo taller permitiendo nulos cuando aún no se capturan
CREATE UNIQUE INDEX uq_vehiculos_taller_vin
    ON vehiculos (taller_id, UPPER(BTRIM(vin)))
    WHERE vin IS NOT NULL AND LENGTH(BTRIM(vin)) > 0;

CREATE UNIQUE INDEX uq_vehiculos_taller_placa
    ON vehiculos (taller_id, UPPER(BTRIM(placa)))
    WHERE placa IS NOT NULL AND LENGTH(BTRIM(placa)) > 0;

CREATE INDEX idx_vehiculos_cliente ON vehiculos (cliente_id);

CREATE TRIGGER trg_vehiculos_actualizado
    BEFORE UPDATE ON vehiculos
    FOR EACH ROW EXECUTE FUNCTION fn_actualizar_timestamp();


-- ============================================================================
-- 6. FICHA TÉCNICA DE INSUMOS Y ESPECIFICACIONES POR VEHÍCULO
-- ============================================================================

CREATE TABLE especificaciones_vehiculo (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehiculo_id BIGINT NOT NULL REFERENCES vehiculos(id) ON DELETE CASCADE,
    grupo_especificacion VARCHAR(60) NOT NULL,  -- Ejemplo: "Lubricación", "Frenos", "Neumáticos"
    clave_especificacion VARCHAR(80) NOT NULL,  -- Ejemplo: "Viscosidad aceite", "Filtro aceite"
    valor_especificacion VARCHAR(150) NOT NULL, -- Ejemplo: "5W-30 Sintético (6.2 L)", "WIX 51348"
    notas VARCHAR(255),
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_especificacion_vehiculo_clave
        UNIQUE (vehiculo_id, grupo_especificacion, clave_especificacion)
);

CREATE TRIGGER trg_especificaciones_actualizado
    BEFORE UPDATE ON especificaciones_vehiculo
    FOR EACH ROW EXECUTE FUNCTION fn_actualizar_timestamp();


-- ============================================================================
-- 7. CATÁLOGO DE SISTEMAS Y CATEGORÍAS DE MANTENIMIENTO
-- ============================================================================

CREATE TABLE categorias_mantenimiento (
    id SMALLINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(60) UNIQUE NOT NULL,
    descripcion VARCHAR(180),
    nombre_icono VARCHAR(40),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);


-- ============================================================================
-- 8. REGLAS DE MANTENIMIENTO PREVENTIVO (MOTOR DE RETENCIÓN POST-VENTA)
-- Permite al taller anticipar próximos servicios y contactar al cliente
-- ============================================================================

CREATE TABLE reglas_mantenimiento (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehiculo_id BIGINT NOT NULL REFERENCES vehiculos(id) ON DELETE CASCADE,
    categoria_id SMALLINT REFERENCES categorias_mantenimiento(id) ON DELETE SET NULL,
    nombre_tarea VARCHAR(120) NOT NULL,
    descripcion TEXT,

    tipo_regla tipo_regla_mantenimiento NOT NULL DEFAULT 'RECURRENTE',

    -- Intervalos para reglas recurrentes
    intervalo_distancia INTEGER CHECK (intervalo_distancia > 0),
    intervalo_meses SMALLINT CHECK (intervalo_meses > 0),

    -- Umbral de aviso previo al vencimiento para seguimiento comercial
    distancia_aviso INTEGER NOT NULL DEFAULT 1000 CHECK (distancia_aviso >= 0),
    dias_aviso SMALLINT NOT NULL DEFAULT 30 CHECK (dias_aviso >= 0),

    -- Control del último servicio realizado o meta única
    ultimo_servicio_odometro INTEGER CHECK (ultimo_servicio_odometro >= 0),
    ultima_fecha_servicio DATE,
    odometro_objetivo INTEGER CHECK (odometro_objetivo >= 0),
    fecha_objetivo DATE,

    prioridad prioridad_mantenimiento NOT NULL DEFAULT 'NORMAL',
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_configuracion_regla_valida CHECK (
        (tipo_regla = 'RECURRENTE' AND (intervalo_distancia IS NOT NULL OR intervalo_meses IS NOT NULL))
        OR
        (tipo_regla = 'UNICA' AND (odometro_objetivo IS NOT NULL OR fecha_objetivo IS NOT NULL))
    )
);

CREATE INDEX idx_reglas_mantenimiento_vehiculo
    ON reglas_mantenimiento (vehiculo_id)
    WHERE activo = TRUE;

CREATE TRIGGER trg_reglas_mantenimiento_actualizado
    BEFORE UPDATE ON reglas_mantenimiento
    FOR EACH ROW EXECUTE FUNCTION fn_actualizar_timestamp();


-- ============================================================================
-- 9. ÓRDENES DE SERVICIO (RECEPCIÓN, PISO Y ENTREGA EN TALLER)
-- ============================================================================

CREATE TABLE ordenes_servicio (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    taller_id BIGINT NOT NULL REFERENCES talleres(id) ON DELETE CASCADE,
    folio VARCHAR(30) NOT NULL,                 -- Ejemplo: "OS-2026-00125"
    vehiculo_id BIGINT NOT NULL REFERENCES vehiculos(id) ON DELETE RESTRICT,
    cliente_id BIGINT NOT NULL REFERENCES clientes(id) ON DELETE RESTRICT,
    recibido_por_usuario_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE RESTRICT,
    mecanico_titular_id BIGINT REFERENCES mecanicos(id) ON DELETE SET NULL,

    estado estado_orden_servicio NOT NULL DEFAULT 'RECEPCION',

    -- Datos físicos de ingreso y salida
    odometro_ingreso INTEGER NOT NULL CHECK (odometro_ingreso >= 0),
    odometro_salida INTEGER CHECK (odometro_salida IS NULL OR odometro_salida >= odometro_ingreso),
    nivel_combustible SMALLINT CHECK (nivel_combustible BETWEEN 0 AND 100),
    motivo_ingreso TEXT NOT NULL,               -- Falla o solicitud reportada por el cliente
    inventario_recepcion JSONB NOT NULL DEFAULT '{}'::jsonb, -- Testigos, refacción, gato, daños previos
    diagnostico_tecnico TEXT,
    observaciones_internas TEXT,                -- Notas visibles solo para admin / super_admin
    recomendaciones_entrega TEXT,               -- Observaciones impresas para el cliente

    -- Tiempos y garantía otorgada por el taller
    fecha_ingreso TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    fecha_promesa_entrega TIMESTAMPTZ,
    fecha_entrega_real TIMESTAMPTZ,
    dias_garantia SMALLINT NOT NULL DEFAULT 30 CHECK (dias_garantia >= 0),
    km_garantia INTEGER NOT NULL DEFAULT 1000 CHECK (km_garantia >= 0),

    -- Totales financieros (subtotales sincronizados automáticamente por triggers)
    subtotal_mano_obra NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (subtotal_mano_obra >= 0),
    subtotal_refacciones NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (subtotal_refacciones >= 0),
    descuento NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (descuento >= 0),
    impuestos NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (impuestos >= 0),
    total NUMERIC(12, 2) GENERATED ALWAYS AS (
        (subtotal_mano_obra + subtotal_refacciones - descuento) + impuestos
    ) STORED,
    estado_pago estado_pago_orden NOT NULL DEFAULT 'PENDIENTE',

    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_orden_taller_folio UNIQUE (taller_id, folio),
    CONSTRAINT chk_orden_descuento_valido CHECK (descuento <= (subtotal_mano_obra + subtotal_refacciones))
);

CREATE INDEX idx_ordenes_taller_estado ON ordenes_servicio (taller_id, estado, fecha_ingreso DESC);
CREATE INDEX idx_ordenes_vehiculo_fecha ON ordenes_servicio (vehiculo_id, fecha_ingreso DESC);
CREATE INDEX idx_ordenes_cliente ON ordenes_servicio (cliente_id, fecha_ingreso DESC);

CREATE TRIGGER trg_ordenes_servicio_actualizado
    BEFORE UPDATE ON ordenes_servicio
    FOR EACH ROW EXECUTE FUNCTION fn_actualizar_timestamp();


-- ============================================================================
-- 10. DETALLE DE TRABAJOS Y MANO DE OBRA POR ORDEN
-- ============================================================================

CREATE TABLE orden_trabajos (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    orden_id BIGINT NOT NULL REFERENCES ordenes_servicio(id) ON DELETE CASCADE,
    regla_id BIGINT REFERENCES reglas_mantenimiento(id) ON DELETE SET NULL,
    categoria_id SMALLINT REFERENCES categorias_mantenimiento(id) ON DELETE SET NULL,
    mecanico_id BIGINT REFERENCES mecanicos(id) ON DELETE SET NULL,
    descripcion VARCHAR(200) NOT NULL,
    notas_tecnicas TEXT,
    precio_mano_obra NUMERIC(10, 2) NOT NULL DEFAULT 0.00 CHECK (precio_mano_obra >= 0),
    completado BOOLEAN NOT NULL DEFAULT FALSE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_orden_trabajos_orden ON orden_trabajos (orden_id);


-- ============================================================================
-- 11. DETALLE DE REFACCIONES E INSUMOS POR ORDEN
-- Separa el costo del taller frente al precio al cliente para calcular utilidad
-- ============================================================================

CREATE TABLE orden_refacciones (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    orden_id BIGINT NOT NULL REFERENCES ordenes_servicio(id) ON DELETE CASCADE,
    trabajo_id BIGINT REFERENCES orden_trabajos(id) ON DELETE SET NULL,
    numero_parte VARCHAR(60),
    marca VARCHAR(60),
    descripcion VARCHAR(180) NOT NULL,
    cantidad NUMERIC(10, 2) NOT NULL DEFAULT 1.00 CHECK (cantidad > 0), -- Soporta decimales (ej. 5.50 litros)
    suministrado_por_cliente BOOLEAN NOT NULL DEFAULT FALSE,
    costo_unitario_taller NUMERIC(10, 2) NOT NULL DEFAULT 0.00 CHECK (costo_unitario_taller >= 0),
    precio_unitario_venta NUMERIC(10, 2) NOT NULL DEFAULT 0.00 CHECK (precio_unitario_venta >= 0),
    importe_total NUMERIC(12, 2) GENERATED ALWAYS AS (
        ROUND(cantidad * precio_unitario_venta, 2)
    ) STORED,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    -- Si el cliente trajo su propia refacción, no se le cobra importe de venta
    CONSTRAINT chk_refaccion_cliente_precio
        CHECK (NOT suministrado_por_cliente OR precio_unitario_venta = 0.00)
);

CREATE INDEX idx_orden_refacciones_orden ON orden_refacciones (orden_id);


-- ============================================================================
-- 12. PAGOS Y ANTICIPOS DE ÓRDENES (CONTROL DE CAJA)
-- ============================================================================

CREATE TABLE pagos_orden (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    orden_id BIGINT NOT NULL REFERENCES ordenes_servicio(id) ON DELETE RESTRICT,
    registrado_por_usuario_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE RESTRICT,
    monto NUMERIC(12, 2) NOT NULL CHECK (monto > 0),
    metodo metodo_pago NOT NULL DEFAULT 'EFECTIVO',
    referencia VARCHAR(100),                    -- Folio de transferencia o voucher
    es_anticipo BOOLEAN NOT NULL DEFAULT FALSE,
    anulado BOOLEAN NOT NULL DEFAULT FALSE,
    notas VARCHAR(255),
    fecha_pago TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_pagos_orden ON pagos_orden (orden_id) WHERE anulado = FALSE;


-- ============================================================================
-- 13. HISTORIAL DE LECTURAS DEL ODÓMETRO
-- Conserva la proyección de desgaste semanal con trazabilidad de origen
-- ============================================================================

CREATE TABLE lecturas_odometro (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehiculo_id BIGINT NOT NULL REFERENCES vehiculos(id) ON DELETE CASCADE,
    orden_id BIGINT REFERENCES ordenes_servicio(id) ON DELETE SET NULL,
    registrado_por_usuario_id BIGINT REFERENCES usuarios(id) ON DELETE SET NULL,
    lectura INTEGER NOT NULL CHECK (lectura >= 0),
    origen VARCHAR(25) NOT NULL DEFAULT 'RECEPCION_TALLER'
        CHECK (origen IN ('RECEPCION_TALLER', 'ENTREGA_TALLER', 'SEGUIMIENTO_CLIENTE', 'AJUSTE_MANUAL')),
    registrada_el DATE NOT NULL DEFAULT CURRENT_DATE,
    notas VARCHAR(255),
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_lecturas_odometro_vehiculo_fecha
    ON lecturas_odometro (vehiculo_id, registrada_el DESC);


-- ============================================================================
-- 14. TRIGGERS DE AUTOMATIZACIÓN E INTEGRIDAD DE NEGOCIO
-- ============================================================================

-- A) Sincroniza vehiculos.odometro_actual cada vez que ingresa una nueva lectura mayor
CREATE OR REPLACE FUNCTION fn_sincronizar_odometro_vehiculo()
RETURNS TRIGGER AS $$
BEGIN
    UPDATE vehiculos
    SET odometro_actual = GREATEST(odometro_actual, NEW.lectura)
    WHERE id = NEW.vehiculo_id
      AND odometro_actual < NEW.lectura;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_lectura_actualiza_vehiculo
    AFTER INSERT ON lecturas_odometro
    FOR EACH ROW EXECUTE FUNCTION fn_sincronizar_odometro_vehiculo();


-- B) Registra lecturas automáticamente al abrir o entregar una orden y actualiza reglas preventivas
CREATE OR REPLACE FUNCTION fn_eventos_operativos_orden()
RETURNS TRIGGER AS $$
BEGIN
    -- Al crear la orden, guarda lectura de recepción
    IF TG_OP = 'INSERT' THEN
        INSERT INTO lecturas_odometro (
            vehiculo_id, orden_id, registrado_por_usuario_id, lectura, origen, notas
        ) VALUES (
            NEW.vehiculo_id, NEW.id, NEW.recibido_por_usuario_id, NEW.odometro_ingreso,
            'RECEPCION_TALLER', 'Lectura automática en ingreso de orden ' || NEW.folio
        );
    END IF;

    -- Si se captura o modifica el odómetro de salida, guarda lectura de entrega
    IF TG_OP = 'UPDATE'
       AND NEW.odometro_salida IS NOT NULL
       AND OLD.odometro_salida IS DISTINCT FROM NEW.odometro_salida THEN
        INSERT INTO lecturas_odometro (
            vehiculo_id, orden_id, registrado_por_usuario_id, lectura, origen, notas
        ) VALUES (
            NEW.vehiculo_id, NEW.id, NEW.recibido_por_usuario_id, NEW.odometro_salida,
            'ENTREGA_TALLER', 'Lectura automática en salida de orden ' || NEW.folio
        );
    END IF;

    -- Al pasar a ENTREGADO, actualiza las reglas preventivas cumplidas en esa orden
    IF NEW.estado = 'ENTREGADO' AND (TG_OP = 'INSERT' OR OLD.estado IS DISTINCT FROM 'ENTREGADO') THEN
        UPDATE reglas_mantenimiento rm
        SET ultimo_servicio_odometro = COALESCE(NEW.odometro_salida, NEW.odometro_ingreso),
            ultima_fecha_servicio = COALESCE(NEW.fecha_entrega_real::DATE, CURRENT_DATE),
            activo = CASE WHEN rm.tipo_regla = 'UNICA' THEN FALSE ELSE rm.activo END
        WHERE rm.id IN (
            SELECT ot.regla_id
            FROM orden_trabajos ot
            WHERE ot.orden_id = NEW.id
              AND ot.completado = TRUE
              AND ot.regla_id IS NOT NULL
        );
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_ordenes_eventos_operativos
    AFTER INSERT OR UPDATE OF odometro_salida, estado ON ordenes_servicio
    FOR EACH ROW EXECUTE FUNCTION fn_eventos_operativos_orden();


-- C) Recalcula automáticamente los subtotales de mano de obra y refacciones en la orden
CREATE OR REPLACE FUNCTION fn_recalcular_subtotales_orden()
RETURNS TRIGGER AS $$
DECLARE
    v_orden_id BIGINT := COALESCE(NEW.orden_id, OLD.orden_id);
BEGIN
    IF TG_TABLE_NAME = 'orden_trabajos' THEN
        UPDATE ordenes_servicio
        SET subtotal_mano_obra = COALESCE((
            SELECT SUM(precio_mano_obra) FROM orden_trabajos WHERE orden_id = v_orden_id
        ), 0.00)
        WHERE id = v_orden_id;
    ELSIF TG_TABLE_NAME = 'orden_refacciones' THEN
        UPDATE ordenes_servicio
        SET subtotal_refacciones = COALESCE((
            SELECT SUM(importe_total) FROM orden_refacciones WHERE orden_id = v_orden_id
        ), 0.00)
        WHERE id = v_orden_id;
    END IF;

    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_recalcular_mano_obra
    AFTER INSERT OR UPDATE OR DELETE ON orden_trabajos
    FOR EACH ROW EXECUTE FUNCTION fn_recalcular_subtotales_orden();

CREATE TRIGGER trg_recalcular_refacciones
    AFTER INSERT OR UPDATE OR DELETE ON orden_refacciones
    FOR EACH ROW EXECUTE FUNCTION fn_recalcular_subtotales_orden();


-- D) Sincroniza el estado de pago de la orden al registrar o anular pagos
CREATE OR REPLACE FUNCTION fn_actualizar_estado_pago_orden()
RETURNS TRIGGER AS $$
DECLARE
    v_orden_id BIGINT := COALESCE(NEW.orden_id, OLD.orden_id);
    v_pagado NUMERIC(12, 2);
    v_total NUMERIC(12, 2);
BEGIN
    SELECT COALESCE(SUM(monto), 0.00)
    INTO v_pagado
    FROM pagos_orden
    WHERE orden_id = v_orden_id AND anulado = FALSE;

    SELECT total INTO v_total FROM ordenes_servicio WHERE id = v_orden_id;

    UPDATE ordenes_servicio
    SET estado_pago = CASE
        WHEN v_pagado <= 0 THEN 'PENDIENTE'::estado_pago_orden
        WHEN v_total > 0 AND v_pagado >= v_total THEN 'PAGADO'::estado_pago_orden
        ELSE 'PARCIAL'::estado_pago_orden
    END
    WHERE id = v_orden_id;

    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_pagos_estado_orden
    AFTER INSERT OR UPDATE OR DELETE ON pagos_orden
    FOR EACH ROW EXECUTE FUNCTION fn_actualizar_estado_pago_orden();