package com.dev.apitorquelog.services.lecturaodometro;

import com.dev.apitorquelog.dto.lecturaodometro.LecturaOdometroRequest;
import com.dev.apitorquelog.dto.lecturaodometro.LecturaOdometroResponse;
import java.util.List;

public interface LecturaOdometroService {

    List<LecturaOdometroResponse> listar(Long vehiculoId, String subject);

    LecturaOdometroResponse obtener(Long id, String subject);

    LecturaOdometroResponse crear(LecturaOdometroRequest solicitud, String subject);

    LecturaOdometroResponse actualizar(Long id, LecturaOdometroRequest solicitud, String subject);

    void eliminar(Long id, String subject);
}
