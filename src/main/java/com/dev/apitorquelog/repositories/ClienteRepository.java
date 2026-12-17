package com.dev.apitorquelog.repositories;

import com.dev.apitorquelog.entities.Cliente;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ClienteRepository extends JpaRepository<Cliente, Long>, JpaSpecificationExecutor<Cliente> {

    List<Cliente> findAllByTaller_IdOrderByNombreCompletoAsc(Long tallerId);

    Optional<Cliente> findByIdAndTaller_Id(Long id, Long tallerId);
}
