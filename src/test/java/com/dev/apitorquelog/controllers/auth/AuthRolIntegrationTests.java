package com.dev.apitorquelog.controllers.auth;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthRolIntegrationTests {

    private static final String CORREO = "rol.prueba@test.com";
    private static final String CONTRASENA = "12345678";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Test
    void sesionExponeElRolDelUsuario() throws Exception {
        MvcResult registro = mockMvc.perform(post("/api/auth/registro")
                        .contentType("application/json")
                        .content(cuerpoRegistro()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.usuario.rol").value("admin"))
                .andExpect(jsonPath("$.data.usuario.tallerId").doesNotExist())
                .andExpect(jsonPath("$.data.usuario.tallerNombre").value("Taller Rol"))
                .andReturn();

        String tokenAcceso = JsonPath.read(registro.getResponse().getContentAsString(), "$.data.tokenAcceso");
        Jwt jwt = jwtDecoder.decode(tokenAcceso);
        Number tallerId = jwt.getClaim("taller_id");
        assertNotNull(tallerId);
        assertTrue(tallerId.longValue() > 0);

        mockMvc.perform(get("/api/auth/verify-sesion")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAcceso))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rol").value("admin"))
                .andExpect(jsonPath("$.data.tallerId").doesNotExist())
                .andExpect(jsonPath("$.data.tallerNombre").value("Taller Rol"));
    }

    private String cuerpoRegistro() {
        return """
                {"nombreTaller":"Taller Rol","nombreCompleto":"Usuario Rol",
                 "correo":"%s","contrasena":"%s"}
                """.formatted(CORREO, CONTRASENA);
    }
}
