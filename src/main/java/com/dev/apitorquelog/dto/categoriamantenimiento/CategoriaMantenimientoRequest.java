package com.dev.apitorquelog.dto.categoriamantenimiento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaMantenimientoRequest(
        @NotBlank @Size(max = 60) String nombre,
        @Size(max = 180) String descripcion,
        @Size(max = 40) String nombreIcono) {
}
