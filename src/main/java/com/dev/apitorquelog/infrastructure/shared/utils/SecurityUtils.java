package com.dev.apitorquelog.infrastructure.shared.utils;

import org.springframework.web.util.HtmlUtils;

/**
 * Clase utilitaria para operaciones de seguridad.
 * <p>
 * Contiene métodos para mitigar vulnerabilidades reportadas, como
 * Log Forging y Parameter Tampering.
 * </p>
 *
 * @author Adrian Velasco Curiel
 * @version 1.0.0
 * @since 2026
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * Sanitiza la entrada para prevenir vulnerabilidades de Log Forging / Log Injection.
     * Reemplaza caracteres de salto de línea, retorno de carro y tabulaciones con un guion bajo.
     *
     * @param input El texto a sanitizar.
     * @return El texto sanitizado.
     */
    public static String sanitizeLog(String input) {
        if (input == null) {
            return null;
        }
        return input.replaceAll("[\r\n\t]", "_");
    }

    /**
     * Sanitiza parámetros para prevenir vulnerabilidades de Parameter Tampering o XSS,
     * utilizando codificación HTML estándar de Spring.
     *
     * @param input El texto a sanitizar.
     * @return El texto sanitizado.
     */
    public static String sanitizeParameter(String input) {
        if (input == null) {
            return null;
        }
        return HtmlUtils.htmlEscape(input);
    }
}
