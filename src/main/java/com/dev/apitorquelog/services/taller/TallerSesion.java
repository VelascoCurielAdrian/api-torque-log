package com.dev.apitorquelog.services.taller;

import com.dev.apitorquelog.entities.Taller;
import com.dev.apitorquelog.entities.Usuario;
import com.dev.apitorquelog.infrastructure.shared.exception.DomainException;
import com.dev.apitorquelog.infrastructure.shared.utils.UsuarioSesionUtils;
import com.dev.apitorquelog.repositories.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Resuelve el taller al que pertenece el usuario autenticado a partir del subject del JWT.
 * Todas las operaciones de negocio sobre clientes, vehículos, lecturas y reglas se acotan a este taller.
 * Las cuentas desactivadas no pueden operar aunque su token todavía sea vigente.
 */
@Component
public class TallerSesion {

    private final UsuarioRepository usuarioRepository;

    public TallerSesion(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Taller obtenerTaller(String subject) {
        Usuario usuario = usuarioRepository.findById(UsuarioSesionUtils.obtenerUsuarioId(subject))
                .orElseThrow(UsuarioSesionUtils::sesionSinUsuario);
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw UsuarioSesionUtils.sesionSinUsuario();
        }
        if (usuario.getTaller() == null) {
            throw new DomainException(
                    "TALLER_NOT_ASSIGNED",
                    "La cuenta no está asociada a un taller",
                    "El usuario con ID " + usuario.getId() + " no tiene un taller asignado",
                    HttpStatus.FORBIDDEN);
        }
        return usuario.getTaller();
    }
}
