package com.portalink.seguimiento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecomendacionRepository extends JpaRepository<Recomendacion, Long> {

    List<Recomendacion> findByEstudianteIdOrderByCreadaEnDesc(Long estudianteId);

    List<Recomendacion> findByEstudianteUsuarioCodigoOrderByCreadaEnDesc(String codigo);

    long countByLeidaTrue();
}
