package com.dev.apitorquelog.controllers.auth;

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

    @Test
    void sesionExponeElRolDelUsuario() throws Exception {
        MvcResult registro = mockMvc.perform(post("/api/auth/registro")
                        .contentType("application/json")
                        .content(cuerpoRegistro()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.usuario.rol").value("admin"))
                .andReturn();

        String tokenAcceso = JsonPath.read(registro.getResponse().getContentAsString(), "$.data.tokenAcceso");

        mockMvc.perform(get("/api/auth/verify-sesion")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAcceso))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rol").value("admin"));
    }

    private String cuerpoRegistro() {
        return """
                {"nombreTaller":"Taller Rol","nombreCompleto":"Usuario Rol",
                 "correo":"%s","contrasena":"%s"}
                """.formatted(CORREO, CONTRASENA);
    }
}
