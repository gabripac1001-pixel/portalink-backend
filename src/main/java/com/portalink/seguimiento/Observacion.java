package com.portalink.seguimiento;

import com.portalink.cita.Cita;
import com.portalink.estudiante.Estudiante;
import com.portalink.psicologo.Psicologo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Nota interna del psicologo sobre un estudiante, para su seguimiento.
 * El estudiante NO la ve. Puede estar ligada a una cita concreta o ser general.
 */
@Entity
@Table(name = "observaciones")
public class Observacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudiante;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "psicologo_id", nullable = false)
    private Psicologo psicologo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cita_id")
    private Cita cita;

    @Column(nullable = false, length = 1000)
    private String texto;

    @Column(name = "creada_en", nullable = false, updatable = false)
    private LocalDateTime creadaEn = LocalDateTime.now();

    protected Observacion() {
        // Requerido por JPA.
    }

    public Observacion(Estudiante estudiante, Psicologo psicologo, Cita cita, String texto) {
        this.estudiante = estudiante;
        this.psicologo = psicologo;
        this.cita = cita;
        this.texto = texto;
        this.creadaEn = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public Psicologo getPsicologo() {
        return psicologo;
    }

    public Cita getCita() {
        return cita;
    }

    public String getTexto() {
        return texto;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }
}
