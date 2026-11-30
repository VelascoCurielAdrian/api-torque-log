package com.dev.apitorquelog.dto.usuario;

import java.time.Instant;

public record UsuarioResponse(
        Long id,
        String nombreCompleto,
        String correo,
        Instant creadoEn,
        Instant actualizadoEn) {
}
