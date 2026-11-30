package com.dev.apitorquelog.infrastructure.shared.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Metadatos asociados a todas las respuestas de la API.
 * <p>
 * Proporciona contexto operativo para facilitar el seguimiento (trazabilidad), auditoría y
 * la lectura de los resultados de las solicitudes por parte del consumidor.
 *
 * @author Adrian Velasco Curiel
 * @version 1.0.0
 * @since 2026
 */
public record Meta(
    String status,
    String traceId,
    Instant timestamp,
    Integer count
) {

    /**
     * Genera una estructura de metadatos estandarizada para escenarios de éxito.
     *
     * @param count el conteo total de elementos devueltos en la respuesta
     * @return instancia de {@link Meta} configurada con estatus SUCCESS, trazabilidad y momento temporal
     */
    public static Meta success(Integer count) {
        return new Meta("SUCCESS", UUID.randomUUID().toString(), Instant.now(), count);
    }

    /**
     * Genera una estructura de metadatos estandarizada para escenarios de falla o error.
     *
     * @return instancia de {@link Meta} configurada con estatus ERROR, trazabilidad y sin conteo
     */
    public static Meta error() {
        return new Meta("ERROR", UUID.randomUUID().toString(), Instant.now(), null);
    }
}
