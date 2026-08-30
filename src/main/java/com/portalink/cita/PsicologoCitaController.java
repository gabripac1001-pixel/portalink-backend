package com.portalink.cita;

import com.portalink.cita.dto.CitaResponse;
import com.portalink.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endpoints de gestion de citas para el psicologo. */
@RestController
@RequestMapping("/api/psicologo/citas")
public class PsicologoCitaController {

    private final CitaService citaService;

    public PsicologoCitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @GetMapping
    public List<CitaResponse> listar(@RequestParam(required = false) String estado) {
        EstadoCita filtro = parsearEstado(estado);
        return citaService.citasDelPsicologo(filtro).stream()
                .map(c -> CitaResponse.de(c, false))
                .toList();
    }

    @PostMapping("/{id}/aceptar")
    public CitaResponse aceptar(@PathVariable Long id) {
        return CitaResponse.de(citaService.aceptar(id), false);
    }

    @PostMapping("/{id}/cancelar")
    public CitaResponse cancelar(@PathVariable Long id) {
        return CitaResponse.de(citaService.cancelarComoPsicologo(id), false);
    }

    @PostMapping("/{id}/finalizar")
    public CitaResponse finalizar(@PathVariable Long id) {
        return CitaResponse.de(citaService.finalizar(id), false);
    }

    private EstadoCita parsearEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            return null;
        }
        try {
            return EstadoCita.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Estado no valido: " + estado);
        }
    }
}
