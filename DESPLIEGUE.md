# Desplegar Portalink "a punta de push"

Objetivo: una URL pública que se actualiza sola cada vez que haces `git push`.

## Antes de empezar: qué puede y qué no puede hacer cada servicio

| Servicio | ¿Corre el backend Java + MySQL? | Para qué sirve aquí |
|---|---|---|
| **Netlify** | **No.** Solo archivos estáticos y funciones JavaScript. | Como mucho, servir el frontend (carpeta `static/`). Inútil solo, porque sin backend nada funciona. |
| **Railway** | **Sí**, y trae MySQL con un clic. | Opción recomendada para este proyecto. |
| **Render** | **Sí** el backend; su base de datos gratis es PostgreSQL (MySQL es de pago o externo). | Alternativa válida si consigues un MySQL aparte. |

Conclusión: el backend va a **Railway** (o Render). Netlify solo tendría sentido para poner el frontend en un dominio propio, y es un paso extra opcional.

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

## Paso 2 — Desplegar en Railway (recomendado)

1. Entra a <https://railway.app> con tu cuenta de GitHub.
2. **New Project → Deploy from GitHub repo →** elige `portalink-backend`.
   Railway detecta el `Dockerfile` y construye la imagen.
3. En el mismo proyecto: **New → Database → Add MySQL**.
4. Abre el servicio del backend → pestaña **Variables** y define:

   | Variable | Valor |
   |---|---|
   | `DATABASE_URL` | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
   | `DB_USER` | `${{MySQL.MYSQLUSER}}` |
   | `DB_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |
   | `JWT_SECRET` | una cadena larga tuya, mínimo 32 caracteres |
   | `PSICOLOGO_PASSWORD` | la contraseña del psicólogo para la demo |
   | `PORTALINK_CORS_ORIGINS` | `*` (o la URL de Netlify si haces el Paso 3) |

   > La sintaxis `${{MySQL.XXX}}` la rellena Railway con los datos de la base que creaste.
5. **Settings → Networking → Generate Domain**. Esa es tu URL pública:
   `https://portalink-backend-production.up.railway.app`
6. Abre esa URL con `/index.html` al final. Listo.

### En Render (alternativa)

1. <https://render.com> → **New → Web Service** → conecta el repo → *Environment: Docker*.
2. Consigue un MySQL aparte (por ejemplo el plan gratuito de <https://aiven.io> o el de Railway) y usa sus datos en `DATABASE_URL`, `DB_USER`, `DB_PASSWORD`.
3. Añade las mismas variables `JWT_SECRET`, `PSICOLOGO_PASSWORD`, etc.
4. Render te da una URL `https://portalink-backend.onrender.com` (el plan gratis se "duerme" tras 15 min sin uso; el primer acceso luego tarda ~30 s).

---

## Paso 3 (opcional) — Frontend en Netlify con dominio propio

Solo si quieres que la URL que la gente visita sea `*.netlify.app`.

1. En este repo, crea `netlify.toml` en la raíz:

```toml
[build]
  publish = "src/main/resources/static"

[[redirects]]
  from = "/api/*"
  to = "https://TU-BACKEND.up.railway.app/api/:splat"
  status = 200
  force = true
```

2. <https://netlify.com> → **Add new site → Import from Git** → elige el repo.
   Netlify publica la carpeta `static/` y reenvía `/api/*` a tu backend de Railway.
3. En las variables del backend, pon `PORTALINK_CORS_ORIGINS=https://TU-SITIO.netlify.app`.

Cada `git push` actualiza **las dos partes**.

---

## Checklist de seguridad antes de que sea público

- [ ] `JWT_SECRET` definido como variable (no el valor por defecto del repo).
- [ ] `DB_PASSWORD` real solo en variables de entorno, nunca en el código.
- [ ] `PSICOLOGO_PASSWORD` cambiado respecto al de ejemplo.
- [ ] `PORTALINK_CORS_ORIGINS` con la URL real del frontend (no `*`) si el frontend está en otro dominio.
- [ ] **No cargar datos reales de estudiantes.** Usar solo datos de demostración.
- [ ] (Más adelante) revisar HTTPS forzado y una política de contraseñas.
