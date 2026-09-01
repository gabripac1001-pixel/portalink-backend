package com.portalink.cita;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findByEstudianteIdOrderByFechaDescHoraDesc(Long estudianteId);

    List<Cita> findByPsicologoIdAndFechaAndEstadoIn(
            Long psicologoId, LocalDate fecha, List<EstadoCita> estados);

    List<Cita> findByPsicologoIdOrderByFechaDescHoraDesc(Long psicologoId);

    List<Cita> findByPsicologoIdAndEstadoOrderByFechaAscHoraAsc(Long psicologoId, EstadoCita estado);

    boolean existsByPsicologoIdAndSlotKey(Long psicologoId, String slotKey);

    long countByEstado(EstadoCita estado);
}
