package com.dev.apitorquelog.dto.vehiculo;

import java.time.Instant;

import com.dev.apitorquelog.entities.enums.UnidadOdometro;

public record VehiculoResponse(
        Long id,
        Long usuarioId,
        String alias,
        String marca,
        String modelo,
        Short anio,
        String especificacionMotor,
        String transmision,
        String vin,
        String placa,
        UnidadOdometro unidadOdometro,
        Integer odometroActual,
        Boolean activo,
        Instant creadoEn,
        Instant actualizadoEn) {
}
