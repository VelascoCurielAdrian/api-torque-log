package com.dev.apitorquelog.dto.cliente;

import java.time.Instant;

import com.dev.apitorquelog.entities.enums.TipoCliente;

public record ClienteResponse(
        Long id,
        Long tallerId,
        TipoCliente tipoCliente,
        String nombreCompleto,
        String nombreEmpresa,
        String identificacionFiscal,
        String telefonoPrincipal,
        String telefonoSecundario,
        String correo,
        String direccion,
        String notas,
        Boolean activo,
        Instant creadoEn,
        Instant actualizadoEn) {
}
