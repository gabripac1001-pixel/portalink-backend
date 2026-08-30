package com.portalink.cuestionario.dto;

import com.portalink.cuestionario.TipoPregunta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Una pregunta dentro de la peticion para crear un cuestionario. */
public class PreguntaRequest {

    @NotBlank(message = "El enunciado de la pregunta es obligatorio.")
    @Size(max = 500, message = "El enunciado no puede superar 500 caracteres.")
    private String enunciado;

    @NotNull(message = "Debes indicar el tipo de la pregunta.")
    private TipoPregunta tipo;

    /** Solo se usa cuando el tipo es OPCION_UNICA. */
    private List<String> opciones;

    public String getEnunciado() {
        return enunciado;
    }

    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public TipoPregunta getTipo() {
        return tipo;
    }

    public void setTipo(TipoPregunta tipo) {
        this.tipo = tipo;
    }

    public List<String> getOpciones() {
        return opciones;
    }

    public void setOpciones(List<String> opciones) {
        this.opciones = opciones;
    }
}
