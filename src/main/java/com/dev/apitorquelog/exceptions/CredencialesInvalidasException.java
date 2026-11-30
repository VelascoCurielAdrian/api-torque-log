package com.dev.apitorquelog.exceptions;

import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class CredencialesInvalidasException extends DomainException {

    public CredencialesInvalidasException() {
        super(
                "AUTH_INVALID_CREDENTIALS",
                "Correo o contraseña incorrectos",
                "Las credenciales proporcionadas no corresponden a una cuenta",
                HttpStatus.UNAUTHORIZED);
    }
}
