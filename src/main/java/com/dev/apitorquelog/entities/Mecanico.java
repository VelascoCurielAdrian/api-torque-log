package com.dev.apitorquelog.entities;

import com.dev.apitorquelog.entities.base.EntidadAuditable;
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
@Table(name = "mecanicos")
@Getter
@Setter
public class Mecanico extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "taller_id", nullable = false)
    private Taller taller;

    @Column(name = "nombre_completo", nullable = false, length = 120)
    private String nombreCompleto;

    @Column(name = "especialidad", length = 80)
    private String especialidad;

    @Column(name = "telefono", length = 25)
    private String telefono;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    protected Mecanico() {
    }

    public static Mecanico nuevo(Taller taller) {
        Mecanico mecanico = new Mecanico();
        mecanico.setTaller(taller);
        return mecanico;
    }
}
