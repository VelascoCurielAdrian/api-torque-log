package com.dev.apitorquelog.repositories;

import com.dev.apitorquelog.entities.LecturaOdometro;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LecturaOdometroRepository extends JpaRepository<LecturaOdometro, Long> {

    List<LecturaOdometro> findAllByVehiculo_Usuario_IdOrderByRegistradaElDescIdDesc(Long usuarioId);

    List<LecturaOdometro> findAllByVehiculo_IdAndVehiculo_Usuario_IdOrderByRegistradaElDescIdDesc(
            Long vehiculoId,
            Long usuarioId);

    Optional<LecturaOdometro> findByIdAndVehiculo_Usuario_Id(Long id, Long usuarioId);

    Optional<LecturaOdometro> findFirstByVehiculo_IdOrderByRegistradaElDescIdDesc(Long vehiculoId);
}
