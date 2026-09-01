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
import com.portalink.cita.EstadoCita;
import com.portalink.cita.CitaRepository;
import com.portalink.common.ApiException;
import com.portalink.cuestionario.Cuestionario;
import com.portalink.cuestionario.CuestionarioRepository;
import com.portalink.cuestionario.AsignacionCuestionarioRepository;
import com.portalink.cuestionario.EstadoAsignacion;
import com.portalink.estudiante.Estudiante;
import com.portalink.estudiante.EstudianteRepository;
import com.portalink.horario.Horario;
import com.portalink.horario.HorarioRepository;
import com.portalink.psicologo.Psicologo;
import com.portalink.psicologo.PsicologoRepository;
import com.portalink.seguimiento.ObservacionRepository;
import com.portalink.seguimiento.RecomendacionRepository;
import com.portalink.usuario.Rol;
import com.portalink.usuario.Usuario;
import com.portalink.usuario.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Logica del panel de administrador: usuarios, estudiantes, psicologos, horarios y cuestionarios. */
@Service
public class AdminService {

    private static final int DURACION_MIN = 30;
    private static final Set<DayOfWeek> DIAS_HABILES = EnumSet.of(
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);

    private final UsuarioRepository usuarios;
    private final EstudianteRepository estudiantes;
    private final PsicologoRepository psicologos;
    private final HorarioRepository horarios;
    private final CitaRepository citas;
    private final CuestionarioRepository cuestionarios;
    private final AsignacionCuestionarioRepository asignaciones;
    private final RecomendacionRepository recomendaciones;
    private final ObservacionRepository observaciones;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UsuarioRepository usuarios,
                        EstudianteRepository estudiantes,
                        PsicologoRepository psicologos,
                        HorarioRepository horarios,
                        CitaRepository citas,
                        CuestionarioRepository cuestionarios,
                        AsignacionCuestionarioRepository asignaciones,
                        RecomendacionRepository recomendaciones,
                        ObservacionRepository observaciones,
                        PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.estudiantes = estudiantes;
        this.psicologos = psicologos;
        this.horarios = horarios;
        this.citas = citas;
        this.cuestionarios = cuestionarios;
        this.asignaciones = asignaciones;
        this.recomendaciones = recomendaciones;
        this.observaciones = observaciones;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------------------------------------------------------------------
    // Resumen
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public Resumen resumen() {
        Map<String, Long> citasPorEstado = new LinkedHashMap<>();
        for (EstadoCita e : EstadoCita.values()) {
            citasPorEstado.put(e.name(), citas.countByEstado(e));
        }
        return new Resumen(
                estudiantes.count(),
                psicologos.count(),
                usuarios.countByActivoTrue(),
                usuarios.count() - usuarios.countByActivoTrue(),
                citasPorEstado,
                cuestionarios.count(),
                cuestionarios.countByActivoTrue(),
                asignaciones.countByEstado(EstadoAsignacion.PENDIENTE),
                asignaciones.countByEstado(EstadoAsignacion.RESPONDIDO),
                recomendaciones.count(),
                recomendaciones.countByLeidaTrue(),
                observaciones.count());
    }

    // ---------------------------------------------------------------------
    // Usuarios
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<UsuarioView> listarUsuarios() {
        Map<Long, String> nombrePorUsuario = new HashMap<>();
        estudiantes.findAll().forEach(e -> nombrePorUsuario.put(e.getUsuario().getId(), e.getNombreCompleto()));
        psicologos.findAll().forEach(p -> nombrePorUsuario.put(p.getUsuario().getId(), p.getNombreCompleto()));

        return usuarios.findAllByOrderByIdAsc().stream()
                .map(u -> new UsuarioView(
                        u.getId(), u.getCodigo(), u.getRol().name(), u.isActivo(),
                        nombrePorUsuario.getOrDefault(u.getId(), "—"), u.getCreadoEn()))
                .toList();
    }

    @Transactional
    public void cambiarActivoUsuario(Long usuarioId, boolean activo, String codigoAdminActual) {
        Usuario u = buscarUsuario(usuarioId);
        if (!activo && u.getCodigo().equals(codigoAdminActual)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No puedes desactivar tu propia cuenta.");
        }
        if (!activo && u.getRol() == Rol.ADMIN && contarAdminsActivos() <= 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "No puedes desactivar al unico administrador activo.");
        }
        u.setActivo(activo);
    }

    private long contarAdminsActivos() {
        return usuarios.findAllByOrderByIdAsc().stream()
                .filter(x -> x.getRol() == Rol.ADMIN && x.isActivo())
                .count();
    }

    @Transactional
    public void resetPassword(Long usuarioId, String nuevaPassword) {
        Usuario u = buscarUsuario(usuarioId);
        u.setPasswordHash(passwordEncoder.encode(nuevaPassword));
    }

    // ---------------------------------------------------------------------
    // Estudiantes
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<EstudianteView> listarEstudiantes() {
        return estudiantes.findAllByOrderByIdAsc().stream()
                .map(this::vista)
                .toList();
    }

    @Transactional
    public EstudianteView editarEstudiante(Long id, EditarEstudianteRequest req) {
        Estudiante e = estudiantes.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "El estudiante no existe."));
        e.setNombreCompleto(req.getNombreCompleto().trim());
        e.setTelefono(limpiar(req.getTelefono()));
        e.setFechaNacimiento(req.getFechaNacimiento());
        e.setGrado(limpiar(req.getGrado()));
        return vista(e);
    }

    private EstudianteView vista(Estudiante e) {
        return new EstudianteView(
                e.getId(), e.getUsuario().getId(), e.getUsuario().getCodigo(), e.getUsuario().isActivo(),
                e.getNombreCompleto(), e.getTelefono(), e.getFechaNacimiento(), e.getGrado());
    }

    // ---------------------------------------------------------------------
    // Psicologos
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<PsicologoView> listarPsicologos() {
        return psicologos.findAllByOrderByIdAsc().stream()
                .map(p -> new PsicologoView(
                        p.getId(), p.getUsuario().getId(), p.getUsuario().getCodigo(),
                        p.getUsuario().isActivo(), p.getNombreCompleto(),
                        horarios.findByPsicologoIdOrderByDiaSemanaAsc(p.getId()).size()))
                .toList();
    }

    @Transactional
    public PsicologoView crearPsicologo(CrearPsicologoRequest req) {
        String codigo = req.getCodigo().trim();
        if (usuarios.existsByCodigo(codigo)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ese codigo ya esta registrado.");
        }
        Usuario u = usuarios.save(new Usuario(
                codigo, passwordEncoder.encode(req.getPassword()), Rol.PSICOLOGO));
        Psicologo p = psicologos.save(new Psicologo(u, req.getNombreCompleto().trim()));

        LocalTime inicio = LocalTime.of(7, 0);
        LocalTime fin = LocalTime.of(15, 0);
        for (DayOfWeek d : DIAS_HABILES) {
            horarios.save(new Horario(p, d, inicio, fin));
        }
        return new PsicologoView(p.getId(), u.getId(), u.getCodigo(), u.isActivo(),
                p.getNombreCompleto(), DIAS_HABILES.size());
    }

    @Transactional
    public PsicologoView editarPsicologo(Long id, EditarPsicologoRequest req) {
        Psicologo p = buscarPsicologo(id);
        p.setNombreCompleto(req.getNombreCompleto().trim());
        return new PsicologoView(p.getId(), p.getUsuario().getId(), p.getUsuario().getCodigo(),
                p.getUsuario().isActivo(), p.getNombreCompleto(),
                horarios.findByPsicologoIdOrderByDiaSemanaAsc(p.getId()).size());
    }

    // ---------------------------------------------------------------------
    // Horarios
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<HorarioView> listarHorarios(Long psicologoId) {
        buscarPsicologo(psicologoId);
        return horarios.findByPsicologoIdOrderByDiaSemanaAsc(psicologoId).stream()
                .map(h -> new HorarioView(h.getId(), h.getDiaSemana().name(),
                        h.getHoraInicio(), h.getHoraFin()))
                .toList();
    }

    @Transactional
    public List<HorarioView> reemplazarHorarios(Long psicologoId, HorariosRequest req) {
        if (!psicologos.existsById(psicologoId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "El psicologo no existe.");
        }

        Set<DayOfWeek> vistos = EnumSet.noneOf(DayOfWeek.class);
        for (HorariosRequest.Bloque b : req.getHorarios()) {
            if (!DIAS_HABILES.contains(b.getDiaSemana())) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Solo se permiten dias de lunes a viernes.");
            }
            if (!vistos.add(b.getDiaSemana())) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "El dia " + b.getDiaSemana() + " esta repetido.");
            }
            if (!b.getHoraInicio().isBefore(b.getHoraFin())) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "En " + b.getDiaSemana() + ", la hora de inicio debe ser anterior a la de fin.");
            }
            if (b.getHoraInicio().plusMinutes(DURACION_MIN).isAfter(b.getHoraFin())) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "En " + b.getDiaSemana() + ", el bloque debe durar al menos " + DURACION_MIN + " minutos.");
            }
        }

        horarios.deleteByPsicologoId(psicologoId);
        Psicologo p = buscarPsicologo(psicologoId); // recargado: el delete limpio el contexto
        List<Horario> nuevos = new ArrayList<>();
        for (HorariosRequest.Bloque b : req.getHorarios()) {
            nuevos.add(horarios.save(new Horario(p, b.getDiaSemana(), b.getHoraInicio(), b.getHoraFin())));
        }
        return nuevos.stream()
                .sorted((h1, h2) -> h1.getDiaSemana().compareTo(h2.getDiaSemana()))
                .map(h -> new HorarioView(h.getId(), h.getDiaSemana().name(),
                        h.getHoraInicio(), h.getHoraFin()))
                .toList();
    }

    // ---------------------------------------------------------------------
    // Cuestionarios
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<CuestionarioView> listarCuestionarios() {
        return cuestionarios.findAllByOrderByCreadoEnDesc().stream()
                .map(c -> new CuestionarioView(
                        c.getId(), c.getTitulo(), c.isActivo(), c.getPreguntas().size(),
                        asignaciones.countByCuestionarioId(c.getId()),
                        asignaciones.countByCuestionarioIdAndEstado(c.getId(), EstadoAsignacion.RESPONDIDO),
                        c.getCreadoPor().getNombreCompleto()))
                .toList();
    }

    @Transactional
    public void cambiarActivoCuestionario(Long id, boolean activo) {
        Cuestionario c = cuestionarios.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "El cuestionario no existe."));
        c.setActivo(activo);
    }

    @Transactional
    public void borrarCuestionario(Long id) {
        if (!cuestionarios.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "El cuestionario no existe.");
        }
        asignaciones.borrarRespuestasDeCuestionario(id);
        asignaciones.borrarAsignacionesDeCuestionario(id);
        cuestionarios.deleteById(id); // en cascada borra preguntas y opciones
    }

    // ---------------------------------------------------------------------
    // Utilidades
    // ---------------------------------------------------------------------

    private Usuario buscarUsuario(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "El usuario no existe."));
    }

    private Psicologo buscarPsicologo(Long id) {
        return psicologos.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "El psicologo no existe."));
    }

    private String limpiar(String texto) {
        if (texto == null) {
            return null;
        }
        String t = texto.trim();
        return t.isEmpty() ? null : t;
    }
}
