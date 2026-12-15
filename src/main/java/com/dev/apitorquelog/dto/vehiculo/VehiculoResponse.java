package com.dev.apitorquelog.dto.vehiculo;

import java.time.Instant;

import com.dev.apitorquelog.entities.enums.TipoCombustible;
import com.dev.apitorquelog.entities.enums.UnidadOdometro;

public record VehiculoResponse(
        Long id,
        Long tallerId,
        Long clienteId,
        String numeroEconomico,
        String marca,
        String modelo,
        Short anio,
        String color,
        TipoCombustible tipoCombustible,
        String especificacionMotor,
        String transmision,
        String traccion,
        String vin,
        String placa,
        UnidadOdometro unidadOdometro,
        Integer odometroActual,
        String notasGenerales,
        Boolean activo,
        Instant creadoEn,
        Instant actualizadoEn) {
}
