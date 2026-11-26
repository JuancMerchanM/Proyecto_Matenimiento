# 06 · Manual de uso y validación de escenarios

**Audiencia:** clientes, técnicos, administración y evaluadores del proyecto.
**Ambiente de demo:** local (`http://localhost:5173` o `http://localhost:8088`) o nube (dominio de Vercel).
**Idioma:** español · **Moneda:** USD

---

## 1. La interfaz en una página

Taller 220 no usa el típico dashboard azul con tarjetas genéricas. La dirección visual es **“Manual de servicio 1974”**:

- **Etiquetas de orden** con borde perforado, código en tipografía monoespaciada y sello de estado inclinado. Cada orden se lee como la etiqueta que se cuelga del equipo.
- **Paleta de taller:** aguacate profundo (`#4E5B36`), mostaza (`#E3A72F`), cobalto (`#2B4C8C`) y hueso (`#EFF0E7`).
- **Tipografía editorial:** Fraunces para títulos, Archivo para texto, IBM Plex Mono para códigos, fechas y números.
- **Textura de papel** sutil y bordes rectos; sin gradientes ni sombras difusas.
- **Estados legibles** con color y texto: recibido, diagnóstico, esperando aprobación, aprobado, en reparación, listo, entregado, cerrado, rechazado, cancelado.

La navegación lateral cambia según el rol. En móvil se oculta tras un menú desplegable y las tablas se transforman en etiquetas apiladas.

### Galería

| Portada | Panel del cliente |
| --- | --- |
| ![Portada](capturas/01-portada.png) | ![Panel del cliente](capturas/02-panel-cliente.png) |

| Órdenes del cliente | Detalle de una orden |
| --- | --- |
| ![Órdenes](capturas/03-ordenes-cliente.png) | ![Detalle](capturas/04-detalle-orden.png) |

| Cola del técnico | Panel de administración |
| --- | --- |
| ![Cola del técnico](capturas/05-cola-tecnico.png) | ![Panel de administración](capturas/06-panel-admin.png) |

| Catálogo e inventario | Panel en móvil |
| --- | --- |
| ![Catálogo](capturas/07-catalogo.png) | ![Móvil](capturas/08-panel-cliente-movil.png) |

---

## 2. Entrar al sistema

### 2.1 Cuentas de demostración

Contraseña para todas: **`Demo1234!`**

| Rol | Correo | Para probar |
| --- | --- | --- |
| Administración | `admin@taller220.ec` | Asignar, cobrar, entregar, catálogo, usuarios, reportes |
| Técnico | `tecnico@taller220.ec` | Diagnóstico, repuestos, avance de órdenes |
| Técnico | `lucia@taller220.ec` | Segunda mesa técnica |
| Cliente | `cliente@taller220.ec` | Equipos, solicitudes, aprobación, calificación |
| Cliente | `marco@taller220.ec` | Orden esperando aprobación |

En la pantalla de login hay botones de acceso rápido que rellenan correo y contraseña.

### 2.2 Registro de un cliente nuevo

1. Landing → **Crear cuenta**.
2. Completa nombre, correo, teléfono (opcional) y contraseña (mínimo 8 caracteres).
3. Al registrarse entra directamente al panel de cliente con el rol `CLIENTE`.

> El registro público solo crea clientes. Los técnicos y administradores los crea la administración desde **Usuarios**.

### 2.3 Sesión y cierre

- El acceso dura 30 minutos y se renueva solo mientras navegas.
- **Salir** está al pie del menú lateral; invalida el refresh token.
- Si recargas la página, la sesión se recupera desde el almacenamiento local.

---

## 3. Recorrido del cliente

### 3.1 Panel “Mi taller”

Al entrar ves cuatro indicadores: equipos registrados, órdenes activas, servicios completados y próxima fecha promesa. Debajo, las órdenes en curso como etiquetas y el acceso a tus equipos.

### 3.2 Registrar un equipo

1. Menú **Equipos** → **Registrar equipo**.
2. Elige tipo (refrigeración, lavado, cocina, climatización, electrónica), marca, modelo, número de serie, fecha de compra y notas.
3. Guarda. El equipo queda disponible para solicitudes.

Reglas visibles:

- No se puede repetir el número de serie para el mismo cliente.
- El equipo se puede editar o dar de baja; las órdenes históricas se conservan.
- Solo ves tus propios equipos.

### 3.3 Solicitar servicio

1. **Solicitar servicio** (desde el panel o el menú).
2. **Paso 01:** elige uno de tus equipos.
3. **Paso 02:** describe la falla con el mayor detalle posible.
4. **Paso 03:** prioridad (baja, media, alta, urgente), fecha deseada y observaciones de acceso.
5. Revisa el resumen y confirma.

Resultado: se crea una orden `OT-AAAA-NNNN` en estado **Recibido**, con el primer registro del historial. La orden aparece de inmediato en tu panel y en la lista de administración.

### 3.4 Seguir el estado

- **Órdenes** muestra todas tus solicitudes con filtro por estado y búsqueda por código, equipo o falla.
- Al abrir una orden ves la etiqueta, la línea de tiempo, el equipo, el diagnóstico, los repuestos, los pagos y la garantía.
- La línea de tiempo indica quién hizo cada cambio y cuándo.

### 3.5 Aprobar o rechazar la cotización

Cuando el técnico envía la cotización, la orden pasa a **Esperando aprobación** y aparece el botón **Aprobar cotización** (o **Rechazar cotización**).

- **Aprobar:** la orden pasa a **Aprobado** y el taller puede reparar.
- **Rechazar:** exige un comentario; la orden termina en **Rechazado** y no se cobra la reparación.
- También puedes **Cancelar orden** mientras no esté lista ni entregada.

> Sin tu aprobación, el taller no repara. Es la regla central del flujo.

### 3.6 Pagos, entrega y garantía

Los pagos los registra la administración (efectivo, transferencia o tarjeta). En el detalle ves:

- **Total** de la cotización.
- **Pagado** acumulado.
- **Saldo** pendiente.
- **Garantía** de 90 días contados desde la entrega.

El botón de entrega permanece bloqueado hasta que el saldo sea cero.

### 3.7 Calificar

Cuando la orden está **Entregado**, aparece la sección **Calificación del servicio**:

1. Elige de 1 a 5 estrellas.
2. Escribe un comentario (opcional).
3. Envía.

La orden pasa a **Cerrado** y tu calificación alimenta el indicador de satisfacción del panel de administración. Solo se califica una vez y solo el cliente dueño.

---

## 4. Recorrido del técnico

### 4.1 Cola de trabajo

El panel muestra un tablero por estado con las órdenes **asignadas a ti**: recibido, diagnóstico, esperando aprobación, aprobado, en reparación y listo. A la derecha, las próximas citas.

Una orden sin técnico no aparece aquí: primero la administración debe asignarla.

### 4.2 Diagnosticar y cotizar

1. Abre una orden asignada.
2. **Registrar diagnóstico** (o **Editar diagnóstico** si ya existe).
3. Escribe el diagnóstico y la mano de obra.
4. Agrega repuestos con el selector y la cantidad; el sistema descuenta stock y recalcula el total.
5. Avanza a **Esperando aprobación** con un comentario para el cliente.

Reglas visibles:

- No se envía la cotización sin diagnóstico ni con total cero.
- El total es mano de obra + repuestos; no se edita a mano.
- Si no hay stock, el sistema rechaza la operación y no modifica la orden.
- Una orden lista, entregada, cerrada, rechazada o cancelada ya no admite cambios técnicos.

### 4.3 Avanzar la reparación

Con la cotización aprobada:

1. **Iniciar reparación** → estado **En reparación**.
2. Al terminar, **Marcar listo** con un comentario de pruebas.

El técnico **no** puede aprobar su propia cotización, cobrar ni entregar: eso es del cliente y de administración.

### 4.4 Agenda

**Agenda** muestra los próximos días con las citas propias. Puedes:

- **Agendar cita** sobre una orden abierta: recepción, visita técnica o entrega.
- Cancelar una cita propia.

La administración ve y gestiona la agenda de todos.

---

## 5. Recorrido de administración

### 5.1 Panel del taller

Indicadores: órdenes abiertas, órdenes del mes, clientes, técnicos, ingresos del mes, tiempo medio de reparación y satisfacción. Además:

- Distribución por estado.
- **Stock bajo** (repuestos en o por debajo del mínimo).
- Últimas órdenes con acceso directo.

### 5.2 Asignar trabajo

1. Abre una orden en **Recibido**.
2. **Asignar técnico** → elige un técnico activo y una fecha promesa.
3. Guarda. La orden aparece en la cola del técnico y se registra en el historial.

Puedes reasignar mientras la orden siga abierta.

### 5.3 Cobrar y entregar

1. Con la orden en **Listo**, abre el detalle.
2. **Registrar pago**: monto, método y referencia.
   - Se permiten pagos parciales.
   - Un monto mayor al saldo se rechaza.
3. Cuando el saldo llega a cero, **Registrar entrega**.
4. La orden pasa a **Entregado** y se calcula la garantía.

### 5.4 Usuarios

**Usuarios** permite:

- Buscar por nombre o correo y filtrar por rol.
- **Nuevo usuario** con rol cliente, técnico o administración.
- Editar nombre, teléfono, rol y estado.
- Desactivar una cuenta: no podrá iniciar sesión, pero su historial se conserva.

### 5.5 Catálogo e inventario

**Catálogo** tiene tres pestañas:

| Pestaña | Acciones |
| --- | --- |
| Repuestos | Crear/editar SKU, nombre, categoría, stock, stock mínimo y precio; buscar; ver alertas de stock bajo |
| Tipos de equipo | Crear/editar nombre e icono; activar/desactivar |
| Marcas | Crear/editar y activar/desactivar |

El stock se descuenta automáticamente al agregar repuestos a una orden y se devuelve al quitarlos.

### 5.6 Reportes

El panel de administración es el reporte operativo. Se actualiza al entrar y resume el pulso del taller: carga, ingresos, tiempos, satisfacción e inventario crítico.

---

## 6. Validación de los escenarios principales

Usa esta matriz para comprobar la aplicación de punta a punta. Cada fila corresponde a un requisito funcional.

| # | Escenario | Pasos | Resultado esperado | RF |
| --- | --- | --- | --- | --- |
| 1 | Registro y login | Crear cuenta nueva → salir → entrar | Entra al panel de cliente; credenciales malas muestran error claro | RF-01 |
| 2 | Ruta protegida | Cerrar sesión → abrir `/app/ordenes` | Redirige a login con retorno a la ruta | RF-01 |
| 3 | Gestión de usuarios | Admin → Usuarios → Nuevo técnico → iniciar sesión con él | El técnico entra a su cola; un cliente no ve el menú Usuarios | RF-02 |
| 4 | Registrar equipo | Cliente → Equipos → Registrar | Aparece en la lista; serie duplicada muestra error | RF-03 |
| 5 | Catálogo | Admin → Catálogo → Nuevo repuesto con stock 2 y mínimo 5 | Aparece resaltado como stock bajo en catálogo y panel | RF-04 |
| 6 | Solicitud | Cliente → Solicitar servicio (3 pasos) | Orden `OT-...` en **Recibido**; historial con “Solicitud creada” | RF-05 |
| 7 | Asignación | Admin abre la orden → Asignar técnico + fecha | La orden aparece en la cola del técnico | RF-06 |
| 8 | Agenda | Técnico → Agenda → Agendar cita | La cita aparece en el día y en “Próximas citas” | RF-06 |
| 9 | Diagnóstico | Técnico → Registrar diagnóstico + mano de obra | Total = mano de obra; historial registra la edición | RF-07 |
| 10 | Repuestos | Técnico agrega 1 repuesto | Total sube; stock baja en 1; no permite cantidad mayor al stock | RF-09 |
| 11 | Cotización | Técnico → Esperando aprobación | Estado cambia; el cliente ve el botón Aprobar | RF-07 |
| 12 | Aprobar | Cliente → Aprobar cotización | Estado **Aprobado**; el técnico puede reparar | RF-08 |
| 13 | Rechazar | Cliente → Rechazar (con comentario) | Estado **Rechazado**; no se puede reparar ni cobrar | RF-08 |
| 14 | Reparación | Técnico → Iniciar reparación → Marcar listo | Estados **En reparación** y **Listo** en la línea de tiempo | RF-07 |
| 15 | Pago parcial | Admin → Registrar pago por la mitad | Pagado y saldo se actualizan; entrega sigue bloqueada | RF-10 |
| 16 | Pago total | Admin registra el saldo restante | Saldo 0; se habilita **Registrar entrega** | RF-10 |
| 17 | Entrega | Admin → Registrar entrega | Estado **Entregado**; aparece garantía hasta la fecha | RF-11 |
| 18 | Calificación | Cliente → 5 estrellas + comentario | Estado **Cerrado**; satisfacción sube en el panel admin | RF-12 |
| 19 | Reportes | Admin → panel | Indicadores coherentes; stock bajo y últimas órdenes visibles | RF-13 |
| 20 | Permisos | Técnico intenta aprobar; cliente intenta pagar | Acciones no disponibles o error 403 | RNF-01 |
| 21 | Persistencia | Recargar en cualquier pantalla | La sesión y los datos se mantienen | RNF-04 |
| 22 | Responsive | Abrir en ventana de 375 px | Menú inferior, etiquetas apiladas, sin desbordes | RNF-02 |

### 6.1 Guion corto de demostración (10 minutos)

1. **Cliente** (`cliente@taller220.ec`): muestra el panel, registra un equipo nuevo y crea una solicitud con prioridad alta.
2. **Administración** (`admin@taller220.ec`): asigna esa orden al técnico Carlos y una fecha promesa.
3. **Técnico** (`tecnico@taller220.ec`): registra diagnóstico, agrega un repuesto y envía la cotización.
4. **Cliente**: aprueba la cotización y muestra la línea de tiempo.
5. **Técnico**: inicia reparación y marca listo.
6. **Administración**: registra el pago total y entrega.
7. **Cliente**: califica con 5 estrellas; la orden queda cerrada.
8. **Administración**: vuelve al panel y muestra ingresos, satisfacción y stock actualizado.

### 6.2 Casos de error que debes ver

| Acción | Respuesta de la interfaz |
| --- | --- |
| Cliente intenta abrir `/app/usuarios` | Redirige a su panel |
| Técnico intenta aprobar la cotización | No ve el botón; la API responde 403 |
| Cliente intenta registrar un pago | No ve el botón; la API responde 403 |
| Pago mayor al saldo | Mensaje “El monto supera el saldo pendiente” |
| Agregar más repuestos que el stock | Mensaje de stock insuficiente; la orden no cambia |
| Entregar con saldo pendiente | Botón bloqueado con explicación |
| Calificar dos veces | La sección desaparece; la API responde 409 |
| Serie de equipo duplicada | Mensaje de conflicto en el formulario |
| Token expirado | Renovación automática; si falla, vuelve al login |

---

## 7. Atajos y detalles útiles

- **Búsqueda de órdenes:** por código, cliente, modelo o texto de la falla.
- **Filtro por estado:** todos o uno; se combina con la búsqueda y la paginación.
- **Etiqueta de orden:** el código y el sello de estado son consistentes en lista, detalle y panel.
- **Fechas:** se muestran en formato local (`dd MMM yyyy`); la API usa ISO-8601.
- **Errores:** siempre en español, con la acción sugerida; nunca muestran trazas técnicas.
- **Carga:** si el backend está dormido (plan free), la primera petición puede tardar; vuelve a intentar tras unos segundos.

---

## 8. Preguntas frecuentes

**¿Puedo cambiar el técnico de una orden?**
Sí, la administración puede reasignar mientras la orden no esté cerrada.

**¿Quién puede cancelar?**
El cliente dueño o la administración, antes de que la orden esté lista.

**¿Qué pasa si el cliente no aprueba?**
La orden queda en **Esperando aprobación**; no se repara ni se cobra. La administración puede cancelarla.

**¿La garantía se calcula desde la compra o desde la entrega?**
Desde la fecha de entrega, por 90 días.

**¿Se puede cobrar antes de reparar?**
Sí, se aceptan pagos parciales en cualquier momento tras la cotización, pero la entrega exige saldo cero.

**¿Dónde veo el historial completo?**
En el detalle de la orden, sección **Historial de la orden**.

**¿Los datos de demo se borran solos?**
No. Se cargan solo si la tabla `usuario` está vacía y `SEED_ENABLED=true`. Para reiniciar, sigue el runbook de [05-despliegue.md](05-despliegue.md) §7.5.
