# 02 · Arquitectura 4+1

**Estilo:** aplicación web en tres capas (presentación, aplicación/dominio, persistencia) con API REST stateless y SPA desacoplada.
**Principio rector:** el flujo de la orden es el corazón del sistema; todo lo demás (inventario, pagos, agenda, reportes) gira alrededor de una máquina de estados auditable.

---

## 1. Vista de escenarios

Los escenarios validan que la arquitectura soporta los requisitos. Se eligen los cuatro recorridos con mayor riesgo.

### E-01 · Cliente solicita servicio

```mermaid
sequenceDiagram
  actor C as Cliente
  participant W as SPA Vue
  participant A as API Spring
  participant S as OrdenService
  participant D as PostgreSQL

  C->>W: Registra equipo (tipo, marca, modelo, serie)
  W->>A: POST /equipos (JWT CLIENTE)
  A->>D: INSERT equipo
  C->>W: Nueva solicitud (falla, prioridad, fecha)
  W->>A: POST /ordenes
  A->>S: crear(request)
  S->>S: valida propiedad del equipo
  S->>S: genera código OT-AAAA-NNNN
  S->>D: INSERT orden + historial RECIBIDO
  A-->>W: 201 OrdenDto
  W-->>C: Etiqueta de orden con estado "Recibido"
```

**Calidad involucrada:** usabilidad (≤ 4 pantallas), seguridad (solo el dueño), integridad (código único).

### E-02 · Técnico diagnostica, cotiza y repara

```mermaid
sequenceDiagram
  actor T as Técnico
  participant A as API
  participant S as OrdenService
  participant R as RepuestoRepository
  participant D as PostgreSQL

  T->>A: PUT /ordenes/{id}/diagnostico
  A->>S: guardarDiagnostico
  S->>D: UPDATE diagnostico, mano_obra
  T->>A: POST /ordenes/{id}/repuestos
  A->>S: agregarDetalle
  S->>R: findByIdForUpdate (lock)
  S->>S: valida stock
  S->>D: UPDATE stock, INSERT detalle, UPDATE total
  T->>A: POST /transiciones {ESPERANDO_APROBACION}
  S->>S: exige diagnóstico y total > 0
  S->>D: UPDATE estado + historial
```

**Calidad involucrada:** integridad de inventario (transacción + lock), trazabilidad, consistencia monetaria.

### E-03 · Administración cobra y entrega

```mermaid
sequenceDiagram
  actor A as Administración
  participant API as API
  participant S as OrdenService
  participant D as PostgreSQL

  A->>API: POST /ordenes/{id}/pagos {monto, metodo}
  API->>S: registrarPago
  S->>S: valida total > 0 y monto <= saldo
  S->>D: INSERT pago
  A->>API: POST /transiciones {ENTREGADO}
  API->>S: transicionar
  S->>S: exige saldo == 0
  S->>D: UPDATE estado, fecha_entrega + historial
  Note over S: garantia_hasta = entrega + 90 días
```

**Calidad involucrada:** seguridad (solo ADMIN), consistencia (no entregar con deuda), garantía calculada.

### E-04 · Arranque en frío en la nube

```mermaid
sequenceDiagram
  actor U as Usuario
  participant V as Vercel CDN
  participant R as Render
  participant N as Neon

  U->>V: GET /
  V-->>U: index.html + assets cacheados
  U->>R: POST /api/v1/auth/login
  R->>N: conexión JDBC (TLS)
  N-->>R: pool listo
  R->>R: Flyway valida esquema
  R-->>U: JWT + perfil
```

**Calidad involucrada:** disponibilidad (cold start tolerado), portabilidad (todo por variables), recuperación (Flyway).

---

## 2. Vista lógica

### 2.1 Capas y responsabilidades

| Capa | Paquete | Responsabilidad | No debe |
| --- | --- | --- | --- |
| Presentación | `web` | Exponer REST, validar entrada (`@Valid`), mapear a DTO | Contener reglas de negocio |
| Aplicación | `service` | Orquestar casos de uso, transacciones, permisos finos | Conocer detalles HTTP |
| Dominio | `domain` | Entidades, enums, máquina de estados, invariantes simples | Depender de Spring Web |
| Persistencia | `repository` | Consultas Spring Data, locks, especificaciones | Decidir reglas de negocio |
| Infraestructura | `security`, `config`, `seed` | JWT, CORS, BCrypt, datos demo | Mezclarse con controladores |
| Contratos | `web.dto`, `web.mapper` | Forma pública de los datos | Exponer entidades JPA |

### 2.2 Componentes

```mermaid
flowchart TB
  subgraph Frontend [SPA Vue 3]
    V[Views] --> ST[Stores Pinia]
    ST --> API[api/*.ts]
    V --> CP[Components]
    RT[Router + guards] --> V
  end

  subgraph Backend [Spring Boot]
    CT[Controllers] --> SV[Services]
    SV --> RP[Repositories]
    SV --> DOM[Domain / State machine]
    SEC[JWT Filter + SecurityConfig] --> CT
    MAP[DtoMapper] --- CT
    EX[GlobalExceptionHandler] --- CT
  end

  API -->|HTTPS JSON| SEC
  RP --> DB[(PostgreSQL)]
```

### 2.3 Modelo de dominio (resumen)

```mermaid
classDiagram
  class Usuario {
    Long id
    String nombre
    String email
    String passwordHash
    Rol rol
    boolean activo
  }
  class Equipo {
    String modelo
    String numeroSerie
    boolean activo
  }
  class OrdenServicio {
    String codigo
    EstadoOrden estado
    Prioridad prioridad
    BigDecimal manoObra
    BigDecimal total
    int garantiaDias
  }
  class DetalleRepuesto {
    int cantidad
    BigDecimal precioUnitario
    BigDecimal subtotal
  }
  class Repuesto {
    String sku
    int stock
    int stockMinimo
    BigDecimal precio
  }
  class Pago {
    BigDecimal monto
    MetodoPago metodo
  }
  class HistorialEstado {
    EstadoOrden estadoAnterior
    EstadoOrden estadoNuevo
    String comentario
  }
  class Calificacion {
    int puntuacion
    String comentario
  }
  class Cita {
    LocalDateTime fechaHora
    TipoCita tipo
  }
  class TipoEquipo
  class Marca

  Usuario "1" --> "*" Equipo : posee
  Usuario "1" --> "*" OrdenServicio : solicita
  Usuario "1" --> "*" OrdenServicio : atiende
  Equipo "1" --> "*" OrdenServicio : recibe
  TipoEquipo "1" --> "*" Equipo
  Marca "1" --> "*" Equipo
  OrdenServicio "1" --> "*" DetalleRepuesto
  Repuesto "1" --> "*" DetalleRepuesto
  OrdenServicio "1" --> "*" Pago
  OrdenServicio "1" --> "*" HistorialEstado
  OrdenServicio "1" --> "0..1" Calificacion
  OrdenServicio "1" --> "*" Cita
```

### 2.4 Decisiones de diseño

| Decisión | Alternativa descartada | Motivo |
| --- | --- | --- |
| DTOs + mapper manual | Exponer entidades | Evita ciclos de serialización y filtración de datos; permite adaptar el contrato sin tocar el dominio |
| Máquina de estados en el enum | `if` dispersos en controladores | Una sola fuente de verdad, testeable, fácil de auditar |
| JWT stateless + refresh en BD | Sesión en servidor | Escala horizontal sin sticky sessions; el refresh puede revocarse |
| Bloqueo pesimista del repuesto | Actualización optimista con reintentos | El stock es un recurso crítico y las operaciones son cortas |
| Flyway | `ddl-auto: update` | Esquema reproducible y versionado; producción con `validate` |
| Baja lógica | Borrado físico | Se conserva la trazabilidad histórica |
| SPA separada | Thymeleaf | Mejor experiencia, despliegue independiente y CDN |

---

## 3. Vista de procesos

### 3.1 Ciclo de una petición

```mermaid
flowchart LR
  R[HTTP] --> CORS[CORS]
  CORS --> JWT[JwtAuthenticationFilter]
  JWT -->|sin token| E401[401 ProblemDetail]
  JWT -->|token válido| SEC[Authorization / @PreAuthorize]
  SEC -->|sin permiso| E403[403 ProblemDetail]
  SEC --> C[Controller @Valid]
  C --> S[Service @Transactional]
  S --> REPO[Repository]
  REPO --> DB[(PostgreSQL)]
  S --> M[DtoMapper]
  M --> R2[JSON 2xx]
  C -->|excepción| H[GlobalExceptionHandler]
  H --> R2
```

### 3.2 Máquina de estados de la orden

```mermaid
stateDiagram-v2
  [*] --> RECIBIDO
  RECIBIDO --> DIAGNOSTICO : técnico/admin
  RECIBIDO --> CANCELADO : cliente/admin
  DIAGNOSTICO --> ESPERANDO_APROBACION : técnico/admin
  DIAGNOSTICO --> CANCELADO : cliente/admin
  ESPERANDO_APROBACION --> APROBADO : cliente/admin
  ESPERANDO_APROBACION --> RECHAZADO : cliente/admin
  ESPERANDO_APROBACION --> CANCELADO : cliente/admin
  APROBADO --> EN_REPARACION : técnico/admin
  APROBADO --> CANCELADO : cliente/admin
  EN_REPARACION --> LISTO : técnico/admin
  EN_REPARACION --> CANCELADO : cliente/admin
  LISTO --> ENTREGADO : admin (saldo 0)
  ENTREGADO --> CERRADO : admin o calificación del cliente
  RECHAZADO --> [*]
  CANCELADO --> [*]
  CERRADO --> [*]
```

Reglas de autorización por transición:

| Destino | Quién puede |
| --- | --- |
| `APROBADO`, `RECHAZADO` | Cliente dueño o administración |
| `ENTREGADO`, `CERRADO` | Solo administración |
| `CANCELADO` | Cliente dueño o administración |
| Resto (`DIAGNOSTICO`, `ESPERANDO_APROBACION`, `EN_REPARACION`, `LISTO`) | Técnico asignado o administración |

### 3.3 Transacciones y concurrencia

| Operación | Transacción | Concurrencia |
| --- | --- | --- |
| Crear orden | Inserta orden + primer historial | Código único con reintento (25 intentos) |
| Agregar repuesto | Lee repuesto con `FOR UPDATE`, valida stock, descuenta, recalcula total, inserta detalle | Lock pesimista evita sobreventa |
| Quitar repuesto | Devuelve stock, elimina detalle, recalcula | Mismo lock |
| Registrar pago | Valida saldo y total, inserta pago | Saldo derivado de la colección de pagos |
| Transición | Valida estado y permisos, actualiza, inserta historial | `@Transactional`; conflicto → 409 |
| Calificar | Inserta calificación y cierra si estaba `ENTREGADO` | Única por orden (`unique`) |

### 3.4 Sesión y tokens

```mermaid
sequenceDiagram
  participant W as SPA
  participant A as API
  participant D as PostgreSQL

  W->>A: POST /auth/login
  A->>D: verifica BCrypt
  A->>D: guarda hash del refresh (7 días)
  A-->>W: access (30 min) + refresh
  W->>A: GET /ordenes (Bearer access)
  A-->>W: 401 si expiró
  W->>A: POST /auth/refresh
  A->>D: valida refresh, lo rota
  A-->>W: nuevo par de tokens
  W->>A: reintenta la petición original
```

El frontend centraliza el reintento en un interceptor de Axios con una sola promesa de refresh compartida (evita tormentas de refresh).

---

## 4. Vista de desarrollo

### 4.1 Organización del repositorio

```
proyecto_2_50/
├── backend/     Módulo Maven único (api)
├── frontend/    Paquete npm único (web)
├── docs/        Documentación de arquitectura y operación
├── .github/     CI
├── docker-compose.yml
└── render.yaml
```

Se eligió un **monorepo** para que backend, frontend y documentación evolucionen en el mismo commit y el despliegue sea reproducible desde un solo repositorio.

### 4.2 Build y calidad

| Etapa | Comando | Resultado |
| --- | --- | --- |
| Pruebas backend | `cd backend && mvn test` | 7 pruebas, H2 en memoria |
| Pruebas frontend | `cd frontend && npm test` | 7 pruebas, Vitest |
| Humo E2E | `./scripts/smoke-test.sh` | 22 controles contra una API viva |
| Empaquetado | `mvn -DskipTests package` | `target/taller220-api-1.0.0.jar` |
| Tipos frontend | `cd frontend && npm run typecheck` | `vue-tsc` sin errores |
| Build frontend | `npm run build` | `dist/` estático |
| CI | GitHub Actions | Ambos jobs en cada push/PR |

Convenciones:

- Java: paquetes por responsabilidad, `record` para DTOs, `BigDecimal` para dinero, fechas `LocalDateTime`/`LocalDate`.
- TypeScript: `strict`, alias `@/`, stores con Composition API, componentes con `<script setup>`.
- API: sustantivos en plural, verbos HTTP estándar, errores `application/problem+json`.
- Git: commits descriptivos en español; ramas cortas por funcionalidad.

### 4.3 Estrategia de pruebas

| Nivel | Herramienta | Qué cubre |
| --- | --- | --- |
| Unidad | JUnit 5 | Máquina de estados |
| Integración | `@SpringBootTest` + MockMvc + H2 | Auth 401, permisos 403, flujo completo, stock, pagos, validaciones |
| Manual guiada | Navegador | Recorridos por rol descritos en el manual |

---

## 5. Vista física

### 5.1 Producción (planes gratuitos)

```mermaid
flowchart TB
  subgraph Usuario
    B[Navegador]
  end
  subgraph Vercel
    CDN[CDN + SPA estática]
  end
  subgraph Render
    API[Contenedor Docker<br/>Spring Boot 8080]
  end
  subgraph Neon
    PG[(PostgreSQL 16<br/>pooler TLS)]
  end

  B -->|HTTPS| CDN
  CDN -->|assets| B
  B -->|HTTPS /api/v1| API
  API -->|JDBC TLS 5432| PG
```

| Nodo | Especificación gratuita | Función |
| --- | --- | --- |
| Vercel Hobby | CDN global, builds ilimitados | Sirve la SPA y cachea assets |
| Render Free | 512 MB RAM, 0.1 CPU, suspensión por inactividad | Ejecuta la API en Docker |
| Neon Free | 0.5 GB, suspensión por inactividad | PostgreSQL administrado con backups |
| GitHub | Repositorio + Actions | Código, CI y origen de despliegues |

### 5.2 Local con Docker Compose

```mermaid
flowchart LR
  U[Navegador :8088] --> FE[nginx + SPA]
  FE -->|/api/ proxy| BE[Spring Boot :8080]
  BE --> DB[(PostgreSQL :5432<br/>host :5434)]
  DEV[Vite :5173] -.->|/api/v1| BE
```

| Servicio | Imagen | Puerto host |
| --- | --- | --- |
| `frontend` | `nginx:1.27-alpine` + build Vite | 8088 |
| `backend` | `eclipse-temurin:17-jre-alpine` | 8080 |
| `db` | `postgres:16-alpine` | 5434 |

### 5.3 Flujo de red y seguridad

- Todo el tráfico público usa HTTPS (Vercel y Render lo proveen).
- La base solo acepta conexiones desde Render mediante credenciales y TLS (`sslmode=require` en la URL de Neon).
- CORS limita los orígenes al dominio de Vercel y a `localhost` en desarrollo.
- Los secretos (`JWT_SECRET`, credenciales de base) viven en variables de entorno, nunca en el repositorio.
- El contenedor del backend corre como usuario sin privilegios.

---

## 6. Atributos de calidad en la arquitectura

| Atributo | Táctica | Módulo |
| --- | --- | --- |
| Seguridad | JWT firmado, BCrypt, autorización por rol y por propiedad, CORS, errores genéricos | `security`, `service` |
| Rendimiento | Paginación, índices, consultas específicas, lazy loading controlado, SPA con code splitting | `repository`, `web`, `router` |
| Disponibilidad | Health check, Flyway idempotente, base administrada, reinicio automático | `config`, infraestructura |
| Mantenibilidad | Capas, DTOs, máquina de estados única, migraciones, CI | todo |
| Portabilidad | Variables de entorno, Docker, sin estado local | `config`, Docker |
| Escalabilidad | API stateless, pool configurable, CDN, paginación | `security`, infraestructura |
| Testeabilidad | H2, MockMvc, perfil de pruebas, CI | `src/test` |
| Usabilidad | Sistema visual propio, estados legibles, flujo guiado, mensajes en español | `frontend` |
