package com.portalink.seguimiento;

import com.portalink.seguimiento.dto.CrearObservacionRequest;
import com.portalink.seguimiento.dto.CrearRecomendacionRequest;
import com.portalink.seguimiento.dto.SeguimientoDtos.ObservacionView;
import com.portalink.seguimiento.dto.SeguimientoDtos.RecomendacionView;
import com.portalink.seguimiento.dto.SeguimientoDtos.Seguimiento;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de seguimiento para el psicologo. */
@RestController
@RequestMapping("/api/psicologo")
public class PsicologoSeguimientoController {

    private final SeguimientoService service;

    public PsicologoSeguimientoController(SeguimientoService service) {
        this.service = service;
    }

    @GetMapping("/estudiantes/{codigo}/seguimiento")
    public Seguimiento seguimiento(@PathVariable String codigo) {
        return service.seguimiento(codigo);
    }

    @PostMapping("/estudiantes/{codigo}/observaciones")
    public ResponseEntity<ObservacionView> crearObservacion(
            @PathVariable String codigo, @Valid @RequestBody CrearObservacionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.crearObservacion(codigo, req));
    }

    @DeleteMapping("/observaciones/{id}")
    public ResponseEntity<Void> borrarObservacion(@PathVariable Long id) {
        service.borrarObservacion(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/estudiantes/{codigo}/recomendaciones")
    public ResponseEntity<RecomendacionView> crearRecomendacion(
            @PathVariable String codigo, @Valid @RequestBody CrearRecomendacionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.crearRecomendacion(codigo, req));
    }

    @DeleteMapping("/recomendaciones/{id}")
    public ResponseEntity<Void> borrarRecomendacion(@PathVariable Long id) {
        service.borrarRecomendacion(id);
        return ResponseEntity.noContent().build();
    }
}
