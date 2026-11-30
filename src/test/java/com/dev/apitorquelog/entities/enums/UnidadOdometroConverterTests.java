package com.dev.apitorquelog.entities.enums;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class UnidadOdometroConverterTests {

    private final UnidadOdometroConverter converter = new UnidadOdometroConverter();

    @Test
    void convierteUnidadesAlFormatoDefinidoEnLaBaseDeDatos() {
        assertEquals("km", converter.convertToDatabaseColumn(UnidadOdometro.KILOMETROS));
        assertEquals("mi", converter.convertToDatabaseColumn(UnidadOdometro.MILLAS));
        assertEquals(UnidadOdometro.KILOMETROS, converter.convertToEntityAttribute("km"));
        assertEquals(UnidadOdometro.MILLAS, converter.convertToEntityAttribute("mi"));
    }

    @Test
    void rechazaCodigosDeUnidadDesconocidos() {
        assertThrows(IllegalArgumentException.class, () -> converter.convertToEntityAttribute("yd"));
    }
}
