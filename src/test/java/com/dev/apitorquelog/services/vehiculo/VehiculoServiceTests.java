package com.dev.apitorquelog.services.vehiculo;

import com.dev.apitorquelog.dto.auth.AuthResponse;
import com.dev.apitorquelog.dto.usuario.UsuarioCrearRequest;
import com.dev.apitorquelog.repositories.UsuarioRepository;
import com.dev.apitorquelog.repositories.VehiculoRepository;
import com.dev.apitorquelog.services.auth.AuthService;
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
class VehiculoServiceTests {

    @Autowired
    private AuthService authService;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void limpiarVehiculos() {
        vehiculoRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    @Test
    void creaConsultaActualizaYEliminaVehiculoDelUsuarioAutenticado() throws Exception {
        AuthResponse sesion = registrar("ada@example.com");
        String vehiculo = """
                {
                  "alias": "Diario",
                  "marca": "Ford",
                  "modelo": "Ranger",
                  "anio": 2024,
                  "especificacionMotor": "2.3 L",
                  "transmision": "Automática",
                  "vin": "1FTXXXXXXX",
                  "placa": "ABC123",
                  "unidadOdometro": "KILOMETROS",
                  "odometroActual": 125,
                  "activo": true
                }
                """;

        mockMvc.perform(post("/api/vehiculos")
                        .header("Authorization", "Bearer " + sesion.tokenAcceso())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehiculo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.usuarioId").value(sesion.usuario().id()))
                .andExpect(jsonPath("$.data.marca").value("Ford"));
        long vehiculoId = vehiculoRepository.findAll().get(0).getId();

        mockMvc.perform(get("/api/vehiculos")
                        .header("Authorization", "Bearer " + sesion.tokenAcceso()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.count").value(1))
                .andExpect(jsonPath("$.data[0].id").value(vehiculoId));

        mockMvc.perform(put("/api/vehiculos/{id}", vehiculoId)
                        .header("Authorization", "Bearer " + sesion.tokenAcceso())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehiculo.replace("\"marca\": \"Ford\"", "\"marca\": \"Toyota\"")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.marca").value("Toyota"));

        mockMvc.perform(delete("/api/vehiculos/{id}", vehiculoId)
                        .header("Authorization", "Bearer " + sesion.tokenAcceso()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/vehiculos/{id}", vehiculoId)
                        .header("Authorization", "Bearer " + sesion.tokenAcceso()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("VEHICLE_NOT_FOUND"));
    }

    @Test
    void usuarioNoPuedeConsultarNiModificarVehiculoDeOtroUsuario() throws Exception {
        AuthResponse propietaria = registrar("ada@example.com");
        AuthResponse otroUsuario = registrar("grace@example.com");
        String vehiculo = """
                {
                  "marca": "Ford",
                  "modelo": "Ranger",
                  "anio": 2024,
                  "unidadOdometro": "KILOMETROS",
                  "odometroActual": 0,
                  "activo": true
                }
                """;
        mockMvc.perform(post("/api/vehiculos")
                        .header("Authorization", "Bearer " + propietaria.tokenAcceso())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehiculo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.usuarioId").value(propietaria.usuario().id()));
        long vehiculoId = vehiculoRepository.findAll().get(0).getId();

        mockMvc.perform(get("/api/vehiculos/{id}", vehiculoId)
                        .header("Authorization", "Bearer " + otroUsuario.tokenAcceso()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("VEHICLE_NOT_FOUND"));

        mockMvc.perform(put("/api/vehiculos/{id}", vehiculoId)
                        .header("Authorization", "Bearer " + otroUsuario.tokenAcceso())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehiculo.replace("\"marca\": \"Ford\"", "\"marca\": \"Toyota\"")))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/vehiculos")
                        .header("Authorization", "Bearer " + propietaria.tokenAcceso()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.count").value(1))
                .andExpect(jsonPath("$.data[0].marca").value("Ford"));
    }

    private AuthResponse registrar(String correo) {
        return authService.registrar(
                new UsuarioCrearRequest("Usuario de prueba", correo, "clave-segura-123"));
    }
}
