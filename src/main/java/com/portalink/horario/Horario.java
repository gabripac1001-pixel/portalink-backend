package com.portalink.horario;

import com.portalink.psicologo.Psicologo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Bloque de disponibilidad semanal del psicologo: un dia de la semana con su
 * hora de inicio y de fin. Las franjas de 30 min se calculan a partir de aqui.
 */
@Entity
@Table(name = "horarios", uniqueConstraints =
        @UniqueConstraint(name = "uq_horario_psico_dia", columnNames = {"psicologo_id", "dia_semana"}))
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "psicologo_id", nullable = false)
    private Psicologo psicologo;

    @Enumerated(EnumType.STRING)
    @Column(name = "dia_semana", nullable = false, length = 10)
    private DayOfWeek diaSemana;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    protected Horario() {
        // Requerido por JPA.
    }

    public Horario(Psicologo psicologo, DayOfWeek diaSemana, LocalTime horaInicio, LocalTime horaFin) {
        this.psicologo = psicologo;
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public Long getId() {
        return id;
    }

    public Psicologo getPsicologo() {
        return psicologo;
    }

    public DayOfWeek getDiaSemana() {
        return diaSemana;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }
}
