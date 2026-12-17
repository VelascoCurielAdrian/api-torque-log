package com.dev.apitorquelog.controllers.mecanico;

import com.dev.apitorquelog.dto.mecanico.MecanicoRequest;
import com.dev.apitorquelog.dto.mecanico.MecanicoResponse;
import com.dev.apitorquelog.infrastructure.shared.api.ApiResponse;
import com.dev.apitorquelog.infrastructure.shared.pagination.Pagina;
import com.dev.apitorquelog.infrastructure.shared.pagination.PaginacionRequest;
import com.dev.apitorquelog.services.mecanico.MecanicoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mecanicos")
public class MecanicoController {

    private final MecanicoService mecanicoService;

    public MecanicoController(MecanicoService mecanicoService) {
        this.mecanicoService = mecanicoService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<?>> listar(
            @Valid PaginacionRequest paginacion,
            @AuthenticationPrincipal Jwt jwt) {
        if (paginacion.solicitaPaginacion()) {
            Pagina<MecanicoResponse> pagina = mecanicoService.listarPaginado(paginacion, jwt.getSubject());
            return ResponseEntity.ok(ApiResponse.paginado(pagina.content(), pagina.content().size(), pagina.paginacion()));
        }
        List<MecanicoResponse> mecanicos = mecanicoService.listar(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.success(mecanicos, mecanicos.size()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MecanicoResponse>> obtener(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(mecanicoService.obtener(id, jwt.getSubject()), 1));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MecanicoResponse>> crear(
            @Valid @RequestBody MecanicoRequest solicitud,
            @AuthenticationPrincipal Jwt jwt) {
        MecanicoResponse mecanico = mecanicoService.crear(solicitud, jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(mecanico, 1));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MecanicoResponse>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody MecanicoRequest solicitud,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(
                mecanicoService.actualizar(id, solicitud, jwt.getSubject()),
                1));
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<ApiResponse<MecanicoResponse>> desactivar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(mecanicoService.desactivar(id, jwt.getSubject()), 1));
    }

    @PatchMapping("/{id}/activar")
    public ResponseEntity<ApiResponse<MecanicoResponse>> activar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(mecanicoService.activar(id, jwt.getSubject()), 1));
    }
}
