package com.dev.apitorquelog.entities;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.dev.apitorquelog.entities.base.EntidadConCreacion;
import com.dev.apitorquelog.entities.enums.RealizadoPor;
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
@Table(name = "registros_servicio")
@Getter
@Setter
public class RegistroServicio extends EntidadConCreacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "regla_id")
    private ReglaMantenimiento regla;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private CategoriaMantenimiento categoria;

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "odometro_en_servicio", nullable = false)
    private Integer odometroEnServicio;

    @Column(name = "fecha_servicio", nullable = false)
    private LocalDate fechaServicio = LocalDate.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "realizado_por", nullable = false, length = 20)
    private RealizadoPor realizadoPor = RealizadoPor.PROPIO;

    @Column(name = "nombre_taller", length = 120)
    private String nombreTaller;

    @Column(name = "refacciones_usadas", columnDefinition = "TEXT")
    private String refaccionesUsadas;

    @Column(name = "costo_refacciones", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoRefacciones = BigDecimal.ZERO;

    @Column(name = "costo_mano_obra", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoManoObra = BigDecimal.ZERO;

    @Column(name = "costo_total", precision = 10, scale = 2, insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private BigDecimal costoTotal;

    @Column(name = "notas", columnDefinition = "TEXT")
    private String notas;

    protected RegistroServicio() {
    }

}
