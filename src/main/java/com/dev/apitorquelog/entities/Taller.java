package com.dev.apitorquelog.entities;

import com.dev.apitorquelog.entities.base.EntidadAuditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "talleres")
@Getter
@Setter
public class Taller extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(name = "nombre_comercial", nullable = false, length = 150)
    private String nombreComercial;

    @Column(name = "razon_social", length = 180)
    private String razonSocial;

    @Column(name = "identificacion_fiscal", length = 30)
    private String identificacionFiscal;

    @Column(name = "telefono", length = 25)
    private String telefono;

    @Column(name = "correo_contacto", length = 150)
    private String correoContacto;

    @Column(name = "direccion", columnDefinition = "TEXT")
    private String direccion;

    @Column(name = "moneda", nullable = false, length = 3)
    @JdbcTypeCode(SqlTypes.CHAR)
    private String moneda = "MXN";

    @Column(name = "notas_pie_orden", columnDefinition = "TEXT")
    private String notasPieOrden;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    protected Taller() {
    }

    public static Taller nuevo(String nombreComercial) {
        Taller taller = new Taller();
        taller.setNombreComercial(nombreComercial);
        return taller;
    }
}
