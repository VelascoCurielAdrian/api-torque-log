package com.dev.apitorquelog.dto.reglamantenimiento;

import java.time.Instant;
import java.time.LocalDate;

import com.dev.apitorquelog.entities.enums.Prioridad;
import com.dev.apitorquelog.entities.enums.TipoRegla;

public record ReglaMantenimientoResponse(
        Long id,
        Long vehiculoId,
        Short categoriaId,
        String nombreTarea,
        String descripcion,
        TipoRegla tipoRegla,
        Integer intervaloDistancia,
        Short intervaloMeses,
        Integer distanciaAviso,
        Short diasAviso,
        Integer ultimoServicioOdometro,
        LocalDate ultimaFechaServicio,
        Integer odometroObjetivo,
        LocalDate fechaObjetivo,
        Prioridad prioridad,
        Boolean activo,
        Instant creadoEn,
        Instant actualizadoEn) {
}
