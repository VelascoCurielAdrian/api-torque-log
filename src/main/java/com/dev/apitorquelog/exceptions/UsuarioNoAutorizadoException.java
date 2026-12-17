package com.dev.apitorquelog.exceptions;

import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class UsuarioNoAutorizadoException extends DomainException {

    public UsuarioNoAutorizadoException() {
        super(
                "USER_FORBIDDEN",
                "No tienes permisos para administrar usuarios",
                "El usuario autenticado no tiene un rol administrativo",
                HttpStatus.FORBIDDEN);
    }
}
