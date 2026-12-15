package com.dev.apitorquelog.dto.cliente;

import com.dev.apitorquelog.entities.enums.TipoCliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotNull TipoCliente tipoCliente,
        @NotBlank @Size(max = 150) String nombreCompleto,
        @Size(max = 150) String nombreEmpresa,
        @Size(max = 30) String identificacionFiscal,
        @NotBlank @Size(max = 25) String telefonoPrincipal,
        @Size(max = 25) String telefonoSecundario,
        @Email @Size(max = 150) String correo,
        String direccion,
        String notas,
        @NotNull Boolean activo) {
}
