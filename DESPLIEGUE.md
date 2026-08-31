# Desplegar Portalink "a punta de push"

Objetivo: una URL pública que se actualiza sola cada vez que haces `git push`.

> **Estado: EN LÍNEA** ✅
> - App: **https://portalink-backend-ru7l.onrender.com/index.html** (Render, Docker, región Oregon)
> - Base de datos: MySQL en Aiven (`defaultdb`)
> - Código: https://github.com/gabripac1001-pixel/portalink-backend — cada `git push` a `main` redespliega.
> - El subdominio `portalink-backend.onrender.com` (sin sufijo) es de otra persona; **no** es este proyecto.

## Antes de empezar: qué puede y qué no puede hacer cada servicio

| Servicio | ¿Corre el backend Java + MySQL? | Para qué sirve aquí |
|---|---|---|
| **Netlify** | **No.** Solo archivos estáticos y funciones JavaScript. | Como mucho, servir el frontend (carpeta `static/`). Inútil solo, porque sin backend nada funciona. |
| **Railway** | **Sí**, y trae MySQL con un clic. | Opción recomendada para este proyecto. |
| **Render** | **Sí** el backend; su base de datos gratis es PostgreSQL (para MySQL hay que usar uno externo gratuito). | **Elegido para este proyecto.** |

Plan elegido: **la app en Render + un MySQL gratis externo** (Paso 2). Netlify es un
extra opcional al final, solo para tener un dominio `*.netlify.app`.

---

## Paso 1 — Subir el código a GitHub  ✅ HECHO

El repositorio ya está en <https://github.com/gabripac1001-pixel/portalink-backend>
y el remoto `origin` ya apunta ahí. A partir de ahora, para subir cambios:

```bash
git add -A
git commit -m "describe tu cambio"
git push
```

Cada `git push` dispara un redepliegue automático (una vez conectada la plataforma del Paso 2).

> Si alguna vez hay que rehacer la conexión del remoto:
> `git remote set-url origin https://github.com/gabripac1001-pixel/portalink-backend.git`

---

## Paso 2 — Conseguir un MySQL gratis (Render no da MySQL)

Render hospeda la app, pero su base de datos gratis es PostgreSQL. Portalink usa
MySQL, así que necesitamos un MySQL en otro sitio. Elige **uno**:

| Proveedor | Notas |
|---|---|
| **Aiven** (<https://aiven.io>) | Plan gratis con 1 servicio MySQL. Pide tarjeta pero no cobra en el free. Estable. **Recomendado.** |
| **TiDB Cloud Serverless** (<https://tidbcloud.com>) | Compatible con MySQL, free generoso, sin tarjeta. Funciona con este proyecto. |
| **Railway** (solo la base) | Crea un proyecto con *Add MySQL* y usa su cadena de conexión pública. Gratis con crédito de prueba. |

De tu proveedor anota: **host**, **puerto**, **nombre de la base**, **usuario** y **contraseña**.
Crea (o deja que se cree) una base llamada `portalink`.

## Paso 3 — Desplegar la app en Render

1. Entra a <https://render.com> y regístrate **con tu cuenta de GitHub**.
2. **New → Web Service → Build and deploy from a Git repository →** elige
   `gabripac1001-pixel/portalink-backend`.
3. Render detecta el archivo `render.yaml` y propone el servicio `portalink-backend`
   (runtime *Docker*, plan *Free*). Acepta.
4. Te pedirá las variables marcadas como secretas. Rellénalas con los datos del Paso 2:

   | Variable | Valor |
   |---|---|
   | `DATABASE_URL` | `jdbc:mysql://HOST:PUERTO/portalink?useSSL=true&serverTimezone=UTC` |
   | `DB_USER` | el usuario de tu MySQL |
   | `DB_PASSWORD` | la contraseña de tu MySQL |
   | `PSICOLOGO_PASSWORD` | la contraseña del psicólogo para la demo |

   > `JWT_SECRET` lo genera Render solo (no lo tienes que escribir).
   > Si tu proveedor **no** usa SSL, cambia `useSSL=true` por
   > `useSSL=false&allowPublicKeyRetrieval=true`.
5. **Create Web Service**. La primera construcción tarda varios minutos (compila con Maven dentro de Docker).
6. Cuando el estado sea *Live*, Render te da una URL:
   `https://portalink-backend.onrender.com`
   Ábrela con `/index.html` al final.

> El plan gratis de Render **se "duerme"** tras 15 min sin visitas; el primer
> acceso después tarda ~30–50 s en despertar. Es normal.

### Cada cambio, "a punta de push"

Ya conectado, cada `git push` a `main` dispara una nueva construcción y despliegue.

---

## Paso 4 (opcional) — Frontend en Netlify con dominio propio

Solo si quieres que la URL que la gente visita sea `*.netlify.app` en vez de la de Render.
El motor (Java + MySQL) sigue viviendo en Render; Netlify solo muestra el frontend y
reenvía las peticiones.

1. En este repo, crea `netlify.toml` en la raíz:

```toml
[build]
  publish = "src/main/resources/static"

[[redirects]]
  from = "/api/*"
  to = "https://portalink-backend.onrender.com/api/:splat"
  status = 200
  force = true
```

2. <https://netlify.com> → **Add new site → Import from Git** → elige el repo.
   Netlify publica la carpeta `static/` y reenvía `/api/*` al backend de Render.
3. En las variables de Render, pon `PORTALINK_CORS_ORIGINS=https://TU-SITIO.netlify.app`.

Cada `git push` actualiza **las dos partes**.

---

## Checklist de seguridad antes de que sea público

- [ ] `JWT_SECRET` definido como variable (no el valor por defecto del repo).
- [ ] `DB_PASSWORD` real solo en variables de entorno, nunca en el código.
- [ ] `PSICOLOGO_PASSWORD` cambiado respecto al de ejemplo.
- [ ] `PORTALINK_CORS_ORIGINS` con la URL real del frontend (no `*`) si el frontend está en otro dominio.
- [ ] **No cargar datos reales de estudiantes.** Usar solo datos de demostración.
- [ ] (Más adelante) revisar HTTPS forzado y una política de contraseñas.
