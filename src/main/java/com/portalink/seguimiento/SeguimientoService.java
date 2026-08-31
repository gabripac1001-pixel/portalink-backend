package com.portalink.seguimiento;

import com.portalink.cita.Cita;
import com.portalink.cita.CitaRepository;
import com.portalink.common.ApiException;
import com.portalink.cuestionario.AsignacionCuestionario;
import com.portalink.cuestionario.AsignacionCuestionarioRepository;
import com.portalink.estudiante.Estudiante;
import com.portalink.estudiante.EstudianteRepository;
import com.portalink.psicologo.Psicologo;
import com.portalink.psicologo.PsicologoRepository;
import com.portalink.seguimiento.dto.CrearObservacionRequest;
import com.portalink.seguimiento.dto.CrearRecomendacionRequest;
import com.portalink.seguimiento.dto.SeguimientoDtos.CitaResumen;
import com.portalink.seguimiento.dto.SeguimientoDtos.CuestionarioResumen;
import com.portalink.seguimiento.dto.SeguimientoDtos.EstudianteDatos;
import com.portalink.seguimiento.dto.SeguimientoDtos.ObservacionView;
import com.portalink.seguimiento.dto.SeguimientoDtos.RecomendacionView;
import com.portalink.seguimiento.dto.SeguimientoDtos.Seguimiento;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Reglas del modulo de seguimiento: observaciones (privadas) y recomendaciones. */
@Service
public class SeguimientoService {

    private final ObservacionRepository observaciones;
    private final RecomendacionRepository recomendaciones;
    private final EstudianteRepository estudiantes;
    private final PsicologoRepository psicologos;
    private final CitaRepository citas;
    private final AsignacionCuestionarioRepository asignaciones;

    public SeguimientoService(ObservacionRepository observaciones,
                              RecomendacionRepository recomendaciones,
                              EstudianteRepository estudiantes,
                              PsicologoRepository psicologos,
                              CitaRepository citas,
                              AsignacionCuestionarioRepository asignaciones) {
        this.observaciones = observaciones;
        this.recomendaciones = recomendaciones;
        this.estudiantes = estudiantes;
        this.psicologos = psicologos;
        this.citas = citas;
        this.asignaciones = asignaciones;
    }

    // ---------------------------------------------------------------------
    // Psicologo: vista consolidada
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public Seguimiento seguimiento(String codigoEstudiante) {
        Estudiante e = buscarEstudiante(codigoEstudiante);

        List<CitaResumen> citasVista = citas
                .findByEstudianteIdOrderByFechaDescHoraDesc(e.getId()).stream()
                .map(c -> new CitaResumen(c.getId(), c.getFecha(), c.getHora(),
                        c.getEstado().name(), c.getMotivo()))
                .toList();

        List<CuestionarioResumen> cuestionariosVista = asignaciones
                .findByEstudianteIdOrderByAsignadoEnDesc(e.getId()).stream()
                .map(a -> new CuestionarioResumen(
                        a.getId(), a.getCuestionario().getTitulo(),
                        a.getEstado().name(), a.getRespondidoEn()))
                .toList();

        List<ObservacionView> observacionesVista = observaciones
                .findByEstudianteIdOrderByCreadaEnDesc(e.getId()).stream()
                .map(this::vista)
                .toList();

        List<RecomendacionView> recomendacionesVista = recomendaciones
                .findByEstudianteIdOrderByCreadaEnDesc(e.getId()).stream()
                .map(this::vista)
                .toList();

        return new Seguimiento(
                new EstudianteDatos(e.getUsuario().getCodigo(), e.getNombreCompleto(),
                        e.getGrado(), e.getTelefono(), e.getFechaNacimiento()),
                citasVista, cuestionariosVista, observacionesVista, recomendacionesVista);
    }

    // ---------------------------------------------------------------------
    // Psicologo: crear / borrar
    // ---------------------------------------------------------------------

    @Transactional
    public ObservacionView crearObservacion(String codigoEstudiante, CrearObservacionRequest req) {
        Estudiante e = buscarEstudiante(codigoEstudiante);
        Psicologo psico = psicologoActual();
        Cita cita = citaDelEstudiante(req.getCitaId(), e);

        Observacion o = observaciones.save(
                new Observacion(e, psico, cita, req.getTexto().trim()));
        return vista(o);
    }

    @Transactional
    public void borrarObservacion(Long id) {
        if (!observaciones.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La observacion no existe.");
        }
        observaciones.deleteById(id);
    }

    @Transactional
    public RecomendacionView crearRecomendacion(String codigoEstudiante, CrearRecomendacionRequest req) {
        Estudiante e = buscarEstudiante(codigoEstudiante);
        Psicologo psico = psicologoActual();
        Cita cita = citaDelEstudiante(req.getCitaId(), e);

        Recomendacion r = recomendaciones.save(
                new Recomendacion(e, psico, cita, req.getTitulo().trim(), req.getTexto().trim()));
        return vista(r);
    }

    @Transactional
    public void borrarRecomendacion(Long id) {
        if (!recomendaciones.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La recomendacion no existe.");
        }
        recomendaciones.deleteById(id);
    }

    // ---------------------------------------------------------------------
    // Estudiante
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<RecomendacionView> misRecomendaciones(String codigoEstudiante) {
        return recomendaciones.findByEstudianteUsuarioCodigoOrderByCreadaEnDesc(codigoEstudiante)
                .stream().map(this::vista).toList();
    }

    @Transactional
    public RecomendacionView marcarLeida(String codigoEstudiante, Long recomendacionId) {
        Recomendacion r = recomendaciones.findById(recomendacionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "La recomendacion no existe."));
        if (!r.getEstudiante().getUsuario().getCodigo().equals(codigoEstudiante)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Esta recomendacion no es tuya.");
        }
        r.marcarLeida();
        return vista(r);
    }

    // ---------------------------------------------------------------------
    // Utilidades
    // ---------------------------------------------------------------------

    private Cita citaDelEstudiante(Long citaId, Estudiante estudiante) {
        if (citaId == null) {
            return null;
        }
        Cita cita = citas.findById(citaId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "La cita indicada no existe."));
        if (!cita.getEstudiante().getId().equals(estudiante.getId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Esa cita no pertenece a este estudiante.");
        }
        return cita;
    }

    private String etiquetaCita(Cita cita) {
        if (cita == null) {
            return null;
        }
        return cita.getFecha() + " " + cita.getHora().toString() + " · " + cita.getEstado().name();
    }

    private ObservacionView vista(Observacion o) {
        return new ObservacionView(
                o.getId(), o.getTexto(),
                o.getCita() == null ? null : o.getCita().getId(),
                etiquetaCita(o.getCita()),
                o.getCreadaEn());
    }

    private RecomendacionView vista(Recomendacion r) {
        return new RecomendacionView(
                r.getId(), r.getTitulo(), r.getTexto(),
                r.getCita() == null ? null : r.getCita().getId(),
                etiquetaCita(r.getCita()),
                r.isLeida(), r.getLeidaEn(), r.getCreadaEn());
    }

    private Estudiante buscarEstudiante(String codigo) {
        return estudiantes.findByUsuarioCodigo(codigo)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "No se encontro el estudiante " + codigo + "."));
    }

    private Psicologo psicologoActual() {
        return psicologos.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Todavia no hay un psicologo configurado en el sistema."));
    }
}
