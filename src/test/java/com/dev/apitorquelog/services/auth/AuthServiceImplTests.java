package com.dev.apitorquelog.services.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;

import com.dev.apitorquelog.dto.auth.AuthResponse;
import com.dev.apitorquelog.dto.auth.InicioSesionRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioCrearRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioResponse;
import com.dev.apitorquelog.entities.Usuario;
import com.dev.apitorquelog.exceptions.CorreoYaRegistradoException;
import com.dev.apitorquelog.exceptions.CredencialesInvalidasException;
import com.dev.apitorquelog.repositories.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthServiceImplTests {

    @Autowired
    private AuthService authService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void limpiarUsuarios() {
        usuarioRepository.deleteAll();
    }

    @Test
    void registraUsuarioConContrasenaCodificadaYEmiteTokenValido() {
        AuthResponse respuesta = authService.registrar(
                new UsuarioCrearRequest("Ada Lovelace", "Ada@Example.com", "clave-segura-123"));

        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase("ada@example.com").orElseThrow();
        assertNotEquals("clave-segura-123", usuario.getHashContrasena());
        assertEquals("ada@example.com", respuesta.usuario().correo());
        assertEquals(usuario.getId().toString(), jwtDecoder.decode(respuesta.tokenAcceso()).getSubject());
        assertFalse(Arrays.stream(UsuarioResponse.class.getRecordComponents())
                .anyMatch(component -> component.getName().equals("hashContrasena")));
    }

    @Test
    void iniciaSesionYRechazaCredencialesInvalidas() {
        authService.registrar(new UsuarioCrearRequest("Ada Lovelace", "ada@example.com", "clave-segura-123"));

        AuthResponse respuesta = authService.iniciarSesion(
                new InicioSesionRequest("ADA@example.com", "clave-segura-123"));

        assertEquals("ada@example.com", jwtDecoder.decode(respuesta.tokenAcceso()).getClaimAsString("correo"));
        assertThrows(CredencialesInvalidasException.class, () -> authService.iniciarSesion(
                new InicioSesionRequest("ada@example.com", "incorrecta")));
    }

    @Test
    void noPermiteRegistrarElMismoCorreoConDistintaMayusculacion() {
        authService.registrar(new UsuarioCrearRequest("Ada Lovelace", "ada@example.com", "clave-segura-123"));

        assertThrows(CorreoYaRegistradoException.class, () -> authService.registrar(
                new UsuarioCrearRequest("Ada Lovelace", "ADA@example.com", "otra-clave-123")));
    }

    @Test
    void endpointDeRegistroEnvuelveLaRespuestaEnElFormatoCompartido() throws Exception {
        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreCompleto": "Ada Lovelace",
                                  "correo": "ada@example.com",
                                  "contrasena": "clave-segura-123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.meta.status").value("SUCCESS"))
                .andExpect(jsonPath("$.meta.count").value(1))
                .andExpect(jsonPath("$.data.tokenAcceso").isNotEmpty())
                .andExpect(jsonPath("$.error").doesNotExist())
                .andExpect(jsonPath("$.data.usuario.hashContrasena").doesNotExist());
    }

    @Test
    void endpointDeInicioDeSesionDevuelveElMismoFormatoDeExito() throws Exception {
        authService.registrar(new UsuarioCrearRequest("Ada Lovelace", "ada@example.com", "clave-segura-123"));

        mockMvc.perform(post("/api/auth/iniciar-sesion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "correo": "ada@example.com",
                                  "contrasena": "clave-segura-123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.tokenAcceso").isNotEmpty())
                .andExpect(jsonPath("$.error").doesNotExist());
    }

    @Test
    void erroresDeDominioValidacionYSeguridadUsanElFormatoCompartido() throws Exception {
        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreCompleto": "",
                                  "correo": "no-es-correo",
                                  "contrasena": "corta"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.meta.status").value("ERROR"))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.error.details[0].field").exists());

        mockMvc.perform(post("/api/auth/iniciar-sesion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "correo": "ada@example.com",
                                  "contrasena": "incorrecta"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.meta.status").value("ERROR"))
                .andExpect(jsonPath("$.error.code").value("AUTH_INVALID_CREDENTIALS"));

        mockMvc.perform(get("/api/vehiculos"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.meta.status").value("ERROR"))
                .andExpect(jsonPath("$.error.code").value("AUTHENTICATION_REQUIRED"));
    }

    @Test
    void excepcionDeCorreoDuplicadoSeConvierteEnErrorEstandarizado() throws Exception {
        authService.registrar(new UsuarioCrearRequest("Ada Lovelace", "ada@example.com", "clave-segura-123"));

        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombreCompleto": "Ada Lovelace",
                                  "correo": "ADA@example.com",
                                  "contrasena": "otra-clave-123"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.meta.status").value("ERROR"))
                .andExpect(jsonPath("$.error.code").value("AUTH_EMAIL_ALREADY_REGISTERED"));
    }
}
