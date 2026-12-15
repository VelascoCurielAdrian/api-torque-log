package com.dev.apitorquelog.controllers.auth;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthRefreshIntegrationTests {

    private static final Pattern PATRON_COOKIE = Pattern.compile("refresh_token=([^;]+)");
    private static final String CORREO = "refresco.prueba@test.com";
    private static final String CONTRASENA = "12345678";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registroDevuelveCookieHttpOnlyConRefreshToken() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/auth/registro")
                        .contentType("application/json")
                        .content(cuerpoRegistro()))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("HttpOnly")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Path=/api/auth")))
                .andReturn();

        assertNotNull(extraerRefresco(resultado));
    }

    @Test
    void refreshConCookieValidaEmiteNuevoAccessToken() throws Exception {
        mockMvc.perform(post("/api/auth/registro")
                .contentType("application/json")
                .content(cuerpoRegistro()));
        String refresco = extraerRefresco(iniciarSesion());

        mockMvc.perform(post("/api/auth/refresh")
                        .cookie(new Cookie("refresh_token", refresco)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tokenAcceso").isNotEmpty())
                .andExpect(jsonPath("$.data.tipoToken").value("Bearer"));
    }

    @Test
    void refreshSinCookieRechazaConSesionExpirada() throws Exception {
        mockMvc.perform(post("/api/auth/refresh"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("AUTH_SESSION_EXPIRED"));
    }

    private MvcResult iniciarSesion() throws Exception {
        return mockMvc.perform(post("/api/auth/iniciar-sesion")
                        .contentType("application/json")
                        .content("""
                                {"correo":"%s","contrasena":"%s"}
                                """.formatted(CORREO, CONTRASENA)))
                .andReturn();
    }

    private String cuerpoRegistro() {
        return """
                {"nombreTaller":"Taller Refresco","nombreCompleto":"Usuario Refresco",
                 "correo":"%s","contrasena":"%s"}
                """.formatted(CORREO, CONTRASENA);
    }

    private String extraerRefresco(MvcResult resultado) {
        String cabecera = resultado.getResponse().getHeader(HttpHeaders.SET_COOKIE);
        assertNotNull(cabecera, "Falta la cabecera Set-Cookie");
        Matcher matcher = PATRON_COOKIE.matcher(cabecera);
        assertTrue(matcher.find(), "No se encontró refresh_token en Set-Cookie");
        return matcher.group(1);
    }
}
