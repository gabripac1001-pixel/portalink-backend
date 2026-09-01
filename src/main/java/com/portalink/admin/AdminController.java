package com.portalink.admin;

import com.portalink.admin.dto.AdminDtos.CuestionarioView;
import com.portalink.admin.dto.AdminDtos.EstudianteView;
import com.portalink.admin.dto.AdminDtos.HorarioView;
import com.portalink.admin.dto.AdminDtos.PsicologoView;
import com.portalink.admin.dto.AdminDtos.Resumen;
import com.portalink.admin.dto.AdminDtos.UsuarioView;
import com.portalink.admin.dto.CrearPsicologoRequest;
import com.portalink.admin.dto.EditarEstudianteRequest;
import com.portalink.admin.dto.EditarPsicologoRequest;
import com.portalink.admin.dto.HorariosRequest;
import com.portalink.admin.dto.ResetPasswordRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Endpoints del panel de administrador. Todos exigen rol ADMIN (ver SecurityConfig). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    // --- Resumen ---

    @GetMapping("/resumen")
    public Resumen resumen() {
        return service.resumen();
    }

    // --- Usuarios ---

    @GetMapping("/usuarios")
    public List<UsuarioView> usuarios() {
        return service.listarUsuarios();
    }

    @PostMapping("/usuarios/{id}/activar")
    public Map<String, String> activarUsuario(@PathVariable Long id, Authentication auth) {
        service.cambiarActivoUsuario(id, true, auth.getName());
        return Map.of("mensaje", "Cuenta activada.");
    }

    @PostMapping("/usuarios/{id}/desactivar")
    public Map<String, String> desactivarUsuario(@PathVariable Long id, Authentication auth) {
        service.cambiarActivoUsuario(id, false, auth.getName());
        return Map.of("mensaje", "Cuenta desactivada.");
    }

    @PostMapping("/usuarios/{id}/reset-password")
    public Map<String, String> resetPassword(@PathVariable Long id,
                                             @Valid @RequestBody ResetPasswordRequest req) {
        service.resetPassword(id, req.getNuevaPassword());
        return Map.of("mensaje", "Contrasena actualizada.");
    }

    // --- Estudiantes ---

    @GetMapping("/estudiantes")
    public List<EstudianteView> estudiantes() {
        return service.listarEstudiantes();
    }

    @PutMapping("/estudiantes/{id}")
    public EstudianteView editarEstudiante(@PathVariable Long id,
                                           @Valid @RequestBody EditarEstudianteRequest req) {
        return service.editarEstudiante(id, req);
    }

    // --- Psicologos ---

    @GetMapping("/psicologos")
    public List<PsicologoView> psicologos() {
        return service.listarPsicologos();
    }

    @PostMapping("/psicologos")
    public ResponseEntity<PsicologoView> crearPsicologo(@Valid @RequestBody CrearPsicologoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearPsicologo(req));
    }

    @PutMapping("/psicologos/{id}")
    public PsicologoView editarPsicologo(@PathVariable Long id,
                                         @Valid @RequestBody EditarPsicologoRequest req) {
        return service.editarPsicologo(id, req);
    }

    @GetMapping("/psicologos/{id}/horarios")
    public List<HorarioView> horarios(@PathVariable Long id) {
        return service.listarHorarios(id);
    }

    @PutMapping("/psicologos/{id}/horarios")
    public List<HorarioView> reemplazarHorarios(@PathVariable Long id,
                                                @Valid @RequestBody HorariosRequest req) {
        return service.reemplazarHorarios(id, req);
    }

    // --- Cuestionarios ---

    @GetMapping("/cuestionarios")
    public List<CuestionarioView> cuestionarios() {
        return service.listarCuestionarios();
    }

    @PostMapping("/cuestionarios/{id}/activar")
    public Map<String, String> activarCuestionario(@PathVariable Long id) {
        service.cambiarActivoCuestionario(id, true);
        return Map.of("mensaje", "Cuestionario activado.");
    }

    @PostMapping("/cuestionarios/{id}/desactivar")
    public Map<String, String> desactivarCuestionario(@PathVariable Long id) {
        service.cambiarActivoCuestionario(id, false);
        return Map.of("mensaje", "Cuestionario desactivado.");
    }

    @DeleteMapping("/cuestionarios/{id}")
    public ResponseEntity<Void> borrarCuestionario(@PathVariable Long id) {
        service.borrarCuestionario(id);
        return ResponseEntity.noContent().build();
    }
}
