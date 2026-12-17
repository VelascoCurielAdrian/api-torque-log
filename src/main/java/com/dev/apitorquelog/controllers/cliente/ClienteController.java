package com.dev.apitorquelog.controllers.cliente;

import com.dev.apitorquelog.dto.cliente.ClienteRequest;
import com.dev.apitorquelog.dto.cliente.ClienteResponse;
import com.dev.apitorquelog.infrastructure.shared.api.ApiResponse;
import com.dev.apitorquelog.infrastructure.shared.pagination.Pagina;
import com.dev.apitorquelog.infrastructure.shared.pagination.PaginacionRequest;
import com.dev.apitorquelog.services.cliente.ClienteService;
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
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<?>> listar(
            @Valid PaginacionRequest paginacion,
            @AuthenticationPrincipal Jwt jwt) {
        if (paginacion.solicitaPaginacion()) {
            Pagina<ClienteResponse> pagina = clienteService.listarPaginado(paginacion, jwt.getSubject());
            return ResponseEntity.ok(ApiResponse.paginado(pagina.content(), pagina.content().size(), pagina.paginacion()));
        }
        List<ClienteResponse> clientes = clienteService.listar(jwt.getSubject());
        return ResponseEntity.ok(ApiResponse.success(clientes, clientes.size()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ClienteResponse>> obtener(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(clienteService.obtener(id, jwt.getSubject()), 1));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ClienteResponse>> crear(
            @Valid @RequestBody ClienteRequest solicitud,
            @AuthenticationPrincipal Jwt jwt) {
        ClienteResponse cliente = clienteService.crear(solicitud, jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(cliente, 1));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ClienteResponse>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ClienteRequest solicitud,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(ApiResponse.success(
                clienteService.actualizar(id, solicitud, jwt.getSubject()),
                1));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        clienteService.eliminar(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}
