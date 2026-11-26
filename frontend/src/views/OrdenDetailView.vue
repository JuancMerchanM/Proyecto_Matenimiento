<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { apiErrorMessage } from '@/api/client'
import { catalogoApi } from '@/api/catalogo'
import { ordenesApi } from '@/api/ordenes'
import { usuariosApi } from '@/api/extra'
import AppButton from '@/components/AppButton.vue'
import AppModal from '@/components/AppModal.vue'
import ApplianceGlyph from '@/components/ApplianceGlyph.vue'
import LoadingBlock from '@/components/LoadingBlock.vue'
import PageHeader from '@/components/PageHeader.vue'
import StarRating from '@/components/StarRating.vue'
import StateTimeline from '@/components/StateTimeline.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import type { EstadoOrden, MetodoPago, Orden, Repuesto, Usuario } from '@/types'
import {
  estadoLabel,
  fecha,
  fechaHora,
  metodoLabel,
  money,
  tipoCitaLabel,
} from '@/utils/format'

const props = defineProps<{ id: string }>()

const auth = useAuthStore()
const toast = useToastStore()
const router = useRouter()

const orden = ref<Orden | null>(null)
const cargando = ref(true)
const guardando = ref(false)
const repuestos = ref<Repuesto[]>([])
const tecnicos = ref<Usuario[]>([])

const mapaTransiciones: Record<EstadoOrden, EstadoOrden[]> = {
  RECIBIDO: ['DIAGNOSTICO', 'CANCELADO'],
  DIAGNOSTICO: ['ESPERANDO_APROBACION', 'CANCELADO'],
  ESPERANDO_APROBACION: ['APROBADO', 'RECHAZADO', 'CANCELADO'],
  APROBADO: ['EN_REPARACION', 'CANCELADO'],
  EN_REPARACION: ['LISTO', 'CANCELADO'],
  LISTO: ['ENTREGADO'],
  ENTREGADO: ['CERRADO'],
  CERRADO: [],
  RECHAZADO: [],
  CANCELADO: [],
}

const etiquetasTransicion: Record<EstadoOrden, string> = {
  RECIBIDO: 'Reabrir como recibido',
  DIAGNOSTICO: 'Iniciar diagnóstico',
  ESPERANDO_APROBACION: 'Enviar cotización al cliente',
  APROBADO: 'Aprobar cotización',
  EN_REPARACION: 'Iniciar reparación',
  LISTO: 'Marcar listo para entrega',
  ENTREGADO: 'Registrar entrega',
  CERRADO: 'Cerrar orden',
  RECHAZADO: 'Rechazar cotización',
  CANCELADO: 'Cancelar orden',
}

const esAdmin = computed(() => auth.esAdmin)
const esTecnicoAsignado = computed(
  () => auth.esTecnico && orden.value?.tecnico?.id === auth.user?.id,
)
const esClientePropietario = computed(
  () => auth.esCliente && orden.value?.cliente.id === auth.user?.id,
)
const editableTecnica = computed(() =>
  Boolean(orden.value && ['RECIBIDO', 'DIAGNOSTICO', 'ESPERANDO_APROBACION', 'APROBADO', 'EN_REPARACION'].includes(orden.value.estado)),
)
const puedeDiagnostico = computed(
  () => Boolean(orden.value) && (esAdmin.value || esTecnicoAsignado.value) && editableTecnica.value,
)
const puedePago = computed(
  () =>
    Boolean(orden.value) &&
    esAdmin.value &&
    (orden.value?.total ?? 0) > 0 &&
    (orden.value?.saldo ?? 0) > 0 &&
    !['CERRADO', 'RECHAZADO', 'CANCELADO'].includes(orden.value?.estado ?? ''),
)
const puedeAsignar = computed(
  () =>
    Boolean(orden.value) &&
    esAdmin.value &&
    !['CERRADO', 'RECHAZADO', 'CANCELADO'].includes(orden.value?.estado ?? ''),
)
const puedeCalificar = computed(
  () =>
    Boolean(orden.value) &&
    esClientePropietario.value &&
    ['ENTREGADO', 'CERRADO'].includes(orden.value?.estado ?? '') &&
    !orden.value?.calificacion,
)

interface Accion {
  estado: EstadoOrden
  label: string
  variante: 'primary' | 'outline' | 'danger'
  comentarioObligatorio: boolean
  bloqueada?: string
}

const acciones = computed<Accion[]>(() => {
  if (!orden.value) return []
  const destinos = mapaTransiciones[orden.value.estado] ?? []
  return destinos
    .filter((destino) => {
      if (esAdmin.value) return true
      if (esClientePropietario.value) return ['APROBADO', 'RECHAZADO', 'CANCELADO'].includes(destino)
      if (esTecnicoAsignado.value)
        return ['DIAGNOSTICO', 'ESPERANDO_APROBACION', 'EN_REPARACION', 'LISTO'].includes(destino)
      return false
    })
    .map((destino) => ({
      estado: destino,
      label: etiquetasTransicion[destino],
      variante:
        destino === 'CANCELADO' || destino === 'RECHAZADO'
          ? 'danger'
          : destino === 'ENTREGADO' || destino === 'APROBADO'
            ? 'primary'
            : 'outline',
      comentarioObligatorio: destino === 'RECHAZADO' || destino === 'CANCELADO',
      bloqueada:
        destino === 'ENTREGADO' && (orden.value?.saldo ?? 0) > 0
          ? `Registra el pago del saldo (${money(orden.value?.saldo)}) antes de entregar.`
          : undefined,
    }))
})

async function cargar() {
  cargando.value = true
  try {
    orden.value = await ordenesApi.obtener(Number(props.id))
  } catch (e) {
    toast.error(apiErrorMessage(e))
    router.replace({ name: 'ordenes' })
  } finally {
    cargando.value = false
  }
}

async function cargarApoyo() {
  try {
    const [listaRepuestos, listaTecnicos] = await Promise.all([
      catalogoApi.repuestos(),
      usuariosApi.tecnicos(),
    ])
    repuestos.value = listaRepuestos.filter((r) => r.activo && r.stock > 0)
    tecnicos.value = listaTecnicos
  } catch {
    // Los catálogos son auxiliares; la orden se muestra igual.
  }
}

/* --- Transiciones --- */
const modalTransicion = ref(false)
const destino = ref<EstadoOrden | null>(null)
const comentario = ref('')

function abrirTransicion(accion: Accion) {
  if (accion.bloqueada) {
    toast.info(accion.bloqueada)
    return
  }
  destino.value = accion.estado
  comentario.value = ''
  modalTransicion.value = true
}

async function confirmarTransicion() {
  if (!orden.value || !destino.value) return
  if (destino.value === 'RECHAZADO' && !comentario.value.trim()) {
    toast.error('Cuéntanos el motivo del rechazo.')
    return
  }
  guardando.value = true
  try {
    orden.value = await ordenesApi.transicionar(
      orden.value.id,
      destino.value,
      comentario.value.trim() || undefined,
    )
    toast.success(`Orden actualizada: ${estadoLabel[destino.value]}.`)
    modalTransicion.value = false
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    guardando.value = false
  }
}

/* --- Diagnóstico --- */
const modalDiagnostico = ref(false)
const diagnostico = ref('')
const manoObra = ref(0)

function abrirDiagnostico() {
  if (!orden.value) return
  diagnostico.value = orden.value.diagnostico ?? ''
  manoObra.value = orden.value.manoObra ?? 0
  modalDiagnostico.value = true
}

async function guardarDiagnostico() {
  if (!orden.value) return
  if (!diagnostico.value.trim()) {
    toast.error('Escribe el diagnóstico antes de guardar.')
    return
  }
  guardando.value = true
  try {
    orden.value = await ordenesApi.guardarDiagnostico(
      orden.value.id,
      diagnostico.value.trim(),
      Number(manoObra.value) || 0,
    )
    toast.success('Diagnóstico y cotización guardados.')
    modalDiagnostico.value = false
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    guardando.value = false
  }
}

/* --- Repuestos --- */
const repuestoId = ref<number | ''>('')
const cantidad = ref(1)

async function agregarRepuesto() {
  if (!orden.value || !repuestoId.value) return
  guardando.value = true
  try {
    orden.value = await ordenesApi.agregarRepuesto(orden.value.id, Number(repuestoId.value), cantidad.value)
    toast.success('Repuesto agregado a la orden.')
    repuestoId.value = ''
    cantidad.value = 1
    await cargarApoyo()
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    guardando.value = false
  }
}

async function quitarRepuesto(detalleId: number) {
  if (!orden.value) return
  guardando.value = true
  try {
    orden.value = await ordenesApi.quitarRepuesto(orden.value.id, detalleId)
    toast.info('Repuesto devuelto al inventario.')
    await cargarApoyo()
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    guardando.value = false
  }
}

/* --- Pagos --- */
const modalPago = ref(false)
const monto = ref(0)
const metodo = ref<MetodoPago>('EFECTIVO')
const referencia = ref('')

function abrirPago() {
  if (!orden.value) return
  monto.value = orden.value.saldo
  metodo.value = 'EFECTIVO'
  referencia.value = ''
  modalPago.value = true
}

async function registrarPago() {
  if (!orden.value) return
  if (!monto.value || monto.value <= 0) {
    toast.error('Ingresa un monto mayor que cero.')
    return
  }
  guardando.value = true
  try {
    orden.value = await ordenesApi.registrarPago(
      orden.value.id,
      Number(monto.value),
      metodo.value,
      referencia.value.trim() || undefined,
    )
    toast.success('Pago registrado.')
    modalPago.value = false
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    guardando.value = false
  }
}

/* --- Asignación --- */
const modalAsignacion = ref(false)
const tecnicoId = ref<number | ''>('')
const fechaPromesa = ref('')

function abrirAsignacion() {
  if (!orden.value) return
  tecnicoId.value = orden.value.tecnico?.id ?? ''
  fechaPromesa.value = orden.value.fechaPromesa ?? ''
  modalAsignacion.value = true
}

async function guardarAsignacion() {
  if (!orden.value) return
  if (!tecnicoId.value) {
    toast.error('Selecciona un técnico.')
    return
  }
  guardando.value = true
  try {
    orden.value = await ordenesApi.asignar(
      orden.value.id,
      Number(tecnicoId.value),
      fechaPromesa.value || undefined,
    )
    toast.success('Técnico asignado.')
    modalAsignacion.value = false
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    guardando.value = false
  }
}

/* --- Calificación --- */
const puntuacion = ref(5)
const comentarioCalificacion = ref('')

async function calificar() {
  if (!orden.value) return
  guardando.value = true
  try {
    orden.value = await ordenesApi.calificar(
      orden.value.id,
      puntuacion.value,
      comentarioCalificacion.value.trim() || undefined,
    )
    toast.success('¡Gracias por calificar el servicio!')
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    guardando.value = false
  }
}

onMounted(async () => {
  await cargar()
  await cargarApoyo()
})
</script>

<template>
  <div>
    <PageHeader
      v-if="orden"
      :title="orden.codigo"
      :subtitle="`${orden.equipo.tipoEquipo} ${orden.equipo.marca} ${orden.equipo.modelo} · Serie ${orden.equipo.numeroSerie}`"
      back-to="/app/ordenes"
      back-label="Volver a órdenes"
    >
      <StatusBadge :estado="orden.estado" />
    </PageHeader>

    <div v-if="cargando" class="panel">
      <LoadingBlock :lineas="8" />
    </div>

    <div v-else-if="orden" class="detalle">
      <div class="principal">
        <section class="panel panel-pad bloque">
          <div class="bloque-head">
            <h2 class="display-s">Falla reportada</h2>
            <span class="mono tiny">{{ fechaHora(orden.fechaRecepcion) }}</span>
          </div>
          <p class="falla">{{ orden.fallaReportada }}</p>
          <p v-if="orden.observaciones" class="small muted obs">{{ orden.observaciones }}</p>
        </section>

        <section class="panel panel-pad bloque">
          <div class="bloque-head">
            <div>
              <h2 class="display-s">Diagnóstico y cotización</h2>
              <p class="small muted">Lo que el técnico encontró y lo que cuesta repararlo.</p>
            </div>
            <button
              v-if="puedeDiagnostico"
              type="button"
              class="btn btn-outline btn-sm"
              @click="abrirDiagnostico"
            >
              {{ orden.diagnostico ? 'Editar' : 'Registrar diagnóstico' }}
            </button>
          </div>

          <div v-if="orden.diagnostico" class="diagnostico">
            <p>{{ orden.diagnostico }}</p>
            <div class="cifras">
              <div>
                <span class="tiny muted">Mano de obra</span>
                <strong>{{ money(orden.manoObra) }}</strong>
              </div>
              <div>
                <span class="tiny muted">Repuestos</span>
                <strong>{{ money(orden.total - orden.manoObra) }}</strong>
              </div>
              <div>
                <span class="tiny muted">Total</span>
                <strong class="total">{{ money(orden.total) }}</strong>
              </div>
            </div>
          </div>
          <p v-else class="vacio small muted">
            Aún no hay diagnóstico. El técnico lo registrará al revisar el equipo.
          </p>

          <div class="repuestos">
            <div class="repuestos-head">
              <h3 class="repuestos-titulo">Repuestos</h3>
              <span class="tiny muted">{{ orden.detalles.length }} en la orden</span>
            </div>

            <ul v-if="orden.detalles.length" class="detalles">
              <li v-for="detalle in orden.detalles" :key="detalle.id" class="detalle">
                <div class="detalle-info">
                  <strong>{{ detalle.nombre }}</strong>
                  <span class="mono tiny">{{ detalle.sku }} · {{ detalle.cantidad }} × {{ money(detalle.precioUnitario) }}</span>
                </div>
                <strong class="detalle-sub">{{ money(detalle.subtotal) }}</strong>
                <button
                  v-if="puedeDiagnostico"
                  type="button"
                  class="quitar"
                  :disabled="guardando"
                  aria-label="Quitar repuesto"
                  @click="quitarRepuesto(detalle.id)"
                >
                  ×
                </button>
              </li>
            </ul>
            <p v-else class="tiny muted">Sin repuestos agregados.</p>

            <form v-if="puedeDiagnostico" class="agregar" @submit.prevent="agregarRepuesto">
              <select v-model="repuestoId" class="select" aria-label="Repuesto">
                <option value="">Agregar repuesto del inventario…</option>
                <option v-for="repuesto in repuestos" :key="repuesto.id" :value="repuesto.id">
                  {{ repuesto.nombre }} · {{ money(repuesto.precio) }} · stock {{ repuesto.stock }}
                </option>
              </select>
              <input
                v-model.number="cantidad"
                class="input cantidad"
                type="number"
                min="1"
                aria-label="Cantidad"
              />
              <AppButton type="submit" variant="outline" size="sm" :loading="guardando">
                Agregar
              </AppButton>
            </form>
          </div>
        </section>

        <section class="panel panel-pad bloque">
          <div class="bloque-head">
            <div>
              <h2 class="display-s">Historial de la orden</h2>
              <p class="small muted">Cada paso, con fecha y responsable.</p>
            </div>
          </div>
          <StateTimeline :estado="orden.estado" :historial="orden.historial" />
        </section>

        <section class="panel panel-pad bloque">
          <div class="bloque-head">
            <div>
              <h2 class="display-s">Pagos</h2>
              <p class="small muted">Saldo: {{ money(orden.saldo) }} de {{ money(orden.total) }}.</p>
            </div>
            <button
              v-if="puedePago"
              type="button"
              class="btn btn-primary btn-sm"
              @click="abrirPago"
            >
              Registrar pago
            </button>
          </div>

          <div v-if="orden.pagos.length" class="pagos">
            <div v-for="pago in orden.pagos" :key="pago.id" class="pago">
              <div>
                <strong>{{ money(pago.monto) }}</strong>
                <span class="tiny muted"> · {{ metodoLabel[pago.metodo] }}</span>
                <p class="tiny muted">
                  {{ fechaHora(pago.fecha) }} · registrado por {{ pago.registradoPor }}
                  <template v-if="pago.referencia"> · ref. {{ pago.referencia }}</template>
                </p>
              </div>
              <span class="pago-estado">Pagado</span>
            </div>
          </div>
          <p v-else class="vacio small muted">Todavía no se registran pagos.</p>
        </section>

        <section v-if="orden.calificacion || puedeCalificar" class="panel panel-pad bloque">
          <div class="bloque-head">
            <h2 class="display-s">Calificación del servicio</h2>
          </div>

          <div v-if="orden.calificacion" class="calificacion">
            <StarRating :model-value="orden.calificacion.puntuacion" :size="22" />
            <p v-if="orden.calificacion.comentario">“{{ orden.calificacion.comentario }}”</p>
            <p class="tiny muted">{{ fecha(orden.calificacion.fecha) }}</p>
          </div>

          <form v-else class="calificar" @submit.prevent="calificar">
            <p class="small">¿Cómo fue tu experiencia con esta reparación?</p>
            <StarRating v-model="puntuacion" :readonly="false" :size="28" />
            <textarea
              v-model="comentarioCalificacion"
              class="textarea"
              maxlength="500"
              placeholder="Cuéntanos qué tal estuvo el servicio (opcional)"
            />
            <AppButton type="submit" variant="primary" :loading="guardando">
              Enviar calificación
            </AppButton>
          </form>
        </section>
      </div>

      <aside class="lateral">
        <section class="panel panel-pad">
          <h2 class="lateral-titulo">Resumen</h2>
          <dl class="resumen">
            <div>
              <dt>Estado</dt>
              <dd><StatusBadge :estado="orden.estado" size="sm" /></dd>
            </div>
            <div>
              <dt>Cliente</dt>
              <dd>{{ orden.cliente.nombre }}</dd>
            </div>
            <div>
              <dt>Técnico</dt>
              <dd>{{ orden.tecnico?.nombre ?? 'Sin asignar' }}</dd>
            </div>
            <div>
              <dt>Ingreso</dt>
              <dd>{{ fecha(orden.fechaRecepcion) }}</dd>
            </div>
            <div>
              <dt>Promesa</dt>
              <dd>{{ fecha(orden.fechaPromesa) }}</dd>
            </div>
            <div>
              <dt>Entrega</dt>
              <dd>{{ fecha(orden.fechaEntrega) }}</dd>
            </div>
            <div>
              <dt>Garantía</dt>
              <dd>
                {{ orden.garantiaDias }} días
                <span v-if="orden.garantiaHasta" class="tiny muted"> · hasta {{ fecha(orden.garantiaHasta) }}</span>
              </dd>
            </div>
            <div class="fila-total">
              <dt>Total</dt>
              <dd>{{ money(orden.total) }}</dd>
            </div>
            <div>
              <dt>Pagado</dt>
              <dd>{{ money(orden.pagado) }}</dd>
            </div>
            <div>
              <dt>Saldo</dt>
              <dd :class="{ saldo: orden.saldo > 0 }">{{ money(orden.saldo) }}</dd>
            </div>
          </dl>
        </section>

        <section class="panel panel-pad">
          <h2 class="lateral-titulo">Equipo</h2>
          <div class="equipo">
            <ApplianceGlyph :type="orden.equipo.icono" :size="56" class="equipo-glyph" />
            <div>
              <strong>{{ orden.equipo.marca }} {{ orden.equipo.modelo }}</strong>
              <p class="tiny muted">{{ orden.equipo.tipoEquipo }}</p>
              <p class="mono tiny">{{ orden.equipo.numeroSerie }}</p>
            </div>
          </div>
          <p v-if="orden.equipo.notas" class="tiny muted notas">{{ orden.equipo.notas }}</p>
        </section>

        <section v-if="acciones.length || puedeAsignar" class="panel panel-pad">
          <h2 class="lateral-titulo">Acciones</h2>
          <div class="acciones">
            <button
              v-for="accion in acciones"
              :key="accion.estado"
              type="button"
              class="btn"
              :class="`btn-${accion.variante}`"
              :disabled="Boolean(accion.bloqueada)"
              :title="accion.bloqueada"
              @click="abrirTransicion(accion)"
            >
              {{ accion.label }}
            </button>
            <button
              v-if="puedeAsignar"
              type="button"
              class="btn btn-outline"
              @click="abrirAsignacion"
            >
              {{ orden.tecnico ? 'Reasignar técnico' : 'Asignar técnico' }}
            </button>
            <p v-if="!acciones.length && !esAdmin" class="tiny muted">
              No hay acciones disponibles para tu rol en este estado.
            </p>
          </div>
        </section>

        <section v-if="orden.citas.length" class="panel panel-pad">
          <h2 class="lateral-titulo">Citas</h2>
          <ul class="citas">
            <li v-for="cita in orden.citas" :key="cita.id">
              <strong>{{ tipoCitaLabel[cita.tipo] }}</strong>
              <span class="tiny muted">{{ fechaHora(cita.fechaHora) }} · {{ cita.tecnicoNombre }}</span>
            </li>
          </ul>
        </section>
      </aside>
    </div>

    <AppModal
      :open="modalTransicion"
      :title="destino ? etiquetasTransicion[destino] : ''"
      subtitle="El cambio queda registrado en el historial."
      @close="modalTransicion = false"
    >
      <form class="stack" @submit.prevent="confirmarTransicion">
        <p class="small muted">
          Estado actual: <strong>{{ orden ? estadoLabel[orden.estado] : '' }}</strong>
          <template v-if="destino"> → <strong>{{ estadoLabel[destino] }}</strong></template>
        </p>
        <div class="field">
          <label class="label" for="comentario">
            Comentario
            <span v-if="destino === 'RECHAZADO'" class="error-text">(obligatorio)</span>
            <span v-else class="hint">(opcional)</span>
          </label>
          <textarea
            id="comentario"
            v-model="comentario"
            class="textarea"
            maxlength="500"
            placeholder="Detalle para el historial de la orden"
          />
        </div>
      </form>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="modalTransicion = false">Cancelar</button>
        <AppButton
          :variant="destino === 'CANCELADO' || destino === 'RECHAZADO' ? 'danger' : 'primary'"
          :loading="guardando"
          @click="confirmarTransicion"
        >
          Confirmar
        </AppButton>
      </template>
    </AppModal>

    <AppModal
      :open="modalDiagnostico"
      title="Diagnóstico y cotización"
      subtitle="Solo se repara con la aprobación del cliente."
      @close="modalDiagnostico = false"
    >
      <form class="stack" @submit.prevent="guardarDiagnostico">
        <div class="field">
          <label class="label" for="diagnostico">Diagnóstico técnico</label>
          <textarea
            id="diagnostico"
            v-model="diagnostico"
            class="textarea"
            maxlength="2000"
            placeholder="Ej. Compresor con bobina abierta. Se recomienda reemplazo y carga de gas."
            required
          />
        </div>
        <div class="field">
          <label class="label" for="manoObra">Mano de obra (USD)</label>
          <input
            id="manoObra"
            v-model.number="manoObra"
            class="input"
            type="number"
            min="0"
            step="0.01"
          />
        </div>
      </form>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="modalDiagnostico = false">Cancelar</button>
        <AppButton :loading="guardando" @click="guardarDiagnostico">Guardar</AppButton>
      </template>
    </AppModal>

    <AppModal
      :open="modalPago"
      title="Registrar pago"
      :subtitle="`Saldo pendiente: ${orden ? money(orden.saldo) : ''}`"
      size="sm"
      @close="modalPago = false"
    >
      <form class="stack" @submit.prevent="registrarPago">
        <div class="field">
          <label class="label" for="monto">Monto (USD)</label>
          <input id="monto" v-model.number="monto" class="input" type="number" min="0.01" step="0.01" />
        </div>
        <div class="field">
          <label class="label" for="metodo">Método</label>
          <select id="metodo" v-model="metodo" class="select">
            <option value="EFECTIVO">Efectivo</option>
            <option value="TRANSFERENCIA">Transferencia</option>
            <option value="TARJETA">Tarjeta</option>
          </select>
        </div>
        <div class="field">
          <label class="label" for="referencia">Referencia <span class="hint">(opcional)</span></label>
          <input id="referencia" v-model="referencia" class="input" maxlength="120" />
        </div>
      </form>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="modalPago = false">Cancelar</button>
        <AppButton :loading="guardando" @click="registrarPago">Registrar</AppButton>
      </template>
    </AppModal>

    <AppModal
      :open="modalAsignacion"
      title="Asignar técnico"
      subtitle="Solo los técnicos activos reciben órdenes."
      size="sm"
      @close="modalAsignacion = false"
    >
      <form class="stack" @submit.prevent="guardarAsignacion">
        <div class="field">
          <label class="label" for="tecnico">Técnico</label>
          <select id="tecnico" v-model="tecnicoId" class="select" required>
            <option value="">Selecciona…</option>
            <option v-for="tecnico in tecnicos" :key="tecnico.id" :value="tecnico.id">
              {{ tecnico.nombre }}
            </option>
          </select>
        </div>
        <div class="field">
          <label class="label" for="promesa">Fecha promesa</label>
          <input id="promesa" v-model="fechaPromesa" class="input" type="date" />
        </div>
      </form>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="modalAsignacion = false">Cancelar</button>
        <AppButton :loading="guardando" @click="guardarAsignacion">Asignar</AppButton>
      </template>
    </AppModal>
  </div>
</template>

<style scoped>
.detalle {
  display: grid;
  grid-template-columns: minmax(0, 1.7fr) minmax(16rem, 1fr);
  gap: 1.5rem;
  align-items: start;
}

.principal,
.lateral {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  min-width: 0;
}

.bloque-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 0.9rem;
}

.bloque-head p {
  margin-top: 0.15rem;
}

.falla {
  font-size: 1rem;
  line-height: 1.5;
}

.obs {
  margin-top: 0.5rem;
  padding-top: 0.5rem;
  border-top: 1px dashed var(--linea);
}

.vacio {
  padding: 0.9rem;
  background: var(--hueso);
  border: 1px dashed var(--linea-fuerte);
  border-radius: var(--radio);
}

.diagnostico p {
  font-size: 0.94rem;
  line-height: 1.55;
}

.cifras {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.75rem;
  margin-top: 1rem;
  padding-top: 0.9rem;
  border-top: 1px solid var(--linea);
}

.cifras div {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
}

.cifras strong {
  font-size: 1rem;
}

.cifras .total {
  font-family: var(--fuente-display);
  font-size: 1.3rem;
}

.repuestos {
  margin-top: 1.25rem;
  padding-top: 1rem;
  border-top: 1px solid var(--linea);
}

.repuestos-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 0.5rem;
  margin-bottom: 0.5rem;
}

.repuestos-titulo {
  font-family: var(--fuente-sans);
  font-size: 0.84rem;
  font-weight: 700;
  letter-spacing: 0.02em;
}

.detalles {
  margin: 0 0 0.7rem;
  padding: 0;
  list-style: none;
}

.detalle {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.5rem 0;
  border-bottom: 1px solid var(--linea);
}

.detalle-info {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
}

.detalle-info strong {
  font-size: 0.86rem;
}

.detalle-sub {
  font-size: 0.85rem;
  font-variant-numeric: tabular-nums;
}

.quitar {
  display: grid;
  place-items: center;
  width: 1.6rem;
  height: 1.6rem;
  padding: 0;
  background: transparent;
  border: 1px solid var(--linea-fuerte);
  border-radius: var(--radio);
  color: var(--rojo);
  font-size: 1rem;
  line-height: 1;
}

.quitar:hover {
  background: var(--rojo-claro);
}

.agregar {
  display: grid;
  grid-template-columns: 1fr 5rem auto;
  gap: 0.5rem;
  align-items: center;
}

.cantidad {
  text-align: center;
}

.pagos {
  display: flex;
  flex-direction: column;
}

.pago {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  padding: 0.55rem 0;
  border-bottom: 1px solid var(--linea);
}

.pago:last-child {
  border-bottom: 0;
}

.pago-estado {
  padding: 0.14rem 0.45rem;
  background: var(--verde-palido);
  border-radius: 999px;
  color: var(--verde-oscuro);
  font-size: 0.68rem;
  font-weight: 650;
}

.calificacion {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.calificacion p {
  font-size: 0.94rem;
  font-style: italic;
}

.calificar {
  display: flex;
  flex-direction: column;
  gap: 0.7rem;
  align-items: flex-start;
}

.calificar .textarea {
  width: 100%;
}

.lateral-titulo {
  margin-bottom: 0.75rem;
  font-family: var(--fuente-sans);
  font-size: 0.8rem;
  font-weight: 700;
  letter-spacing: 0.03em;
  text-transform: uppercase;
  color: var(--tinta-50);
}

.resumen {
  display: flex;
  flex-direction: column;
  gap: 0.42rem;
  margin: 0;
}

.resumen > div {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 0.75rem;
  font-size: 0.84rem;
}

.resumen dt {
  color: var(--tinta-50);
  font-size: 0.78rem;
}

.resumen dd {
  margin: 0;
  text-align: right;
}

.resumen .fila-total {
  margin-top: 0.35rem;
  padding-top: 0.5rem;
  border-top: 1px solid var(--linea);
  font-size: 1rem;
}

.saldo {
  color: var(--rojo);
  font-weight: 700;
}

.equipo {
  display: flex;
  align-items: center;
  gap: 0.8rem;
}

.equipo-glyph {
  flex: none;
  color: var(--verde);
}

.notas {
  margin-top: 0.6rem;
  padding-top: 0.6rem;
  border-top: 1px dashed var(--linea);
}

.acciones {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.acciones .btn {
  justify-content: flex-start;
}

.citas {
  display: flex;
  flex-direction: column;
  gap: 0.55rem;
  margin: 0;
  padding: 0;
  list-style: none;
}

.citas li {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid var(--linea);
}

.citas li:last-child {
  border-bottom: 0;
  padding-bottom: 0;
}

.citas strong {
  font-size: 0.84rem;
}

@media (max-width: 980px) {
  .detalle {
    grid-template-columns: 1fr;
  }

  .lateral {
    order: 2;
  }
}

@media (max-width: 560px) {
  .bloque-head {
    flex-direction: column;
  }

  .cifras {
    grid-template-columns: 1fr;
  }

  .agregar {
    grid-template-columns: 1fr;
  }
}
</style>
