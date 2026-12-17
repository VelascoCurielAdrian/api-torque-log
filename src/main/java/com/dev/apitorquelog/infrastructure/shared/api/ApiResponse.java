package com.dev.apitorquelog.infrastructure.shared.api;

import com.dev.apitorquelog.infrastructure.shared.pagination.Paginacion;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Estructura general para las respuestas enviadas por la API.
 * <p>
 * Envuelve los datos requeridos e incluye metadatos adicionales, unificando el
 * formato para casos exitosos y errores, promoviendo una respuesta consistente.
 *
 * @author Adrian Velasco Curiel
 * @version 1.0.0
 * @since 2026
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
    Meta meta,
    T data,
    ApiError error
) {

    /**
     * Construye una respuesta exitosa con sus respectivos metadatos de suceso.
     *
     * @param <T> el tipo de los datos de respuesta
     * @param data contenido que se incluirá en el cuerpo principal de la respuesta
     * @param count número de elementos u operaciones procesadas exitosamente
     * @return instancia de {@link ApiResponse} configurada para un escenario exitoso
     */
    public static <T> ApiResponse<T> success(T data, int count) {
        return new ApiResponse<>(Meta.success(count), data, null);
    }

    /**
     * Construye una respuesta exitosa de un listado paginado, incluyendo {@code meta.paginacion}.
     *
     * @param <T> el tipo de los datos de respuesta
     * @param data elementos de la página actual
     * @param count número de elementos de la página actual
     * @param paginacion metadatos de la página
     * @return instancia de {@link ApiResponse} con paginación
     */
    public static <T> ApiResponse<T> paginado(T data, int count, Paginacion paginacion) {
        return new ApiResponse<>(Meta.paginado(count, paginacion), data, null);
    }

    /**
     * Construye una respuesta fallida incluyendo los metadatos de error.
     *
     * @param <T> el tipo de los datos de respuesta (generalmente Void o T)
     * @param error detalles técnicos y descriptivos asociados al error ocurrido
     * @return instancia de {@link ApiResponse} configurada para el manejo de excepciones
     */
    public static <T> ApiResponse<T> error(ApiError error) {
        return new ApiResponse<>(Meta.error(), null, error);
    }
}
