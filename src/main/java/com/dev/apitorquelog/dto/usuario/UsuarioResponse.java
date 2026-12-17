package com.dev.apitorquelog.dto.usuario;

import java.time.Instant;

public record UsuarioResponse(
        Long id,
        String tallerNombre,
        String rol,
        String nombreCompleto,
        String correo,
        Boolean activo,
        Instant creadoEn,
        Instant actualizadoEn) {
}
