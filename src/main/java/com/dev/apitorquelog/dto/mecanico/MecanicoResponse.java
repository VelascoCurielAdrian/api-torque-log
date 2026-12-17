package com.dev.apitorquelog.dto.mecanico;

import java.time.Instant;

public record MecanicoResponse(
        Long id,
        Long tallerId,
        String nombreCompleto,
        String especialidad,
        String telefono,
        Boolean activo,
        Instant creadoEn,
        Instant actualizadoEn) {
}
