# Portalink - Backend (Spring Boot + MySQL)

Plataforma de orientación psicológica escolar para la I.E. INEM José Félix de Restrepo.

- **Hito 1:** Registro + Inicio de sesión de extremo a extremo.
- **Hito 2:** Módulo de citas (disponibilidad, solicitud, gestión por el psicólogo).
- **Hito 3:** Módulo de cuestionarios (el psicólogo los crea y asigna; el estudiante los responde una vez).
- **Hito 4:** Seguimiento — observaciones (privadas del psicólogo) y recomendaciones (visibles para el estudiante).
- **Hito 5:** Panel de administrador — usuarios, estudiantes, psicólogos, horarios, cuestionarios y un resumen.

## Qué incluye

- Backend **Spring Boot 3.3** (Java 17) con arquitectura por capas.
- Base de datos **MySQL** (`portalink`): `usuarios`, `estudiantes`, `psicologos`, `horarios`, `citas`,
  `cuestionarios`, `preguntas`, `opciones_pregunta`, `asignaciones_cuestionario`, `respuestas`,
  `observaciones`, `recomendaciones`. (El Hito 5 no agrega tablas: reutiliza las existentes.)
- Autenticación con **JWT** y contraseñas cifradas con **BCrypt**; control de acceso por rol.
- El frontend (HTML/CSS/JS) se sirve desde el propio backend en `http://localhost:8080`.
- Al arrancar se crean solo, si no existen: el psicólogo `PSICO-001` / `Psico2026` (horario lun-vie 07:00–15:00)
  y el administrador `ADMIN-001` / `Admin2026`. Ambos configurables por variables de entorno.

## Requisitos ya instalados en este equipo

| Herramienta | Estado |
|---|---|
| Java 17 (Amazon Corretto) | Instalado |
| MySQL Server 9.7 | Instalado en `C:\tools\mysql\` |
| MySQL Workbench 8.0 | Instalado |
| Maven | Se descarga solo la primera vez con `mvnw.cmd` |

## Cómo ejecutar

### 1. Iniciar MySQL

Doble clic en **`START-MYSQL.bat`** (deja esa ventana abierta).
Si MySQL ya está corriendo como servicio, omite este paso.

Datos de conexión:

- Host: `localhost`  Puerto: `3306`
- Base de datos: `portalink`
- Usuario de la app: `portalink`  /  Contraseña: `Portalink2026`
- Usuario `root`  /  Contraseña: `Portalink2026`

### 2. Arrancar el backend

Desde esta carpeta, en PowerShell o CMD:

```
.\mvnw.cmd spring-boot:run
```

La primera vez descarga Maven y las librerías (puede tardar unos minutos).

### 3. Abrir la plataforma

Ir a: **http://localhost:8080/index.html**

**Como estudiante:**
- **Registrate** -> crea una cuenta de estudiante.
- **Iniciar Sesión** -> entra con el código y la contraseña -> `panel.html`.
- En el panel: solicita una cita, consulta "Mis citas" y responde los cuestionarios que te asignaron.

**Como psicólogo:**
- Inicia sesión con `PSICO-001` / `Psico2026` -> `psicologo.html`.
- Pestaña **Citas**: revisa solicitudes y pulsa Aceptar / Rechazar / Finalizar / Cancelar.
- Pestaña **Cuestionarios**: crea un cuestionario, asígnalo a estudiantes y revisa sus respuestas.
- Pestaña **Estudiantes**: abre el seguimiento de un estudiante y registra observaciones
  (privadas) y recomendaciones (que el estudiante verá en su panel).

**Como administrador:**
- Inicia sesión con `ADMIN-001` / `Admin2026` -> `admin.html`.
- Pestañas: **Resumen** (conteos), **Usuarios** (activar/desactivar, resetear contraseña),
  **Estudiantes** (editar datos), **Psicólogos** (crear otro, renombrar, activar/desactivar,
  editar horarios de atención) y **Cuestionarios** (activar/desactivar, eliminar).

## Despliegue

Ver [`DESPLIEGUE.md`](DESPLIEGUE.md). Resumen: el backend (Java + MySQL) **no** corre en
Netlify; va en **Railway** (trae MySQL) o **Render**, conectado a GitHub para redesplegar
en cada `git push`. La configuración sensible se pasa por variables de entorno
(ver [`.env.example`](.env.example)); el `Dockerfile` construye la imagen.

## Pruebas automáticas

No necesitan MySQL (usan una base H2 en memoria):

```
.\mvnw.cmd test
```

29 pruebas: `AuthFlowTest` (4), `CitasFlowTest` (6), `CuestionarioFlowTest` (5),
`SeguimientoFlowTest` (5) y `AdminFlowTest` (9).

## Endpoints

| Rol | Método | Ruta | Descripción |
|---|---|---|---|
| — | `POST` | `/api/auth/registro` | Crea usuario (rol ESTUDIANTE) + estudiante |
| — | `POST` | `/api/auth/login` | Devuelve `{ token, rol, nombre }` |
| Autenticado | `GET` | `/api/estudiantes/yo` | Perfil del estudiante autenticado |
| Estudiante | `GET` | `/api/citas/disponibilidad?fecha=YYYY-MM-DD` | Horas libres de esa fecha |
| Estudiante | `POST` | `/api/citas` | Solicitar cita `{ fecha, hora, motivo }` |
| Estudiante | `GET` | `/api/citas/mias` | Sus citas y estados |
| Estudiante | `POST` | `/api/citas/{id}/cancelar` | Cancela su cita si es futura y está activa |
| Psicólogo | `GET` | `/api/psicologo/citas?estado=` | Lista de citas con datos del estudiante |
| Psicólogo | `POST` | `/api/psicologo/citas/{id}/aceptar` | SOLICITADA -> ACEPTADA |
| Psicólogo | `POST` | `/api/psicologo/citas/{id}/cancelar` | Activa -> CANCELADA |
| Psicólogo | `POST` | `/api/psicologo/citas/{id}/finalizar` | ACEPTADA -> FINALIZADA |
| Psicólogo | `POST` | `/api/psicologo/cuestionarios` | Crear cuestionario con sus preguntas |
| Psicólogo | `GET` | `/api/psicologo/cuestionarios` | Lista con nº de preguntas y de respondidos |
| Psicólogo | `GET` | `/api/psicologo/cuestionarios/{id}` | Detalle (preguntas y opciones) |
| Psicólogo | `GET` | `/api/psicologo/estudiantes` | Lista de estudiantes para asignar |
| Psicólogo | `POST` | `/api/psicologo/cuestionarios/{id}/asignar` | Asignar a `{ estudianteCodigos: [...] }` |
| Psicólogo | `POST` | `/api/psicologo/cuestionarios/{id}/activar` · `/desactivar` | Cambiar estado |
| Psicólogo | `GET` | `/api/psicologo/cuestionarios/{id}/resultados` | Respuestas por estudiante |
| Estudiante | `GET` | `/api/cuestionarios/mios` | Cuestionarios asignados y su estado |
| Estudiante | `GET` | `/api/cuestionarios/mios/{asignacionId}` | Cuestionario para responder (o respuestas si ya respondió) |
| Estudiante | `POST` | `/api/cuestionarios/mios/{asignacionId}/responder` | Enviar respuestas (una sola vez) |
| Psicólogo | `GET` | `/api/psicologo/estudiantes/{codigo}/seguimiento` | Vista consolidada del estudiante |
| Psicólogo | `POST` | `/api/psicologo/estudiantes/{codigo}/observaciones` | Registrar observación `{ texto, citaId? }` |
| Psicólogo | `DELETE` | `/api/psicologo/observaciones/{id}` | Borrar observación |
| Psicólogo | `POST` | `/api/psicologo/estudiantes/{codigo}/recomendaciones` | Crear recomendación `{ titulo, texto, citaId? }` |
| Psicólogo | `DELETE` | `/api/psicologo/recomendaciones/{id}` | Borrar recomendación |
| Estudiante | `GET` | `/api/recomendaciones/mias` | Sus recomendaciones |
| Estudiante | `POST` | `/api/recomendaciones/mias/{id}/marcar-leida` | Marcar una recomendación como leída |
| Admin | `GET` | `/api/admin/resumen` | Conteos del sistema |
| Admin | `GET` | `/api/admin/usuarios` | Todas las cuentas |
| Admin | `POST` | `/api/admin/usuarios/{id}/activar` · `/desactivar` | Cambiar estado de una cuenta |
| Admin | `POST` | `/api/admin/usuarios/{id}/reset-password` | `{ nuevaPassword }` |
| Admin | `GET` · `PUT` | `/api/admin/estudiantes` · `/estudiantes/{id}` | Listar / editar datos de un estudiante |
| Admin | `GET` · `POST` | `/api/admin/psicologos` | Listar / crear psicólogo |
| Admin | `PUT` | `/api/admin/psicologos/{id}` | Renombrar psicólogo |
| Admin | `GET` · `PUT` | `/api/admin/psicologos/{id}/horarios` | Ver / reemplazar horarios de atención |
| Admin | `GET` | `/api/admin/cuestionarios` | Todos los cuestionarios |
| Admin | `POST` · `DELETE` | `/api/admin/cuestionarios/{id}/activar` · `/desactivar` · `{id}` | Cambiar estado / eliminar |

## Estructura

```
src/main/java/com/portalink/
  auth/         -> registro e inicio de sesión (controller, service, DTOs)
  security/     -> JWT (creación, filtro, carga de usuario)
  config/       -> Spring Security + DataInitializer (siembra del psicólogo)
  usuario/      -> entidad Usuario + repositorio
  estudiante/   -> entidad Estudiante + repositorio + controller
  psicologo/    -> entidad Psicologo + repositorio
  horario/      -> entidad Horario (disponibilidad semanal) + repositorio
  cita/         -> entidad Cita, servicio, controllers (estudiante y psicólogo), DTOs
  cuestionario/ -> entidades (Cuestionario, Pregunta, OpcionPregunta, AsignacionCuestionario,
                   Respuesta), servicio, controllers (estudiante y psicólogo), DTOs
  seguimiento/  -> entidades (Observacion, Recomendacion), servicio, controllers, DTOs
  admin/        -> AdminService + AdminController + DTOs (panel de administrador)
  common/       -> manejo uniforme de errores
src/main/resources/
  application.properties  -> conexión a MySQL, JWT y duración de franja
  db/schema.sql           -> script de referencia para Workbench
  static/                 -> frontend responsive: theme.css (sistema de diseño
                             compartido: tokens, tipografía Fraunces + Inter),
                             index, newAccount, panel, psicologo, admin,
                             cuestionario, crear-cuestionario, seguimiento, api.js
```
