package com.portalink.cuestionario.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** Peticion del estudiante para enviar sus respuestas a un cuestionario. */
public class ResponderRequest {

    @NotEmpty(message = "Debes enviar al menos una respuesta.")
    private List<Item> respuestas;

    public List<Item> getRespuestas() {
        return respuestas;
    }

    public void setRespuestas(List<Item> respuestas) {
        this.respuestas = respuestas;
    }

    /** Respuesta a una pregunta. Segun el tipo se llena opcionId, texto o valorEscala. */
    public static class Item {

        @NotNull(message = "Falta el identificador de la pregunta.")
        private Long preguntaId;

        private Long opcionId;
        private String texto;
        private Integer valorEscala;

        public Long getPreguntaId() {
            return preguntaId;
        }

        public void setPreguntaId(Long preguntaId) {
            this.preguntaId = preguntaId;
        }

        public Long getOpcionId() {
            return opcionId;
        }

        public void setOpcionId(Long opcionId) {
            this.opcionId = opcionId;
        }

        public String getTexto() {
            return texto;
        }

        public void setTexto(String texto) {
            this.texto = texto;
        }

        public Integer getValorEscala() {
            return valorEscala;
        }

        public void setValorEscala(Integer valorEscala) {
            this.valorEscala = valorEscala;
        }
    }
}
