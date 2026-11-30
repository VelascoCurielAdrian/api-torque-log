package com.dev.apitorquelog.dto.registroservicio;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.dev.apitorquelog.entities.enums.RealizadoPor;

public record RegistroServicioResponse(
        Long id,
        Long vehiculoId,
        Long reglaId,
        Short categoriaId,
        String titulo,
        Integer odometroEnServicio,
        LocalDate fechaServicio,
        RealizadoPor realizadoPor,
        String nombreTaller,
        String refaccionesUsadas,
        BigDecimal costoRefacciones,
        BigDecimal costoManoObra,
        BigDecimal costoTotal,
        String notas,
        Instant creadoEn) {
}
