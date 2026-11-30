package com.dev.apitorquelog.dto.especificacionvehiculo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EspecificacionVehiculoRequest(
        @NotNull Long vehiculoId,
        @NotBlank @Size(max = 60) String grupoEspecificacion,
        @NotBlank @Size(max = 80) String claveEspecificacion,
        @NotBlank @Size(max = 150) String valorEspecificacion,
        @Size(max = 255) String notas) {
}
