# 04 · API REST

**Base local:** `http://localhost:8080/api/v1`
**Base producción:** `https://<servicio>.onrender.com/api/v1`
**Formato:** JSON UTF-8 · **Fechas:** ISO-8601 (`2026-11-28`, `2026-11-28T09:30:00`)
**Documentación interactiva:** `/swagger-ui.html` · **OpenAPI:** `/v3/api-docs`

---

## 1. Autenticación

Todas las rutas salvo `/auth/**`, `/actuator/health` y Swagger requieren:

```http
Authorization: Bearer <accessToken>
```

### 1.1 Flujo de tokens

| Token | Duración | Almacenamiento | Uso |
| --- | --- | --- | --- |
| Access | 30 min (`JWT_ACCESS_MINUTES`) | `localStorage` | Cabecera `Authorization` |
| Refresh | 7 días (`JWT_REFRESH_DAYS`) | `localStorage`, hash en BD | Renovar el access |

- El refresh es **rotativo**: cada uso revoca el anterior y emite uno nuevo.
- El logout revoca el refresh enviado.
- Si el access expira, el frontend llama a `/auth/refresh` y reintenta la petición original una vez.

### 1.2 Endpoints

| Método | Ruta | Cuerpo | Respuesta |
| --- | --- | --- | --- |
| POST | `/auth/register` | `{nombre, email, password, telefono?}` | 201 `AuthResponse` (rol `CLIENTE`) |
| POST | `/auth/login` | `{email, password}` | 200 `AuthResponse` |
| POST | `/auth/refresh` | `{refreshToken}` | 200 `AuthResponse` |
| POST | `/auth/logout` | `{refreshToken}` o vacío | 204 |
| GET | `/auth/me` | — | 200 `UsuarioDto` |

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "b7f1...",
  "expiresInSeconds": 1800,
  "usuario": {
    "id": 4,
    "nombre": "Ana Torres",
    "email": "cliente@taller220.ec",
    "telefono": "0991000004",
    "rol": "CLIENTE",
    "activo": true,
    "creadoEn": "2026-11-20T14:02:11"
  }
}
```

---

## 2. Formato de errores

Se usa `application/problem+json` (RFC 7807):

```json
{
  "type": "https://taller220.dev/errors/409",
  "title": "Conflict",
  "status": 409,
  "detail": "Stock insuficiente de Correa de lavadora. Disponible: 3.",
  "instance": "/api/v1/ordenes/12/repuestos"
}
```

Errores de validación agregan `errors`:

```json
{
  "type": "https://taller220.dev/errors/400",
  "title": "Bad Request",
  "status": 400,
  "detail": "Revisa los datos del formulario.",
  "errors": { "email": "Ingresa un correo válido" }
}
```

| Código | Significado |
| --- | --- |
| 400 | Datos inválidos o regla de negocio incumplida |
| 401 | Sin token, token expirado o credenciales incorrectas |
| 403 | Autenticado pero sin permiso (rol o propiedad) |
| 404 | Recurso inexistente |
| 409 | Conflicto de estado, stock, unicidad o transición inválida |
| 500 | Error inesperado (mensaje genérico) |

---

## 3. Matriz de permisos

| Recurso | CLIENTE | TECNICO | ADMIN |
| --- | --- | --- | --- |
| Auth | registro/login | login | login |
| Usuarios | — | lista de técnicos | CRUD |
| Equipos | CRUD propios | lectura si tiene orden | lectura y edición |
| Catálogo | lectura | lectura | CRUD |
| Órdenes | crear, ver propias, aprobar/rechazar/cancelar, calificar | ver asignadas, diagnóstico, repuestos, avanzar | todo |
| Pagos | — | — | registrar |
| Citas | — | propias | todas |
| Reportes | — | — | resumen |

---

## 4. Usuarios

| Método | Ruta | Rol | Descripción |
| --- | --- | --- | --- |
| GET | `/usuarios` | ADMIN | Lista todos |
| GET | `/usuarios/tecnicos` | autenticado | Técnicos activos (para asignación y citas) |
| GET | `/usuarios/{id}` | ADMIN | Detalle |
| POST | `/usuarios` | ADMIN | Crea usuario con rol |
| PUT | `/usuarios/{id}` | ADMIN | Actualiza nombre, teléfono, rol y estado |

```json
POST /usuarios
{
  "nombre": "Carlos Mera",
  "email": "carlos@taller220.ec",
  "password": "Secreta123",
  "telefono": "0991234567",
  "rol": "TECNICO"
}
```

---

## 5. Equipos

| Método | Ruta | Rol | Descripción |
| --- | --- | --- | --- |
| GET | `/equipos` | CLIENTE / ADMIN | Cliente: solo activos propios. Admin: todos |
| GET | `/equipos/{id}` | dueño / técnico asignado / ADMIN | Detalle |
| POST | `/equipos` | CLIENTE | Registra equipo |
| PUT | `/equipos/{id}` | dueño / ADMIN | Edita |
| DELETE | `/equipos/{id}` | dueño / ADMIN | Baja lógica (204) |

```json
POST /equipos
{
  "tipoEquipoId": 1,
  "marcaId": 1,
  "modelo": "RT38 No Frost",
  "numeroSerie": "RF-8842-A",
  "fechaCompra": "2022-03-15",
  "notas": "Nevera de dos puertas, 380 L."
}
```

Respuesta:

```json
{
  "id": 1,
  "tipoEquipoId": 1,
  "tipoEquipo": "Refrigeración",
  "icono": "fridge",
  "marcaId": 1,
  "marca": "Samsung",
  "modelo": "RT38 No Frost",
  "numeroSerie": "RF-8842-A",
  "fechaCompra": "2022-03-15",
  "notas": "Nevera de dos puertas, 380 L.",
  "activo": true,
  "ordenes": 1,
  "creadoEn": "2026-11-20T14:05:00"
}
```

---

## 6. Catálogo

| Método | Ruta | Rol | Descripción |
| --- | --- | --- | --- |
| GET | `/tipos-equipo` | autenticado | Tipos activos e inactivos |
| POST/PUT/DELETE | `/tipos-equipo[/{id}]` | ADMIN | Gestión |
| GET | `/marcas` | autenticado | Marcas |
| POST/PUT/DELETE | `/marcas[/{id}]` | ADMIN | Gestión |
| GET | `/repuestos` | autenticado | Inventario |
| GET | `/repuestos/stock-bajo` | ADMIN | Bajo mínimo |
| POST/PUT/DELETE | `/repuestos[/{id}]` | ADMIN | Gestión |

```json
POST /repuestos
{
  "sku": "REP-003",
  "nombre": "Correa de lavadora",
  "categoria": "Lavado",
  "stock": 11,
  "stockMinimo": 4,
  "precio": 14.75
}
```

---

## 7. Órdenes de servicio

### 7.1 Endpoints

| Método | Ruta | Rol | Descripción |
| --- | --- | --- | --- |
| GET | `/ordenes` | autenticado | Lista paginada y filtrada según rol |
| GET | `/ordenes/{id}` | dueño / técnico asignado / ADMIN | Detalle completo |
| GET | `/ordenes/{id}/historial` | mismo acceso | Línea de tiempo |
| POST | `/ordenes` | CLIENTE | Crea solicitud |
| PATCH | `/ordenes/{id}/asignacion` | ADMIN | Asigna técnico y fecha promesa |
| PUT | `/ordenes/{id}/diagnostico` | TECNICO asignado / ADMIN | Diagnóstico y mano de obra |
| POST | `/ordenes/{id}/transiciones` | según destino | Cambia de estado |
| POST | `/ordenes/{id}/repuestos` | TECNICO asignado / ADMIN | Agrega repuesto |
| DELETE | `/ordenes/{id}/repuestos/{detalleId}` | TECNICO asignado / ADMIN | Quita repuesto y devuelve stock |
| POST | `/ordenes/{id}/pagos` | ADMIN | Registra pago |
| POST | `/ordenes/{id}/calificacion` | CLIENTE dueño | Califica tras la entrega |

### 7.2 Filtros de listado

| Parámetro | Tipo | Ejemplo |
| --- | --- | --- |
| `estado` | enum | `EN_REPARACION` |
| `q` | texto | código, falla, cliente o modelo |
| `clienteId` | long | solo ADMIN |
| `tecnicoId` | long | solo ADMIN |
| `desde`, `hasta` | fecha | `2026-11-01` |
| `page`, `size` | int | `0`, `10` (máx. 100) |

```json
GET /ordenes?estado=LISTO&page=0&size=10
{
  "content": [
    {
      "id": 12,
      "codigo": "OT-2026-8530",
      "estado": "LISTO",
      "prioridad": "ALTA",
      "clienteNombre": "Ana Torres",
      "tecnicoNombre": "Carlos Mera",
      "equipo": "Samsung RT38 No Frost",
      "fallaReportada": "No enfría y hace ruido.",
      "fechaRecepcion": "2026-11-24T09:12:00",
      "fechaPromesa": "2026-11-28",
      "total": 54.75,
      "saldo": 54.75
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1
}
```

### 7.3 Crear solicitud

```json
POST /ordenes
{
  "equipoId": 1,
  "fallaReportada": "No enfría y hace un ruido fuerte al arrancar.",
  "prioridad": "ALTA",
  "fechaPromesa": "2026-12-05",
  "observaciones": "Cliente disponible por la tarde."
}
```

`201 Created` devuelve la orden con `estado: "RECIBIDO"`, `total: 0`, `saldo: 0` y el primer registro de historial.

### 7.4 Asignación (ADMIN)

```json
PATCH /ordenes/12/asignacion
{ "tecnicoId": 2, "fechaPromesa": "2026-12-05" }
```

### 7.5 Diagnóstico (TECNICO asignado)

```json
PUT /ordenes/12/diagnostico
{
  "diagnostico": "Compresor con bobina abierta. Se reemplaza y se recarga el circuito.",
  "manoObra": 80.00
}
```

### 7.6 Transiciones

```json
POST /ordenes/12/transiciones
{ "estado": "ESPERANDO_APROBACION", "comentario": "Cotización enviada al cliente." }
```

| Destino | Quién | Requisito adicional |
| --- | --- | --- |
| `DIAGNOSTICO` | Técnico asignado / ADMIN | — |
| `ESPERANDO_APROBACION` | Técnico asignado / ADMIN | Diagnóstico y total > 0 |
| `APROBADO` / `RECHAZADO` | Cliente dueño / ADMIN | Rechazo con comentario |
| `EN_REPARACION` / `LISTO` | Técnico asignado / ADMIN | — |
| `ENTREGADO` | ADMIN | Saldo = 0 |
| `CERRADO` | ADMIN | — |
| `CANCELADO` | Cliente dueño / ADMIN | — |

### 7.7 Repuestos

```json
POST /ordenes/12/repuestos
{ "repuestoId": 3, "cantidad": 2 }
```

- Descuenta stock de forma transaccional.
- Si el repuesto ya está en la orden, suma la cantidad.
- `409` si no hay stock.

### 7.8 Pagos

```json
POST /ordenes/12/pagos
{ "monto": 54.75, "metodo": "TARJETA", "referencia": "POS-0091" }
```

- `400` si el monto supera el saldo o la orden no tiene cotización.
- `409` si la orden está cerrada, rechazada o cancelada.
- El saldo se deriva de los pagos; no se envía desde el cliente.

### 7.9 Calificación

```json
POST /ordenes/12/calificacion
{ "puntuacion": 5, "comentario": "Quedó como nueva." }
```

- Solo el cliente dueño, en `ENTREGADO` o `CERRADO`.
- Si estaba `ENTREGADO`, la orden pasa a `CERRADO` y se registra en el historial.
- `409` si ya fue calificada.

### 7.10 Detalle de orden

```json
{
  "id": 12,
  "codigo": "OT-2026-8530",
  "estado": "ENTREGADO",
  "prioridad": "ALTA",
  "fallaReportada": "No enfría y hace ruido.",
  "diagnostico": "Correa vencida. Se reemplaza.",
  "observaciones": null,
  "fechaRecepcion": "2026-11-24T09:12:00",
  "fechaPromesa": "2026-11-28",
  "fechaEntrega": "2026-11-26T16:40:00",
  "manoObra": 40.00,
  "total": 54.75,
  "pagado": 54.75,
  "saldo": 0.00,
  "garantiaDias": 90,
  "garantiaHasta": "2027-02-24",
  "cliente": { "id": 4, "nombre": "Ana Torres", "email": "cliente@taller220.ec", "rol": "CLIENTE", "activo": true },
  "tecnico": { "id": 2, "nombre": "Carlos Mera", "email": "tecnico@taller220.ec", "rol": "TECNICO", "activo": true },
  "equipo": { "id": 1, "tipoEquipo": "Refrigeración", "marca": "Samsung", "modelo": "RT38 No Frost", "numeroSerie": "RF-8842-A", "activo": true, "ordenes": 1 },
  "detalles": [
    { "id": 5, "repuestoId": 3, "sku": "REP-003", "nombre": "Correa de lavadora", "cantidad": 1, "precioUnitario": 14.75, "subtotal": 14.75 }
  ],
  "pagos": [
    { "id": 9, "monto": 54.75, "metodo": "TARJETA", "referencia": "POS-0091", "fecha": "2026-11-26T16:35:00", "registradoPor": "Administrador Taller" }
  ],
  "historial": [
    { "id": 40, "estadoAnterior": null, "estadoNuevo": "RECIBIDO", "comentario": "Solicitud creada por el cliente.", "usuario": "Ana Torres", "fecha": "2026-11-24T09:12:00" }
  ],
  "calificacion": { "id": 4, "puntuacion": 5, "comentario": "Excelente servicio.", "fecha": "2026-11-26T17:00:00" },
  "citas": [],
  "creadoEn": "2026-11-24T09:12:00"
}
```

---

## 8. Citas

| Método | Ruta | Rol | Descripción |
| --- | --- | --- | --- |
| GET | `/citas?desde=YYYY-MM-DD&hasta=YYYY-MM-DD` | TECNICO / ADMIN | Próximas citas (default: hoy a +14 días) |
| POST | `/citas` | TECNICO / ADMIN | Agenda cita |
| DELETE | `/citas/{id}` | dueño técnico / ADMIN | Cancela |

```json
POST /citas
{
  "ordenId": 12,
  "tecnicoId": 2,
  "fechaHora": "2026-11-28T09:30:00",
  "tipo": "ENTREGA",
  "notas": "Cliente recoge en local."
}
```

---

## 9. Reportes

`GET /reportes/resumen` · **ADMIN**

```json
{
  "ordenesAbiertas": 3,
  "ordenesMes": 4,
  "clientes": 2,
  "tecnicos": 2,
  "ingresosMes": 54.75,
  "tiempoMedioHoras": 168.0,
  "satisfaccion": 5.0,
  "calificaciones": 1,
  "porEstado": {
    "RECIBIDO": 1,
    "EN_REPARACION": 1,
    "ESPERANDO_APROBACION": 1,
    "CERRADO": 1
  },
  "stockBajo": [
    { "id": 4, "sku": "REP-004", "nombre": "Capacitor 35 uF", "stock": 2, "stockMinimo": 5, "precio": 9.90, "stockBajo": true }
  ],
  "recientes": []
}
```

`tiempoMedioHoras` solo considera órdenes con `fechaEntrega`; `satisfaccion` es el promedio de calificaciones (o `null` si no hay).

---

## 10. Ejemplo completo con cURL

```bash
API=http://localhost:8080/api/v1

# 1. Login del cliente
TOKEN=$(curl -s -X POST $API/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"cliente@taller220.ec","password":"Demo1234!"}' | jq -r .accessToken)

# 2. Equipos del cliente
curl -s $API/equipos -H "Authorization: Bearer $TOKEN" | jq

# 3. Crear solicitud
curl -s -X POST $API/ordenes \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"equipoId":1,"fallaReportada":"No enfría.","prioridad":"ALTA"}' | jq

# 4. Ver la orden
curl -s $API/ordenes/12 -H "Authorization: Bearer $TOKEN" | jq
```
