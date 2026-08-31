package com.portalink.seguimiento.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para registrar una observacion sobre un estudiante. */
public class CrearObservacionRequest {

    @NotBlank(message = "La observacion no puede estar vacia.")
    @Size(max = 1000, message = "La observacion no puede superar 1000 caracteres.")
    private String texto;

    /** Opcional: id de una cita del estudiante a la que se asocia la observacion. */
    private Long citaId;

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public Long getCitaId() {
        return citaId;
    }

    public void setCitaId(Long citaId) {
        this.citaId = citaId;
    }
}
