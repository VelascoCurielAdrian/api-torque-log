package com.dev.apitorquelog.entities.enums;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;

@Getter
public enum RolUsuario {
    ADMIN("admin"),
    SUPER_ADMIN("super_admin");

    @EnumeratedValue
    private final String codigo;

    RolUsuario(String codigo) {
        this.codigo = codigo;
    }
}
