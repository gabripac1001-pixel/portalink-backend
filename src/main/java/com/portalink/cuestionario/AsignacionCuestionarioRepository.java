package com.portalink.cuestionario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AsignacionCuestionarioRepository extends JpaRepository<AsignacionCuestionario, Long> {

    List<AsignacionCuestionario> findByEstudianteIdOrderByAsignadoEnDesc(Long estudianteId);

    List<AsignacionCuestionario> findByCuestionarioIdOrderByAsignadoEnAsc(Long cuestionarioId);

    Optional<AsignacionCuestionario> findByCuestionarioIdAndEstudianteId(Long cuestionarioId, Long estudianteId);

    boolean existsByCuestionarioIdAndEstudianteId(Long cuestionarioId, Long estudianteId);

    long countByCuestionarioId(Long cuestionarioId);

    long countByCuestionarioIdAndEstado(Long cuestionarioId, EstadoAsignacion estado);
}
