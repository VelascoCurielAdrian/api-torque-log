package com.dev.apitorquelog.controllers.auth;

import com.dev.apitorquelog.dto.auth.AuthResponse;
import com.dev.apitorquelog.dto.auth.InicioSesionRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioCrearRequest;
import com.dev.apitorquelog.infrastructure.shared.api.ApiResponse;
import com.dev.apitorquelog.services.auth.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    public ResponseEntity<ApiResponse<AuthResponse>> registrar(
            @Valid @RequestBody UsuarioCrearRequest solicitud) {
        AuthResponse respuesta = authService.registrar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(respuesta, 1));
    }

    @PostMapping("/iniciar-sesion")
    public ResponseEntity<ApiResponse<AuthResponse>> iniciarSesion(
            @Valid @RequestBody InicioSesionRequest solicitud) {
        AuthResponse respuesta = authService.iniciarSesion(solicitud);
        return ResponseEntity.ok(ApiResponse.success(respuesta, 1));
    }
}
