package com.dev.apitorquelog.controllers.lecturaodometro;

import com.dev.apitorquelog.dto.lecturaodometro.LecturaOdometroRequest;
import com.dev.apitorquelog.dto.lecturaodometro.LecturaOdometroResponse;
import com.dev.apitorquelog.infrastructure.shared.api.ApiResponse;
import com.dev.apitorquelog.services.lecturaodometro.LecturaOdometroService;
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
@RequestMapping("/lecturas-odometro")
public class LecturaOdometroController {

    private final LecturaOdometroService lecturaService;

    public LecturaOdometroController(LecturaOdometroService lecturaService) {
        this.lecturaService = lecturaService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LecturaOdometroResponse>>> listar(
            @RequestParam(required = false) Long vehiculoId,
            @AuthenticationPrincipal Jwt jwt) {
        List<LecturaOdometroResponse> lecturas = lecturaService.listar(vehiculoId, jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.success(lecturas, lecturas.size()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LecturaOdometroResponse>> obtener(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(lecturaService.obtener(id, jwt.getSubject()), 1));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LecturaOdometroResponse>> crear(
            @Valid @RequestBody LecturaOdometroRequest solicitud,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(lecturaService.crear(solicitud, jwt.getSubject()), 1));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LecturaOdometroResponse>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody LecturaOdometroRequest solicitud,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(
                lecturaService.actualizar(id, solicitud, jwt.getSubject()),
                1));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        lecturaService.eliminar(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}
