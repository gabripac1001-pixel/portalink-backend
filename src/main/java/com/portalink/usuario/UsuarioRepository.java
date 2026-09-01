package com.portalink.usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    List<Usuario> findAllByOrderByIdAsc();

    long countByActivoTrue();

    long countByRol(Rol rol);
}
