package com.portalink.cuestionario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AsignacionCuestionarioRepository extends JpaRepository<AsignacionCuestionario, Long> {

    List<AsignacionCuestionario> findByEstudianteIdOrderByAsignadoEnDesc(Long estudianteId);

    List<AsignacionCuestionario> findByCuestionarioIdOrderByAsignadoEnAsc(Long cuestionarioId);

    Optional<AsignacionCuestionario> findByCuestionarioIdAndEstudianteId(Long cuestionarioId, Long estudianteId);

    boolean existsByCuestionarioIdAndEstudianteId(Long cuestionarioId, Long estudianteId);

    long countByCuestionarioId(Long cuestionarioId);

    long countByCuestionarioIdAndEstado(Long cuestionarioId, EstadoAsignacion estado);

    long countByEstado(EstadoAsignacion estado);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Respuesta r where r.asignacion.cuestionario.id = :cuestionarioId")
    void borrarRespuestasDeCuestionario(@Param("cuestionarioId") Long cuestionarioId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from AsignacionCuestionario a where a.cuestionario.id = :cuestionarioId")
    void borrarAsignacionesDeCuestionario(@Param("cuestionarioId") Long cuestionarioId);
}
