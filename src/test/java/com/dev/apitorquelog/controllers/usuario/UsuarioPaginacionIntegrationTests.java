package com.dev.apitorquelog.controllers.usuario;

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
class UsuarioPaginacionIntegrationTests {

    private static final String CONTRASENA = "12345678";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void paginaYBusquedaPorNombreOCorreo() throws Exception {
        String token = registrarTaller("pag.usu.busqueda@test.com", "Taller Usu Busqueda");
        crearUsuario(token, "pag.usu.ana@test.com", "Ana Lopez");
        crearUsuario(token, "pag.usu.bruno@test.com", "Bruno Diaz");

        mockMvc.perform(get("/api/usuarios")
                        .param("page", "0")
                        .param("size", "2")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.count").value(2))
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(3))
                .andExpect(jsonPath("$.meta.paginacion.totalPages").value(2));

        mockMvc.perform(get("/api/usuarios")
                        .param("search", "BRUNO")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(1))
                .andExpect(jsonPath("$.data[0].nombreCompleto").value("Bruno Diaz"));

        mockMvc.perform(get("/api/usuarios")
                        .param("search", "pag.usu.ana@")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(1));
    }

    @Test
    void busquedaNoExponeUsuariosDeOtroTaller() throws Exception {
        String tokenA = registrarTaller("pag.usu.aislado.a@test.com", "Taller Usu Aislado A");
        String tokenB = registrarTaller("pag.usu.aislado.b@test.com", "Taller Usu Aislado B");
        crearUsuario(tokenA, "pag.usu.aislado.nuevo@test.com", "Carla Perez");

        mockMvc.perform(get("/api/usuarios")
                        .param("search", "carla")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(0));
    }

    @Test
    void rechazaTamanoFueraDeRango() throws Exception {
        String token = registrarTaller("pag.usu.tamano@test.com", "Taller Usu Tamano");

        mockMvc.perform(get("/api/usuarios")
                        .param("size", "0")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    private String registrarTaller(String correo, String nombreTaller) throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/auth/registro")
                        .contentType("application/json")
                        .content("""
                                {"nombreTaller":"%s","nombreCompleto":"Admin %s",
                                 "correo":"%s","contrasena":"%s"}
                                """.formatted(nombreTaller, nombreTaller, correo, CONTRASENA)))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(resultado.getResponse().getContentAsString(), "$.data.tokenAcceso");
    }

    private void crearUsuario(String token, String correo, String nombreCompleto) throws Exception {
        mockMvc.perform(post("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"nombreCompleto":"%s","correo":"%s","contrasena":"%s","rol":"ADMIN"}
                                """.formatted(nombreCompleto, correo, CONTRASENA)))
                .andExpect(status().isCreated());
    }
}
