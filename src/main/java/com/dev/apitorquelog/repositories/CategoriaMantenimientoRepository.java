package com.dev.apitorquelog.repositories;

import com.dev.apitorquelog.entities.CategoriaMantenimiento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaMantenimientoRepository extends JpaRepository<CategoriaMantenimiento, Short> {

    List<CategoriaMantenimiento> findAllByOrderByNombreAsc();

    boolean existsByNombre(String nombre);

    boolean existsByNombreAndIdNot(String nombre, Short id);
}
