package com.dev.apitorquelog.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "categorias_mantenimiento")
@Getter
@Setter
public class CategoriaMantenimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Short id;

    @Column(name = "nombre", nullable = false, unique = true, length = 60)
    private String nombre;

    @Column(name = "descripcion", length = 180)
    private String descripcion;

    @Column(name = "nombre_icono", length = 40)
    private String nombreIcono;

    protected CategoriaMantenimiento() {
    }

    public static CategoriaMantenimiento nueva(String nombre, String descripcion, String nombreIcono) {
        CategoriaMantenimiento categoria = new CategoriaMantenimiento();
        categoria.setNombre(nombre);
        categoria.setDescripcion(descripcion);
        categoria.setNombreIcono(nombreIcono);
        return categoria;
    }

}
