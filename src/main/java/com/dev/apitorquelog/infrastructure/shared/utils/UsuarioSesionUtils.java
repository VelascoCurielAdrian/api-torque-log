package com.dev.apitorquelog.infrastructure.shared.utils;

import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public final class UsuarioSesionUtils {

    private UsuarioSesionUtils() {
    }

    public static Long obtenerUsuarioId(String subject) {
        try {
            long usuarioId = Long.parseLong(subject);
            if (usuarioId > 0) {
                return usuarioId;
            }
        } catch (NumberFormatException exception) {
            throw sesionSinUsuario();
        }
        throw sesionSinUsuario();
    }

    public static DomainException sesionSinUsuario() {
        return new DomainException(
                "AUTH_USER_NOT_FOUND",
                "La sesión no corresponde a un usuario válido",
                "No se encontró el usuario asociado al subject del JWT",
                HttpStatus.UNAUTHORIZED);
    }
}
