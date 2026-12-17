package com.dev.apitorquelog.exceptions;

import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class MecanicoNoEncontradoException extends DomainException {

    public MecanicoNoEncontradoException(Long id) {
        super(
                "MECHANIC_NOT_FOUND",
                "No se encontró el mecánico solicitado",
                "No existe un mecánico con el ID " + id + " en el taller autenticado",
                HttpStatus.NOT_FOUND);
    }
}
