package com.dev.apitorquelog.dto.categoriamantenimiento;

public record CategoriaMantenimientoResponse(
        Short id,
        String nombre,
        String descripcion,
        String nombreIcono) {
}
