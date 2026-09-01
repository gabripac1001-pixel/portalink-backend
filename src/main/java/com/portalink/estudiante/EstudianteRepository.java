package com.portalink.estudiante;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    Optional<Estudiante> findByUsuarioCodigo(String codigo);

    List<Estudiante> findAllByOrderByIdAsc();
}
