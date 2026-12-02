package com.dev.apitorquelog.repositories;

import com.dev.apitorquelog.entities.Vehiculo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    List<Vehiculo> findAllByUsuario_IdOrderByIdAsc(Long usuarioId);

    Optional<Vehiculo> findByIdAndUsuario_Id(Long id, Long usuarioId);
}
