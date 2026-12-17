package com.dev.apitorquelog.exceptions;

import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class UsuarioNoEncontradoException extends DomainException {

    public UsuarioNoEncontradoException(Long id) {
        super(
                "USER_NOT_FOUND",
                "No se encontró el usuario solicitado",
                "No existe un usuario con el ID " + id + " en el taller autenticado",
                HttpStatus.NOT_FOUND);
    }
}
