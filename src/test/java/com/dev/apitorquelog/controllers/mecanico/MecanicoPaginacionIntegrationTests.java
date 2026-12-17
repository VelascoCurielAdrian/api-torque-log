package com.dev.apitorquelog.controllers.mecanico;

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
class MecanicoPaginacionIntegrationTests {

    private static final String CONTRASENA = "12345678";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void paginaYBusquedaPorNombreEspecialidadOTelefono() throws Exception {
        String token = registrarTaller("pag.mec.busqueda@test.com", "Taller Mec Busqueda");
        crearMecanico(token, "Ana Lopez", "Frenos", "5551110001");
        crearMecanico(token, "Bruno Diaz", "Motor", "5551110002");
        crearMecanico(token, "Carlos Ruiz", "Eléctrico", "5559990003");

        mockMvc.perform(get("/api/mecanicos")
                        .param("page", "0")
                        .param("size", "2")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.count").value(2))
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(3))
                .andExpect(jsonPath("$.meta.paginacion.totalPages").value(2));

        mockMvc.perform(get("/api/mecanicos")
                        .param("search", "BRUNO")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(1))
                .andExpect(jsonPath("$.data[0].nombreCompleto").value("Bruno Diaz"));

        mockMvc.perform(get("/api/mecanicos")
                        .param("search", "eléctrico")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(1))
                .andExpect(jsonPath("$.data[0].nombreCompleto").value("Carlos Ruiz"));

        mockMvc.perform(get("/api/mecanicos")
                        .param("search", "5559990")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(1));
    }

    @Test
    void busquedaNoExponeMecanicosDeOtroTaller() throws Exception {
        String tokenA = registrarTaller("pag.mec.aislado.a@test.com", "Taller Mec Aislado A");
        String tokenB = registrarTaller("pag.mec.aislado.b@test.com", "Taller Mec Aislado B");
        crearMecanico(tokenA, "Carla Perez", "Transmisión", "5552220001");

        mockMvc.perform(get("/api/mecanicos")
                        .param("search", "carla")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(0));
    }

    @Test
    void rechazaTamanoFueraDeRango() throws Exception {
        String token = registrarTaller("pag.mec.tamano@test.com", "Taller Mec Tamano");

        mockMvc.perform(get("/api/mecanicos")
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

    private void crearMecanico(String token, String nombreCompleto, String especialidad, String telefono)
            throws Exception {
        mockMvc.perform(post("/api/mecanicos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"nombreCompleto":"%s","especialidad":"%s","telefono":"%s","activo":true}
                                """.formatted(nombreCompleto, especialidad, telefono)))
                .andExpect(status().isCreated());
    }
}
