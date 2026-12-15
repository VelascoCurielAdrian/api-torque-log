package com.dev.apitorquelog.repositories;

import com.dev.apitorquelog.entities.Vehiculo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    List<Vehiculo> findAllByTaller_IdOrderByIdAsc(Long tallerId);

    Optional<Vehiculo> findByIdAndTaller_Id(Long id, Long tallerId);

    boolean existsByCliente_Id(Long clienteId);
}
