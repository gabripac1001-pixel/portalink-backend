package com.portalink.cuestionario;

import com.portalink.common.ApiException;
import com.portalink.cuestionario.dto.AsignarRequest;
import com.portalink.cuestionario.dto.CrearCuestionarioRequest;
import com.portalink.cuestionario.dto.CuestionarioDtos.AsignacionEstudianteView;
import com.portalink.cuestionario.dto.CuestionarioDtos.AsignacionResultado;
import com.portalink.cuestionario.dto.CuestionarioDtos.CuestionarioDetalle;
import com.portalink.cuestionario.dto.CuestionarioDtos.CuestionarioParaResponder;
import com.portalink.cuestionario.dto.CuestionarioDtos.CuestionarioResumen;
import com.portalink.cuestionario.dto.CuestionarioDtos.EstudianteResumen;
import com.portalink.cuestionario.dto.CuestionarioDtos.OpcionView;
import com.portalink.cuestionario.dto.CuestionarioDtos.PreguntaView;
import com.portalink.cuestionario.dto.CuestionarioDtos.RespuestaView;
import com.portalink.cuestionario.dto.CuestionarioDtos.ResultadoView;
import com.portalink.cuestionario.dto.PreguntaRequest;
import com.portalink.cuestionario.dto.ResponderRequest;
import com.portalink.estudiante.Estudiante;
import com.portalink.estudiante.EstudianteRepository;
import com.portalink.psicologo.Psicologo;
import com.portalink.psicologo.PsicologoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reglas del modulo de cuestionarios: creacion, asignacion, respuesta y resultados. */
@Service
public class CuestionarioService {

    private static final int ESCALA_MIN = 1;
    private static final int ESCALA_MAX = 5;

    private final CuestionarioRepository cuestionarios;
    private final AsignacionCuestionarioRepository asignaciones;
    private final PsicologoRepository psicologos;
    private final EstudianteRepository estudiantes;

    public CuestionarioService(CuestionarioRepository cuestionarios,
                               AsignacionCuestionarioRepository asignaciones,
                               PsicologoRepository psicologos,
                               EstudianteRepository estudiantes) {
        this.cuestionarios = cuestionarios;
        this.asignaciones = asignaciones;
        this.psicologos = psicologos;
        this.estudiantes = estudiantes;
    }

    // ---------------------------------------------------------------------
    // Psicologo: crear y listar
    // ---------------------------------------------------------------------

    @Transactional
    public Long crear(CrearCuestionarioRequest req) {
        Psicologo psico = psicologoActual();

        Cuestionario cuestionario = new Cuestionario(
                req.getTitulo().trim(),
                limpiar(req.getDescripcion()),
                psico);

        int ordenPregunta = 0;
        for (PreguntaRequest pr : req.getPreguntas()) {
            Pregunta pregunta = new Pregunta(pr.getEnunciado().trim(), pr.getTipo(), ordenPregunta++);

            if (pr.getTipo() == TipoPregunta.OPCION_UNICA) {
                List<String> textos = pr.getOpciones() == null ? List.of() : pr.getOpciones().stream()
                        .filter(o -> o != null && !o.isBlank())
                        .map(String::trim)
                        .toList();
                if (textos.size() < 2) {
                    throw new ApiException(HttpStatus.BAD_REQUEST,
                            "La pregunta \"" + pregunta.getEnunciado()
                                    + "\" es de opcion unica y necesita al menos dos opciones.");
                }
                int ordenOpcion = 0;
                for (String texto : textos) {
                    pregunta.agregarOpcion(new OpcionPregunta(texto, ordenOpcion++));
                }
            }

            cuestionario.agregarPregunta(pregunta);
        }

        return cuestionarios.save(cuestionario).getId();
    }

    @Transactional(readOnly = true)
    public List<CuestionarioResumen> listarDelPsicologo() {
        Psicologo psico = psicologoActual();
        return cuestionarios.findByCreadoPorIdOrderByCreadoEnDesc(psico.getId()).stream()
                .map(c -> new CuestionarioResumen(
                        c.getId(), c.getTitulo(), c.getDescripcion(), c.isActivo(),
                        c.getPreguntas().size(),
                        asignaciones.countByCuestionarioId(c.getId()),
                        asignaciones.countByCuestionarioIdAndEstado(c.getId(), EstadoAsignacion.RESPONDIDO)))
                .toList();
    }

    @Transactional(readOnly = true)
    public CuestionarioDetalle detalle(Long cuestionarioId) {
        Cuestionario c = buscarCuestionario(cuestionarioId);
        return new CuestionarioDetalle(
                c.getId(), c.getTitulo(), c.getDescripcion(), c.isActivo(),
                vistaPreguntas(c));
    }

    @Transactional
    public void cambiarEstado(Long cuestionarioId, boolean activo) {
        buscarCuestionario(cuestionarioId).setActivo(activo);
    }

    @Transactional(readOnly = true)
    public List<EstudianteResumen> estudiantesParaAsignar() {
        return estudiantes.findAll().stream()
                .map(e -> new EstudianteResumen(
                        e.getUsuario().getCodigo(), e.getNombreCompleto(), e.getGrado()))
                .toList();
    }

    // ---------------------------------------------------------------------
    // Psicologo: asignar y ver resultados
    // ---------------------------------------------------------------------

    @Transactional
    public AsignacionResultado asignar(Long cuestionarioId, AsignarRequest req) {
        Cuestionario cuestionario = buscarCuestionario(cuestionarioId);
        if (!cuestionario.isActivo()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "El cuestionario esta inactivo. Actívalo antes de asignarlo.");
        }

        List<String> noEncontrados = new ArrayList<>();
        List<Estudiante> destinatarios = new ArrayList<>();
        for (String codigo : req.getEstudianteCodigos()) {
            estudiantes.findByUsuarioCodigo(codigo.trim())
                    .ifPresentOrElse(destinatarios::add, () -> noEncontrados.add(codigo));
        }
        if (!noEncontrados.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "No se encontraron estos codigos de estudiante: " + String.join(", ", noEncontrados));
        }

        int nuevos = 0;
        int repetidos = 0;
        for (Estudiante estudiante : destinatarios) {
            if (asignaciones.existsByCuestionarioIdAndEstudianteId(cuestionarioId, estudiante.getId())) {
                repetidos++;
            } else {
                asignaciones.save(new AsignacionCuestionario(cuestionario, estudiante));
                nuevos++;
            }
        }
        return new AsignacionResultado(nuevos, repetidos);
    }

    @Transactional(readOnly = true)
    public List<ResultadoView> resultados(Long cuestionarioId) {
        buscarCuestionario(cuestionarioId);
        return asignaciones.findByCuestionarioIdOrderByAsignadoEnAsc(cuestionarioId).stream()
                .map(a -> new ResultadoView(
                        a.getEstudiante().getNombreCompleto(),
                        a.getEstudiante().getUsuario().getCodigo(),
                        a.getEstudiante().getGrado(),
                        a.getEstado().name(),
                        a.getRespondidoEn(),
                        a.estaRespondido() ? vistaRespuestas(a) : List.of()))
                .toList();
    }

    // ---------------------------------------------------------------------
    // Estudiante
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<AsignacionEstudianteView> misAsignaciones(String codigoEstudiante) {
        Estudiante estudiante = buscarEstudiante(codigoEstudiante);
        return asignaciones.findByEstudianteIdOrderByAsignadoEnDesc(estudiante.getId()).stream()
                .map(a -> new AsignacionEstudianteView(
                        a.getId(), a.getCuestionario().getId(),
                        a.getCuestionario().getTitulo(), a.getCuestionario().getDescripcion(),
                        a.getEstado().name(), a.getAsignadoEn()))
                .toList();
    }

    @Transactional(readOnly = true)
    public CuestionarioParaResponder paraResponder(String codigoEstudiante, Long asignacionId) {
        AsignacionCuestionario a = asignacionDelEstudiante(codigoEstudiante, asignacionId);
        Cuestionario c = a.getCuestionario();
        return new CuestionarioParaResponder(
                a.getId(), c.getTitulo(), c.getDescripcion(), a.estaRespondido(),
                vistaPreguntas(c),
                a.estaRespondido() ? vistaRespuestas(a) : List.of());
    }

    @Transactional
    public void responder(String codigoEstudiante, Long asignacionId, ResponderRequest req) {
        AsignacionCuestionario a = asignacionDelEstudiante(codigoEstudiante, asignacionId);
        if (a.estaRespondido()) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya respondiste este cuestionario.");
        }

        Map<Long, Pregunta> preguntasPorId = new LinkedHashMap<>();
        for (Pregunta p : a.getCuestionario().getPreguntas()) {
            preguntasPorId.put(p.getId(), p);
        }

        Map<Long, ResponderRequest.Item> itemsPorPregunta = new LinkedHashMap<>();
        for (ResponderRequest.Item item : req.getRespuestas()) {
            itemsPorPregunta.put(item.getPreguntaId(), item);
        }

        for (Pregunta pregunta : preguntasPorId.values()) {
            ResponderRequest.Item item = itemsPorPregunta.get(pregunta.getId());
            if (item == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Falta responder la pregunta: " + pregunta.getEnunciado());
            }
            a.agregarRespuesta(construirRespuesta(pregunta, item));
        }

        a.marcarRespondido();
    }

    // ---------------------------------------------------------------------
    // Utilidades
    // ---------------------------------------------------------------------

    private Respuesta construirRespuesta(Pregunta pregunta, ResponderRequest.Item item) {
        return switch (pregunta.getTipo()) {
            case OPCION_UNICA -> {
                if (item.getOpcionId() == null) {
                    throw new ApiException(HttpStatus.BAD_REQUEST,
                            "Elige una opcion en: " + pregunta.getEnunciado());
                }
                OpcionPregunta opcion = pregunta.getOpciones().stream()
                        .filter(o -> o.getId().equals(item.getOpcionId()))
                        .findFirst()
                        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                                "La opcion elegida no pertenece a la pregunta: " + pregunta.getEnunciado()));
                yield new Respuesta(pregunta, opcion, null, null);
            }
            case ESCALA -> {
                Integer valor = item.getValorEscala();
                if (valor == null || valor < ESCALA_MIN || valor > ESCALA_MAX) {
                    throw new ApiException(HttpStatus.BAD_REQUEST,
                            "En \"" + pregunta.getEnunciado() + "\" elige un numero del "
                                    + ESCALA_MIN + " al " + ESCALA_MAX + ".");
                }
                yield new Respuesta(pregunta, null, null, valor);
            }
            case ABIERTA -> {
                String texto = item.getTexto() == null ? "" : item.getTexto().trim();
                if (texto.isEmpty()) {
                    throw new ApiException(HttpStatus.BAD_REQUEST,
                            "Escribe una respuesta en: " + pregunta.getEnunciado());
                }
                if (texto.length() > 1000) {
                    throw new ApiException(HttpStatus.BAD_REQUEST,
                            "La respuesta a \"" + pregunta.getEnunciado() + "\" es demasiado larga.");
                }
                yield new Respuesta(pregunta, null, texto, null);
            }
        };
    }

    private List<PreguntaView> vistaPreguntas(Cuestionario c) {
        return c.getPreguntas().stream()
                .map(p -> new PreguntaView(
                        p.getId(), p.getEnunciado(), p.getTipo().name(),
                        p.getOpciones().stream()
                                .map(o -> new OpcionView(o.getId(), o.getTexto()))
                                .toList()))
                .toList();
    }

    private List<RespuestaView> vistaRespuestas(AsignacionCuestionario a) {
        return a.getRespuestas().stream()
                .sorted((r1, r2) -> Integer.compare(r1.getPregunta().getOrden(), r2.getPregunta().getOrden()))
                .map(r -> new RespuestaView(
                        r.getPregunta().getId(), r.getPregunta().getEnunciado(),
                        r.getPregunta().getTipo().name(), r.comoTexto()))
                .toList();
    }

    private Cuestionario buscarCuestionario(Long id) {
        return cuestionarios.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "El cuestionario no existe."));
    }

    private AsignacionCuestionario asignacionDelEstudiante(String codigoEstudiante, Long asignacionId) {
        AsignacionCuestionario a = asignaciones.findById(asignacionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "El cuestionario asignado no existe."));
        if (!a.getEstudiante().getUsuario().getCodigo().equals(codigoEstudiante)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Este cuestionario no esta asignado a ti.");
        }
        return a;
    }

    private Estudiante buscarEstudiante(String codigo) {
        return estudiantes.findByUsuarioCodigo(codigo)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "No se encontro el perfil del estudiante."));
    }

    private Psicologo psicologoActual() {
        return psicologos.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Todavia no hay un psicologo configurado en el sistema."));
    }

    private String limpiar(String texto) {
        if (texto == null) {
            return null;
        }
        String t = texto.trim();
        return t.isEmpty() ? null : t;
    }
}
