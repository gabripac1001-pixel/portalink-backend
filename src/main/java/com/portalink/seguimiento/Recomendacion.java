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
 * Consejo o indicacion que el psicologo crea PARA un estudiante. El estudiante la
 * consulta y puede marcarla como leida. Puede estar ligada a una cita o ser general.
 */
@Entity
@Table(name = "recomendaciones")
public class Recomendacion {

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

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 2000)
    private String texto;

    @Column(nullable = false)
    private boolean leida = false;

    @Column(name = "leida_en")
    private LocalDateTime leidaEn;

    @Column(name = "creada_en", nullable = false, updatable = false)
    private LocalDateTime creadaEn = LocalDateTime.now();

    protected Recomendacion() {
        // Requerido por JPA.
    }

    public Recomendacion(Estudiante estudiante, Psicologo psicologo, Cita cita,
                         String titulo, String texto) {
        this.estudiante = estudiante;
        this.psicologo = psicologo;
        this.cita = cita;
        this.titulo = titulo;
        this.texto = texto;
        this.leida = false;
        this.creadaEn = LocalDateTime.now();
    }

    public void marcarLeida() {
        if (!this.leida) {
            this.leida = true;
            this.leidaEn = LocalDateTime.now();
        }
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

    public String getTitulo() {
        return titulo;
    }

    public String getTexto() {
        return texto;
    }

    public boolean isLeida() {
        return leida;
    }

    public LocalDateTime getLeidaEn() {
        return leidaEn;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }
}
