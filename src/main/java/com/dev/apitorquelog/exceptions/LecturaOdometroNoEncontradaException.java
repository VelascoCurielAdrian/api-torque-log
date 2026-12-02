package com.dev.apitorquelog.exceptions;

import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class LecturaOdometroNoEncontradaException extends DomainException {

    public LecturaOdometroNoEncontradaException(Long id) {
        super(
                "ODOMETER_READING_NOT_FOUND",
                "No se encontró la lectura solicitada",
                "No existe la lectura con ID " + id + " para el usuario autenticado",
                HttpStatus.NOT_FOUND);
    }
}
