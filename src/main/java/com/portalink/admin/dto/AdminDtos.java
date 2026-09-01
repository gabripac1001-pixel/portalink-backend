package com.portalink.admin.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;

/** Objetos de salida del panel de administrador. */
public final class AdminDtos {

    private AdminDtos() {
    }

    public record UsuarioView(
            Long id,
            String codigo,
            String rol,
            boolean activo,
            String nombre,
            LocalDateTime creadoEn
    ) {
    }

    public record EstudianteView(
            Long id,
            Long usuarioId,
            String codigo,
            boolean activo,
            String nombreCompleto,
            String telefono,
            LocalDate fechaNacimiento,
            String grado
    ) {
    }

    public record PsicologoView(
            Long id,
            Long usuarioId,
            String codigo,
            boolean activo,
            String nombreCompleto,
            int numHorarios
    ) {
    }

    public record HorarioView(
            Long id,
            String diaSemana,
            LocalTime horaInicio,
            LocalTime horaFin
    ) {
    }

    public record CuestionarioView(
            Long id,
            String titulo,
            boolean activo,
            int numPreguntas,
            long numAsignados,
            long numRespondidos,
            String creadoPor
    ) {
    }

    /** Resumen con conteos para la pantalla de inicio del admin. */
    public record Resumen(
            long estudiantes,
            long psicologos,
            long usuariosActivos,
            long usuariosInactivos,
            Map<String, Long> citasPorEstado,
            long cuestionariosTotal,
            long cuestionariosActivos,
            long asignacionesPendientes,
            long asignacionesRespondidas,
            long recomendacionesTotal,
            long recomendacionesLeidas,
            long observaciones
    ) {
    }
}
