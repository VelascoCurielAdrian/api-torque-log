package com.dev.apitorquelog.services.mantenimiento;

import com.dev.apitorquelog.dto.auth.AuthResponse;
import com.dev.apitorquelog.dto.usuario.UsuarioCrearRequest;
import com.dev.apitorquelog.dto.vehiculo.VehiculoRequest;
import com.dev.apitorquelog.dto.vehiculo.VehiculoResponse;
import com.dev.apitorquelog.entities.enums.UnidadOdometro;
import com.dev.apitorquelog.repositories.CategoriaMantenimientoRepository;
import com.dev.apitorquelog.repositories.LecturaOdometroRepository;
import com.dev.apitorquelog.repositories.ReglaMantenimientoRepository;
import com.dev.apitorquelog.repositories.RegistroServicioRepository;
import com.dev.apitorquelog.repositories.UsuarioRepository;
import com.dev.apitorquelog.repositories.VehiculoRepository;
import com.dev.apitorquelog.services.auth.AuthService;
import com.dev.apitorquelog.services.vehiculo.VehiculoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MantenimientoServiceTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    @Autowired
    private VehiculoService vehiculoService;

    @Autowired
    private LecturaOdometroRepository lecturaRepository;

    @Autowired
    private ReglaMantenimientoRepository reglaRepository;

    @Autowired
    private CategoriaMantenimientoRepository categoriaRepository;

    @Autowired
    private RegistroServicioRepository registroServicioRepository;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @BeforeEach
    void limpiarDatos() {
        registroServicioRepository.deleteAll();
        reglaRepository.deleteAll();
        lecturaRepository.deleteAll();
        vehiculoRepository.deleteAll();
        categoriaRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    @Test
    void lecturasActualizanOdometroPorFechaYRespetanPropietario() throws Exception {
        AuthResponse sesion = registrar("ada@example.com");
        AuthResponse otraSesion = registrar("grace@example.com");
        VehiculoResponse vehiculo = crearVehiculo(sesion);

        mockMvc.perform(post("/api/lecturas-odometro")
                        .header("Authorization", bearer(sesion))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lecturaJson(vehiculo.id(), 700, "2026-12-01")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.lectura").value(700));

        mockMvc.perform(post("/api/lecturas-odometro")
                        .header("Authorization", bearer(sesion))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lecturaJson(vehiculo.id(), 600, "2026-11-30")))
                .andExpect(status().isCreated());

        long lecturaMasReciente = lecturaRepository
                .findFirstByVehiculo_IdOrderByRegistradaElDescIdDesc(vehiculo.id())
                .orElseThrow()
                .getId();

        mockMvc.perform(get("/api/vehiculos/{id}", vehiculo.id())
                        .header("Authorization", bearer(sesion)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.odometroActual").value(700));

        mockMvc.perform(get("/api/lecturas-odometro/{id}", lecturaMasReciente)
                        .header("Authorization", bearer(otraSesion)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("ODOMETER_READING_NOT_FOUND"));

        mockMvc.perform(put("/api/lecturas-odometro/{id}", lecturaMasReciente)
                        .header("Authorization", bearer(sesion))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lecturaJson(vehiculo.id(), 800, "2026-12-01")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.lectura").value(800));

        mockMvc.perform(get("/api/vehiculos/{id}", vehiculo.id())
                        .header("Authorization", bearer(sesion)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.odometroActual").value(800));

        mockMvc.perform(delete("/api/lecturas-odometro/{id}", lecturaMasReciente)
                        .header("Authorization", bearer(sesion)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/vehiculos/{id}", vehiculo.id())
                        .header("Authorization", bearer(sesion)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.odometroActual").value(600));
    }

    @Test
    void administraCategoriasYReglasSoloEnVehiculosPropios() throws Exception {
        AuthResponse sesion = registrar("ada@example.com");
        AuthResponse otraSesion = registrar("grace@example.com");
        VehiculoResponse vehiculo = crearVehiculo(sesion);

        mockMvc.perform(post("/api/categorias-mantenimiento")
                        .header("Authorization", bearer(sesion))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Motor",
                                  "nombreIcono": "engine"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.nombre").value("Motor"));
        short categoriaId = categoriaRepository.findAll().get(0).getId();

        mockMvc.perform(post("/api/categorias-mantenimiento")
                        .header("Authorization", bearer(sesion))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Motor"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("MAINTENANCE_CATEGORY_ALREADY_EXISTS"));

        mockMvc.perform(post("/api/reglas-mantenimiento")
                        .header("Authorization", bearer(sesion))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reglaJson(vehiculo.id(), categoriaId, "Cambio de aceite", 5000)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.nombreTarea").value("Cambio de aceite"));
        long reglaId = reglaRepository.findAllByVehiculo_Usuario_IdOrderByIdAsc(sesion.usuario().id())
                .get(0)
                .getId();

        mockMvc.perform(get("/api/reglas-mantenimiento?vehiculoId={id}", vehiculo.id())
                        .header("Authorization", bearer(sesion)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.count").value(1));

        mockMvc.perform(get("/api/reglas-mantenimiento/{id}", reglaId)
                        .header("Authorization", bearer(otraSesion)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("MAINTENANCE_RULE_NOT_FOUND"));

        mockMvc.perform(delete("/api/categorias-mantenimiento/{id}", categoriaId)
                        .header("Authorization", bearer(sesion)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("MAINTENANCE_CATEGORY_IN_USE"));

        mockMvc.perform(put("/api/reglas-mantenimiento/{id}", reglaId)
                        .header("Authorization", bearer(sesion))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reglaJson(vehiculo.id(), categoriaId, "Cambio de aceite", 6000)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.intervaloDistancia").value(6000));

        mockMvc.perform(delete("/api/reglas-mantenimiento/{id}", reglaId)
                        .header("Authorization", bearer(sesion)))
                .andExpect(status().isNoContent());

        mockMvc.perform(put("/api/categorias-mantenimiento/{id}", categoriaId)
                        .header("Authorization", bearer(sesion))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Motor y transmisión",
                                  "nombreIcono": "engine"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nombre").value("Motor y transmisión"));

        mockMvc.perform(delete("/api/categorias-mantenimiento/{id}", categoriaId)
                        .header("Authorization", bearer(sesion)))
                .andExpect(status().isNoContent());
    }

    @Test
    void rutaInexistenteDevuelveNotFoundConElFormatoDeLaApi() throws Exception {
        AuthResponse sesion = registrar("ada@example.com");

        mockMvc.perform(get("/api/ruta-inexistente")
                        .header("Authorization", bearer(sesion)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.meta.status").value("ERROR"))
                .andExpect(jsonPath("$.error.code").value("RESOURCE_NOT_FOUND"));
    }

    private AuthResponse registrar(String correo) {
        return authService.registrar(new UsuarioCrearRequest("Usuario de prueba", correo, "clave-segura-123"));
    }

    private VehiculoResponse crearVehiculo(AuthResponse sesion) {
        return vehiculoService.crear(
                new VehiculoRequest(
                        null,
                        "Honda",
                        "Civic",
                        (short) 2020,
                        null,
                        null,
                        null,
                        null,
                        UnidadOdometro.KILOMETROS,
                        0,
                        true),
                sesion.usuario().id().toString());
    }

    private String bearer(AuthResponse sesion) {
        return "Bearer " + sesion.tokenAcceso();
    }

    private String lecturaJson(Long vehiculoId, int lectura, String registradaEl) {
        return """
                {
                  "vehiculoId": %d,
                  "lectura": %d,
                  "registradaEl": "%s",
                  "notas": "Prueba"
                }
                """.formatted(vehiculoId, lectura, registradaEl);
    }

    private String reglaJson(Long vehiculoId, short categoriaId, String nombre, int intervaloDistancia) {
        return """
                {
                  "vehiculoId": %d,
                  "categoriaId": %d,
                  "nombreTarea": "%s",
                  "descripcion": "Mantenimiento preventivo",
                  "tipoRegla": "RECURRENTE",
                  "intervaloDistancia": %d,
                  "intervaloMeses": null,
                  "distanciaAviso": 1000,
                  "diasAviso": 30,
                  "ultimoServicioOdometro": 0,
                  "ultimaFechaServicio": "2026-11-01",
                  "odometroObjetivo": null,
                  "fechaObjetivo": null,
                  "prioridad": "NORMAL",
                  "activo": true
                }
                """.formatted(vehiculoId, categoriaId, nombre, intervaloDistancia);
    }
}
