package com.dev.apitorquelog.exceptions;

import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class ReglaMantenimientoNoEncontradaException extends DomainException {

    public ReglaMantenimientoNoEncontradaException(Long id) {
        super(
                "MAINTENANCE_RULE_NOT_FOUND",
                "No se encontró la regla de mantenimiento solicitada",
                "No existe la regla con ID " + id + " para el usuario autenticado",
                HttpStatus.NOT_FOUND);
    }
}
