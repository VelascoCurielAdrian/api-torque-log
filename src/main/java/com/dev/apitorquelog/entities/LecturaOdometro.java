package com.dev.apitorquelog.entities;

import java.time.LocalDate;
import java.time.ZoneId;

import com.dev.apitorquelog.entities.base.EntidadConCreacion;
import com.dev.apitorquelog.entities.enums.OrigenLectura;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "lecturas_odometro")
@Getter
@Setter
public class LecturaOdometro extends EntidadConCreacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;

    @Column(name = "lectura", nullable = false)
    private Integer lectura;

    @Column(name = "origen", nullable = false, length = 25)
    @Enumerated(EnumType.STRING)
    private OrigenLectura origen = OrigenLectura.AJUSTE_MANUAL;

    @Column(name = "registrada_el", nullable = false)
    private LocalDate registradaEl = LocalDate.now(ZoneId.systemDefault());

    @Column(name = "notas", length = 255)
    private String notas;

    protected LecturaOdometro() {
    }

    public static LecturaOdometro nueva(Vehiculo vehiculo, Integer lectura, LocalDate registradaEl, String notas) {
        LecturaOdometro entidad = new LecturaOdometro();
        entidad.setVehiculo(vehiculo);
        entidad.setLectura(lectura);
        entidad.setRegistradaEl(registradaEl);
        entidad.setNotas(notas);
        return entidad;
    }

}
