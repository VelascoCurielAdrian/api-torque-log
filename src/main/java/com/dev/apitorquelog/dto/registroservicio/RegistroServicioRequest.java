package com.dev.apitorquelog.dto.registroservicio;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.dev.apitorquelog.entities.enums.RealizadoPor;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record RegistroServicioRequest(
        @NotNull Long vehiculoId,
        Long reglaId,
        Short categoriaId,
        @NotBlank @Size(max = 150) String titulo,
        @NotNull @PositiveOrZero Integer odometroEnServicio,
        LocalDate fechaServicio,
        @NotNull RealizadoPor realizadoPor,
        @Size(max = 120) String nombreTaller,
        String refaccionesUsadas,
        @DecimalMin("0.00") BigDecimal costoRefacciones,
        @DecimalMin("0.00") BigDecimal costoManoObra,
        String notas) {
}
