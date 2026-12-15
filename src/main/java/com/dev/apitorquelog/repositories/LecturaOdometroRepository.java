package com.dev.apitorquelog.repositories;

import com.dev.apitorquelog.entities.LecturaOdometro;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LecturaOdometroRepository extends JpaRepository<LecturaOdometro, Long> {

    List<LecturaOdometro> findAllByVehiculo_Taller_IdOrderByRegistradaElDescIdDesc(Long tallerId);

    List<LecturaOdometro> findAllByVehiculo_IdAndVehiculo_Taller_IdOrderByRegistradaElDescIdDesc(
            Long vehiculoId,
            Long tallerId);

    Optional<LecturaOdometro> findByIdAndVehiculo_Taller_Id(Long id, Long tallerId);

    Optional<LecturaOdometro> findFirstByVehiculo_IdOrderByRegistradaElDescIdDesc(Long vehiculoId);
}
