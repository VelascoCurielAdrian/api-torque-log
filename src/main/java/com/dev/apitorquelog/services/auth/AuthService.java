package com.dev.apitorquelog.services.auth;

import com.dev.apitorquelog.dto.auth.AuthResponse;
import com.dev.apitorquelog.dto.auth.InicioSesionRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioCrearRequest;

public interface AuthService {

    AuthResponse registrar(UsuarioCrearRequest solicitud);

    AuthResponse iniciarSesion(InicioSesionRequest solicitud);
}
