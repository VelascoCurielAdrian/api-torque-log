package com.dev.apitorquelog.infrastructure.shared.exception;

import org.springframework.http.HttpStatus;
import lombok.Getter;

/**
 * Excepción base que centraliza los errores generados por la lógica de negocio (dominio).
 * <p>
 * Se emplea para aislar las reglas operacionales de la lógica técnica, y permite que las
 * fallas sean capturadas e interpretadas uniformemente por manejadores globales.
 *
 * @author Adrian Velasco Curiel
 * @version 1.0.0
 * @since 2026
 */
@Getter
public class DomainException extends RuntimeException {
    private final String errorCode;
    private final String devMessage;
    private final HttpStatus httpStatus;

    public DomainException(String errorCode, String userMessage, String devMessage) {
        this(errorCode, userMessage, devMessage, HttpStatus.BAD_REQUEST);
    }

    public DomainException(String errorCode, String userMessage, String devMessage, HttpStatus httpStatus) {
        super(userMessage);
        this.errorCode = errorCode;
        this.devMessage = devMessage;
        this.httpStatus = httpStatus;
    }

    public DomainException(String errorCode, String userMessage, String devMessage, Throwable cause) {
        this(errorCode, userMessage, devMessage, HttpStatus.BAD_REQUEST, cause);
    }

    public DomainException(
            String errorCode,
            String userMessage,
            String devMessage,
            HttpStatus httpStatus,
            Throwable cause) {
        super(userMessage, cause);
        this.errorCode = errorCode;
        this.devMessage = devMessage;
        this.httpStatus = httpStatus;
    }

}
