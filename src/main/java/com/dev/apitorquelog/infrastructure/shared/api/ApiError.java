package com.dev.apitorquelog.infrastructure.shared.api;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * DTO que encapsula la información de los errores generados por la API.
 * <p>
 * Proporciona un formato estructurado para detallar el fallo ocurrido, incluyendo
 * un código de error y un mensaje. Opcionalmente puede contener detalles adicionales.
 *
 * @author Adrian Velasco Curiel
 * @version 1.0.0
 * @since 2026
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        String code,
        String message,
        Object details) {

    public ApiError(String code, String message) {
        this(code, message, null);
    }
}
