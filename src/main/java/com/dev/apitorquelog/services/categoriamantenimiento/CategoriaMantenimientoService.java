package com.dev.apitorquelog.services.categoriamantenimiento;

import com.dev.apitorquelog.dto.categoriamantenimiento.CategoriaMantenimientoRequest;
import com.dev.apitorquelog.dto.categoriamantenimiento.CategoriaMantenimientoResponse;
import java.util.List;

public interface CategoriaMantenimientoService {

    List<CategoriaMantenimientoResponse> listar();

    CategoriaMantenimientoResponse obtener(Short id);

    CategoriaMantenimientoResponse crear(CategoriaMantenimientoRequest solicitud);

    CategoriaMantenimientoResponse actualizar(Short id, CategoriaMantenimientoRequest solicitud);

    void eliminar(Short id);
}
