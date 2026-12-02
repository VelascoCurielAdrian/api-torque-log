package com.dev.apitorquelog.exceptions;

import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class CategoriaMantenimientoNoEncontradaException extends DomainException {

    public CategoriaMantenimientoNoEncontradaException(Short id) {
        super(
                "MAINTENANCE_CATEGORY_NOT_FOUND",
                "No se encontró la categoría solicitada",
                "No existe la categoría con ID " + id,
                HttpStatus.NOT_FOUND);
    }
}
