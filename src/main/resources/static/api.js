// ============================================================
// api.js - funciones para hablar con el backend de Portalink.
// Todas devuelven una promesa y lanzan un Error con un mensaje
// legible cuando algo sale mal, para mostrarlo en pantalla.
// ============================================================

// El backend sirve el frontend, asi que la API esta en el mismo origen.
const API_BASE = "";

const TOKEN_KEY = "portalink_token";
const NOMBRE_KEY = "portalink_nombre";
const ROL_KEY = "portalink_rol";

function guardarSesion(datos) {
  localStorage.setItem(TOKEN_KEY, datos.token);
  localStorage.setItem(NOMBRE_KEY, datos.nombre || "");
  localStorage.setItem(ROL_KEY, datos.rol || "");
}

function cerrarSesion() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(NOMBRE_KEY);
  localStorage.removeItem(ROL_KEY);
}

// Si una llamada protegida devuelve 401 (token vencido, invalido, o la cuenta ya
// no existe), cerramos la sesion y volvemos al inicio en vez de mostrar un error
// confuso. No aplica a /api/auth/** (ahi el 401 es "contrasena incorrecta").
(function interceptar401() {
  const fetchOriginal = window.fetch.bind(window);
  window.fetch = async function (entrada, opciones) {
    const respuesta = await fetchOriginal(entrada, opciones);
    try {
      const url = typeof entrada === "string" ? entrada : (entrada && entrada.url) || "";
      if (
        respuesta.status === 401 &&
        url.includes("/api/") &&
        !url.includes("/api/auth/")
      ) {
        cerrarSesion();
        if (!location.pathname.endsWith("/index.html") && location.pathname !== "/") {
          location.href = "index.html?sesion=expirada";
        }
      }
    } catch (e) {
      // No romper la peticion por un fallo del interceptor.
    }
    return respuesta;
  };
})();

function obtenerToken() {
  return localStorage.getItem(TOKEN_KEY);
}

function rolActual() {
  return localStorage.getItem(ROL_KEY);
}

function nombreActual() {
  return localStorage.getItem(NOMBRE_KEY);
}

// Encabezados con el token para las rutas protegidas.
function authHeaders(extra) {
  const h = Object.assign({}, extra || {});
  const token = obtenerToken();
  if (token) {
    h["Authorization"] = "Bearer " + token;
  }
  return h;
}

// Manda al usuario a la pagina que le corresponde segun su rol.
function irAPanelSegunRol() {
  const rol = rolActual();
  if (rol === "PSICOLOGO") {
    window.location.href = "psicologo.html";
  } else if (rol === "ADMIN") {
    window.location.href = "admin.html";
  } else {
    window.location.href = "panel.html";
  }
}

async function leerError(respuesta, mensajePorDefecto) {
  try {
    const cuerpo = await respuesta.json();
    return cuerpo.error || cuerpo.mensaje || mensajePorDefecto;
  } catch (e) {
    return mensajePorDefecto;
  }
}

async function registrar(datos) {
  const respuesta = await fetch(API_BASE + "/api/auth/registro", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(datos),
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo crear la cuenta."));
  }
  return respuesta.json();
}

async function iniciarSesion(codigo, password) {
  const respuesta = await fetch(API_BASE + "/api/auth/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ codigo, password }),
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo iniciar sesion."));
  }
  const datos = await respuesta.json();
  guardarSesion(datos);
  return datos;
}

async function miPerfil() {
  const token = obtenerToken();
  if (!token) {
    throw new Error("No has iniciado sesion.");
  }
  const respuesta = await fetch(API_BASE + "/api/estudiantes/yo", {
    headers: { Authorization: "Bearer " + token },
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "Tu sesion no es valida."));
  }
  return respuesta.json();
}

// ================== Citas (estudiante) ==================

async function consultarDisponibilidad(fecha) {
  const respuesta = await fetch(
    API_BASE + "/api/citas/disponibilidad?fecha=" + encodeURIComponent(fecha),
    { headers: authHeaders() }
  );
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo consultar la disponibilidad."));
  }
  return respuesta.json(); // { fecha, horasDisponibles: [...] }
}

async function solicitarCita(fecha, hora, motivo) {
  const respuesta = await fetch(API_BASE + "/api/citas", {
    method: "POST",
    headers: authHeaders({ "Content-Type": "application/json" }),
    body: JSON.stringify({ fecha, hora, motivo }),
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo solicitar la cita."));
  }
  return respuesta.json();
}

async function misCitas() {
  const respuesta = await fetch(API_BASE + "/api/citas/mias", { headers: authHeaders() });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudieron cargar tus citas."));
  }
  return respuesta.json();
}

async function cancelarMiCita(id) {
  const respuesta = await fetch(API_BASE + "/api/citas/" + id + "/cancelar", {
    method: "POST",
    headers: authHeaders(),
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo cancelar la cita."));
  }
  return respuesta.json();
}

// ================== Citas (psicologo) ==================

async function psicoListarCitas(estado) {
  const url = estado
    ? API_BASE + "/api/psicologo/citas?estado=" + encodeURIComponent(estado)
    : API_BASE + "/api/psicologo/citas";
  const respuesta = await fetch(url, { headers: authHeaders() });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudieron cargar las citas."));
  }
  return respuesta.json();
}

async function psicoAccionCita(id, accion) {
  // accion: "aceptar" | "cancelar" | "finalizar"
  const respuesta = await fetch(API_BASE + "/api/psicologo/citas/" + id + "/" + accion, {
    method: "POST",
    headers: authHeaders(),
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo actualizar la cita."));
  }
  return respuesta.json();
}

// ================== Cuestionarios (estudiante) ==================

async function misCuestionarios() {
  const respuesta = await fetch(API_BASE + "/api/cuestionarios/mios", { headers: authHeaders() });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudieron cargar tus cuestionarios."));
  }
  return respuesta.json();
}

async function cuestionarioParaResponder(asignacionId) {
  const respuesta = await fetch(API_BASE + "/api/cuestionarios/mios/" + asignacionId, {
    headers: authHeaders(),
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo abrir el cuestionario."));
  }
  return respuesta.json();
}

async function responderCuestionario(asignacionId, respuestas) {
  const respuesta = await fetch(
    API_BASE + "/api/cuestionarios/mios/" + asignacionId + "/responder",
    {
      method: "POST",
      headers: authHeaders({ "Content-Type": "application/json" }),
      body: JSON.stringify({ respuestas }),
    }
  );
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudieron enviar las respuestas."));
  }
  return respuesta.json();
}

// ================== Cuestionarios (psicologo) ==================

async function psicoListarEstudiantes() {
  const respuesta = await fetch(API_BASE + "/api/psicologo/estudiantes", { headers: authHeaders() });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo cargar la lista de estudiantes."));
  }
  return respuesta.json();
}

async function psicoCrearCuestionario(datos) {
  const respuesta = await fetch(API_BASE + "/api/psicologo/cuestionarios", {
    method: "POST",
    headers: authHeaders({ "Content-Type": "application/json" }),
    body: JSON.stringify(datos),
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo crear el cuestionario."));
  }
  return respuesta.json();
}

async function psicoListarCuestionarios() {
  const respuesta = await fetch(API_BASE + "/api/psicologo/cuestionarios", { headers: authHeaders() });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudieron cargar los cuestionarios."));
  }
  return respuesta.json();
}

async function psicoDetalleCuestionario(id) {
  const respuesta = await fetch(API_BASE + "/api/psicologo/cuestionarios/" + id, {
    headers: authHeaders(),
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo cargar el cuestionario."));
  }
  return respuesta.json();
}

async function psicoCambiarEstadoCuestionario(id, activar) {
  const accion = activar ? "activar" : "desactivar";
  const respuesta = await fetch(API_BASE + "/api/psicologo/cuestionarios/" + id + "/" + accion, {
    method: "POST",
    headers: authHeaders(),
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo cambiar el estado."));
  }
  return respuesta.json();
}

async function psicoAsignarCuestionario(id, estudianteCodigos) {
  const respuesta = await fetch(API_BASE + "/api/psicologo/cuestionarios/" + id + "/asignar", {
    method: "POST",
    headers: authHeaders({ "Content-Type": "application/json" }),
    body: JSON.stringify({ estudianteCodigos }),
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo asignar el cuestionario."));
  }
  return respuesta.json();
}

async function psicoResultadosCuestionario(id) {
  const respuesta = await fetch(API_BASE + "/api/psicologo/cuestionarios/" + id + "/resultados", {
    headers: authHeaders(),
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudieron cargar los resultados."));
  }
  return respuesta.json();
}

// ================== Seguimiento (psicologo) ==================

async function psicoSeguimiento(codigoEstudiante) {
  const respuesta = await fetch(
    API_BASE + "/api/psicologo/estudiantes/" + encodeURIComponent(codigoEstudiante) + "/seguimiento",
    { headers: authHeaders() }
  );
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo cargar el seguimiento."));
  }
  return respuesta.json();
}

async function psicoCrearObservacion(codigoEstudiante, datos) {
  const respuesta = await fetch(
    API_BASE + "/api/psicologo/estudiantes/" + encodeURIComponent(codigoEstudiante) + "/observaciones",
    {
      method: "POST",
      headers: authHeaders({ "Content-Type": "application/json" }),
      body: JSON.stringify(datos),
    }
  );
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo guardar la observacion."));
  }
  return respuesta.json();
}

async function psicoBorrarObservacion(id) {
  const respuesta = await fetch(API_BASE + "/api/psicologo/observaciones/" + id, {
    method: "DELETE",
    headers: authHeaders(),
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo borrar la observacion."));
  }
}

async function psicoCrearRecomendacion(codigoEstudiante, datos) {
  const respuesta = await fetch(
    API_BASE + "/api/psicologo/estudiantes/" + encodeURIComponent(codigoEstudiante) + "/recomendaciones",
    {
      method: "POST",
      headers: authHeaders({ "Content-Type": "application/json" }),
      body: JSON.stringify(datos),
    }
  );
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo guardar la recomendacion."));
  }
  return respuesta.json();
}

async function psicoBorrarRecomendacion(id) {
  const respuesta = await fetch(API_BASE + "/api/psicologo/recomendaciones/" + id, {
    method: "DELETE",
    headers: authHeaders(),
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo borrar la recomendacion."));
  }
}

// ================== Recomendaciones (estudiante) ==================

async function misRecomendaciones() {
  const respuesta = await fetch(API_BASE + "/api/recomendaciones/mias", { headers: authHeaders() });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudieron cargar tus recomendaciones."));
  }
  return respuesta.json();
}

async function marcarRecomendacionLeida(id) {
  const respuesta = await fetch(API_BASE + "/api/recomendaciones/mias/" + id + "/marcar-leida", {
    method: "POST",
    headers: authHeaders(),
  });
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "No se pudo marcar como leida."));
  }
  return respuesta.json();
}

// ================== Administrador ==================

async function adminApi(ruta, opciones) {
  const conf = Object.assign({ headers: authHeaders() }, opciones || {});
  if (opciones && opciones.body) {
    conf.headers = authHeaders({ "Content-Type": "application/json" });
    conf.body = JSON.stringify(opciones.body);
  }
  const respuesta = await fetch(API_BASE + "/api/admin" + ruta, conf);
  if (!respuesta.ok) {
    throw new Error(await leerError(respuesta, "La operacion no se pudo completar."));
  }
  if (respuesta.status === 204) return null;
  return respuesta.json();
}

const adminResumen = () => adminApi("/resumen");
const adminUsuarios = () => adminApi("/usuarios");
const adminActivarUsuario = (id, activar) =>
  adminApi("/usuarios/" + id + (activar ? "/activar" : "/desactivar"), { method: "POST" });
const adminResetPassword = (id, nuevaPassword) =>
  adminApi("/usuarios/" + id + "/reset-password", { method: "POST", body: { nuevaPassword } });
const adminEstudiantes = () => adminApi("/estudiantes");
const adminEditarEstudiante = (id, datos) =>
  adminApi("/estudiantes/" + id, { method: "PUT", body: datos });
const adminPsicologos = () => adminApi("/psicologos");
const adminCrearPsicologo = (datos) => adminApi("/psicologos", { method: "POST", body: datos });
const adminEditarPsicologo = (id, datos) =>
  adminApi("/psicologos/" + id, { method: "PUT", body: datos });
const adminHorarios = (id) => adminApi("/psicologos/" + id + "/horarios");
const adminGuardarHorarios = (id, horarios) =>
  adminApi("/psicologos/" + id + "/horarios", { method: "PUT", body: { horarios } });
const adminCuestionarios = () => adminApi("/cuestionarios");
const adminActivarCuestionario = (id, activar) =>
  adminApi("/cuestionarios/" + id + (activar ? "/activar" : "/desactivar"), { method: "POST" });
const adminBorrarCuestionario = (id) => adminApi("/cuestionarios/" + id, { method: "DELETE" });
