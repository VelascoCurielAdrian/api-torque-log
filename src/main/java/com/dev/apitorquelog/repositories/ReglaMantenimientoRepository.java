package com.dev.apitorquelog.repositories;

import com.dev.apitorquelog.entities.ReglaMantenimiento;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReglaMantenimientoRepository extends JpaRepository<ReglaMantenimiento, Long> {

    List<ReglaMantenimiento> findAllByVehiculo_Usuario_IdOrderByIdAsc(Long usuarioId);

    List<ReglaMantenimiento> findAllByVehiculo_IdAndVehiculo_Usuario_IdOrderByIdAsc(
            Long vehiculoId,
            Long usuarioId);

    Optional<ReglaMantenimiento> findByIdAndVehiculo_Usuario_Id(Long id, Long usuarioId);

    boolean existsByCategoria_Id(Short categoriaId);
}
