package com.dev.apitorquelog.controllers.vehiculo;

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
class VehiculoPaginacionIntegrationTests {

    private static final String CONTRASENA = "12345678";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sinParametrosDevuelveListaCompletaSinMetadatosDePaginacion() throws Exception {
        String token = registrarTaller("pag.veh.sinparams@test.com", "Taller Veh Sin Params");
        crearVehiculo(token, "Ford", "Ranger", "ABC123");

        mockMvc.perform(get("/api/vehiculos").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.count").value(1))
                .andExpect(jsonPath("$.meta.paginacion").doesNotExist());
    }

    @Test
    void paginaYBusquedaPorMarcaOPlaca() throws Exception {
        String token = registrarTaller("pag.veh.busqueda@test.com", "Taller Veh Busqueda");
        crearVehiculo(token, "Ford", "Ranger", "ABC123");
        crearVehiculo(token, "Nissan", "Frontier", "XYZ999");
        crearVehiculo(token, "Ford", "F-150", "QQQ111");

        mockMvc.perform(get("/api/vehiculos")
                        .param("page", "0")
                        .param("size", "2")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.count").value(2))
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(3))
                .andExpect(jsonPath("$.meta.paginacion.totalPages").value(2));

        mockMvc.perform(get("/api/vehiculos")
                        .param("search", "ford")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(2));

        mockMvc.perform(get("/api/vehiculos")
                        .param("search", "xyz999")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(1))
                .andExpect(jsonPath("$.data[0].marca").value("Nissan"));
    }

    @Test
    void busquedaNoExponeVehiculosDeOtroTaller() throws Exception {
        String tokenA = registrarTaller("pag.veh.aislado.a@test.com", "Taller Veh Aislado A");
        String tokenB = registrarTaller("pag.veh.aislado.b@test.com", "Taller Veh Aislado B");
        crearVehiculo(tokenA, "Ford", "Ranger", "ABC123");

        mockMvc.perform(get("/api/vehiculos")
                        .param("search", "ford")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(0));
    }

    @Test
    void rechazaCampoDeOrdenNoPermitido() throws Exception {
        String token = registrarTaller("pag.veh.campo@test.com", "Taller Veh Campo");

        mockMvc.perform(get("/api/vehiculos")
                        .param("sort", "clienteId,asc")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("PAGINATION_INVALID"));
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

    private void crearVehiculo(String token, String marca, String modelo, String placa) throws Exception {
        long clienteId = crearCliente(token);
        mockMvc.perform(post("/api/vehiculos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"clienteId":%d,"marca":"%s","modelo":"%s","anio":2024,
                                 "tipoCombustible":"GASOLINA","placa":"%s",
                                 "unidadOdometro":"KILOMETROS","odometroActual":0,"activo":true}
                                """.formatted(clienteId, marca, modelo, placa)))
                .andExpect(status().isCreated());
    }

    private long crearCliente(String token) throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/clientes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"tipoCliente":"PARTICULAR","nombreCompleto":"Cliente Vehiculo",
                                 "telefonoPrincipal":"5550000000","activo":true}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        Integer id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.data.id");
        return id.longValue();
    }
}
