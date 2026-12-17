package com.dev.apitorquelog.controllers.usuario;

import com.dev.apitorquelog.dto.usuario.UsuarioActualizarRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioAltaRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioResponse;
import com.dev.apitorquelog.infrastructure.shared.api.ApiResponse;
import com.dev.apitorquelog.infrastructure.shared.pagination.Pagina;
import com.dev.apitorquelog.infrastructure.shared.pagination.PaginacionRequest;
import com.dev.apitorquelog.services.usuario.UsuarioService;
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
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<?>> listar(
            @Valid PaginacionRequest paginacion,
            @AuthenticationPrincipal Jwt jwt) {
        if (paginacion.solicitaPaginacion()) {
            Pagina<UsuarioResponse> pagina = usuarioService.listarPaginado(paginacion, jwt.getSubject());
            return ResponseEntity.ok(ApiResponse.paginado(pagina.content(), pagina.content().size(), pagina.paginacion()));
        }
        List<UsuarioResponse> usuarios = usuarioService.listar(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.success(usuarios, usuarios.size()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UsuarioResponse>> obtener(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(usuarioService.obtener(id, jwt.getSubject()), 1));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UsuarioResponse>> crear(
            @Valid @RequestBody UsuarioAltaRequest solicitud,
            @AuthenticationPrincipal Jwt jwt) {
        UsuarioResponse usuario = usuarioService.crear(solicitud, jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(usuario, 1));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UsuarioResponse>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioActualizarRequest solicitud,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(
                usuarioService.actualizar(id, solicitud, jwt.getSubject()),
                1));
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<ApiResponse<UsuarioResponse>> desactivar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(usuarioService.desactivar(id, jwt.getSubject()), 1));
    }

    @PatchMapping("/{id}/activar")
    public ResponseEntity<ApiResponse<UsuarioResponse>> activar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(usuarioService.activar(id, jwt.getSubject()), 1));
    }
}
