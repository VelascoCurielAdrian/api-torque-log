package com.dev.apitorquelog.services.reglamantenimiento;

import com.dev.apitorquelog.dto.reglamantenimiento.ReglaMantenimientoRequest;
import com.dev.apitorquelog.dto.reglamantenimiento.ReglaMantenimientoResponse;
import java.util.List;

public interface ReglaMantenimientoService {

    List<ReglaMantenimientoResponse> listar(Long vehiculoId, String subject);

    ReglaMantenimientoResponse obtener(Long id, String subject);

    ReglaMantenimientoResponse crear(ReglaMantenimientoRequest solicitud, String subject);

    ReglaMantenimientoResponse actualizar(Long id, ReglaMantenimientoRequest solicitud, String subject);

    void eliminar(Long id, String subject);
}
