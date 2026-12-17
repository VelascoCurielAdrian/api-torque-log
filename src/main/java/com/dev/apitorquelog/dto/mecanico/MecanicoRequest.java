package com.dev.apitorquelog.dto.mecanico;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MecanicoRequest(
        @NotBlank @Size(max = 120) String nombreCompleto,
        @Size(max = 80) String especialidad,
        @Size(max = 25) String telefono,
        @NotNull Boolean activo) {
}
