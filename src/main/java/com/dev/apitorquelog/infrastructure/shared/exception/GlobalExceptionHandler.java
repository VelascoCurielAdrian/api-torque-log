package com.dev.apitorquelog.infrastructure.shared.exception;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestCookieException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.dev.apitorquelog.infrastructure.shared.api.ApiError;
import com.dev.apitorquelog.infrastructure.shared.api.ApiResponse;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import com.dev.apitorquelog.infrastructure.shared.utils.SecurityUtils;

/**
 * Interceptor global para el manejo centralizado de excepciones en la
 * aplicación.
 * <p>
 * Atrapa los errores que ocurren en los controladores y los transforma en
 * respuestas HTTP estandarizadas con la estructura de {@link ApiResponse},
 * asegurando consistencia en la comunicación de fallos hacia el cliente.
 *
 * @author Adrian Velasco Curiel
 * @version 1.0.0
 * @since 2026
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maneja las excepciones de dominio generadas por la lógica de negocio.
     *
     * @param ex la excepción de dominio capturada
     * @param request la petición HTTP que originó el error
     * @return la respuesta estructurada con los detalles del error y el estado
     * HTTP correspondiente
     */
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ApiResponse<ApiError>> handleDomainException(DomainException ex, HttpServletRequest request) {
        ApiError error = new ApiError(
                ex.getErrorCode(),
                ex.getMessage(),
                ex.getDevMessage()
        );

        return ResponseEntity.status(ex.getHttpStatus()).body(ApiResponse.error(error));
    }

    /**
     * Gestiona los errores de validación provenientes de los argumentos de
     * entrada de los controladores.
     *
     * @param ex la excepción que contiene los errores de validación de los
     * campos
     * @param request la petición HTTP que originó el error
     * @return la respuesta estructurada con el desglose de los campos inválidos
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<ApiError>> handleValidationExceptions(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<Map<String, String>> details = ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> {
                    Map<String, String> detail = new HashMap<>();
                    detail.put("field", fieldError.getField());
                    detail.put("error", fieldError.getDefaultMessage());
                    return detail;
                })
                .toList();

        ApiError error = new ApiError("VALIDATION_ERROR", "Datos de entrada inválidos", details);

        log.warn("Error de validación en la ruta {}: {}", SecurityUtils.sanitizeLog(request.getRequestURI()), details);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(error));
    }

    /**
     * Gestiona los errores de validación de parámetros de consulta enlazados a objetos
     * (por ejemplo, {@code page}, {@code size} o {@code sort} de los listados).
     *
     * @param ex la excepción de enlace que contiene los errores de validación
     * @param request la petición HTTP que originó el error
     * @return la respuesta estructurada con el desglose de los parámetros inválidos
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiResponse<ApiError>> handleBindException(BindException ex, HttpServletRequest request) {
        List<Map<String, String>> details = ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> {
                    Map<String, String> detail = new HashMap<>();
                    detail.put("field", fieldError.getField());
                    detail.put("error", fieldError.getDefaultMessage());
                    return detail;
                })
                .toList();

        ApiError error = new ApiError("VALIDATION_ERROR", "Parámetros de consulta inválidos", details);

        log.warn("Parámetros inválidos en la ruta {}: {}", SecurityUtils.sanitizeLog(request.getRequestURI()), details);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(error));
    }

    /**
     * Gestiona los parámetros de consulta con un tipo incorrecto (por ejemplo, {@code page=abc}).
     *
     * @param ex la excepción producida al convertir el valor del parámetro
     * @param request la petición HTTP que originó el error
     * @return la respuesta estructurada indicando el parámetro inválido
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<ApiError>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {
        ApiError error = new ApiError(
                "VALIDATION_ERROR",
                "Parámetros de consulta inválidos",
                List.of(Map.of("field", ex.getName(), "error", "valor con formato inválido")));

        log.warn("Parámetro con tipo inválido en la ruta {}: {}", SecurityUtils.sanitizeLog(request.getRequestURI()), ex.getName());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(error));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<ApiError>> handleUnreadableRequest(HttpMessageNotReadableException ex) {
        ApiError error = new ApiError("INVALID_REQUEST", "El cuerpo de la petición no tiene un formato válido");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(error));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<ApiError>> handleResourceNotFound(
            NoResourceFoundException ex,
            HttpServletRequest request) {
        ApiError error = new ApiError("RESOURCE_NOT_FOUND", "No se encontró la ruta solicitada");
        log.warn("Ruta no encontrada: {}", SecurityUtils.sanitizeLog(request.getRequestURI()));
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(error));
    }

    /**
     * Intercepta la ausencia de cookies requeridas en la solicitud HTTP.
     *
     * @param ex la excepción producida por la falta de una cookie esperada
     * @param request la petición HTTP que originó el error
     * @return la respuesta estructurada informando la omisión de la cookie
     */
    @ExceptionHandler(org.springframework.web.bind.MissingRequestCookieException.class)
    public ResponseEntity<ApiResponse<ApiError>> handleMissingRequestCookieException(MissingRequestCookieException ex, HttpServletRequest request) {
        ApiError error = new ApiError(
                "MISSING_COOKIE",
                "Falta información requerida en la petición (Cookie).",
                "Required cookie '" + ex.getCookieName() + "' for method parameter type " + ex.getParameter().getParameterType().getSimpleName() + " is not present"
        );

        log.warn("Cookie requerida no encontrada en la ruta {}: {}", SecurityUtils.sanitizeLog(request.getRequestURI()), SecurityUtils.sanitizeLog(ex.getMessage()));

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error(error));
    }

    /**
     * Captura cualquier excepción no manejada explícitamente para evitar la
     * exposición de detalles internos del servidor.
     *
     * @param ex la excepción genérica no controlada
     * @param request la petición HTTP que originó el error
     * @return la respuesta estructurada con un mensaje de error genérico y
     * estado HTTP 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<ApiError>> handleGenericException(Exception ex, HttpServletRequest request) {
        ApiError error = new ApiError("INTERNAL_SERVER_ERROR", "Ocurrió un error inesperado. Por favor, contacte a soporte.", "Revisa los logs internos del servidor con el traceId del meta.");
        log.error("Error crítico no controlado en la ruta {}", SecurityUtils.sanitizeLog(request.getRequestURI()), ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error(error));
    }
}
