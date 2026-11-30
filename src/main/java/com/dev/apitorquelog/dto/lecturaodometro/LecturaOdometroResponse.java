package com.dev.apitorquelog.dto.lecturaodometro;

import java.time.Instant;
import java.time.LocalDate;

public record LecturaOdometroResponse(
        Long id,
        Long vehiculoId,
        Integer lectura,
        LocalDate registradaEl,
        String notas,
        Instant creadoEn) {
}
