package com.dev.apitorquelog.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InicioSesionRequest(
        @NotBlank @Email @Size(max = 150) String correo,
        @NotBlank @Size(max = 72) String contrasena) {
}
