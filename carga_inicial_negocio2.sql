
-- ============================================================================
-- CARGA INICIAL - NEGOCIO 2 (negicioV2.sql)
-- Ejecutar DESPUÉS de negicioV2.sql. Es idempotente: puede ejecutarse varias
-- veces sin duplicar registros.
-- ============================================================================

BEGIN;

-- ============================================================================
-- CATÁLOGO DE CATEGORÍAS DE MANTENIMIENTO (compartido por todos los talleres)
-- ============================================================================

INSERT INTO categorias_mantenimiento (nombre, descripcion, nombre_icono, activo)
VALUES
    ('Motor', 'Motor, distribución y sistema de enfriamiento', 'engine', TRUE),
    ('Transmisión', 'Caja de cambios, embrague y diferenciales', 'transmission', TRUE),
    ('Lubricación', 'Aceite de motor, filtros y fluidos', 'oil', TRUE),
    ('Frenos', 'Balatas, discos, tambores y líquido de frenos', 'brake', TRUE),
    ('Suspensión', 'Amortiguadores, resortes, rótulas y terminales', 'suspension', TRUE),
    ('Dirección', 'Caja de dirección, cremallera y bombas', 'steering', TRUE),
    ('Neumáticos', 'Llantas, balanceo, alineación y rotación', 'tire', TRUE),
    ('Sistema eléctrico', 'Batería, alternador, marcha y luces', 'electric', TRUE),
    ('Sistema de combustible', 'Filtros, inyectores y bomba de combustible', 'fuel', TRUE),
    ('Sistema de escape', 'Catalizador, silenciador y tubos de escape', 'exhaust', TRUE),
    ('Climatización', 'Aire acondicionado, filtro de cabina y calefacción', 'ac', TRUE),
    ('Diagnóstico', 'Escaneo electrónico y revisión de códigos de falla', 'diagnostic', TRUE),
    ('Inspección general', 'Revisiones preventivas y puntos de seguridad', 'inspection', TRUE)
ON CONFLICT (nombre) DO NOTHING;

-- ============================================================================
-- TALLER INICIAL
-- ============================================================================

INSERT INTO talleres (nombre_comercial)
SELECT 'El Chicarcas'
WHERE NOT EXISTS (
    SELECT 1
    FROM talleres
    WHERE LOWER(BTRIM(nombre_comercial)) = LOWER('El Chicarcas')
);

-- ============================================================================
-- USUARIO DE DESARROLLO (SUPER ADMIN ASOCIADO AL TALLER INICIAL)
-- Contraseña de desarrollo: 123 (BCrypt costo 12, igual que PasswordConfig)
-- Cambiar antes de usar en cualquier entorno compartido.
-- ============================================================================

WITH taller_inicial AS (
    SELECT id
    FROM talleres
    WHERE LOWER(BTRIM(nombre_comercial)) = LOWER('El Chicarcas')
    ORDER BY id
    LIMIT 1
)
INSERT INTO usuarios (taller_id, rol, nombre_completo, correo, telefono, hash_contrasena, activo)
SELECT
    id,
    'super_admin',
    'Adrian Velasco Curiel',
    'adrian.velascocuriel2502@gmail.com',
    NULL,
    '$2b$12$sZ.hEErnglm4vUjj9QrpEu7wA6BOZAbMJQu1l9G3Lsfb5ZnfBtMWu',
    TRUE
FROM taller_inicial
ON CONFLICT (correo) DO UPDATE
SET taller_id = EXCLUDED.taller_id;

COMMIT;

