package com.portalink.cita;

import com.portalink.estudiante.Estudiante;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Cita de orientacion entre un estudiante y el psicologo, en una fecha y una
 * franja de 30 minutos.
 *
 * <p>El campo {@code slotKey} vale {@code fecha + "T" + hora} mientras la cita
 * esta activa (SOLICITADA o ACEPTADA) y pasa a {@code null} cuando se cancela o
 * finaliza. Con el indice unico (psicologo_id, slot_key) esto impide, a nivel de
 * base de datos, dos citas activas en la misma franja, pero deja libre la franja
 * cuando la cita deja de estar activa.</p>
 */
@Entity
@Table(name = "citas", uniqueConstraints =
        @UniqueConstraint(name = "uq_cita_slot", columnNames = {"psicologo_id", "slot_key"}))
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudiante;

    @ManyToOne(optional = false)
    @JoinColumn(name = "psicologo_id", nullable = false)
    private Psicologo psicologo;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime hora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private EstadoCita estado;

    @Column(length = 300)
    private String motivo;

    @Column(name = "slot_key", length = 30)
    private String slotKey;

    @Column(name = "creada_en", nullable = false, updatable = false)
    private LocalDateTime creadaEn = LocalDateTime.now();

    @Column(name = "actualizada_en", nullable = false)
    private LocalDateTime actualizadaEn = LocalDateTime.now();

    protected Cita() {
        // Requerido por JPA.
    }

    public Cita(Estudiante estudiante, Psicologo psicologo, LocalDate fecha, LocalTime hora, String motivo) {
        this.estudiante = estudiante;
        this.psicologo = psicologo;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.estado = EstadoCita.SOLICITADA;
        this.slotKey = calcularSlotKey(fecha, hora);
        this.creadaEn = LocalDateTime.now();
        this.actualizadaEn = this.creadaEn;
    }

    public static String calcularSlotKey(LocalDate fecha, LocalTime hora) {
        return fecha.toString() + "T" + hora.toString();
    }

    public boolean estaActiva() {
        return estado == EstadoCita.SOLICITADA || estado == EstadoCita.ACEPTADA;
    }

    public void aceptar() {
        this.estado = EstadoCita.ACEPTADA;
        tocar();
    }

    public void cancelar() {
        this.estado = EstadoCita.CANCELADA;
        this.slotKey = null;
        tocar();
    }

    public void finalizar() {
        this.estado = EstadoCita.FINALIZADA;
        this.slotKey = null;
        tocar();
    }

    private void tocar() {
        this.actualizadaEn = LocalDateTime.now();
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

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public String getMotivo() {
        return motivo;
    }

    public String getSlotKey() {
        return slotKey;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }

    public LocalDateTime getActualizadaEn() {
        return actualizadaEn;
    }
}
