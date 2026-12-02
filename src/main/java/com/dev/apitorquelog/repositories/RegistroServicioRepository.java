package com.dev.apitorquelog.repositories;

import com.dev.apitorquelog.entities.RegistroServicio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroServicioRepository extends JpaRepository<RegistroServicio, Long> {

    boolean existsByCategoria_Id(Short categoriaId);
}
