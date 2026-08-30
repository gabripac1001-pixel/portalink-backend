package com.portalink.cuestionario.dto;

import java.time.LocalDateTime;
import java.util.List;

/** Objetos de salida (lo que el backend devuelve al frontend) del modulo de cuestionarios. */
public final class CuestionarioDtos {

    private CuestionarioDtos() {
    }

    /** Fila de la lista de cuestionarios del psicologo. */
    public record CuestionarioResumen(
            Long id,
            String titulo,
            String descripcion,
            boolean activo,
            int numPreguntas,
            long numAsignados,
            long numRespondidos
    ) {
    }

    public record OpcionView(Long id, String texto) {
    }

    public record PreguntaView(
            Long id,
            String enunciado,
            String tipo,
            List<OpcionView> opciones
    ) {
    }

    /** Cuestionario completo con sus preguntas (para editar/ver o para responder). */
    public record CuestionarioDetalle(
            Long id,
            String titulo,
            String descripcion,
            boolean activo,
            List<PreguntaView> preguntas
    ) {
    }

    /** Vista de una respuesta ya dada, en texto legible. */
    public record RespuestaView(
            Long preguntaId,
            String enunciado,
            String tipo,
            String respuesta
    ) {
    }

    /** Lo que ve el estudiante al abrir un cuestionario asignado. */
    public record CuestionarioParaResponder(
            Long asignacionId,
            String titulo,
            String descripcion,
            boolean yaRespondido,
            List<PreguntaView> preguntas,
            List<RespuestaView> respuestasPrevias
    ) {
    }

    /** Fila de "Mis cuestionarios" del estudiante. */
    public record AsignacionEstudianteView(
            Long asignacionId,
            Long cuestionarioId,
            String titulo,
            String descripcion,
            String estado,
            LocalDateTime asignadoEn
    ) {
    }

    /** Resultado de un estudiante para un cuestionario (lo consulta el psicologo). */
    public record ResultadoView(
            String estudianteNombre,
            String estudianteCodigo,
            String estudianteGrado,
            String estado,
            LocalDateTime respondidoEn,
            List<RespuestaView> respuestas
    ) {
    }

    /** Estudiante en la lista para asignar. */
    public record EstudianteResumen(String codigo, String nombre, String grado) {
    }

    /** Resultado de una operacion de asignacion. */
    public record AsignacionResultado(int asignados, int yaEstaban) {
    }
}
