package com.dev.apitorquelog.services.auth;

import com.dev.apitorquelog.dto.auth.InicioSesionRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioCrearRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioResponse;

public interface AuthService {

    ResultadoAutenticacion registrar(UsuarioCrearRequest solicitud);

    ResultadoAutenticacion iniciarSesion(InicioSesionRequest solicitud);

    ResultadoAutenticacion refrescar(String tokenRefresco);

    UsuarioResponse obtenerUsuarioSesion(String usuarioId);
}
