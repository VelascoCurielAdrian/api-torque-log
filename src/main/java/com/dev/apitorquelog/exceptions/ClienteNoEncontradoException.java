package com.dev.apitorquelog.exceptions;

import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class ClienteNoEncontradoException extends DomainException {

    public ClienteNoEncontradoException(Long id) {
        super(
                "CLIENT_NOT_FOUND",
                "No se encontró el cliente solicitado",
                "No existe un cliente con el ID " + id + " en el taller autenticado",
                HttpStatus.NOT_FOUND);
    }
}
