package com.dev.apitorquelog.infrastructure.shared.pagination;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

/**
 * Resultado paginado independiente de la capa de persistencia.
 *
 * @param <T> tipo de respuesta de cada elemento
 * @param content elementos de la página ya convertidos a DTO
 * @param paginacion metadatos de la página
 *
 * @author Adrian Velasco Curiel
 * @version 1.0.0
 * @since 2026
 */
public record Pagina<T>(List<T> content, Paginacion paginacion) {

    /**
     * Convierte una {@link Page} de entidades en una {@link Pagina} de DTOs.
     *
     * @param <E> tipo de entidad
     * @param <T> tipo de DTO
     * @param pagina página obtenida del repositorio
     * @param mapeador función que convierte cada entidad en DTO
     * @return página con contenido y metadatos
     */
    public static <E, T> Pagina<T> de(Page<E> pagina, Function<E, T> mapeador) {
        List<T> contenido = pagina.getContent().stream().map(mapeador).toList();
        return new Pagina<>(contenido, new Paginacion(
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages(),
                pagina.isFirst(),
                pagina.isLast()));
    }
}
