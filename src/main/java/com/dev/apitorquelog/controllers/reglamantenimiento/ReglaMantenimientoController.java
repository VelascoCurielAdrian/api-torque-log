package com.dev.apitorquelog.controllers.reglamantenimiento;

import com.dev.apitorquelog.dto.reglamantenimiento.ReglaMantenimientoRequest;
import com.dev.apitorquelog.dto.reglamantenimiento.ReglaMantenimientoResponse;
import com.dev.apitorquelog.infrastructure.shared.api.ApiResponse;
import com.dev.apitorquelog.services.reglamantenimiento.ReglaMantenimientoService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reglas-mantenimiento")
public class ReglaMantenimientoController {

    private final ReglaMantenimientoService reglaService;

    public ReglaMantenimientoController(ReglaMantenimientoService reglaService) {
        this.reglaService = reglaService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ReglaMantenimientoResponse>>> listar(
            @RequestParam(required = false) Long vehiculoId,
            @AuthenticationPrincipal Jwt jwt) {
        List<ReglaMantenimientoResponse> reglas = reglaService.listar(vehiculoId, jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.success(reglas, reglas.size()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReglaMantenimientoResponse>> obtener(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(reglaService.obtener(id, jwt.getSubject()), 1));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReglaMantenimientoResponse>> crear(
            @Valid @RequestBody ReglaMantenimientoRequest solicitud,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(reglaService.crear(solicitud, jwt.getSubject()), 1));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ReglaMantenimientoResponse>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ReglaMantenimientoRequest solicitud,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(
                reglaService.actualizar(id, solicitud, jwt.getSubject()),
                1));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        reglaService.eliminar(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}
