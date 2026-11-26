<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { apiErrorMessage } from '@/api/client'
import { ordenesApi } from '@/api/ordenes'
import EmptyState from '@/components/EmptyState.vue'
import LoadingBlock from '@/components/LoadingBlock.vue'
import PageHeader from '@/components/PageHeader.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import type { EstadoOrden, OrdenResumen } from '@/types'
import { estadoLabel, fechaCorta, money, prioridadLabel } from '@/utils/format'

const auth = useAuthStore()
const toast = useToastStore()
const route = useRoute()
const router = useRouter()

const ordenes = ref<OrdenResumen[]>([])
const cargando = ref(true)
const total = ref(0)
const pagina = ref(0)
const tamano = 12

const busqueda = ref('')
const estado = ref<EstadoOrden | ''>('')

const estados: EstadoOrden[] = [
  'RECIBIDO',
  'DIAGNOSTICO',
  'ESPERANDO_APROBACION',
  'APROBADO',
  'EN_REPARACION',
  'LISTO',
  'ENTREGADO',
  'CERRADO',
  'RECHAZADO',
  'CANCELADO',
]

const titulo = computed(() => (auth.esCliente ? 'Mis órdenes' : 'Órdenes de servicio'))
const subtitulo = computed(() => {
  if (auth.esCliente) return 'Cada reparación, su estado y su historial completo.'
  if (auth.esTecnico) return 'Las órdenes que tienes asignadas en la mesa de trabajo.'
  return 'Todas las órdenes del taller, con filtros por estado y búsqueda.'
})

const totalPaginas = computed(() => Math.max(1, Math.ceil(total.value / tamano)))

async function cargar() {
  cargando.value = true
  try {
    const data = await ordenesApi.listar({
      q: busqueda.value.trim() || undefined,
      estado: estado.value,
      page: pagina.value,
      size: tamano,
    })
    ordenes.value = data.content
    total.value = data.totalElements
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    cargando.value = false
  }
}

function filtrar() {
  pagina.value = 0
  cargar()
}

function irPagina(delta: number) {
  const destino = pagina.value + delta
  if (destino < 0 || destino >= totalPaginas.value) return
  pagina.value = destino
  cargar()
}

let temporizador: number | undefined
watch(busqueda, () => {
  window.clearTimeout(temporizador)
  temporizador = window.setTimeout(filtrar, 320)
})

watch(estado, filtrar)

onMounted(() => {
  const inicial = route.query.estado
  if (typeof inicial === 'string' && estados.includes(inicial as EstadoOrden)) {
    estado.value = inicial as EstadoOrden
  }
  cargar()
})
</script>

<template>
  <div>
    <PageHeader :title="titulo" :subtitle="subtitulo">
      <RouterLink v-if="auth.esCliente" to="/app/solicitudes/nueva" class="btn btn-primary">
        Nueva solicitud
      </RouterLink>
    </PageHeader>

    <div class="filtros">
      <div class="buscador">
        <label class="sr-only" for="buscar">Buscar orden</label>
        <input
          id="buscar"
          v-model="busqueda"
          class="input"
          type="search"
          placeholder="Buscar por código, equipo, cliente o falla…"
        />
      </div>
      <div class="selector">
        <label class="sr-only" for="estado">Filtrar por estado</label>
        <select id="estado" v-model="estado" class="select">
          <option value="">Todos los estados</option>
          <option v-for="e in estados" :key="e" :value="e">{{ estadoLabel[e] }}</option>
        </select>
      </div>
      <span class="conteo tiny muted">{{ total }} {{ total === 1 ? 'orden' : 'órdenes' }}</span>
    </div>

    <div v-if="cargando" class="panel">
      <LoadingBlock :lineas="7" />
    </div>

    <template v-else>
      <div v-if="ordenes.length" class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Orden</th>
              <th>Equipo</th>
              <th v-if="!auth.esCliente">Cliente</th>
              <th>Estado</th>
              <th>Prioridad</th>
              <th>Promesa</th>
              <th class="num">Total</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="orden in ordenes"
              :key="orden.id"
              class="fila"
              tabindex="0"
              @click="router.push(`/app/ordenes/${orden.id}`)"
              @keydown.enter="router.push(`/app/ordenes/${orden.id}`)"
            >
              <td>
                <span class="mono codigo">{{ orden.codigo }}</span>
                <div class="tiny muted">Ingreso {{ fechaCorta(orden.fechaRecepcion) }}</div>
              </td>
              <td>
                <div class="equipo">{{ orden.equipo }}</div>
                <div class="tiny muted falla">{{ orden.fallaReportada }}</div>
              </td>
              <td v-if="!auth.esCliente">
                <div class="cliente">{{ orden.clienteNombre }}</div>
                <div v-if="orden.tecnicoNombre" class="tiny muted">{{ orden.tecnicoNombre }}</div>
              </td>
              <td><StatusBadge :estado="orden.estado" size="sm" /></td>
              <td>
                <span class="prioridad" :class="`prio-${orden.prioridad.toLowerCase()}`">
                  {{ prioridadLabel[orden.prioridad] }}
                </span>
              </td>
              <td class="tiny">{{ fechaCorta(orden.fechaPromesa) }}</td>
              <td class="num">
                <div>{{ money(orden.total) }}</div>
                <div v-if="orden.saldo > 0" class="tiny saldo">Saldo {{ money(orden.saldo) }}</div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <EmptyState
        v-else
        title="No hay órdenes con esos filtros"
        :text="
          auth.esCliente
            ? 'Solicita servicio para tu primer equipo y aquí verás el seguimiento.'
            : 'Prueba con otro estado o limpia la búsqueda.'
        "
        icono="tag"
      >
        <RouterLink v-if="auth.esCliente" to="/app/solicitudes/nueva" class="btn btn-primary">
          Solicitar servicio
        </RouterLink>
        <button v-else type="button" class="btn btn-outline" @click="busqueda = ''; estado = ''">
          Limpiar filtros
        </button>
      </EmptyState>

      <nav v-if="totalPaginas > 1" class="paginacion" aria-label="Paginación de órdenes">
        <button
          type="button"
          class="btn btn-outline btn-sm"
          :disabled="pagina === 0"
          @click="irPagina(-1)"
        >
          ← Anterior
        </button>
        <span class="tiny muted">Página {{ pagina + 1 }} de {{ totalPaginas }}</span>
        <button
          type="button"
          class="btn btn-outline btn-sm"
          :disabled="pagina >= totalPaginas - 1"
          @click="irPagina(1)"
        >
          Siguiente →
        </button>
      </nav>
    </template>
  </div>
</template>

<style scoped>
.filtros {
  display: flex;
  align-items: center;
  gap: 0.7rem;
  margin-bottom: 1rem;
  flex-wrap: wrap;
}

.buscador {
  flex: 1 1 18rem;
}

.selector {
  flex: 0 0 13rem;
}

.conteo {
  margin-left: auto;
  white-space: nowrap;
}

.fila {
  cursor: pointer;
}

.fila:focus-visible {
  outline: 2px solid var(--cobalto);
  outline-offset: -2px;
}

.codigo {
  font-weight: 600;
}

.equipo {
  font-size: 0.86rem;
  font-weight: 650;
}

.falla {
  max-width: 24ch;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cliente {
  font-size: 0.84rem;
  font-weight: 600;
}

.prioridad {
  font-size: 0.72rem;
  font-weight: 650;
  letter-spacing: 0.02em;
  text-transform: uppercase;
}

.prio-baja {
  color: var(--tinta-50);
}

.prio-media {
  color: var(--cobalto);
}

.prio-alta {
  color: #8a6100;
}

.prio-urgente {
  color: var(--rojo);
}

.saldo {
  color: var(--rojo);
}

.paginacion {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  margin-top: 1.2rem;
}

@media (max-width: 600px) {
  .selector {
    flex: 1 1 100%;
  }

  .conteo {
    margin-left: 0;
  }
}
</style>
