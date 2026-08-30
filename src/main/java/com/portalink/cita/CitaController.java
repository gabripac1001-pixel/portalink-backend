package com.portalink.cita;

import com.portalink.cita.dto.CitaResponse;
import com.portalink.cita.dto.CrearCitaRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/** Endpoints de citas para el estudiante autenticado. */
@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @GetMapping("/disponibilidad")
    public Map<String, Object> disponibilidad(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        List<String> horas = citaService.disponibilidad(fecha).stream()
                .map(LocalTime::toString)
                .toList();
        return Map.of("fecha", fecha.toString(), "horasDisponibles", horas);
    }

    @PostMapping
    public ResponseEntity<CitaResponse> solicitar(Authentication auth,
                                                  @Valid @RequestBody CrearCitaRequest req) {
        Cita cita = citaService.solicitar(auth.getName(), req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CitaResponse.de(cita, citaService.puedeCancelarEstudiante(cita)));
    }

    @GetMapping("/mias")
    public List<CitaResponse> mias(Authentication auth) {
        return citaService.misCitas(auth.getName()).stream()
                .map(c -> CitaResponse.de(c, citaService.puedeCancelarEstudiante(c)))
                .toList();
    }

    @PostMapping("/{id}/cancelar")
    public CitaResponse cancelar(Authentication auth, @PathVariable Long id) {
        Cita cita = citaService.cancelarComoEstudiante(auth.getName(), id);
        return CitaResponse.de(cita, false);
    }
}
