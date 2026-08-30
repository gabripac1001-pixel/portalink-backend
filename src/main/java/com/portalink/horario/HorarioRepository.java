package com.portalink.horario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

public interface HorarioRepository extends JpaRepository<Horario, Long> {

    Optional<Horario> findByPsicologoIdAndDiaSemana(Long psicologoId, DayOfWeek diaSemana);

    List<Horario> findByPsicologoIdOrderByDiaSemanaAsc(Long psicologoId);
}
