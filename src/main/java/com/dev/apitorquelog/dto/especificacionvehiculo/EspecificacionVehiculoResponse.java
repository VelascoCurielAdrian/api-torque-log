package com.dev.apitorquelog.dto.especificacionvehiculo;

public record EspecificacionVehiculoResponse(
        Long id,
        Long vehiculoId,
        String grupoEspecificacion,
        String claveEspecificacion,
        String valorEspecificacion,
        String notas) {
}
