package com.dev.apitorquelog.dto.reglamantenimiento;

import java.time.LocalDate;

import com.dev.apitorquelog.entities.enums.Prioridad;
import com.dev.apitorquelog.entities.enums.TipoRegla;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ReglaMantenimientoRequest(
        @NotNull Long vehiculoId,
        Short categoriaId,
        @NotBlank @Size(max = 120) String nombreTarea,
        String descripcion,
        @NotNull TipoRegla tipoRegla,
        @Positive Integer intervaloDistancia,
        @Positive Short intervaloMeses,
        @NotNull @PositiveOrZero Integer distanciaAviso,
        @NotNull @PositiveOrZero Short diasAviso,
        @PositiveOrZero Integer ultimoServicioOdometro,
        LocalDate ultimaFechaServicio,
        @PositiveOrZero Integer odometroObjetivo,
        LocalDate fechaObjetivo,
        @NotNull Prioridad prioridad,
        @NotNull Boolean activo) {
}
