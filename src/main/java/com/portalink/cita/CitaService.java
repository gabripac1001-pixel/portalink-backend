package com.portalink.cita;

import com.portalink.cita.dto.CrearCitaRequest;
import com.portalink.common.ApiException;
import com.portalink.estudiante.Estudiante;
import com.portalink.estudiante.EstudianteRepository;
import com.portalink.horario.Horario;
import com.portalink.horario.HorarioRepository;
import com.portalink.psicologo.Psicologo;
import com.portalink.psicologo.PsicologoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Reglas del modulo de citas: disponibilidad, solicitud y cambios de estado. */
@Service
public class CitaService {

    private static final List<EstadoCita> ACTIVAS = List.of(EstadoCita.SOLICITADA, EstadoCita.ACEPTADA);

    private final CitaRepository citas;
    private final EstudianteRepository estudiantes;
    private final PsicologoRepository psicologos;
    private final HorarioRepository horarios;
    private final int duracionMin;

    public CitaService(CitaRepository citas,
                       EstudianteRepository estudiantes,
                       PsicologoRepository psicologos,
                       HorarioRepository horarios,
                       @Value("${portalink.citas.duracion-min:30}") int duracionMin) {
        this.citas = citas;
        this.estudiantes = estudiantes;
        this.psicologos = psicologos;
        this.horarios = horarios;
        this.duracionMin = duracionMin;
    }

    // ---------------------------------------------------------------------
    // Consulta de disponibilidad
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<LocalTime> disponibilidad(LocalDate fecha) {
        if (fecha == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debes indicar una fecha.");
        }
        LocalDate hoy = LocalDate.now();
        if (fecha.isBefore(hoy)) {
            return List.of();
        }

        Psicologo psico = psicologoActual();
        Horario horario = horarios
                .findByPsicologoIdAndDiaSemana(psico.getId(), fecha.getDayOfWeek())
                .orElse(null);
        if (horario == null) {
            return List.of();
        }

        List<LocalTime> ocupadas = citas
                .findByPsicologoIdAndFechaAndEstadoIn(psico.getId(), fecha, ACTIVAS)
                .stream().map(Cita::getHora).toList();

        LocalTime ahora = LocalTime.now();
        List<LocalTime> libres = new ArrayList<>();
        for (LocalTime franja : franjasBase(horario)) {
            if (ocupadas.contains(franja)) {
                continue;
            }
            if (fecha.isEqual(hoy) && !franja.isAfter(ahora)) {
                continue;
            }
            libres.add(franja);
        }
        return libres;
    }

    private List<LocalTime> franjasBase(Horario horario) {
        List<LocalTime> franjas = new ArrayList<>();
        LocalTime t = horario.getHoraInicio();
        while (!t.plusMinutes(duracionMin).isAfter(horario.getHoraFin())) {
            franjas.add(t);
            t = t.plusMinutes(duracionMin);
        }
        return franjas;
    }

    // ---------------------------------------------------------------------
    // Solicitud de cita (estudiante)
    // ---------------------------------------------------------------------

    @Transactional
    public Cita solicitar(String codigoEstudiante, CrearCitaRequest req) {
        Estudiante estudiante = estudiantes.findByUsuarioCodigo(codigoEstudiante)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "No se encontro el perfil del estudiante."));
        Psicologo psico = psicologoActual();

        LocalDate fecha = req.getFecha();
        LocalTime hora = req.getHora();
        LocalDate hoy = LocalDate.now();

        if (fecha.isBefore(hoy)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No puedes solicitar una cita en una fecha pasada.");
        }
        if (esFinDeSemana(fecha)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El servicio de orientacion solo atiende de lunes a viernes.");
        }

        Horario horario = horarios.findByPsicologoIdAndDiaSemana(psico.getId(), fecha.getDayOfWeek())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "Ese dia no hay atencion disponible."));

        if (!franjasBase(horario).contains(hora)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "La hora seleccionada no es una franja valida para ese dia.");
        }
        if (fecha.isEqual(hoy) && !hora.isAfter(LocalTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Esa hora ya paso. Elige una mas tarde.");
        }

        String slotKey = Cita.calcularSlotKey(fecha, hora);
        if (citas.existsByPsicologoIdAndSlotKey(psico.getId(), slotKey)) {
            throw new ApiException(HttpStatus.CONFLICT, "Esa franja ya fue reservada. Elige otra.");
        }

        Cita cita = new Cita(estudiante, psico, fecha, hora, limpiar(req.getMotivo()));
        try {
            return citas.saveAndFlush(cita);
        } catch (DataIntegrityViolationException ex) {
            // Otra solicitud tomo la misma franja al mismo tiempo.
            throw new ApiException(HttpStatus.CONFLICT, "Esa franja ya fue reservada. Elige otra.");
        }
    }

    // ---------------------------------------------------------------------
    // Consultas de citas
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<Cita> misCitas(String codigoEstudiante) {
        Estudiante estudiante = estudiantes.findByUsuarioCodigo(codigoEstudiante)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "No se encontro el perfil del estudiante."));
        return citas.findByEstudianteIdOrderByFechaDescHoraDesc(estudiante.getId());
    }

    @Transactional(readOnly = true)
    public List<Cita> citasDelPsicologo(EstadoCita estado) {
        Psicologo psico = psicologoActual();
        if (estado == null) {
            return citas.findByPsicologoIdOrderByFechaDescHoraDesc(psico.getId());
        }
        return citas.findByPsicologoIdAndEstadoOrderByFechaAscHoraAsc(psico.getId(), estado);
    }

    // ---------------------------------------------------------------------
    // Cambios de estado
    // ---------------------------------------------------------------------

    @Transactional
    public Cita cancelarComoEstudiante(String codigoEstudiante, Long citaId) {
        Cita cita = citas.findById(citaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "La cita no existe."));

        if (!cita.getEstudiante().getUsuario().getCodigo().equals(codigoEstudiante)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Esta cita no es tuya.");
        }
        if (!cita.estaActiva()) {
            throw new ApiException(HttpStatus.CONFLICT, "Esta cita ya no se puede cancelar.");
        }
        if (yaPaso(cita)) {
            throw new ApiException(HttpStatus.CONFLICT, "No puedes cancelar una cita que ya paso.");
        }
        cita.cancelar();
        return cita;
    }

    @Transactional
    public Cita aceptar(Long citaId) {
        Cita cita = buscar(citaId);
        if (cita.getEstado() != EstadoCita.SOLICITADA) {
            throw new ApiException(HttpStatus.CONFLICT, "Solo se pueden aceptar citas que estan SOLICITADAS.");
        }
        cita.aceptar();
        return cita;
    }

    @Transactional
    public Cita cancelarComoPsicologo(Long citaId) {
        Cita cita = buscar(citaId);
        if (!cita.estaActiva()) {
            throw new ApiException(HttpStatus.CONFLICT, "Esta cita ya no se puede cancelar.");
        }
        cita.cancelar();
        return cita;
    }

    @Transactional
    public Cita finalizar(Long citaId) {
        Cita cita = buscar(citaId);
        if (cita.getEstado() != EstadoCita.ACEPTADA) {
            throw new ApiException(HttpStatus.CONFLICT, "Solo se pueden finalizar citas que estan ACEPTADAS.");
        }
        cita.finalizar();
        return cita;
    }

    // ---------------------------------------------------------------------
    // Utilidades
    // ---------------------------------------------------------------------

    public boolean puedeCancelarEstudiante(Cita cita) {
        return cita.estaActiva() && !yaPaso(cita);
    }

    private Cita buscar(Long citaId) {
        return citas.findById(citaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "La cita no existe."));
    }

    private Psicologo psicologoActual() {
        return psicologos.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Todavia no hay un psicologo configurado en el sistema."));
    }

    private boolean esFinDeSemana(LocalDate fecha) {
        DayOfWeek d = fecha.getDayOfWeek();
        return d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY;
    }

    private boolean yaPaso(Cita cita) {
        return LocalDateTime.of(cita.getFecha(), cita.getHora()).isBefore(LocalDateTime.now());
    }

    private String limpiar(String texto) {
        if (texto == null) {
            return null;
        }
        String t = texto.trim();
        return t.isEmpty() ? null : t;
    }
}
