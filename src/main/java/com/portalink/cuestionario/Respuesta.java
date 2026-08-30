package com.portalink.cuestionario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

/**
 * Respuesta de un estudiante a una pregunta concreta. Segun el tipo de pregunta
 * se llena uno de los campos: {@code opcion} (OPCION_UNICA), {@code texto}
 * (ABIERTA) o {@code valorEscala} (ESCALA).
 */
@Entity
@Table(name = "respuestas", uniqueConstraints =
        @UniqueConstraint(name = "uq_respuesta_asignacion_pregunta",
                columnNames = {"asignacion_id", "pregunta_id"}))
public class Respuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "asignacion_id", nullable = false)
    private AsignacionCuestionario asignacion;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "pregunta_id", nullable = false)
    private Pregunta pregunta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "opcion_id")
    private OpcionPregunta opcion;

    @Column(length = 1000)
    private String texto;

    @Column(name = "valor_escala")
    private Integer valorEscala;

    @Column(name = "respondida_en", nullable = false, updatable = false)
    private LocalDateTime respondidaEn = LocalDateTime.now();

    protected Respuesta() {
        // Requerido por JPA.
    }

    public Respuesta(Pregunta pregunta, OpcionPregunta opcion, String texto, Integer valorEscala) {
        this.pregunta = pregunta;
        this.opcion = opcion;
        this.texto = texto;
        this.valorEscala = valorEscala;
        this.respondidaEn = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public AsignacionCuestionario getAsignacion() {
        return asignacion;
    }

    public void setAsignacion(AsignacionCuestionario asignacion) {
        this.asignacion = asignacion;
    }

    public Pregunta getPregunta() {
        return pregunta;
    }

    public OpcionPregunta getOpcion() {
        return opcion;
    }

    public String getTexto() {
        return texto;
    }

    public Integer getValorEscala() {
        return valorEscala;
    }

    public LocalDateTime getRespondidaEn() {
        return respondidaEn;
    }

    /** Texto legible de la respuesta, para mostrarselo al psicologo. */
    public String comoTexto() {
        if (opcion != null) {
            return opcion.getTexto();
        }
        if (valorEscala != null) {
            return String.valueOf(valorEscala);
        }
        return texto == null ? "" : texto;
    }
}
