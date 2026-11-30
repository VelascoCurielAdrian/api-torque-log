package com.dev.apitorquelog.dto.lecturaodometro;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record LecturaOdometroRequest(
        @NotNull Long vehiculoId,
        @NotNull @PositiveOrZero Integer lectura,
        LocalDate registradaEl,
        @Size(max = 255) String notas) {
}
