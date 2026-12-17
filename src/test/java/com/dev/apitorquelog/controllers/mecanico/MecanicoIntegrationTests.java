package com.dev.apitorquelog.controllers.mecanico;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class MecanicoIntegrationTests {

    private static final String CONTRASENA = "12345678";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void administradorDaDeAltaYListaMecanicosDeSuTaller() throws Exception {
        String token = registrarTaller("mec.lista@test.com", "Taller Mec Lista");

        crearMecanico(token, "Juan Frenos", "Frenos");

        mockMvc.perform(get("/api/mecanicos").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.count").value(1))
                .andExpect(jsonPath("$.data[0].nombreCompleto").value("Juan Frenos"))
                .andExpect(jsonPath("$.data[0].activo").value(true));
    }

    @Test
    void obtenerDevuelveMecanicoPropio() throws Exception {
        String token = registrarTaller("mec.obtener@test.com", "Taller Mec Obtener");
        long id = crearMecanico(token, "Ana Diagnostico", "Diagnóstico");

        mockMvc.perform(get("/api/mecanicos/" + id).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(id))
                .andExpect(jsonPath("$.data.especialidad").value("Diagnóstico"));
    }

    @Test
    void mecanicoDeOtroTallerRespondeNoEncontrado() throws Exception {
        String tokenA = registrarTaller("mec.aislado.a@test.com", "Taller Mec Aislado A");
        String tokenB = registrarTaller("mec.aislado.b@test.com", "Taller Mec Aislado B");
        long idMecanicoA = crearMecanico(tokenA, "Luis Motor", "Motor");

        mockMvc.perform(get("/api/mecanicos/" + idMecanicoA).header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("MECHANIC_NOT_FOUND"));
    }

    @Test
    void actualizarCambiaDatosDelMecanico() throws Exception {
        String token = registrarTaller("mec.edicion@test.com", "Taller Mec Edicion");
        long id = crearMecanico(token, "Pedro Suspension", "Suspensión");

        mockMvc.perform(put("/api/mecanicos/" + id)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"nombreCompleto":"Pedro Editado","especialidad":"Electrónica","telefono":"5551234567","activo":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nombreCompleto").value("Pedro Editado"))
                .andExpect(jsonPath("$.data.especialidad").value("Electrónica"))
                .andExpect(jsonPath("$.data.telefono").value("5551234567"));
    }

    @Test
    void desactivarYActivarCambiaEstadoDelMecanico() throws Exception {
        String token = registrarTaller("mec.estado@test.com", "Taller Mec Estado");
        long id = crearMecanico(token, "Rosa Electrico", "Eléctrico");

        mockMvc.perform(patch("/api/mecanicos/" + id + "/desactivar")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.activo").value(false));

        mockMvc.perform(patch("/api/mecanicos/" + id + "/activar")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.activo").value(true));
    }

    @Test
    void rechazaAltaSinNombre() throws Exception {
        String token = registrarTaller("mec.validacion@test.com", "Taller Mec Validacion");

        mockMvc.perform(post("/api/mecanicos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"nombreCompleto":"","especialidad":"Motor","telefono":"555","activo":true}
                                """))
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

    private long crearMecanico(String token, String nombreCompleto, String especialidad) throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/mecanicos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"nombreCompleto":"%s","especialidad":"%s","telefono":"5550000000","activo":true}
                                """.formatted(nombreCompleto, especialidad)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.nombreCompleto").value(nombreCompleto))
                .andReturn();
        Integer id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.data.id");
        return id.longValue();
    }
}
