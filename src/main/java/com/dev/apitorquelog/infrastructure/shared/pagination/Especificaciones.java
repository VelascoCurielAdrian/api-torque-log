package com.dev.apitorquelog.infrastructure.shared.pagination;

import jakarta.persistence.criteria.Predicate;
import java.util.Arrays;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/**
 * Especificaciones reutilizables para filtrar listados: aislamiento por taller y búsqueda de texto.
 *
 * @author Adrian Velasco Curiel
 * @version 1.0.0
 * @since 2026
 */
public final class Especificaciones {

    private Especificaciones() {
    }

    /**
     * Restringe los registros al taller indicado (aislamiento multi-tenant).
     *
     * @param <T> entidad que tiene la relación {@code taller}
     * @param tallerId identificador del taller autenticado
     * @return especificación de igualdad sobre {@code taller.id}
     */
    public static <T> Specification<T> delTaller(Long tallerId) {
        return (root, query, cb) -> cb.equal(root.get("taller").get("id"), tallerId);
    }

    /**
     * Busca el texto (sin distinguir mayúsculas) dentro de cualquiera de los atributos indicados.
     * Los caracteres {@code %}, {@code _} y {@code \} se escapan para tratarse como texto literal.
     *
     * @param <T> entidad consultada
     * @param texto valor buscado; si es nulo o vacío no filtra
     * @param atributos propiedades de la entidad donde buscar
     * @return especificación de búsqueda
     */
    public static <T> Specification<T> contieneTexto(String texto, String... atributos) {
        if (texto == null || texto.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String patron = "%" + escapar(texto.trim().toLowerCase(Locale.ROOT)) + "%";
        return (root, query, cb) -> cb.or(Arrays.stream(atributos)
                .map(atributo -> cb.like(cb.lower(root.<String>get(atributo)), patron, '\\'))
                .toArray(Predicate[]::new));
    }

    private static String escapar(String valor) {
        return valor.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
