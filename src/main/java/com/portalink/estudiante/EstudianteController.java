package com.portalink.estudiante;

import com.portalink.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/estudiantes")
public class EstudianteController {

    private final EstudianteRepository estudiantes;

    public EstudianteController(EstudianteRepository estudiantes) {
        this.estudiantes = estudiantes;
    }

    /** Devuelve el perfil del estudiante que esta autenticado (segun el token). */
    @GetMapping("/yo")
    public Map<String, Object> miPerfil(Authentication auth) {
        String codigo = auth.getName();
        Estudiante e = estudiantes.findByUsuarioCodigo(codigo)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "No se encontro el perfil del estudiante."));

        Map<String, Object> perfil = new LinkedHashMap<>();
        perfil.put("codigo", e.getUsuario().getCodigo());
        perfil.put("nombreCompleto", e.getNombreCompleto());
        perfil.put("grado", e.getGrado());
        perfil.put("telefono", e.getTelefono());
        perfil.put("fechaNacimiento", e.getFechaNacimiento());
        perfil.put("rol", e.getUsuario().getRol().name());
        return perfil;
    }
}
