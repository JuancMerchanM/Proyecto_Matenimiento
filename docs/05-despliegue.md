# 05 · Despliegue y operación

**Objetivo:** publicar Taller 220 completo en servicios gratuitos, con base de datos administrada y despliegue reproducible desde GitHub.

```
GitHub ──► Render (Docker, Spring Boot) ──► Neon (PostgreSQL 16)
   │
   └────► Vercel (Vite + Vue, SPA estática)
```

| Componente | Servicio | Plan | Región sugerida |
| --- | --- | --- | --- |
| Código y CI | GitHub | Free | — |
| API | Render | Free (Docker) | Oregon (US West) |
| Base de datos | Neon | Free | AWS us-west-2 (misma región que Render) |
| SPA | Vercel | Hobby | Global CDN |

> Mantén **Render y Neon en la misma región** para reducir latencia. Si usas otra región, cámbiala en ambos servicios.

---

## 1. Antes de empezar

Necesitas:

- Cuenta de GitHub con el repositorio subido.
- Cuentas gratuitas de [Neon](https://neon.tech), [Render](https://render.com) y [Vercel](https://vercel.com) (puedes entrar con GitHub).
- El proyecto compilando en local (`mvn test` y `npm run build`).

Genera un secreto para los JWT:

```bash
openssl rand -base64 48
```

Guárdalo: será `JWT_SECRET` en Render. No lo subas al repositorio.

---

## 2. Base de datos en Neon

1. En Neon, **New Project**.
   - Nombre: `taller220`
   - PostgreSQL: 16
   - Región: la más cercana a Render (por ejemplo `AWS us-west-2`).
2. En la consola del proyecto, pulsa **Connect** (arriba a la derecha). Se abre el modal **Connect to your branch**.
   - Elige la rama `main`, el compute activo, la base `neondb` y el rol propietario.
   - Verás el interruptor **Connection pooling**. **Desactívalo** para obtener la cadena **directa**.
   - Copia la cadena completa. En la cadena directa el host **no** lleva `-pooler`.
3. Convierte la cadena al formato JDBC que espera Spring:

```text
# Neon entrega algo así (conexión directa):
postgresql://usuario:clave@ep-xxx.us-west-2.aws.neon.tech/neondb?sslmode=require&channel_binding=require

# Render necesita:
DB_URL=jdbc:postgresql://ep-xxx.us-west-2.aws.neon.tech/neondb?sslmode=require&channel_binding=require
DB_USER=usuario
DB_PASSWORD=clave
```

> **¿Por qué directa y no pooled?** Flyway ejecuta las migraciones al arrancar y usa bloqueos de sesión, que Neon recomienda no ejecutar a través del pooler en modo transacción. Con `DB_POOL_SIZE=3` y el plan gratuito, la conexión directa es suficiente. Si más adelante usas la cadena pooled para la aplicación, ejecuta las migraciones con una conexión directa aparte.

Notas:

- Si ves el host con **`-pooler`**, el interruptor **Connection pooling** está activo: apágalo para copiar la cadena directa.
- Si tu cadena incluye `channel_binding=require`, consérvalo.
- No uses `jdbc:postgresql://.../neondb?sslmode=require` sin usuario/clave: Render los pasa por variables separadas.
- Flyway crea el esquema en el primer arranque; no ejecutes SQL a mano.

**Verificación:** en el SQL Editor de Neon, tras el primer despliegue, `SELECT count(*) FROM usuario;` debe devolver 5 (seed) o 0 si `SEED_ENABLED=false`.

---

## 3. Backend en Render

### 3.1 Opción A — Blueprint (recomendada)

El repositorio incluye `render.yaml`.

1. Render → **New → Blueprint**.
2. Conecta GitHub y elige el repositorio.
3. Render detecta `render.yaml` y muestra el servicio `taller220-api`.
4. Completa las variables marcadas con `sync: false`:

| Variable | Valor |
| --- | --- |
| `DB_URL` | `jdbc:postgresql://ep-xxx.<region>.aws.neon.tech/neondb?sslmode=require&channel_binding=require` (host sin `-pooler`) |
| `DB_USER` | usuario de Neon |
| `DB_PASSWORD` | clave de Neon |
| `CORS_ORIGINS` | `https://<proyecto>.vercel.app` (se actualiza al final) |

5. **Apply**. El primer build tarda 5–10 minutos (descarga Maven y compila).

### 3.2 Opción B — servicio manual

1. **New → Web Service** → conecta el repositorio.
2. Configuración:
   - **Language:** Docker
   - **Root Directory:** `backend`
   - **Dockerfile Path:** `backend/Dockerfile`
   - **Instance Type:** Free
   - **Health Check Path:** `/actuator/health`
3. Variables de entorno:

| Variable | Obligatoria | Ejemplo / valor |
| --- | --- | --- |
| `DB_URL` | sí | `jdbc:postgresql://...neon.tech/neondb?sslmode=require` |
| `DB_USER` | sí | `neondb_owner` |
| `DB_PASSWORD` | sí | clave de Neon |
| `JWT_SECRET` | sí | salida de `openssl rand -base64 48` |
| `CORS_ORIGINS` | sí | `https://taller220.vercel.app` |
| `JWT_ACCESS_MINUTES` | no | `30` |
| `JWT_REFRESH_DAYS` | no | `7` |
| `SEED_ENABLED` | no | `true` (demo) / `false` (producción real) |
| `DEMO_PASSWORD` | no | `Demo1234!` |
| `DB_POOL_SIZE` | no | `3` |

4. Deploy y espera a que el health check pase a **Live**.

**Verificación:**

```bash
curl -s https://<servicio>.onrender.com/actuator/health
# {"status":"UP"}

curl -s -o /dev/null -w "%{http_code}\n" https://<servicio>.onrender.com/api/v1/ordenes
# 401

curl -s -X POST https://<servicio>.onrender.com/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"admin@taller220.ec","password":"Demo1234!"}' | jq '.usuario.rol'
# "ADMIN"
```

> **Cold start:** el plan free suspende el servicio tras ~15 minutos sin tráfico. La primera petición puede tardar 30–60 s; el frontend muestra un aviso de carga. Es esperado.

---

## 4. Frontend en Vercel

1. Vercel → **Add New → Project** → importa el repositorio.
2. Configuración:
   - **Framework Preset:** Vite
   - **Root Directory:** `frontend`
   - **Build Command:** `npm run build`
   - **Output Directory:** `dist`
   - **Install Command:** `npm ci`
3. Variable de entorno (Production, Preview y Development):

```text
VITE_API_BASE_URL=https://<servicio>.onrender.com/api/v1
```

4. **Deploy**. `frontend/vercel.json` ya define el rewrite de SPA (`/* → /index.html`), necesario para que `/app/ordenes/12` funcione al recargar.
5. Copia el dominio final, por ejemplo `https://taller220.vercel.app`.

**Verificación:** abre la URL, entra con `cliente@taller220.ec` / `Demo1234!` y comprueba que el panel carga datos. Si la consola muestra errores de CORS, continúa con el paso 5.

---

## 5. Cerrar el círculo de CORS

1. En Render → servicio `taller220-api` → **Environment**.
2. Actualiza:

```text
CORS_ORIGINS=https://taller220.vercel.app
```

3. Guarda; Render redepliega solo. Si agregas un dominio propio o un preview de Vercel, sepáralos por coma **sin espacios**:

```text
CORS_ORIGINS=https://taller220.vercel.app,https://taller220-git-main-usuario.vercel.app
```

4. Recarga el frontend y verifica en DevTools → Network que las respuestas incluyen `access-control-allow-origin`.

> El frontend **no** usa proxy en producción: llama directo a Render con la URL absoluta de `VITE_API_BASE_URL`.

---

## 6. Entorno local

### 6.1 Docker Compose

```bash
cp .env.example .env
docker compose up --build
```

| Servicio | URL / puerto |
| --- | --- |
| SPA + nginx | <http://localhost:8088> |
| API | <http://localhost:8080> |
| Swagger | <http://localhost:8080/swagger-ui.html> |
| PostgreSQL | `localhost:5434` · `taller220` / `taller220` |

nginx reenvía `/api/` a `http://backend:8080`, por eso el build usa `VITE_API_BASE_URL=/api/v1`.

Comandos:

```bash
docker compose logs -f backend     # logs de la API
docker compose down                # detener conservando datos
docker compose down -v             # detener y borrar la base local
```

### 6.2 Sin Docker

```bash
# Backend
cd backend
DB_URL=jdbc:postgresql://localhost:5432/taller220 \
DB_USER=taller220 DB_PASSWORD=taller220 \
mvn spring-boot:run

# Frontend
cd frontend
cp .env.example .env.local
npm install
npm run dev
```

Si usas una instancia PostgreSQL local en otro puerto, ajusta `DB_URL`.

### 6.3 Solo pruebas

```bash
cd backend && mvn test        # H2 en memoria, no requiere PostgreSQL
cd frontend && npm run typecheck && npm run build
```

---

## 7. Runbook

### 7.1 Verificar el estado del servicio

```bash
curl -s https://<servicio>.onrender.com/actuator/health | jq
curl -s https://<servicio>.onrender.com/actuator/info | jq
```

### 7.2 Ver logs

- Render → servicio → **Logs** (streaming en vivo).
- Busca `Started Taller220Application`, `Successfully applied` (Flyway) y errores `ERROR`.

### 7.3 Redeploy manual

Render → **Manual Deploy → Deploy latest commit**. Si cambiaste variables, usa **Save and deploy**.

### 7.4 Rotar el secreto JWT

1. Genera uno nuevo con `openssl rand -base64 48`.
2. Actualiza `JWT_SECRET` en Render y redespliega.
3. Todos los usuarios deberán iniciar sesión de nuevo (los refresh tokens quedan inválidos porque el hash no cambia, pero el access anterior ya no verifica).

### 7.5 Reiniciar la base de datos de demo

```sql
-- En Neon SQL Editor
TRUNCATE TABLE calificacion, cita, historial_estado, pago, detalle_repuesto,
               orden_servicio, equipo, refresh_token, repuesto, marca,
               tipo_equipo, usuario RESTART IDENTITY CASCADE;
```

Luego reinicia el servicio en Render con `SEED_ENABLED=true` para volver a cargar los datos demo.

> **Nunca** ejecutes `DROP SCHEMA` en producción: Flyway no volverá a aplicar `V1` si `flyway_schema_history` existe.

### 7.6 Respaldar y restaurar

- Neon free incluye historial de ramas y restauración a un punto en el tiempo (ventana corta). Para un respaldo manual:

```bash
pg_dump "postgresql://usuario:clave@host/neondb?sslmode=require" \
  --no-owner --no-privileges -Fc -f taller220.dump
pg_restore --clean --no-owner --no-privileges -d "$DATABASE_URL" taller220.dump
```

- Guarda el `.dump` fuera del repositorio.

### 7.7 Actualizar el esquema

1. Crea `backend/src/main/resources/db/migration/V2__descripcion.sql`.
2. Nunca edites `V1` ya aplicada.
3. Prueba en local con una base limpia y luego despliega; Flyway aplica solo las nuevas.
4. Si un script falla, Flyway deja la migración marcada como fallida: corrige el SQL en una migración nueva o repara con `flyway repair` (no a mano en producción).

---

## 8. Diagnóstico de problemas

| Síntoma | Causa probable | Solución |
| --- | --- | --- |
| Render falla con `Connection refused` o timeout a la base | `DB_URL` mal formada o falta `sslmode=require` | Usa el host `-pooler` y la URL JDBC completa; verifica usuario/clave |
| `password authentication failed` | Credenciales de Neon desactualizadas | Recopia la cadena en Neon → Connect |
| `Schema-validation: missing table` | Flyway deshabilitado o migración no aplicada | Revisa logs de Flyway; no uses `ddl-auto=update` |
| Flyway falla o se queda bloqueado con Neon | `DB_URL` usa el host `-pooler` (PgBouncer en modo transacción) | Usa la cadena directa (sin `-pooler`) para `DB_URL`; el pooler no es apto para migraciones |
| Frontend muestra “No se pudo conectar” | `VITE_API_BASE_URL` incorrecta o backend dormido | Verifica la URL, espera el cold start y revisa CORS |
| Error CORS en consola | `CORS_ORIGINS` no incluye el dominio exacto | Agrega el dominio sin `/` final y redespliega |
| 401 inmediato tras login | Reloj del servidor desfasado o `JWT_SECRET` cambió | Redespliega y vuelve a iniciar sesión |
| 403 en el panel del técnico | La orden no está asignada a ese técnico | Asígnala desde administración |
| El build de Vercel falla en `vue-tsc` | Error de tipos | Ejecuta `npm run typecheck` en local y corrige |
| Render duerme y el primer login tarda | Plan free | Esperado; opcional: monitoreo externo periódico |
| Neon suspende la base | Plan free por inactividad | Primer acceso despierta la base en segundos |

---

## 9. Límites de los planes gratuitos

| Servicio | Límite | Impacto |
| --- | --- | --- |
| Render Free | 512 MB RAM, 0.1 CPU, suspensión por inactividad, 750 h/mes | Suficiente para demo; cold start de 30–60 s |
| Neon Free | 0.5 GB de almacenamiento, 1 proyecto, suspensión por inactividad | Datos de demo entran de sobra; despierta en segundos |
| Vercel Hobby | 100 GB de banda/mes, uso no comercial | Suficiente para la entrega académica |
| GitHub Actions | 2 000 min/mes en repos públicos | El CI usa ~3 min por ejecución |

---

## 10. Lista de verificación del despliegue

- [ ] `mvn test` pasa en local (7 pruebas).
- [ ] `npm run typecheck` y `npm run build` pasan.
- [ ] Neon creado y cadena JDBC copiada.
- [ ] Render en estado **Live** y `/actuator/health` responde `UP`.
- [ ] `SEED_ENABLED=true` y login de administración funciona.
- [ ] Vercel desplegado con `VITE_API_BASE_URL` apuntando a Render.
- [ ] `CORS_ORIGINS` incluye el dominio de Vercel.
- [ ] Recarga directa de `/app/ordenes` no da 404 (rewrite de SPA).
- [ ] Flujo completo probado en la nube: crear orden → asignar → diagnosticar → aprobar → pagar → entregar → calificar.
- [ ] `JWT_SECRET` distinto al de desarrollo y guardado en un gestor de secretos.
- [ ] `DEMO_PASSWORD` cambiada si el sitio es público más allá de la demo.
