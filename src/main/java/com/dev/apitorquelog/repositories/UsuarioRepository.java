package com.dev.apitorquelog.repositories;

import com.dev.apitorquelog.entities.Usuario;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>, JpaSpecificationExecutor<Usuario> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCase(String correo);

    List<Usuario> findAllByTaller_IdOrderByNombreCompletoAsc(Long tallerId);

    Optional<Usuario> findByIdAndTaller_Id(Long id, Long tallerId);
}
