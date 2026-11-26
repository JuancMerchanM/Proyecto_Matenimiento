# 01 · Requisitos

**Proyecto:** Taller 220 — gestión de servicio técnico de electrodomésticos y electrónica
**Versión:** 1.0 · **Fecha:** noviembre 2026

---

## 1. Contexto y alcance

Taller 220 recibe equipos (refrigeración, lavado, cocina, climatización y electrónica), diagnostica fallas, cotiza, repara y entrega con garantía. Hoy el control se lleva en cuadernos y mensajes: se pierden repuestos, no hay trazabilidad del estado ni claridad sobre pagos y garantías.

El sistema reemplaza ese control con una aplicación web:

- **Clientes:** registran sus equipos, solicitan servicio, siguen el estado, aprueban cotizaciones, pagan y califican.
- **Técnicos:** reciben órdenes asignadas, documentan diagnóstico, consumen repuestos y avanzan el flujo.
- **Administración:** asigna trabajo, agenda, controla inventario, registra pagos, entrega equipos y consulta indicadores.

**Fuera de alcance v1:** facturación electrónica con el SRI, pasarela de pago en línea, notificaciones por SMS/WhatsApp, aplicación móvil nativa, multi-sucursal.

---

## 2. Actores

| Actor | Descripción | Permisos principales |
| --- | --- | --- |
| Cliente | Persona dueña del equipo | Registrarse, gestionar sus equipos, crear órdenes, aprobar/rechazar cotización, calificar, ver sus pagos e historial |
| Técnico | Personal de mesa técnica | Ver órdenes asignadas, registrar diagnóstico y mano de obra, agregar/quitar repuestos, avanzar estados, agendar sus citas |
| Administración | Dueño o coordinador del taller | Todo lo anterior a nivel global, asignar técnicos, registrar pagos, entregar/cerrar, gestionar usuarios y catálogo, ver reportes |
| Sistema | Automatizaciones | Generar códigos, calcular totales/saldos/garantía, descontar stock, auditar historial, emitir tokens |

---

## 3. Requisitos funcionales — 60 puntos

| ID | Requisito | Pts | Criterio de aceptación verificable |
| --- | --- | --- | --- |
| **RF-01** | **Autenticación y cuentas.** Registro público de clientes, inicio de sesión, refresh token rotativo y cierre de sesión. | **5** | Un cliente se registra y recibe sesión; credenciales inválidas devuelven 401; el refresh renueva el acceso; el logout invalida el refresh; las rutas privadas exigen token. |
| **RF-02** | **Gestión de usuarios.** La administración lista, crea, edita rol/estado y activa/desactiva cuentas. | **3** | Se crea un técnico y puede iniciar sesión; al desactivarlo no puede autenticarse; un cliente recibe 403 en `/usuarios`. |
| **RF-03** | **Registro de equipos.** El cliente registra tipo, marca, modelo, serie, fecha de compra y notas; puede editar y dar de baja. | **5** | El equipo aparece en el panel del cliente; serie duplicada devuelve 409; el cliente no ve equipos de otro cliente; la baja es lógica. |
| **RF-04** | **Catálogo e inventario.** Administración gestiona tipos de equipo, marcas y repuestos con SKU, stock, stock mínimo, precio y categoría. | **6** | El técnico puede seleccionar repuestos activos; el stock bajo se resalta en el panel y en el catálogo; SKU duplicado devuelve 409. |
| **RF-05** | **Solicitud de servicio.** El cliente crea una orden sobre un equipo propio con falla, prioridad, fecha deseada y observaciones. | **5** | Se genera un código único `OT-AAAA-NNNN`; la orden nace en `RECIBIDO`; solo el dueño del equipo puede crearla; queda el primer registro de historial. |
| **RF-06** | **Asignación y agenda.** Administración asigna técnico activo y fecha promesa; técnicos y administración gestionan citas de recepción, visita o entrega. | **5** | Una orden sin técnico no aparece en la cola del técnico; al asignarla sí aparece; se agenda una cita y se lista en los próximos 30 días; el técnico solo agenda citas propias. |
| **RF-07** | **Diagnóstico y cotización.** El técnico asignado registra diagnóstico, mano de obra y repuestos; el total se recalcula automáticamente. | **7** | El total = mano de obra + suma de subtotales; no se puede cotizar sin diagnóstico ni con total 0; una orden finalizada no admite edición; el cliente ve el desglose. |
| **RF-08** | **Aprobación del cliente.** El cliente aprueba o rechaza la cotización; solo él (o la administración) puede hacerlo. | **4** | En `ESPERANDO_APROBACION` el cliente aprueba y la orden pasa a `APROBADO`; el rechazo exige comentario y termina la orden; el técnico recibe 403 al intentar aprobar. |
| **RF-09** | **Repuestos y stock.** Agregar/quitar repuestos descuenta/devuelve stock de forma transaccional. | **5** | Agregar 2 unidades baja el stock en 2; quitar el detalle lo restaura; sin stock devuelve 409 y no modifica la orden; el stock nunca queda negativo. |
| **RF-10** | **Pagos y saldo.** Administración registra pagos parciales o totales; el sistema calcula pagado y saldo. | **5** | No se registra pago sin cotización; un pago mayor al saldo devuelve 400; el saldo llega a 0 con el pago total; el cliente no puede registrar pagos (403). |
| **RF-11** | **Entrega, garantía y cierre.** La administración entrega solo con saldo cero; se registra fecha de entrega y garantía de 90 días. | **4** | Con saldo pendiente la entrega devuelve 409; al entregar se guarda `fechaEntrega`; la garantía se calcula desde la entrega; la orden pasa a `ENTREGADO`. |
| **RF-12** | **Calificaciones.** El cliente califica de 1 a 5 con comentario tras la entrega; la orden se cierra. | **2** | Solo el cliente dueño califica; solo en `ENTREGADO`/`CERRADO`; una segunda calificación devuelve 409; al calificar en `ENTREGADO` la orden pasa a `CERRADO`. |
| **RF-13** | **Reportes.** Panel con órdenes abiertas, ingresos del mes, tiempo medio, satisfacción, distribución por estado, stock bajo y órdenes recientes. | **4** | El resumen responde con datos coherentes al seed; el tiempo medio se calcula entre recepción y entrega; la satisfacción promedia calificaciones; solo administración accede. |
| | **Total** | **60** | |

### 3.1 Reglas de negocio transversales

1. **Aprobación obligatoria:** ninguna orden pasa a reparación sin aprobación del cliente (o de administración en su nombre).
2. **Máquina de estados:** solo se permiten las transiciones definidas; un salto inválido devuelve 409.
3. **Propiedad de los datos:** un cliente solo accede a sus equipos y órdenes; un técnico solo a las órdenes asignadas.
4. **Auditoría:** cada cambio de estado y cada edición técnica deja un registro con usuario, fecha y comentario.
5. **Integridad monetaria:** los importes usan `BigDecimal` con 2 decimales; el saldo nunca es negativo.
6. **Integridad de inventario:** el stock se modifica dentro de la misma transacción que la orden, con bloqueo pesimista del repuesto.
7. **Baja lógica:** equipos, tipos, marcas y repuestos se desactivan; el historial se conserva.

---

## 4. Variables de calidad — 40 puntos

| ID | Variable | Pts | Escenario de calidad | Métrica / meta | Estrategia implementada | Verificación |
| --- | --- | --- | --- | --- | --- | --- |
| **RNF-01** | **Seguridad** | **8** | Un atacante intenta acceder a órdenes ajenas o elevar privilegios. | 100 % de rutas privadas con 401 sin token; 403 en accesos cruzados; contraseñas nunca en claro; tokens firmados y con expiración. | JWT HS256, BCrypt, filtro stateless, `@PreAuthorize`, validación de propiedad en servicios, CORS restringido, errores sin filtrar datos internos. | Pruebas de 401/403 + revisión de configuración. |
| **RNF-02** | **Usabilidad** | **6** | Un cliente nuevo solicita servicio sin capacitación. | Completar una solicitud en ≤ 3 minutos y ≤ 4 pantallas; errores comprensibles en español. | Flujo guiado por pasos, etiquetas de estado legibles, mensajes de error del backend en español, formularios con valores por defecto y ayudas contextuales. | Prueba manual con el recorrido del manual §4. |
| **RNF-03** | **Rendimiento** | **5** | 50 usuarios consultan el panel en horario pico. | Respuestas de listado < 800 ms con 10 000 órdenes; índice por estado, fecha, cliente y técnico. | Paginación en servidor (máx. 100), consultas con `Specification`, índices SQL, pool Hikari acotado, frontend con carga diferida por ruta. | Prueba de carga simple + `EXPLAIN` de consultas clave. |
| **RNF-04** | **Disponibilidad** | **5** | El backend se reinicia o la base se suspende por inactividad. | Recuperación automática sin pérdida de datos; health check en ≤ 60 s. | PostgreSQL administrado (Neon), Flyway idempotente, health check `/actuator/health`, Render reinicia el contenedor, datos persistidos fuera del contenedor. | Reinicio del servicio en Render y verificación de login. |
| **RNF-05** | **Mantenibilidad** | **5** | Se agrega un nuevo estado o un campo a la orden. | Cambio localizado en ≤ 3 archivos de dominio/servicio; build y pruebas en < 5 min. | Arquitectura por capas, DTOs y mapper separados, máquina de estados centralizada, migraciones versionadas, nombres y mensajes consistentes. | Revisión de estructura + CI. |
| **RNF-06** | **Portabilidad** | **4** | Ejecutar el sistema en otra máquina o nube. | Levantar todo con `docker compose up` o variables de entorno, sin cambios de código. | Configuración 100 % por variables, Dockerfile multi-stage, Compose, blueprint de Render, SPA estática. | Prueba en limpio con Compose. |
| **RNF-07** | **Escalabilidad** | **4** | Aumenta el volumen de órdenes y técnicos. | Sostener 10 000 órdenes y 50 usuarios con paginación; escalar réplicas sin estado local. | API stateless (JWT), paginación, índices, pool configurable, frontend cacheado por CDN, base administrada con conexiones acotadas. | Prueba de carga con datos sintéticos. |
| **RNF-08** | **Testeabilidad** | **3** | Validar automáticamente las reglas críticas antes de desplegar. | Suite automatizada < 30 s que cubra autenticación, máquina de estados, stock, pagos y permisos. | Perfil `test` con H2, MockMvc, JUnit 5, AssertJ, CI en GitHub Actions. | `mvn test` y pipeline verde. |
| | **Total** | **40** | | | | |

---

## 5. Casos de uso principales

```mermaid
flowchart LR
  C[Cliente] -->|registra equipo| U1((Gestionar equipos))
  C -->|crea solicitud| U2((Solicitar servicio))
  C -->|aprueba/rechaza| U3((Decidir cotización))
  C -->|califica| U4((Calificar servicio))
  T[Técnico] -->|diagnostica| U5((Documentar reparación))
  T -->|agenda| U6((Gestionar agenda))
  A[Administración] -->|asigna| U7((Asignar trabajo))
  A -->|cobra y entrega| U8((Pagos y entrega))
  A -->|gestiona| U9((Catálogo y usuarios))
  A -->|consulta| U10((Reportes))
```

| CU | Nombre | Actor | Resultado |
| --- | --- | --- | --- |
| CU-01 | Registrarse e iniciar sesión | Cliente | Sesión JWT activa |
| CU-02 | Registrar equipo | Cliente | Equipo disponible para solicitudes |
| CU-03 | Solicitar servicio | Cliente | Orden en `RECIBIDO` con código único |
| CU-04 | Asignar técnico | Administración | Orden visible en la cola del técnico |
| CU-05 | Diagnosticar y cotizar | Técnico | Total calculado y orden en `ESPERANDO_APROBACION` |
| CU-06 | Aprobar o rechazar | Cliente | Orden en `APROBADO` o `RECHAZADO` |
| CU-07 | Reparar y marcar listo | Técnico | Orden en `LISTO` |
| CU-08 | Registrar pago y entregar | Administración | Saldo 0 y orden `ENTREGADO` con garantía |
| CU-09 | Calificar | Cliente | Orden `CERRADO` con puntuación |
| CU-10 | Consultar reportes | Administración | Indicadores del taller |
| CU-11 | Agendar cita | Técnico / Administración | Cita visible en agenda |
| CU-12 | Gestionar catálogo | Administración | Inventario actualizado |

---

## 6. Restricciones y supuestos

- **Presupuesto:** solo servicios gratuitos (Neon free, Render free, Vercel Hobby).
- **Idioma:** interfaz y mensajes en español; moneda USD; zona horaria de la base en UTC.
- **Volumen inicial:** 1 taller, hasta 10 técnicos y 5 000 clientes.
- **Navegadores:** últimas dos versiones de Chrome, Edge, Firefox y Safari; diseño responsive desde 360 px.
- **Datos personales:** solo nombre, correo y teléfono; no se almacenan datos de tarjetas (el pago se registra manualmente).
- **Disponibilidad:** los planes gratuitos pueden suspender instancias; se acepta un arranque en frío de hasta 60 s.

---

## 7. Trazabilidad requisito → implementación → prueba

| Requisito | Implementación principal | Prueba |
| --- | --- | --- |
| RF-01 | `AuthService`, `AuthController`, `JwtService`, `JwtAuthenticationFilter` | `autenticacionObligatoria` |
| RF-02 | `UsuarioService`, `UsuarioController`, `AdminUsuariosView` | Manual + revisión de roles |
| RF-03 | `EquipoService`, `EquipoController`, `EquiposView` | Manual; validación de propiedad en servicios |
| RF-04 | `CatalogoService`, `CatalogoController`, `AdminCatalogoView` | Manual + `stockInsuficiente` |
| RF-05 | `OrdenService.crear`, `NuevaSolicitudView` | `flujoCompletoDeUnaOrden` |
| RF-06 | `OrdenService.asignar`, `CitaService`, `AgendaView` | `flujoCompletoDeUnaOrden` + manual |
| RF-07 | `OrdenService.guardarDiagnostico`, `agregarDetalle` | `flujoCompletoDeUnaOrden` |
| RF-08 | `OrdenService.validarPermisoTransicion` | `flujoCompletoDeUnaOrden` (403 del técnico) |
| RF-09 | `agregarDetalle`, `quitarDetalle`, bloqueo pesimista | `stockInsuficiente`, verificación de stock |
| RF-10 | `OrdenService.registrarPago` | `flujoCompletoDeUnaOrden` (403 y 400) |
| RF-11 | `transicionar` a `ENTREGADO`, `garantiaHasta` | `flujoCompletoDeUnaOrden` |
| RF-12 | `OrdenService.calificar` | `flujoCompletoDeUnaOrden` |
| RF-13 | `ReporteService`, `ReporteController`, `AdminDashboardView` | Manual + seed |
| RNF-01 | `SecurityConfig`, `@PreAuthorize`, `buscarConAcceso` | 401/403 automatizados |
| RNF-08 | Perfil `test`, H2, MockMvc, CI | `mvn test` |
