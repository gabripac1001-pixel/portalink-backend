package com.portalink.seguimiento.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** Objetos de salida del modulo de seguimiento (observaciones y recomendaciones). */
public final class SeguimientoDtos {

    private SeguimientoDtos() {
    }

    public record ObservacionView(
            Long id,
            String texto,
            Long citaId,
            String citaEtiqueta,
            LocalDateTime creadaEn
    ) {
    }

    public record RecomendacionView(
            Long id,
            String titulo,
            String texto,
            Long citaId,
            String citaEtiqueta,
            boolean leida,
            LocalDateTime leidaEn,
            LocalDateTime creadaEn
    ) {
    }

    /** Fila de cita dentro de la vista de seguimiento. */
    public record CitaResumen(
            Long id,
            LocalDate fecha,
            LocalTime hora,
            String estado,
            String motivo
    ) {
    }

    /** Fila de cuestionario dentro de la vista de seguimiento. */
    public record CuestionarioResumen(
            Long asignacionId,
            String titulo,
            String estado,
            LocalDateTime respondidoEn
    ) {
    }

    public record EstudianteDatos(
            String codigo,
            String nombreCompleto,
            String grado,
            String telefono,
            LocalDate fechaNacimiento
    ) {
    }

    /** Vista consolidada de un estudiante para el psicologo. */
    public record Seguimiento(
            EstudianteDatos estudiante,
            List<CitaResumen> citas,
            List<CuestionarioResumen> cuestionarios,
            List<ObservacionView> observaciones,
            List<RecomendacionView> recomendaciones
    ) {
    }
}
