package com.portalink.cuestionario;

import com.portalink.cuestionario.dto.AsignarRequest;
import com.portalink.cuestionario.dto.CrearCuestionarioRequest;
import com.portalink.cuestionario.dto.CuestionarioDtos.AsignacionResultado;
import com.portalink.cuestionario.dto.CuestionarioDtos.CuestionarioDetalle;
import com.portalink.cuestionario.dto.CuestionarioDtos.CuestionarioResumen;
import com.portalink.cuestionario.dto.CuestionarioDtos.EstudianteResumen;
import com.portalink.cuestionario.dto.CuestionarioDtos.ResultadoView;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Endpoints de cuestionarios para el psicologo. */
@RestController
@RequestMapping("/api/psicologo")
public class PsicologoCuestionarioController {

    private final CuestionarioService service;

    public PsicologoCuestionarioController(CuestionarioService service) {
        this.service = service;
    }

    @GetMapping("/estudiantes")
    public List<EstudianteResumen> estudiantes() {
        return service.estudiantesParaAsignar();
    }

    @PostMapping("/cuestionarios")
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody CrearCuestionarioRequest req) {
        Long id = service.crear(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("id", id, "mensaje", "Cuestionario creado."));
    }

    @GetMapping("/cuestionarios")
    public List<CuestionarioResumen> listar() {
        return service.listarDelPsicologo();
    }

    @GetMapping("/cuestionarios/{id}")
    public CuestionarioDetalle detalle(@PathVariable Long id) {
        return service.detalle(id);
    }

    @PostMapping("/cuestionarios/{id}/activar")
    public Map<String, String> activar(@PathVariable Long id) {
        service.cambiarEstado(id, true);
        return Map.of("mensaje", "Cuestionario activado.");
    }

    @PostMapping("/cuestionarios/{id}/desactivar")
    public Map<String, String> desactivar(@PathVariable Long id) {
        service.cambiarEstado(id, false);
        return Map.of("mensaje", "Cuestionario desactivado.");
    }

    @PostMapping("/cuestionarios/{id}/asignar")
    public AsignacionResultado asignar(@PathVariable Long id, @Valid @RequestBody AsignarRequest req) {
        return service.asignar(id, req);
    }

    @GetMapping("/cuestionarios/{id}/resultados")
    public List<ResultadoView> resultados(@PathVariable Long id) {
        return service.resultados(id);
    }
}
