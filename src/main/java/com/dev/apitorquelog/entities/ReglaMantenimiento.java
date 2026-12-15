package com.dev.apitorquelog.entities;

import java.time.LocalDate;

import com.dev.apitorquelog.entities.base.EntidadAuditable;
import com.dev.apitorquelog.entities.enums.Prioridad;
import com.dev.apitorquelog.entities.enums.TipoRegla;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "reglas_mantenimiento")
@Getter
@Setter
public class ReglaMantenimiento extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private CategoriaMantenimiento categoria;

    @Column(name = "nombre_tarea", nullable = false, length = 120)
    private String nombreTarea;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "tipo_regla", nullable = false)
    private TipoRegla tipoRegla = TipoRegla.RECURRENTE;

    @Column(name = "intervalo_distancia")
    private Integer intervaloDistancia;

    @Column(name = "intervalo_meses")
    private Short intervaloMeses;

    @Column(name = "distancia_aviso", nullable = false)
    private Integer distanciaAviso = 1000;

    @Column(name = "dias_aviso", nullable = false)
    private Short diasAviso = 30;

    @Column(name = "ultimo_servicio_odometro")
    private Integer ultimoServicioOdometro;

    @Column(name = "ultima_fecha_servicio")
    private LocalDate ultimaFechaServicio;

    @Column(name = "odometro_objetivo")
    private Integer odometroObjetivo;

    @Column(name = "fecha_objetivo")
    private LocalDate fechaObjetivo;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "prioridad", nullable = false)
    private Prioridad prioridad = Prioridad.NORMAL;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    protected ReglaMantenimiento() {
    }

    public static ReglaMantenimiento nueva(Vehiculo vehiculo) {
        ReglaMantenimiento regla = new ReglaMantenimiento();
        regla.setVehiculo(vehiculo);
        return regla;
    }

}
