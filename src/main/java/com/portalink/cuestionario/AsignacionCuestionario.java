package com.portalink.cuestionario;

import com.portalink.estudiante.Estudiante;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Cuestionario asignado a un estudiante concreto. Es el "puente" entre el
 * cuestionario y las respuestas de ese estudiante.
 */
@Entity
@Table(name = "asignaciones_cuestionario", uniqueConstraints =
        @UniqueConstraint(name = "uq_asignacion_cuestionario_estudiante",
                columnNames = {"cuestionario_id", "estudiante_id"}))
public class AsignacionCuestionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cuestionario_id", nullable = false)
    private Cuestionario cuestionario;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudiante;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private EstadoAsignacion estado = EstadoAsignacion.PENDIENTE;

    @Column(name = "asignado_en", nullable = false, updatable = false)
    private LocalDateTime asignadoEn = LocalDateTime.now();

    @Column(name = "respondido_en")
    private LocalDateTime respondidoEn;

    @OneToMany(mappedBy = "asignacion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Respuesta> respuestas = new ArrayList<>();

    protected AsignacionCuestionario() {
        // Requerido por JPA.
    }

    public AsignacionCuestionario(Cuestionario cuestionario, Estudiante estudiante) {
        this.cuestionario = cuestionario;
        this.estudiante = estudiante;
        this.estado = EstadoAsignacion.PENDIENTE;
        this.asignadoEn = LocalDateTime.now();
    }

    public void agregarRespuesta(Respuesta respuesta) {
        respuesta.setAsignacion(this);
        this.respuestas.add(respuesta);
    }

    public void marcarRespondido() {
        this.estado = EstadoAsignacion.RESPONDIDO;
        this.respondidoEn = LocalDateTime.now();
    }

    public boolean estaRespondido() {
        return estado == EstadoAsignacion.RESPONDIDO;
    }

    public Long getId() {
        return id;
    }

    public Cuestionario getCuestionario() {
        return cuestionario;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public EstadoAsignacion getEstado() {
        return estado;
    }

    public LocalDateTime getAsignadoEn() {
        return asignadoEn;
    }

    public LocalDateTime getRespondidoEn() {
        return respondidoEn;
    }

    public List<Respuesta> getRespuestas() {
        return respuestas;
    }
}
