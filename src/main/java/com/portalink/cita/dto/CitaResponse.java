package com.portalink.cita.dto;

import com.portalink.cita.Cita;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Vista de una cita para el frontend. Incluye datos del estudiante para que el
 * psicologo los vea; el estudiante simplemente ignora esos campos.
 */
public record CitaResponse(
        Long id,
        LocalDate fecha,
        LocalTime hora,
        String estado,
        String motivo,
        String estudianteNombre,
        String estudianteGrado,
        String estudianteCodigo,
        boolean puedeCancelarEstudiante
) {

    public static CitaResponse de(Cita c, boolean puedeCancelarEstudiante) {
        return new CitaResponse(
                c.getId(),
                c.getFecha(),
                c.getHora(),
                c.getEstado().name(),
                c.getMotivo(),
                c.getEstudiante().getNombreCompleto(),
                c.getEstudiante().getGrado(),
                c.getEstudiante().getUsuario().getCodigo(),
                puedeCancelarEstudiante
        );
    }
}
