package com.portalink.admin.dto;

import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

/** Reemplaza por completo la lista de horarios de un psicologo. */
public class HorariosRequest {

    @NotNull(message = "Debes enviar la lista de horarios (puede ir vacia).")
    private List<Bloque> horarios;

    public List<Bloque> getHorarios() {
        return horarios;
    }

    public void setHorarios(List<Bloque> horarios) {
        this.horarios = horarios;
    }

    public static class Bloque {

        @NotNull
        private DayOfWeek diaSemana;

        @NotNull
        private LocalTime horaInicio;

        @NotNull
        private LocalTime horaFin;

        public DayOfWeek getDiaSemana() {
            return diaSemana;
        }

        public void setDiaSemana(DayOfWeek diaSemana) {
            this.diaSemana = diaSemana;
        }

        public LocalTime getHoraInicio() {
            return horaInicio;
        }

        public void setHoraInicio(LocalTime horaInicio) {
            this.horaInicio = horaInicio;
        }

        public LocalTime getHoraFin() {
            return horaFin;
        }

        public void setHoraFin(LocalTime horaFin) {
            this.horaFin = horaFin;
        }
    }
}
