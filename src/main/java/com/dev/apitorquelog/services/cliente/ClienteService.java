package com.dev.apitorquelog.services.cliente;

import com.dev.apitorquelog.dto.cliente.ClienteRequest;
import com.dev.apitorquelog.dto.cliente.ClienteResponse;
import java.util.List;

public interface ClienteService {

    List<ClienteResponse> listar(String subject);

    ClienteResponse obtener(Long id, String subject);

    ClienteResponse crear(ClienteRequest solicitud, String subject);

    ClienteResponse actualizar(Long id, ClienteRequest solicitud, String subject);

    void eliminar(Long id, String subject);
}
