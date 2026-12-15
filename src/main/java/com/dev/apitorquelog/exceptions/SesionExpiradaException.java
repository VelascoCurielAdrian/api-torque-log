package com.dev.apitorquelog.exceptions;

import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class SesionExpiradaException extends DomainException {

    public SesionExpiradaException() {
        super(
                "AUTH_SESSION_EXPIRED",
                "Tu sesión expiró, inicia sesión nuevamente",
                "El refresh token es inválido, expiró o no corresponde a un usuario activo",
                HttpStatus.UNAUTHORIZED);
    }
}
