package com.dev.apitorquelog.infrastructure.shared.pagination;

import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

/**
 * Parámetros estándar de paginación, búsqueda y ordenamiento para los listados.
 * <p>
 * Se reciben como query params: {@code page} (base 0), {@code size} (1-100),
 * {@code search} (texto libre) y {@code sort} ({@code campo,asc|desc}).
 * Si ninguno se envía, el listado conserva su comportamiento de lista completa.
 *
 * @author Adrian Velasco Curiel
 * @version 1.0.0
 * @since 2026
 */
public record PaginacionRequest(
        @Min(0) Integer page,
        @Min(1) @Max(100) Integer size,
        @Size(max = 100) String search,
        @Size(max = 100) String sort) {

    public static final int TAMANIO_PREDETERMINADO = 10;
    private static final String CAMPO_DESEMPATE = "id";

    /**
     * Indica si el cliente solicitó un listado paginado o filtrado.
     *
     * @return {@code true} si se envió alguno de los parámetros estándar
     */
    public boolean solicitaPaginacion() {
        return page != null
                || size != null
                || (sort != null && !sort.isBlank())
                || (search != null && !search.isBlank());
    }

    /**
     * Traduce los parámetros a un {@link Pageable} validando el campo de orden contra una lista blanca.
     *
     * @param camposOrdenables propiedades de la entidad que el cliente puede usar en {@code sort}
     * @param ordenPorDefecto orden aplicado cuando no se envía {@code sort}
     * @return paginación con orden determinista (se agrega {@code id} como desempate)
     * @throws DomainException con código {@code PAGINATION_INVALID} si el campo o la dirección no son válidos
     */
    public Pageable aPageable(Set<String> camposOrdenables, Sort ordenPorDefecto) {
        Sort orden = (sort == null || sort.isBlank()) ? ordenPorDefecto : aSort(camposOrdenables);
        return PageRequest.of(
                page != null ? page : 0,
                size != null ? size : TAMANIO_PREDETERMINADO,
                orden.and(Sort.by(Sort.Direction.ASC, CAMPO_DESEMPATE)));
    }

    /**
     * Indica el texto de búsqueda normalizado, o {@code null} si no se envió.
     *
     * @return texto sin espacios laterales o {@code null}
     */
    public String textoBusqueda() {
        return (search == null || search.isBlank()) ? null : search.trim();
    }

    private Sort aSort(Set<String> camposOrdenables) {
        String[] partes = sort.trim().split(",");
        String campo = partes[0].trim();
        if (partes.length > 2 || !camposOrdenables.contains(campo)) {
            throw parametroInvalido("sort", "campo no permitido '" + campo + "'. Permitidos: " + camposOrdenables);
        }
        Sort.Direction direccion = Sort.Direction.ASC;
        if (partes.length == 2) {
            direccion = Sort.Direction.fromOptionalString(partes[1].trim())
                    .orElseThrow(() -> parametroInvalido("sort", "dirección debe ser asc o desc"));
        }
        return Sort.by(direccion, campo);
    }

    private static DomainException parametroInvalido(String parametro, String detalle) {
        return new DomainException(
                "PAGINATION_INVALID",
                "Parámetros de paginación inválidos",
                "Parámetro '" + parametro + "': " + detalle,
                HttpStatus.BAD_REQUEST);
    }
}
