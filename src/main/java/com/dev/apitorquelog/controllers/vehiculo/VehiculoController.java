package com.dev.apitorquelog.controllers.vehiculo;

import com.dev.apitorquelog.dto.vehiculo.VehiculoRequest;
import com.dev.apitorquelog.dto.vehiculo.VehiculoResponse;
import com.dev.apitorquelog.infrastructure.shared.api.ApiResponse;
import com.dev.apitorquelog.services.vehiculo.VehiculoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vehiculos")
public class VehiculoController {

    private final VehiculoService vehiculoService;

    public VehiculoController(VehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VehiculoResponse>>> listar(
            @AuthenticationPrincipal Jwt jwt) {
        List<VehiculoResponse> vehiculos = vehiculoService.listar(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.success(vehiculos, vehiculos.size()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VehiculoResponse>> obtener(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        VehiculoResponse vehiculo = vehiculoService.obtener(id, jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.success(vehiculo, 1));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VehiculoResponse>> crear(
            @Valid @RequestBody VehiculoRequest solicitud,
            @AuthenticationPrincipal Jwt jwt) {
        VehiculoResponse vehiculo = vehiculoService.crear(solicitud, jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(vehiculo, 1));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VehiculoResponse>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody VehiculoRequest solicitud,
            @AuthenticationPrincipal Jwt jwt) {
        VehiculoResponse vehiculo = vehiculoService.actualizar(id, solicitud, jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.success(vehiculo, 1));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        vehiculoService.eliminar(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}
