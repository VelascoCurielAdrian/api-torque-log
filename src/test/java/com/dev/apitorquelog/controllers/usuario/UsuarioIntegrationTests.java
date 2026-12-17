package com.dev.apitorquelog.controllers.usuario;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dev.apitorquelog.entities.Usuario;
import com.dev.apitorquelog.entities.enums.RolUsuario;
import com.dev.apitorquelog.repositories.UsuarioRepository;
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
class UsuarioIntegrationTests {

    private static final String CONTRASENA = "12345678";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void administradorDaDeAltaYListaUsuariosDeSuTaller() throws Exception {
        String token = registrarTaller("gestion.lista@test.com", "Taller Lista");

        crearUsuario(token, "gestion.lista.nuevo@test.com", "ADMIN");

        mockMvc.perform(get("/api/usuarios").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.count").value(2))
                .andExpect(jsonPath("$.data[0].activo").value(true))
                .andExpect(jsonPath("$.data[0].tallerNombre").value("Taller Lista"));
    }

    @Test
    void altaRechazaCorreoYaRegistrado() throws Exception {
        String token = registrarTaller("gestion.duplicado@test.com", "Taller Duplicado");

        mockMvc.perform(post("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content(cuerpoAlta("gestion.duplicado@test.com", "ADMIN")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("AUTH_EMAIL_ALREADY_REGISTERED"));
    }

    @Test
    void administradorNoPuedeCrearSuperAdmin() throws Exception {
        String token = registrarTaller("gestion.rol@test.com", "Taller Rol Gestion");

        mockMvc.perform(post("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content(cuerpoAlta("gestion.rol.nuevo@test.com", "SUPER_ADMIN")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("USER_FORBIDDEN"));
    }

    @Test
    void superAdminPuedeCrearSuperAdmin() throws Exception {
        String token = registrarTaller("gestion.super@test.com", "Taller Super");
        promoverASuperAdmin("gestion.super@test.com");

        crearUsuario(token, "gestion.super.nuevo@test.com", "SUPER_ADMIN");
    }

    @Test
    void usuarioDeOtroTallerRespondeNoEncontrado() throws Exception {
        String tokenA = registrarTaller("gestion.aislado.a@test.com", "Taller Aislado A");
        String tokenB = registrarTaller("gestion.aislado.b@test.com", "Taller Aislado B");
        long idUsuarioA = idSesion(tokenA);

        mockMvc.perform(get("/api/usuarios/" + idUsuarioA)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenB))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("USER_NOT_FOUND"));
    }

    @Test
    void actualizarCambiaNombreYCorreo() throws Exception {
        String token = registrarTaller("gestion.edicion@test.com", "Taller Edicion");
        long id = crearUsuario(token, "gestion.edicion.nuevo@test.com", "ADMIN");

        mockMvc.perform(put("/api/usuarios/" + id)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content("""
                                {"nombreCompleto":"Nombre Editado","correo":"gestion.edicion.editado@test.com","rol":"ADMIN"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nombreCompleto").value("Nombre Editado"))
                .andExpect(jsonPath("$.data.correo").value("gestion.edicion.editado@test.com"));
    }

    @Test
    void desactivarImpideIniciarSesionYUsarTokenExistente() throws Exception {
        String tokenAdmin = registrarTaller("gestion.baja@test.com", "Taller Baja");
        String correoNuevo = "gestion.baja.nuevo@test.com";
        long idNuevo = crearUsuario(tokenAdmin, correoNuevo, "ADMIN");
        String tokenNuevo = iniciarSesion(correoNuevo);

        mockMvc.perform(patch("/api/usuarios/" + idNuevo + "/desactivar")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.activo").value(false));

        mockMvc.perform(post("/api/auth/iniciar-sesion")
                        .contentType("application/json")
                        .content("""
                                {"correo":"%s","contrasena":"%s"}
                                """.formatted(correoNuevo, CONTRASENA)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("AUTH_INVALID_CREDENTIALS"));

        mockMvc.perform(get("/api/clientes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenNuevo))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("AUTH_USER_NOT_FOUND"));
    }

    @Test
    void reactivarPermiteIniciarSesionDeNuevo() throws Exception {
        String tokenAdmin = registrarTaller("gestion.reactiva@test.com", "Taller Reactiva");
        String correoNuevo = "gestion.reactiva.nuevo@test.com";
        long idNuevo = crearUsuario(tokenAdmin, correoNuevo, "ADMIN");

        mockMvc.perform(patch("/api/usuarios/" + idNuevo + "/desactivar")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/usuarios/" + idNuevo + "/activar")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.activo").value(true));

        iniciarSesion(correoNuevo);
    }

    @Test
    void administradorNoPuedeDesactivarseASiMismo() throws Exception {
        String token = registrarTaller("gestion.yo@test.com", "Taller Yo");
        long idPropio = idSesion(token);

        mockMvc.perform(patch("/api/usuarios/" + idPropio + "/desactivar")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("USER_SELF_DEACTIVATION"));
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

    private String iniciarSesion(String correo) throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/auth/iniciar-sesion")
                        .contentType("application/json")
                        .content("""
                                {"correo":"%s","contrasena":"%s"}
                                """.formatted(correo, CONTRASENA)))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(resultado.getResponse().getContentAsString(), "$.data.tokenAcceso");
    }

    private long idSesion(String token) throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/auth/verify-sesion")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        Integer id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.data.id");
        return id.longValue();
    }

    private long crearUsuario(String token, String correo, String rol) throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType("application/json")
                        .content(cuerpoAlta(correo, rol)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.correo").value(correo))
                .andReturn();
        Integer id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.data.id");
        return id.longValue();
    }

    private void promoverASuperAdmin(String correo) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correo).orElseThrow();
        usuario.setRol(RolUsuario.SUPER_ADMIN);
        usuarioRepository.save(usuario);
    }

    private String cuerpoAlta(String correo, String rol) {
        return """
                {"nombreCompleto":"Usuario Nuevo","correo":"%s","contrasena":"%s","rol":"%s"}
                """.formatted(correo, CONTRASENA, rol);
    }
}
