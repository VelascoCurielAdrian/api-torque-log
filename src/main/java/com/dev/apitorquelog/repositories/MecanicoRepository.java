package com.dev.apitorquelog.repositories;

import com.dev.apitorquelog.entities.Mecanico;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MecanicoRepository extends JpaRepository<Mecanico, Long>, JpaSpecificationExecutor<Mecanico> {

    List<Mecanico> findAllByTaller_IdOrderByNombreCompletoAsc(Long tallerId);

    Optional<Mecanico> findByIdAndTaller_Id(Long id, Long tallerId);
}
