package com.dev.apitorquelog.entities;

import com.dev.apitorquelog.entities.base.EntidadAuditable;
import com.dev.apitorquelog.entities.enums.UnidadOdometro;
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
@Table(name = "vehiculos")
@Getter
@Setter
public class Vehiculo extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(name = "alias", length = 80)
    private String alias;

    @Column(name = "marca", nullable = false, length = 60)
    private String marca;

    @Column(name = "modelo", nullable = false, length = 60)
    private String modelo;

    @Column(name = "anio", nullable = false)
    private Short anio;

    @Column(name = "especificacion_motor", length = 100)
    private String especificacionMotor;

    @Column(name = "transmision", length = 40)
    private String transmision;

    @Column(name = "vin", length = 30)
    private String vin;

    @Column(name = "placa", length = 20)
    private String placa;

    @Column(name = "unidad_odometro", nullable = false, length = 5)
    private UnidadOdometro unidadOdometro = UnidadOdometro.KILOMETROS;

    @Column(name = "odometro_actual", nullable = false)
    private Integer odometroActual = 0;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    protected Vehiculo() {
    }

    public static Vehiculo nuevo(Usuario usuario) {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setUsuario(usuario);
        return vehiculo;
    }

}
