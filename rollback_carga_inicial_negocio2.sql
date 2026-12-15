-- ============================================================================
-- ROLLBACK DE LA CARGA INICIAL - NEGOCIO 2 (carga_inicial_negocio2.sql)
-- Elimina únicamente los registros creados por la carga inicial.
-- Si algún registro de la carga está en uso, la transacción se cancela y
-- no se elimina nada.
-- ============================================================================

BEGIN;

DO $$
DECLARE
    v_usuario_id BIGINT;
    v_referencias BIGINT;
    v_categorias_en_uso TEXT;
BEGIN
    -- 1) Usuario de desarrollo
    SELECT id INTO v_usuario_id
    FROM usuarios
    WHERE correo = 'adrian.velascocuriel2502@gmail.com';

    IF v_usuario_id IS NOT NULL THEN
        SELECT
            (SELECT COUNT(*) FROM ordenes_servicio WHERE recibido_por_usuario_id = v_usuario_id)
          + (SELECT COUNT(*) FROM pagos_orden WHERE registrado_por_usuario_id = v_usuario_id)
          + (SELECT COUNT(*) FROM lecturas_odometro WHERE registrado_por_usuario_id = v_usuario_id)
        INTO v_referencias;

        IF v_referencias > 0 THEN
            RAISE EXCEPTION 'Rollback cancelado: el usuario % tiene % registros asociados',
                v_usuario_id, v_referencias;
        END IF;

        DELETE FROM usuarios WHERE id = v_usuario_id;
    END IF;

    -- 2) Categorías de la carga inicial (solo si no están en uso)
    SELECT STRING_AGG(c.nombre, ', ' ORDER BY c.nombre)
    INTO v_categorias_en_uso
    FROM categorias_mantenimiento c
    WHERE c.nombre IN (
            'Motor', 'Transmisión', 'Lubricación', 'Frenos', 'Suspensión',
            'Dirección', 'Neumáticos', 'Sistema eléctrico', 'Sistema de combustible',
            'Sistema de escape', 'Climatización', 'Diagnóstico', 'Inspección general'
        )
      AND (
            EXISTS (SELECT 1 FROM reglas_mantenimiento r WHERE r.categoria_id = c.id)
         OR EXISTS (SELECT 1 FROM orden_trabajos t WHERE t.categoria_id = c.id)
      );

    IF v_categorias_en_uso IS NOT NULL THEN
        RAISE EXCEPTION 'Rollback cancelado: categorías en uso: %', v_categorias_en_uso;
    END IF;

    DELETE FROM categorias_mantenimiento
    WHERE nombre IN (
            'Motor', 'Transmisión', 'Lubricación', 'Frenos', 'Suspensión',
            'Dirección', 'Neumáticos', 'Sistema eléctrico', 'Sistema de combustible',
            'Sistema de escape', 'Climatización', 'Diagnóstico', 'Inspección general'
        );
END $$;

COMMIT;
