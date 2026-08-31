package com.portalink.seguimiento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ObservacionRepository extends JpaRepository<Observacion, Long> {

    List<Observacion> findByEstudianteIdOrderByCreadaEnDesc(Long estudianteId);
}
