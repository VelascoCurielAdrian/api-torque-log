package com.dev.apitorquelog.services.mecanico;

import com.dev.apitorquelog.dto.mecanico.MecanicoRequest;
import com.dev.apitorquelog.dto.mecanico.MecanicoResponse;
import com.dev.apitorquelog.infrastructure.shared.pagination.Pagina;
import com.dev.apitorquelog.infrastructure.shared.pagination.PaginacionRequest;
import java.util.List;

public interface MecanicoService {

    List<MecanicoResponse> listar(String subject);

    Pagina<MecanicoResponse> listarPaginado(PaginacionRequest paginacion, String subject);

    MecanicoResponse obtener(Long id, String subject);

    MecanicoResponse crear(MecanicoRequest solicitud, String subject);

    MecanicoResponse actualizar(Long id, MecanicoRequest solicitud, String subject);

    MecanicoResponse desactivar(Long id, String subject);

    MecanicoResponse activar(Long id, String subject);
}
