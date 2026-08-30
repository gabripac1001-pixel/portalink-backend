package com.portalink.auth;

import com.portalink.auth.dto.LoginRequest;
import com.portalink.auth.dto.LoginResponse;
import com.portalink.auth.dto.RegistroRequest;
import com.portalink.common.ApiException;
import com.portalink.estudiante.Estudiante;
import com.portalink.estudiante.EstudianteRepository;
import com.portalink.security.JwtService;
import com.portalink.usuario.Rol;
import com.portalink.usuario.Usuario;
import com.portalink.usuario.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Logica de registro e inicio de sesion. */
@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final EstudianteRepository estudiantes;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarios,
                       EstudianteRepository estudiantes,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.usuarios = usuarios;
        this.estudiantes = estudiantes;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** Crea la cuenta de un estudiante y sus datos personales. */
    @Transactional
    public void registrarEstudiante(RegistroRequest req) {
        String codigo = req.getCodigo().trim();

        if (usuarios.existsByCodigo(codigo)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ese codigo ya esta registrado.");
        }

        Usuario usuario = new Usuario(
                codigo,
                passwordEncoder.encode(req.getPassword()),
                Rol.ESTUDIANTE
        );
        usuarios.save(usuario);

        Estudiante estudiante = new Estudiante(
                usuario,
                req.getNombreCompleto().trim(),
                req.getTelefono() == null ? null : req.getTelefono().trim(),
                req.getFechaNacimiento(),
                req.getGrado() == null ? null : req.getGrado().trim()
        );
        estudiantes.save(estudiante);
    }

    /** Verifica las credenciales y devuelve un token JWT. */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        String codigo = req.getCodigo().trim();

        Usuario usuario = usuarios.findByCodigo(codigo)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED,
                        "Codigo o contrasena incorrectos."));

        if (!usuario.isActivo()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "La cuenta esta desactivada.");
        }

        if (!passwordEncoder.matches(req.getPassword(), usuario.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Codigo o contrasena incorrectos.");
        }

        String nombre = estudiantes.findByUsuarioCodigo(codigo)
                .map(Estudiante::getNombreCompleto)
                .orElse(codigo);

        String token = jwtService.generarToken(usuario.getCodigo(), usuario.getRol().name());
        return new LoginResponse(token, usuario.getRol().name(), nombre);
    }
}
