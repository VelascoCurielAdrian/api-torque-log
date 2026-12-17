package com.dev.apitorquelog.infrastructure.shared.pagination;

/**
 * Metadatos de una página de resultados, expuestos en {@code meta.paginacion}.
 *
 * @param page número de página actual (base 0)
 * @param size tamaño de página solicitado
 * @param totalElements total de registros que cumplen el filtro
 * @param totalPages total de páginas
 * @param first indica si es la primera página
 * @param last indica si es la última página
 *
 * @author Adrian Velasco Curiel
 * @version 1.0.0
 * @since 2026
 */
public record Paginacion(
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last) {
}
