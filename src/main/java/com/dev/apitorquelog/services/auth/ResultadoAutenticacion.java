package com.dev.apitorquelog.services.auth;

import com.dev.apitorquelog.dto.auth.AuthResponse;

public record ResultadoAutenticacion(AuthResponse respuesta, String tokenRefresco) {
}
