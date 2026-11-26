# 07 · Pruebas y aseguramiento de calidad

**Filosofía:** probar barato lo que más duele. La máquina de estados, los permisos, el stock y el dinero se verifican automáticamente; los recorridos visuales se validan con una matriz manual reproducible.

---

## 1. Estrategia

```
        ▲  Manual guiada (navegador)        22 escenarios · docs/06
       ╱ ╲
      ╱   ╲  Humo end-to-end (curl)          22 controles · scripts/smoke-test.sh
     ╱─────╲
    ╱       ╲ Integración API (MockMvc+H2)   4 pruebas · flujo, permisos, stock
   ╱─────────╲
  ╱           ╲ Unidad (JUnit/Vitest)        3 backend + 7 frontend
 ╱─────────────╲
```

| Nivel | Herramienta | Qué responde | Velocidad |
| --- | --- | --- | --- |
| Unidad backend | JUnit 5 + AssertJ | ¿La máquina de estados permite lo correcto? | milisegundos |
| Integración backend | `@SpringBootTest` + MockMvc + H2 | ¿El flujo HTTP completo respeta roles, stock y dinero? | ~15 s |
| Unidad frontend | Vitest + Vue Test Utils | ¿El formato y las etiquetas de estado son correctos? | ~2 s |
| Humo E2E | Bash + curl + jq | ¿La API desplegada funciona de punta a punta? | ~3 s |
| Manual | Navegador | ¿La interfaz guía al usuario y muestra los errores? | 10–20 min |

---

## 2. Pruebas automatizadas del backend

### 2.1 Configuración

`src/test/resources/application-test.yml`:

- H2 en memoria con `MODE=PostgreSQL` (compatible con el SQL y los enums).
- `ddl-auto: create-drop` y Flyway deshabilitado: el esquema de prueba lo genera Hibernate.
- Seed deshabilitado: cada prueba crea sus propios usuarios y datos.
- `@Transactional` por prueba: cada caso revierte al terminar.
- `JWT_SECRET` de prueba y CORS local.

No requiere PostgreSQL ni Docker.

### 2.2 Casos

| Clase | Prueba | Verifica | Requisito |
| --- | --- | --- | --- |
| `EstadoOrdenTest` | `flujoFeliz` | Recorrido `RECIBIDO → … → CERRADO` y estado final | RF-05, RF-07, RF-11 |
| `EstadoOrdenTest` | `transicionesInvalidas` | No se salta de `RECIBIDO` a `LISTO`; `CERRADO` no reabre; `CANCELADO` no revive | RF-07, RNF-01 |
| `EstadoOrdenTest` | `edicionTecnica` | Solo estados en curso admiten edición técnica | RF-07 |
| `ApiFlowIntegrationTest` | `autenticacionObligatoria` | 401 sin token y 401 con credenciales inválidas | RF-01, RNF-01 |
| `ApiFlowIntegrationTest` | `flujoCompletoDeUnaOrden` | Crear, asignar, diagnosticar, reponer stock, cotizar, aprobar, reparar, cobrar, entregar, calificar e historial | RF-05…RF-12 |
| `ApiFlowIntegrationTest` | `accesoCruzadoEntreClientes` | Un cliente no puede ver la orden de otro (403) | RNF-01 |
| `ApiFlowIntegrationTest` | `stockInsuficiente` | Cantidad mayor al stock devuelve 409 y no altera el inventario | RF-09 |

### 2.3 Qué comprueba el flujo completo

1. El cliente crea la orden: `201`, estado `RECIBIDO`, total `0`, código `OT-…`.
2. La administración asigna técnico y fecha promesa.
3. El técnico registra diagnóstico de 40.00 y 2 repuestos de 10.00 → total 60.00.
4. El stock baja de 5 a 3.
5. Transiciones a `DIAGNOSTICO` y `ESPERANDO_APROBACION`.
6. El técnico recibe **403** al intentar aprobar.
7. El cliente aprueba; el técnico repara y marca `LISTO`.
8. Una transición inválida desde `LISTO` devuelve **409**.
9. El cliente recibe **403** al intentar pagar; un pago de 100 sobre saldo 60 devuelve **400**.
10. El pago de 60 deja saldo `0`; la administración entrega y la garantía queda calculada.
11. El cliente califica con 5; la orden pasa a `CERRADO`.
12. El historial contiene `RECIBIDO` y `CERRADO`; el cliente solo ve 1 orden en su listado.

### 2.4 Ejecutar

```bash
cd backend
mvn test
```

Resultado esperado:

```text
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0  -- EstadoOrdenTest
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0  -- ApiFlowIntegrationTest
BUILD SUCCESS
```

---

## 3. Pruebas automatizadas del frontend

### 3.1 Herramientas

- **Vitest** con entorno `jsdom`.
- **Vue Test Utils** para montar componentes.
- Alias `@/` compartido con Vite.

### 3.2 Casos

| Archivo | Prueba | Verifica |
| --- | --- | --- |
| `src/utils/format.test.ts` | Importes | `money(54.75)` contiene `54,75`; nulos → `0,00` |
| `src/utils/format.test.ts` | Fechas | ISO → `24 de nov 2026`; nulo → `—` |
| `src/utils/format.test.ts` | Iniciales | `Ana Torres` → `AT`; vacío → `''` |
| `src/utils/format.test.ts` | Traducciones | Estados, prioridades y métodos de pago en español |
| `src/utils/format.test.ts` | Tonos | Cada estado recibe su color semántico |
| `src/components/StatusBadge.test.ts` | Etiqueta | `ESPERANDO_APROBACION` se muestra como “Esperando aprobación” |
| `src/components/StatusBadge.test.ts` | Variantes | `RECHAZADO` aplica `tono-rojo` y `sm` aplica `badge-sm` |

### 3.3 Ejecutar

```bash
cd frontend
npm test          # 7 pruebas
npm run typecheck # vue-tsc, sin errores
npm run build     # build de producción
```

Resultado esperado:

```text
Test Files  2 passed (2)
     Tests  7 passed (7)
```

### 3.4 Validación visual automatizada

Además de las pruebas unitarias, la interfaz se recorrió con **Playwright + Firefox** contra la API local:

| Aspecto | Cobertura |
| --- | --- |
| Resoluciones | 1440×900 (escritorio) y 390×844 (móvil) |
| Roles | Público, cliente, técnico y administración |
| Pantallas | Portada, login, paneles, órdenes, detalle, equipos, nueva solicitud, agenda, usuarios y catálogo |
| Controles | Sin errores de consola, sin peticiones fallidas y sin desborde horizontal (`scrollWidth ≤ clientWidth`) |
| Evidencia | 8 capturas en [`docs/capturas/`](capturas/) |

Resultado: todas las pantallas cargaron datos reales del seed y no se detectaron desbordes ni errores de JavaScript. Las capturas se usan en el [manual de uso](06-manual-uso.md).

---

## 4. Prueba de humo end-to-end

`scripts/smoke-test.sh` valida una API **en ejecución** (local, Docker o Render) usando las cuentas demo. Crea una orden real, la recorre hasta `CERRADO` y comprueba permisos y stock.

```bash
# Local
./scripts/smoke-test.sh

# Nube
API=https://<servicio>.onrender.com/api/v1 ./scripts/smoke-test.sh
```

Controles que ejecuta:

| # | Control | Esperado |
| --- | --- | --- |
| 1 | Login de los tres roles | 200 |
| 2 | Equipo del cliente (o creación) | id válido |
| 3 | Crear solicitud | 201 · `RECIBIDO` |
| 4 | Asignar técnico | 200 |
| 5 | Diagnóstico 40.00 | total `40.00` |
| 6 | Agregar repuesto | 200 |
| 7 | Stock descontado | −1 |
| 8 | Transiciones del técnico | 200 |
| 9 | Técnico aprueba | **403** |
| 10 | Cliente aprueba | 200 |
| 11 | Reparar y marcar listo | 200 |
| 12 | Transición inválida | **409** |
| 13 | Cliente paga | **403** |
| 14 | Pago total | saldo `0.00` |
| 15 | Entrega | 200 + garantía |
| 16 | Calificación | `CERRADO` |
| 17 | Sin token | **401** |
| 18 | Técnico ve su orden | 200 |

Salida esperada: `Prueba de humo completa: todos los controles pasaron.`

> El script modifica datos reales. Úsalo con `SEED_ENABLED=true` en demo o con una base desechable; no lo apuntes a producción con datos de clientes.

---

## 5. Integración continua

`.github/workflows/ci.yml` se ejecuta en cada push a `main` y en cada pull request:

```yaml
backend:  mvn -B test
frontend: npm ci → npm run typecheck → npm test → npm run build
```

| Job | Duración aproximada | Caché |
| --- | --- | --- |
| Backend | 2–4 min | Maven (`~/.m2`) |
| Frontend | 1–2 min | npm (`~/.npm`) |

Un fallo en tipos, pruebas o build bloquea la fusión. El despliegue de Render y Vercel ocurre después, desde `main`.

---

## 6. Matriz manual de aceptación

La matriz completa (22 escenarios con pasos y resultado esperado) está en [06-manual-uso.md](06-manual-uso.md) §6. Resumen por requisito:

| Requisito | Escenario manual | Automatizado |
| --- | --- | --- |
| RF-01 Autenticación | 1, 2 | `autenticacionObligatoria` |
| RF-02 Usuarios | 3 | — (revisión de roles) |
| RF-03 Equipos | 4 | — (validación en servicio) |
| RF-04 Catálogo | 5 | — |
| RF-05 Solicitud | 6 | `flujoCompletoDeUnaOrden` |
| RF-06 Asignación y agenda | 7, 8 | `flujoCompletoDeUnaOrden` |
| RF-07 Diagnóstico y cotización | 9, 11, 14 | `flujoCompletoDeUnaOrden` |
| RF-08 Aprobación | 12, 13 | 403 del técnico |
| RF-09 Repuestos y stock | 10 | `stockInsuficiente` + stock 5→3 |
| RF-10 Pagos | 15, 16 | 400 y 403 en el flujo |
| RF-11 Entrega y garantía | 17 | `flujoCompletoDeUnaOrden` |
| RF-12 Calificación | 18 | `flujoCompletoDeUnaOrden` |
| RF-13 Reportes | 19 | — (seed + revisión) |
| RNF-01 Seguridad | 20 | 401, 403 y acceso cruzado |
| RNF-02 Usabilidad | 22 + guion de 10 min | — |
| RNF-03 Rendimiento | — | Prueba de carga pendiente (ver §8) |
| RNF-04 Disponibilidad | 21 | Health check en despliegue |
| RNF-05 Mantenibilidad | — | Revisión de capas |
| RNF-06 Portabilidad | — | Compose + variables |
| RNF-07 Escalabilidad | — | Diseño stateless + índices |
| RNF-08 Testeabilidad | — | Suite + CI |

---

## 7. Datos de prueba

- **Automatizados:** cada prueba crea sus usuarios (`admin@test.ec`, `tecnico@test.ec`, `cliente@test.ec`, `otro@test.ec`), un tipo, una marca, dos equipos y un repuesto con stock 5. No dependen del seed.
- **Humo y manual:** usan el seed (`SEED_ENABLED=true`), que crea 5 usuarios, 5 tipos, 6 marcas, 6 repuestos, 4 equipos y 4 órdenes en estados distintos.
- **Aislamiento:** el perfil `test` usa una base H2 nueva por ejecución; el humo crea una orden adicional y la cierra.

---

## 8. Limitaciones conocidas y trabajo futuro

| Limitación | Motivo | Mitigación actual | Siguiente paso |
| --- | --- | --- | --- |
| Sin pruebas E2E de navegador (Playwright/Cypress) | Tiempo y peso del proyecto | Matriz manual + smoke de API | Agregar 3 recorridos: login, nueva solicitud y aprobación |
| Sin prueba de carga | Los planes free no soportan carga sostenida | Diseño con índices y paginación | k6 con 50 usuarios virtuales sobre datos sintéticos |
| Sin Testcontainers | Docker no disponible en el entorno de desarrollo | H2 en modo PostgreSQL | Perfil `test` con Testcontainers en CI |
| Cobertura no medida | No se configuró JaCoCo | Pruebas centradas en reglas críticas | Añadir JaCoCo y umbral 60 % en dominio/servicio |
| Reportes sin prueba automatizada | Dependen de fechas y del seed | Verificación manual del resumen | Prueba de integración con fechas fijas |

---

## 9. Cómo agregar una prueba

### Backend

```java
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MiReglaTest {
    @Autowired MockMvc mvc;
    // crear datos con repositorios, autenticar con /auth/login y afirmar con jsonPath
}
```

Reglas:

- Un caso por regla de negocio, nombre en español y `@DisplayName` claro.
- No depender del orden de ejecución ni del seed.
- Verificar tanto el código HTTP como el efecto en la base (stock, estado, saldo).

### Frontend

```ts
import { mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'

describe('MiComponente', () => {
  it('describe el comportamiento esperado', () => {
    const wrapper = mount(MiComponente, { props: { /* … */ } })
    expect(wrapper.text()).toContain('…')
  })
})
```

Los archivos `*.test.ts` quedan excluidos de `vue-tsc` (ver `tsconfig.json`) y son ejecutados por Vitest.

---

## 10. Criterio de salida

Una versión se considera lista para desplegar cuando:

- [ ] `mvn test` pasa (7/7).
- [ ] `npm test` pasa (7/7).
- [ ] `npm run typecheck` no reporta errores.
- [ ] `npm run build` genera `dist/`.
- [ ] El smoke test pasa contra el entorno objetivo.
- [ ] Los 22 escenarios manuales críticos fueron revisados al menos una vez.
- [ ] `/actuator/health` responde `UP` en Render.
