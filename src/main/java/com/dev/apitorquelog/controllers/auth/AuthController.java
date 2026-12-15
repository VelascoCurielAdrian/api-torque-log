package com.dev.apitorquelog.controllers.auth;

import com.dev.apitorquelog.dto.auth.AuthResponse;
import com.dev.apitorquelog.dto.auth.InicioSesionRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioCrearRequest;
import com.dev.apitorquelog.infrastructure.shared.api.ApiResponse;
import com.dev.apitorquelog.dto.usuario.UsuarioResponse;
import com.dev.apitorquelog.services.auth.AuthService;
import com.dev.apitorquelog.services.auth.ResultadoAutenticacion;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/auth")
public class AuthController {

    static final String COOKIE_REFRESCO = "refresh_token";
    static final String RUTA_COOKIE_REFRESCO = "/api/auth";

    private final AuthService authService;
    private final Duration duracionRefresco;
    private final boolean cookieSegura;

    public AuthController(
            AuthService authService,
            @Value("${jwt.refresh-token-ttl}") Duration duracionRefresco,
            @Value("${jwt.refresh-cookie-secure}") boolean cookieSegura) {
        this.authService = authService;
        this.duracionRefresco = duracionRefresco;
        this.cookieSegura = cookieSegura;
    }

    @PostMapping("/registro")
    public ResponseEntity<ApiResponse<AuthResponse>> registrar(
            @Valid @RequestBody UsuarioCrearRequest solicitud) {
        ResultadoAutenticacion resultado = authService.registrar(solicitud);
        return respuestaConSesion(HttpStatus.CREATED, resultado);
    }

    @PostMapping("/iniciar-sesion")
    public ResponseEntity<ApiResponse<AuthResponse>> iniciarSesion(
            @Valid @RequestBody InicioSesionRequest solicitud) {
        ResultadoAutenticacion resultado = authService.iniciarSesion(solicitud);
        return respuestaConSesion(HttpStatus.OK, resultado);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refrescar(
            @CookieValue(name = COOKIE_REFRESCO, required = false) String tokenRefresco) {
        ResultadoAutenticacion resultado = authService.refrescar(tokenRefresco);
        return respuestaConSesion(HttpStatus.OK, resultado);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> cerrarSesion() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, construirCookie("", Duration.ZERO).toString())
                .build();
    }

    @GetMapping("/verify-sesion")
    public ResponseEntity<ApiResponse<UsuarioResponse>> verificarSesion(@AuthenticationPrincipal Jwt jwt) {
        UsuarioResponse usuario = authService.obtenerUsuarioSesion(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.success(usuario, 1));
    }

    private ResponseEntity<ApiResponse<AuthResponse>> respuestaConSesion(
            HttpStatus estado,
            ResultadoAutenticacion resultado) {
        return ResponseEntity.status(estado)
                .header(HttpHeaders.SET_COOKIE,
                        construirCookie(resultado.tokenRefresco(), duracionRefresco).toString())
                .body(ApiResponse.success(resultado.respuesta(), 1));
    }

    private ResponseCookie construirCookie(String valor, Duration vigencia) {
        return ResponseCookie.from(COOKIE_REFRESCO, valor)
                .httpOnly(true)
                .secure(cookieSegura)
                .sameSite(cookieSegura ? "None" : "Lax")
                .path(RUTA_COOKIE_REFRESCO)
                .maxAge(vigencia)
                .build();
    }
}
