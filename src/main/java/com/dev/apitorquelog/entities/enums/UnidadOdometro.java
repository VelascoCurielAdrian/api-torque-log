package com.dev.apitorquelog.entities.enums;

import lombok.Getter;

@Getter
public enum UnidadOdometro {
    KILOMETROS("km"),
    MILLAS("mi");

    private final String codigo;

    UnidadOdometro(String codigo) {
        this.codigo = codigo;
    }

}
