package com.dev.apitorquelog.repositories;

import com.dev.apitorquelog.entities.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {
}
