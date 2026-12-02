package com.dev.apitorquelog.exceptions;

import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class VehiculoNoEncontradoException extends DomainException {

    public VehiculoNoEncontradoException(Long id) {
        super(
                "VEHICLE_NOT_FOUND",
                "No se encontró el vehículo solicitado",
                "No existe un vehículo con el ID " + id + " para el usuario autenticado",
                HttpStatus.NOT_FOUND);
    }
}
