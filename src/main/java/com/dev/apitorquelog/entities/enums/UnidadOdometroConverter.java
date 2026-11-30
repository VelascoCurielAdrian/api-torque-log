package com.dev.apitorquelog.entities.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class UnidadOdometroConverter implements AttributeConverter<UnidadOdometro, String> {

    @Override
    public String convertToDatabaseColumn(UnidadOdometro unidad) {
        return unidad == null ? null : unidad.getCodigo();
    }

    @Override
    public UnidadOdometro convertToEntityAttribute(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (UnidadOdometro unidad : UnidadOdometro.values()) {
            if (unidad.getCodigo().equals(codigo)) {
                return unidad;
            }
        }
        throw new IllegalArgumentException("Unidad de odómetro no reconocida: " + codigo);
    }
}
