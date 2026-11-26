# Taller 220

Sistema de gestión para un taller de electrodomésticos y electrónica: los clientes registran sus equipos y solicitan servicio; los técnicos documentan el diagnóstico, la cotización y la reparación; la administración asigna trabajo, controla inventario, registra pagos y consulta reportes.

> **Identidad visual:** “Manual de servicio 1974”. Etiquetas de orden perforadas, tipografía editorial (Fraunces + Archivo), paleta aguacate / mostaza / cobalto y textura de papel. No es un dashboard genérico: cada orden se presenta como la etiqueta física que se cuelga del equipo.

![Portada de Taller 220](docs/capturas/01-portada.png)

---

## 1. Stack

| Capa | Tecnología |
| --- | --- |
| Backend | Spring Boot 3.5 · Java 17 · Spring Web · Spring Data JPA · Spring Security |
| Base de datos | PostgreSQL 16 (Neon en la nube) · Flyway para migraciones |
| Autenticación | JWT de acceso (30 min) + refresh rotativo (7 días) · BCrypt · roles `ADMIN`, `TECNICO`, `CLIENTE` |
| Frontend | Vue 3 · TypeScript · Vite · Pinia · Vue Router |
| Pruebas | JUnit 5 · MockMvc · AssertJ · H2 en memoria |
| Despliegue | Render (API en Docker) · Vercel (SPA) · Neon (PostgreSQL) |
| Local | Docker Compose (db + api + web) |

---

## 2. Arranque rápido en local

### Opción A — Docker Compose (recomendada)

```bash
cp .env.example .env          # opcional: cambia JWT_SECRET
docker compose up --build
```

- Web: <http://localhost:8088>
- API: <http://localhost:8080>
- Swagger: <http://localhost:8080/swagger-ui.html>
- PostgreSQL: `localhost:5434` (usuario/clave `taller220`)

La primera vez se cargan datos de demostración (usuarios, equipos, repuestos y 4 órdenes en distintos estados).

### Opción B — desarrollo sin Docker

Requisitos: Java 17, Maven 3.9+, Node 20.19+/22.12+, PostgreSQL 16.

```bash
# 1. Base de datos
createdb taller220   # o usa una instancia existente

# 2. Backend
cd backend
DB_URL=jdbc:postgresql://localhost:5432/taller220 \
DB_USER=taller220 DB_PASSWORD=taller220 \
mvn spring-boot:run

# 3. Frontend (otra terminal)
cd frontend
npm install
npm run dev
```

Frontend en <http://localhost:5173>, API en <http://localhost:8080>.

### Opción C — probar sin PostgreSQL

```bash
cd backend
mvn test        # usa H2 en memoria, no requiere base de datos
```

```bash
cd frontend
npm test        # Vitest + Vue Test Utils
```

Con la API en marcha (local o en la nube) puedes ejecutar la prueba de humo completa:

```bash
./scripts/smoke-test.sh
API=https://<servicio>.onrender.com/api/v1 ./scripts/smoke-test.sh
```

---

## 3. Cuentas de demostración

Contraseña para todas: **`Demo1234!`**

| Rol | Correo | Uso |
| --- | --- | --- |
| Administración | `admin@taller220.ec` | Asigna técnicos, registra pagos, entrega, gestiona catálogo y usuarios |
| Técnico | `tecnico@taller220.ec` | Diagnóstico, repuestos y avance de sus órdenes |
| Técnico | `lucia@taller220.ec` | Segunda mesa técnica |
| Cliente | `cliente@taller220.ec` | Equipos, solicitudes, aprobación de cotización y calificación |
| Cliente | `marco@taller220.ec` | Segundo cliente con una orden esperando aprobación |

Los datos se cargan solo si la tabla `usuario` está vacía. Se controlan con `SEED_ENABLED` y `DEMO_PASSWORD`.

---

## 4. Flujo principal

1. El **cliente** registra un equipo (tipo, marca, modelo, serie) y crea una solicitud de servicio.
2. La **administración** asigna un técnico y una fecha promesa.
3. El **técnico** registra diagnóstico y mano de obra, agrega repuestos (descuenta stock) y envía la cotización.
4. El **cliente** aprueba o rechaza la cotización. Nada se repara sin aprobación.
5. El técnico repara y marca la orden como lista.
6. La **administración** registra el pago y entrega el equipo. La garantía (90 días) se calcula desde la entrega.
7. El **cliente** califica el servicio; la orden se cierra automáticamente.

Estados: `RECIBIDO → DIAGNOSTICO → ESPERANDO_APROBACION → APROBADO → EN_REPARACION → LISTO → ENTREGADO → CERRADO`, con salidas `RECHAZADO` y `CANCELADO`.

---

## 5. Estructura del repositorio

```
.
├── backend/            API Spring Boot
│   ├── src/main/java/com/taller220/
│   │   ├── domain/     Entidades JPA y máquina de estados
│   │   ├── repository/ Repositorios Spring Data
│   │   ├── service/    Reglas de negocio y transacciones
│   │   ├── web/        Controladores REST y DTOs
│   │   ├── security/   JWT, filtros y configuración
│   │   └── seed/       Datos de demostración
│   ├── src/main/resources/db/migration/  Flyway
│   └── src/test/       Pruebas unitarias e integración
├── frontend/           SPA Vue 3 + TypeScript
│   └── src/
│       ├── api/        Cliente HTTP y endpoints
│       ├── components/ Etiquetas, sellos, timeline, modales
│       ├── layouts/    Público y panel
│       ├── stores/     Pinia (sesión, avisos)
│       ├── styles/     Tokens y base del sistema visual
│       └── views/      Landing, login, dashboards y gestión
├── docs/               Requisitos, arquitectura 4+1, modelo, API, despliegue y manual
├── scripts/            Prueba de humo end-to-end
├── docker-compose.yml  Entorno local completo
├── render.yaml         Blueprint del backend en Render
└── .github/workflows/  CI de pruebas y build
```

---

## 6. Documentación

| Documento | Contenido |
| --- | --- |
| [Requisitos](docs/01-requisitos.md) | 13 requisitos funcionales (60 pts) y 8 variables de calidad (40 pts) |
| [Arquitectura 4+1](docs/02-arquitectura-4+1.md) | Vistas de escenarios, lógica, proceso, desarrollo y física |
| [Modelo de datos](docs/03-modelo-datos.md) | Entidades, relaciones, restricciones e índices |
| [API REST](docs/04-api.md) | Endpoints, roles, ejemplos y errores |
| [Despliegue](docs/05-despliegue.md) | Neon + Render + Vercel paso a paso, Docker y runbook |
| [Manual de uso](docs/06-manual-uso.md) | Recorrido de la interfaz por rol y escenarios de validación |
| [Pruebas](docs/07-pruebas.md) | Estrategia, casos automatizados y matriz manual |

---

## 7. Comandos útiles

```bash
# Backend
cd backend
mvn test                 # pruebas (H2)
mvn -DskipTests package  # JAR en target/
java -jar target/taller220-api-1.0.0.jar

# Frontend
cd frontend
npm run dev
npm run typecheck
npm test
npm run build
npm run preview

# Docker
docker compose up --build
docker compose down          # conserva el volumen
docker compose down -v       # borra también la base local

# Humo end-to-end (API en ejecución)
./scripts/smoke-test.sh
```

---

## 8. Despliegue en la nube

Resumen (detalle en [docs/05-despliegue.md](docs/05-despliegue.md)):

1. **Neon** → crear proyecto PostgreSQL y copiar la cadena de conexión.
2. **Render** → *New Blueprint* con este repositorio; completar `DB_URL`, `DB_USER`, `DB_PASSWORD` y `CORS_ORIGINS`.
3. **Vercel** → importar el repositorio con *Root Directory* `frontend`; definir `VITE_API_BASE_URL=https://<api>.onrender.com/api/v1`.
4. Volver a Render y actualizar `CORS_ORIGINS` con el dominio de Vercel.

> Los planes gratuitos de Render suspenden el servicio tras un periodo de inactividad; la primera petición puede tardar ~30–60 s. Neon también suspende la base; el primer acceso puede tardar unos segundos.
