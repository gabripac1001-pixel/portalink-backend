package com.portalink.cuestionario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CuestionarioRepository extends JpaRepository<Cuestionario, Long> {

    List<Cuestionario> findByCreadoPorIdOrderByCreadoEnDesc(Long psicologoId);

    List<Cuestionario> findAllByOrderByCreadoEnDesc();

    long countByActivoTrue();
}
