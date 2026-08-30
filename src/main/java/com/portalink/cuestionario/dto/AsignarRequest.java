package com.portalink.cuestionario.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/** Peticion del psicologo para asignar un cuestionario a uno o varios estudiantes. */
public class AsignarRequest {

    @NotEmpty(message = "Debes elegir al menos un estudiante.")
    private List<String> estudianteCodigos;

    public List<String> getEstudianteCodigos() {
        return estudianteCodigos;
    }

    public void setEstudianteCodigos(List<String> estudianteCodigos) {
        this.estudianteCodigos = estudianteCodigos;
    }
}
