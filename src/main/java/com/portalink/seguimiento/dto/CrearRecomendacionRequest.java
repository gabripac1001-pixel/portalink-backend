package com.portalink.seguimiento.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para crear una recomendacion dirigida a un estudiante. */
public class CrearRecomendacionRequest {

    @NotBlank(message = "El titulo es obligatorio.")
    @Size(max = 150, message = "El titulo no puede superar 150 caracteres.")
    private String titulo;

    @NotBlank(message = "El texto de la recomendacion es obligatorio.")
    @Size(max = 2000, message = "El texto no puede superar 2000 caracteres.")
    private String texto;

    /** Opcional: id de una cita del estudiante a la que se asocia la recomendacion. */
    private Long citaId;

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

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
