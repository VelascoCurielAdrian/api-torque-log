package com.dev.apitorquelog.entities;

import com.dev.apitorquelog.entities.base.EntidadAuditable;
import com.dev.apitorquelog.entities.enums.TipoCliente;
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
@Table(name = "clientes")
@Getter
@Setter
public class Cliente extends EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "taller_id", nullable = false)
    private Taller taller;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_cliente", nullable = false, length = 15)
    private TipoCliente tipoCliente = TipoCliente.PARTICULAR;

    @Column(name = "nombre_completo", nullable = false, length = 150)
    private String nombreCompleto;

    @Column(name = "nombre_empresa", length = 150)
    private String nombreEmpresa;

    @Column(name = "identificacion_fiscal", length = 30)
    private String identificacionFiscal;

    @Column(name = "telefono_principal", nullable = false, length = 25)
    private String telefonoPrincipal;

    @Column(name = "telefono_secundario", length = 25)
    private String telefonoSecundario;

    @Column(name = "correo", length = 150)
    private String correo;

    @Column(name = "direccion", columnDefinition = "TEXT")
    private String direccion;

    @Column(name = "notas", columnDefinition = "TEXT")
    private String notas;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    protected Cliente() {
    }

    public static Cliente nuevo(Taller taller) {
        Cliente cliente = new Cliente();
        cliente.setTaller(taller);
        return cliente;
    }

}
