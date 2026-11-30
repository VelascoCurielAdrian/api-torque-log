package com.dev.apitorquelog.exceptions;

import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class CorreoYaRegistradoException extends DomainException {

    public CorreoYaRegistradoException() {
        super(
                "AUTH_EMAIL_ALREADY_REGISTERED",
                "El correo ya está registrado",
                "Se intentó crear una cuenta con un correo existente",
                HttpStatus.CONFLICT);
    }
}
