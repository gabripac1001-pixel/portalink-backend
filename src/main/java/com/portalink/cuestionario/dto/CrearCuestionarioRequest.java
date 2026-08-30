package com.portalink.cuestionario.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Peticion del psicologo para crear un cuestionario con sus preguntas. */
public class CrearCuestionarioRequest {

    @NotBlank(message = "El titulo es obligatorio.")
    @Size(max = 150, message = "El titulo no puede superar 150 caracteres.")
    private String titulo;

    @Size(max = 500, message = "La descripcion no puede superar 500 caracteres.")
    private String descripcion;

    @NotEmpty(message = "El cuestionario debe tener al menos una pregunta.")
    @Valid
    private List<PreguntaRequest> preguntas;

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<PreguntaRequest> getPreguntas() {
        return preguntas;
    }

    public void setPreguntas(List<PreguntaRequest> preguntas) {
        this.preguntas = preguntas;
    }
}
