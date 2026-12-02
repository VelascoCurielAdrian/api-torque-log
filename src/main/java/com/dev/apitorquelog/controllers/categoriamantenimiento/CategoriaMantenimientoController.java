package com.dev.apitorquelog.controllers.categoriamantenimiento;

import com.dev.apitorquelog.dto.categoriamantenimiento.CategoriaMantenimientoRequest;
import com.dev.apitorquelog.dto.categoriamantenimiento.CategoriaMantenimientoResponse;
import com.dev.apitorquelog.infrastructure.shared.api.ApiResponse;
import com.dev.apitorquelog.services.categoriamantenimiento.CategoriaMantenimientoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/categorias-mantenimiento")
public class CategoriaMantenimientoController {

    private final CategoriaMantenimientoService categoriaService;

    public CategoriaMantenimientoController(CategoriaMantenimientoService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoriaMantenimientoResponse>>> listar() {
        List<CategoriaMantenimientoResponse> categorias = categoriaService.listar();
        return ResponseEntity.ok(ApiResponse.success(categorias, categorias.size()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoriaMantenimientoResponse>> obtener(@PathVariable Short id) {
        return ResponseEntity.ok(ApiResponse.success(categoriaService.obtener(id), 1));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoriaMantenimientoResponse>> crear(
            @Valid @RequestBody CategoriaMantenimientoRequest solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(categoriaService.crear(solicitud), 1));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoriaMantenimientoResponse>> actualizar(
            @PathVariable Short id,
            @Valid @RequestBody CategoriaMantenimientoRequest solicitud) {
        return ResponseEntity.ok(ApiResponse.success(categoriaService.actualizar(id, solicitud), 1));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Short id) {
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
