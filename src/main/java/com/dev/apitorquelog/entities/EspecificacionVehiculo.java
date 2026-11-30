package com.dev.apitorquelog.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "especificaciones_vehiculo")
@Getter
@Setter
public class EspecificacionVehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;

    @Column(name = "grupo_especificacion", nullable = false, length = 60)
    private String grupoEspecificacion;

    @Column(name = "clave_especificacion", nullable = false, length = 80)
    private String claveEspecificacion;

    @Column(name = "valor_especificacion", nullable = false, length = 150)
    private String valorEspecificacion;

    @Column(name = "notas", length = 255)
    private String notas;

    protected EspecificacionVehiculo() {
    }

}
