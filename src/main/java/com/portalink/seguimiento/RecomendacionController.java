package com.portalink.seguimiento;

import com.portalink.seguimiento.dto.SeguimientoDtos.RecomendacionView;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endpoints de recomendaciones para el estudiante autenticado. */
@RestController
@RequestMapping("/api/recomendaciones")
public class RecomendacionController {

    private final SeguimientoService service;

    public RecomendacionController(SeguimientoService service) {
        this.service = service;
    }

    @GetMapping("/mias")
    public List<RecomendacionView> mias(Authentication auth) {
        return service.misRecomendaciones(auth.getName());
    }

    @PostMapping("/mias/{id}/marcar-leida")
    public RecomendacionView marcarLeida(Authentication auth, @PathVariable Long id) {
        return service.marcarLeida(auth.getName(), id);
    }
}
