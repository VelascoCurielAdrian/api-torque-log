package com.dev.apitorquelog.services.usuario;

import com.dev.apitorquelog.dto.usuario.UsuarioActualizarRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioAltaRequest;
import com.dev.apitorquelog.dto.usuario.UsuarioResponse;
import java.util.List;

public interface UsuarioService {

    List<UsuarioResponse> listar(String subject);

    UsuarioResponse obtener(Long id, String subject);

    UsuarioResponse crear(UsuarioAltaRequest solicitud, String subject);

    UsuarioResponse actualizar(Long id, UsuarioActualizarRequest solicitud, String subject);

    UsuarioResponse desactivar(Long id, String subject);

    UsuarioResponse activar(Long id, String subject);
}
