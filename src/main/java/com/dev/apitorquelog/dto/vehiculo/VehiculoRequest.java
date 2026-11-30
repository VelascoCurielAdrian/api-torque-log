package com.dev.apitorquelog.dto.vehiculo;

import com.dev.apitorquelog.entities.enums.UnidadOdometro;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record VehiculoRequest(
        Long usuarioId,
        @Size(max = 80) String alias,
        @NotBlank @Size(max = 60) String marca,
        @NotBlank @Size(max = 60) String modelo,
        @NotNull @Min(1886) @Max(Short.MAX_VALUE) Short anio,
        @Size(max = 100) String especificacionMotor,
        @Size(max = 40) String transmision,
        @Size(max = 30) String vin,
        @Size(max = 20) String placa,
        @NotNull UnidadOdometro unidadOdometro,
        @NotNull @PositiveOrZero Integer odometroActual,
        @NotNull Boolean activo) {
}
