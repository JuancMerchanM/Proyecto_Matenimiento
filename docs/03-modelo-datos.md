# 03 · Modelo de datos

**Motor:** PostgreSQL 16 · **Migración:** Flyway `V1__schema.sql` · **Acceso:** Spring Data JPA

---

## 1. Diagrama entidad-relación

```mermaid
erDiagram
    USUARIO ||--o{ EQUIPO : "posee"
    USUARIO ||--o{ ORDEN_SERVICIO : "solicita (cliente)"
    USUARIO ||--o{ ORDEN_SERVICIO : "atiende (técnico)"
    USUARIO ||--o{ PAGO : "registra"
    USUARIO ||--o{ HISTORIAL_ESTADO : "ejecuta"
    USUARIO ||--o{ CITA : "agenda"
    USUARIO ||--o{ REFRESH_TOKEN : "tiene"

    TIPO_EQUIPO ||--o{ EQUIPO : "clasifica"
    MARCA ||--o{ EQUIPO : "identifica"

    EQUIPO ||--o{ ORDEN_SERVICIO : "recibe"

    ORDEN_SERVICIO ||--o{ DETALLE_REPUESTO : "incluye"
    REPUESTO ||--o{ DETALLE_REPUESTO : "se usa en"
    ORDEN_SERVICIO ||--o{ PAGO : "cobra"
    ORDEN_SERVICIO ||--o{ HISTORIAL_ESTADO : "audita"
    ORDEN_SERVICIO ||--o{ CITA : "agenda"
    ORDEN_SERVICIO ||--o| CALIFICACION : "recibe"

    USUARIO {
        bigint id PK
        varchar nombre
        varchar email UK
        varchar password_hash
        varchar telefono
        varchar rol
        boolean activo
        timestamp creado_en
        timestamp actualizado_en
    }
    TIPO_EQUIPO {
        bigint id PK
        varchar nombre UK
        varchar icono
        boolean activo
    }
    MARCA {
        bigint id PK
        varchar nombre UK
        boolean activo
    }
    EQUIPO {
        bigint id PK
        bigint cliente_id FK
        bigint tipo_equipo_id FK
        bigint marca_id FK
        varchar modelo
        varchar numero_serie
        date fecha_compra
        varchar foto_url
        varchar notas
        boolean activo
    }
    REPUESTO {
        bigint id PK
        varchar sku UK
        varchar nombre
        varchar categoria
        integer stock
        integer stock_minimo
        numeric precio
        boolean activo
        bigint version
    }
    ORDEN_SERVICIO {
        bigint id PK
        varchar codigo UK
        bigint cliente_id FK
        bigint tecnico_id FK
        bigint equipo_id FK
        varchar estado
        varchar prioridad
        varchar falla_reportada
        varchar diagnostico
        varchar observaciones
        timestamp fecha_recepcion
        date fecha_promesa
        timestamp fecha_entrega
        numeric mano_obra
        numeric total
        integer garantia_dias
        bigint version
    }
    DETALLE_REPUESTO {
        bigint id PK
        bigint orden_id FK
        bigint repuesto_id FK
        integer cantidad
        numeric precio_unitario
        numeric subtotal
    }
    PAGO {
        bigint id PK
        bigint orden_id FK
        numeric monto
        varchar metodo
        varchar referencia
        timestamp fecha
        bigint registrado_por FK
    }
    HISTORIAL_ESTADO {
        bigint id PK
        bigint orden_id FK
        varchar estado_anterior
        varchar estado_nuevo
        varchar comentario
        bigint usuario_id FK
        timestamp fecha
    }
    CALIFICACION {
        bigint id PK
        bigint orden_id FK_UK
        integer puntuacion
        varchar comentario
        timestamp fecha
    }
    CITA {
        bigint id PK
        bigint orden_id FK
        bigint tecnico_id FK
        timestamp fecha_hora
        varchar tipo
        varchar notas
    }
    REFRESH_TOKEN {
        bigint id PK
        bigint usuario_id FK
        varchar token_hash UK
        timestamp expira_en
        boolean revocado
    }
```

**Versión PlantUML (notación crow's foot, con cardinalidades y restricciones):**

- Código fuente: [`08-diagrama-er.puml`](08-diagrama-er.puml)
- Diagrama renderizado: [`08-diagrama-er.svg`](08-diagrama-er.svg) · [`08-diagrama-er.png`](08-diagrama-er.png)
- Regenerar: `plantuml docs/08-diagrama-er.puml`

---

## 2. Entidades y reglas

### 2.1 `usuario`

| Campo | Tipo | Restricción | Nota |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, identidad | |
| `nombre` | VARCHAR(120) | NOT NULL | |
| `email` | VARCHAR(160) | NOT NULL, UNIQUE | Se normaliza a minúsculas en login |
| `password_hash` | VARCHAR(100) | NOT NULL | BCrypt (60 caracteres) |
| `telefono` | VARCHAR(30) | NULL | |
| `rol` | VARCHAR(20) | NOT NULL | `ADMIN`, `TECNICO`, `CLIENTE` |
| `activo` | BOOLEAN | NOT NULL, default TRUE | Un usuario inactivo no autentica |
| `creado_en` / `actualizado_en` | TIMESTAMP | NOT NULL / NULL | Auditoría Spring Data (`@CreatedDate`, `@LastModifiedDate`) |

### 2.2 `equipo`

- Pertenece a un `usuario` con rol `CLIENTE`.
- `UNIQUE (cliente_id, numero_serie)`: un cliente no repite serie; dos clientes sí pueden tener la misma.
- Baja lógica con `activo = FALSE`; las órdenes históricas se conservan.

### 2.3 `orden_servicio`

| Campo | Regla |
| --- | --- |
| `codigo` | Único, formato `OT-AAAA-NNNN`, generado con reintentos |
| `cliente_id` | Obligatorio; debe ser el dueño del equipo al crear |
| `tecnico_id` | Nulo hasta la asignación; debe ser `TECNICO` activo |
| `estado` | Enum `EstadoOrden`; transiciones controladas por el dominio |
| `prioridad` | Enum `Prioridad`: `BAJA`, `MEDIA`, `ALTA`, `URGENTE` |
| `mano_obra`, `total` | `NUMERIC(12,2)`; `total = mano_obra + Σ subtotales` |
| `garantia_dias` | Default 90; `garantia_hasta` se deriva de `fecha_entrega + días` |
| `version` | Bloqueo optimista de JPA |

**Campos derivados (no persistidos):**

- `pagado = Σ pago.monto`
- `saldo = total − pagado`
- `garantiaHasta = fecha_entrega.toLocalDate() + garantia_dias` (solo si hay entrega)

### 2.4 `detalle_repuesto`

- `UNIQUE` lógico por `(orden_id, repuesto_id)`: al agregar el mismo repuesto se incrementa la cantidad.
- `precio_unitario` se congela al momento de agregar (no cambia si luego sube el precio del repuesto).
- `subtotal = cantidad × precio_unitario`.
- `CHECK (cantidad > 0)`.

### 2.5 `pago`

- `monto > 0`; la suma de pagos no puede superar el total (validado en servicio).
- `metodo`: `EFECTIVO`, `TRANSFERENCIA`, `TARJETA`.
- `registrado_por` conserva quién cobró.
- No se permiten pagos en órdenes cerradas, rechazadas o canceladas.

### 2.6 `historial_estado`

- Registro inmutable de cada cambio y de cada edición técnica (diagnóstico/repuestos) con el estado actual como anterior y nuevo.
- `usuario_id` identifica al responsable; `comentario` explica el motivo.
- Es la fuente de la línea de tiempo del frontend.

### 2.7 `calificacion`

- `UNIQUE (orden_id)`: una calificación por orden.
- `CHECK (puntuacion BETWEEN 1 AND 5)`.
- Solo el cliente dueño califica y solo tras la entrega.

### 2.8 `cita`

- Tipos: `RECEPCION`, `VISITA`, `ENTREGA`.
- Se agenda sobre órdenes no finalizadas.
- El técnico solo crea/elimina citas propias; la administración, cualquiera.

### 2.9 `refresh_token`

- Se guarda solo el **hash SHA-256** del token, nunca el valor.
- `expira_en` (7 días) y `revocado` permiten rotación y logout.
- Al renovar se revoca el anterior y se emite uno nuevo.

---

## 3. Índices

| Índice | Tabla | Uso |
| --- | --- | --- |
| `idx_equipo_cliente` | `equipo(cliente_id)` | Panel del cliente |
| `idx_orden_cliente` | `orden_servicio(cliente_id)` | "Mis órdenes" |
| `idx_orden_tecnico` | `orden_servicio(tecnico_id)` | Cola del técnico |
| `idx_orden_estado` | `orden_servicio(estado)` | Filtros y tablero |
| `idx_orden_recepcion` | `orden_servicio(fecha_recepcion)` | Orden cronológico y reportes |
| `idx_detalle_orden` | `detalle_repuesto(orden_id)` | Detalle de la orden |
| `idx_pago_orden` | `pago(orden_id)` | Saldo y pagos |
| `idx_historial_orden` | `historial_estado(orden_id)` | Línea de tiempo |
| `idx_cita_tecnico_fecha` | `cita(tecnico_id, fecha_hora)` | Agenda por técnico |

Índices implícitos por `UNIQUE`: `usuario.email`, `tipo_equipo.nombre`, `marca.nombre`, `equipo(cliente_id, numero_serie)`, `repuesto.sku`, `orden_servicio.codigo`, `calificacion.orden_id`, `refresh_token.token_hash`.

---

## 4. Enumeraciones

| Enum | Valores |
| --- | --- |
| `Rol` | `ADMIN`, `TECNICO`, `CLIENTE` |
| `EstadoOrden` | `RECIBIDO`, `DIAGNOSTICO`, `ESPERANDO_APROBACION`, `APROBADO`, `EN_REPARACION`, `LISTO`, `ENTREGADO`, `CERRADO`, `RECHAZADO`, `CANCELADO` |
| `Prioridad` | `BAJA`, `MEDIA`, `ALTA`, `URGENTE` |
| `MetodoPago` | `EFECTIVO`, `TRANSFERENCIA`, `TARJETA` |
| `TipoCita` | `RECEPCION`, `VISITA`, `ENTREGA` |

Se almacenan como `VARCHAR` (`@Enumerated(EnumType.STRING)`) para que el esquema sea legible y resistente a reordenamientos.

---

## 5. Integridad y transacciones

1. **Stock:** `findByIdForUpdate` bloquea el repuesto; se valida `stock >= cantidad`; se descuenta y se guarda en la misma transacción que la orden. `CHECK (stock >= 0)` actúa como última barrera.
2. **Totales:** se recalculan en el servidor tras cada cambio de mano de obra o repuestos; el cliente nunca envía el total.
3. **Saldo:** se deriva de los pagos; no se persiste para evitar inconsistencias.
4. **Estados:** el servicio valida la transición antes de escribir; un salto inválido devuelve 409 sin cambios.
5. **Código de orden:** generación aleatoria con verificación de unicidad y reintento; la restricción `UNIQUE` es la garantía final.
6. **Borrados:** en cascada solo para hijos de la orden (detalles, pagos, historial, citas, calificación) y refresh tokens del usuario; el resto es baja lógica.

---

## 6. Datos de demostración

El `DataSeeder` (solo si `app.seed.enabled=true` y la tabla `usuario` está vacía) crea:

- 5 usuarios (1 admin, 2 técnicos, 2 clientes).
- 5 tipos de equipo, 6 marcas y 6 repuestos con distintos niveles de stock.
- 4 equipos y 4 órdenes: una cerrada/pagada/calificada, una en reparación, una recibida sin técnico y una esperando aprobación de otro cliente.

Esto permite validar de inmediato los paneles de los tres roles sin cargar datos manualmente.
