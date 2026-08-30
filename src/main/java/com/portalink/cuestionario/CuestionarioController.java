package com.portalink.cuestionario;

import com.portalink.cuestionario.dto.CuestionarioDtos.AsignacionEstudianteView;
import com.portalink.cuestionario.dto.CuestionarioDtos.CuestionarioParaResponder;
import com.portalink.cuestionario.dto.ResponderRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Endpoints de cuestionarios para el estudiante autenticado. */
@RestController
@RequestMapping("/api/cuestionarios")
public class CuestionarioController {

    private final CuestionarioService service;

    public CuestionarioController(CuestionarioService service) {
        this.service = service;
    }

    @GetMapping("/mios")
    public List<AsignacionEstudianteView> mios(Authentication auth) {
        return service.misAsignaciones(auth.getName());
    }

    @GetMapping("/mios/{asignacionId}")
    public CuestionarioParaResponder paraResponder(Authentication auth, @PathVariable Long asignacionId) {
        return service.paraResponder(auth.getName(), asignacionId);
    }

    @PostMapping("/mios/{asignacionId}/responder")
    public Map<String, String> responder(Authentication auth,
                                         @PathVariable Long asignacionId,
                                         @Valid @RequestBody ResponderRequest req) {
        service.responder(auth.getName(), asignacionId, req);
        return Map.of("mensaje", "Respuestas enviadas. Gracias.");
    }
}
