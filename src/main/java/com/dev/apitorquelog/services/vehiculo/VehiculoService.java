package com.dev.apitorquelog.services.vehiculo;

import com.dev.apitorquelog.dto.vehiculo.VehiculoRequest;
import com.dev.apitorquelog.dto.vehiculo.VehiculoResponse;
import com.dev.apitorquelog.infrastructure.shared.pagination.Pagina;
import com.dev.apitorquelog.infrastructure.shared.pagination.PaginacionRequest;
import java.util.List;

public interface VehiculoService {

    List<VehiculoResponse> listar(String subject);

    Pagina<VehiculoResponse> listarPaginado(PaginacionRequest paginacion, String subject);

    VehiculoResponse obtener(Long id, String subject);

    VehiculoResponse crear(VehiculoRequest solicitud, String subject);

    VehiculoResponse actualizar(Long id, VehiculoRequest solicitud, String subject);

    void eliminar(Long id, String subject);
}
