package com.dev.apitorquelog.controllers.cliente;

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
class ClientePaginacionIntegrationTests {

    private static final String CONTRASENA = "12345678";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sinParametrosDevuelveListaCompletaSinMetadatosDePaginacion() throws Exception {
        String token = registrarTaller("pag.cli.sinparams@test.com", "Taller Cli Sin Params");
        crearCliente(token, "Ana Lopez");
        crearCliente(token, "Bruno Diaz");

        mockMvc.perform(get("/api/clientes").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.count").value(2))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.meta.paginacion").doesNotExist());
    }

    @Test
    void paginaDevuelveContenidoYMetadatos() throws Exception {
        String token = registrarTaller("pag.cli.paginas@test.com", "Taller Cli Paginas");
        crearCliente(token, "Ana Lopez");
        crearCliente(token, "Bruno Diaz");
        crearCliente(token, "Carla Perez");

        mockMvc.perform(get("/api/clientes")
                        .param("page", "0")
                        .param("size", "2")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.count").value(2))
                .andExpect(jsonPath("$.meta.paginacion.page").value(0))
                .andExpect(jsonPath("$.meta.paginacion.size").value(2))
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(3))
                .andExpect(jsonPath("$.meta.paginacion.totalPages").value(2))
                .andExpect(jsonPath("$.meta.paginacion.first").value(true))
                .andExpect(jsonPath("$.meta.paginacion.last").value(false))
                .andExpect(jsonPath("$.data[0].nombreCompleto").value("Ana Lopez"));

        mockMvc.perform(get("/api/clientes")
                        .param("page", "1")
                        .param("size", "2")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.count").value(1))
                .andExpect(jsonPath("$.meta.paginacion.last").value(true))
                .andExpect(jsonPath("$.data[0].nombreCompleto").value("Carla Perez"));
    }

    @Test
    void busquedaFiltraSinDistinguirMayusculas() throws Exception {
        String token = registrarTaller("pag.cli.busqueda@test.com", "Taller Cli Busqueda");
        crearCliente(token, "Ana Lopez");
        crearCliente(token, "Bruno Diaz");

        mockMvc.perform(get("/api/clientes")
                        .param("search", "BRUNO")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(1))
                .andExpect(jsonPath("$.data[0].nombreCompleto").value("Bruno Diaz"));
    }

    @Test
    void busquedaTrataComodinesComoTextoLiteral() throws Exception {
        String token = registrarTaller("pag.cli.comodin@test.com", "Taller Cli Comodin");
        crearCliente(token, "Ana Lopez");

        mockMvc.perform(get("/api/clientes")
                        .param("search", "%")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(0))
                .andExpect(jsonPath("$.data.length()").value(0));
    }


    @Test
    void ordenaPorCampoPermitidoEnDireccionDescendente() throws Exception {
        String token = registrarTaller("pag.cli.orden@test.com", "Taller Cli Orden");
        crearCliente(token, "Ana Lopez");
        crearCliente(token, "Carla Perez");

        mockMvc.perform(get("/api/clientes")
                        .param("sort", "nombreCompleto,desc")
                        .param("size", "1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].nombreCompleto").value("Carla Perez"));
    }

    @Test
    void rechazaCampoDeOrdenNoPermitido() throws Exception {
        String token = registrarTaller("pag.cli.campo@test.com", "Taller Cli Campo");

        mockMvc.perform(get("/api/clientes")
                        .param("sort", "tallerId,asc")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("PAGINATION_INVALID"));
    }

    @Test
    void rechazaTamanoFueraDeRango() throws Exception {
        String token = registrarTaller("pag.cli.tamano@test.com", "Taller Cli Tamano");

        mockMvc.perform(get("/api/clientes")
                        .param("size", "500")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void rechazaPaginaNoNumerica() throws Exception {
        String token = registrarTaller("pag.cli.tipo@test.com", "Taller Cli Tipo");

        mockMvc.perform(get("/api/clientes")
                        .param("page", "abc")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
    }

    @Test
    void busquedaNoExponeClientesDeOtroTaller() throws Exception {
        String tokenA = registrarTaller("pag.cli.aislado.a@test.com", "Taller Cli Aislado A");
        String tokenB = registrarTaller("pag.cli.aislado.b@test.com", "Taller Cli Aislado B");
        crearCliente(tokenA, "Ana Lopez");

        mockMvc.perform(get("/api/clientes")
                        .param("search", "ana")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.paginacion.totalElements").value(0));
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

    private void crearCliente(String token, String nombreCompleto) throws Exception {
        mockMvc.perform(post("/api/clientes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"tipoCliente":"PARTICULAR","nombreCompleto":"%s",
                                 "telefonoPrincipal":"5550000000","activo":true}
                                """.formatted(nombreCompleto)))
                .andExpect(status().isCreated());
    }
}
