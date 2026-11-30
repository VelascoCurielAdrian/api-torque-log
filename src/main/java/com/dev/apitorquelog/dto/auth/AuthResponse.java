package com.dev.apitorquelog.dto.auth;

import com.dev.apitorquelog.dto.usuario.UsuarioResponse;

public record AuthResponse(
        String tipoToken,
        String tokenAcceso,
        long expiraEnSegundos,
        UsuarioResponse usuario) {
}
