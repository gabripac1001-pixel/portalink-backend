package com.portalink.cuestionario;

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
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** Una pregunta de un cuestionario. */
@Entity
@Table(name = "preguntas")
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cuestionario_id", nullable = false)
    private Cuestionario cuestionario;

    @Column(nullable = false, length = 500)
    private String enunciado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private TipoPregunta tipo;

    @Column(nullable = false)
    private int orden;

    @OneToMany(mappedBy = "pregunta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC, id ASC")
    private List<OpcionPregunta> opciones = new ArrayList<>();

    protected Pregunta() {
        // Requerido por JPA.
    }

    public Pregunta(String enunciado, TipoPregunta tipo, int orden) {
        this.enunciado = enunciado;
        this.tipo = tipo;
        this.orden = orden;
    }

    public void agregarOpcion(OpcionPregunta opcion) {
        opcion.setPregunta(this);
        this.opciones.add(opcion);
    }

    public Long getId() {
        return id;
    }

    public Cuestionario getCuestionario() {
        return cuestionario;
    }

    public void setCuestionario(Cuestionario cuestionario) {
        this.cuestionario = cuestionario;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public TipoPregunta getTipo() {
        return tipo;
    }

    public int getOrden() {
        return orden;
    }

    public List<OpcionPregunta> getOpciones() {
        return opciones;
    }
}
