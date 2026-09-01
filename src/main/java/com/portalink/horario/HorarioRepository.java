package com.portalink.horario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

public interface HorarioRepository extends JpaRepository<Horario, Long> {

    Optional<Horario> findByPsicologoIdAndDiaSemana(Long psicologoId, DayOfWeek diaSemana);

    List<Horario> findByPsicologoIdOrderByDiaSemanaAsc(Long psicologoId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Horario h where h.psicologo.id = :psicologoId")
    void deleteByPsicologoId(@Param("psicologoId") Long psicologoId);
}
