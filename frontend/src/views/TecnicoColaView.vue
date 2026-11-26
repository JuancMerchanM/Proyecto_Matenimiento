<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { apiErrorMessage } from '@/api/client'
import { citasApi } from '@/api/extra'
import { ordenesApi } from '@/api/ordenes'
import EmptyState from '@/components/EmptyState.vue'
import LoadingBlock from '@/components/LoadingBlock.vue'
import OrderTag from '@/components/OrderTag.vue'
import PageHeader from '@/components/PageHeader.vue'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import type { Cita, EstadoOrden, OrdenResumen } from '@/types'
import { fecha, fechaHora, hora, tipoCitaLabel } from '@/utils/format'

const auth = useAuthStore()
const toast = useToastStore()

const ordenes = ref<OrdenResumen[]>([])
const citas = ref<Cita[]>([])
const cargando = ref(true)
const recargando = ref(false)

const columnas: { estado: EstadoOrden; label: string }[] = [
  { estado: 'RECIBIDO', label: 'Recibido' },
  { estado: 'DIAGNOSTICO', label: 'Diagnóstico' },
  { estado: 'ESPERANDO_APROBACION', label: 'Esperando aprobación' },
  { estado: 'APROBADO', label: 'Aprobado' },
  { estado: 'EN_REPARACION', label: 'En reparación' },
  { estado: 'LISTO', label: 'Listo' },
]

const porEstado = computed(() => {
  const mapa = new Map<EstadoOrden, OrdenResumen[]>()
  for (const columna of columnas) mapa.set(columna.estado, [])
  for (const orden of ordenes.value) {
    mapa.get(orden.estado)?.push(orden)
  }
  return mapa
})

const nombre = computed(() => auth.user?.nombre.split(' ')[0] ?? '')
const proximas = computed(() => citas.value.slice(0, 6))

async function cargar(silencioso = false) {
  if (silencioso) recargando.value = true
  else cargando.value = true
  try {
    const hoy = new Date()
    const desde = hoy.toISOString().slice(0, 10)
    const hasta = new Date(hoy.getTime() + 14 * 86400000).toISOString().slice(0, 10)
    const [pagina, agenda] = await Promise.all([
      ordenesApi.listar({ size: 100 }),
      citasApi.listar(desde, hasta),
    ])
    ordenes.value = pagina.content
    citas.value = agenda
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    cargando.value = false
    recargando.value = false
  }
}

onMounted(() => cargar())
</script>

<template>
  <div>
    <PageHeader
      title="Cola de trabajo"
      :subtitle="`Hola, ${nombre}. Estas son las órdenes que tienes en la mesa.`"
    >
      <button class="btn btn-outline" type="button" :disabled="recargando" @click="cargar(true)">
        {{ recargando ? 'Actualizando…' : 'Actualizar' }}
      </button>
    </PageHeader>

    <div v-if="cargando" class="panel">
      <LoadingBlock :lineas="6" />
    </div>

    <template v-else>
      <div class="tablero" role="region" aria-label="Órdenes por estado">
        <section v-for="columna in columnas" :key="columna.estado" class="columna">
          <header class="columna-head">
            <h2>{{ columna.label }}</h2>
            <span class="contador">{{ porEstado.get(columna.estado)?.length ?? 0 }}</span>
          </header>
          <div class="columna-cuerpo">
            <OrderTag
              v-for="orden in porEstado.get(columna.estado)"
              :key="orden.id"
              :orden="orden"
              :to="`/app/ordenes/${orden.id}`"
            />
            <p v-if="!porEstado.get(columna.estado)?.length" class="vacio-columna">
              Sin órdenes
            </p>
          </div>
        </section>
      </div>

      <section class="agenda">
        <div class="agenda-head">
          <div>
            <h2 class="display-m">Próximas citas</h2>
            <p class="small muted">Los siguientes 14 días.</p>
          </div>
          <RouterLink to="/app/agenda" class="btn btn-ghost btn-sm">Ver agenda →</RouterLink>
        </div>

        <div v-if="proximas.length" class="citas">
          <RouterLink
            v-for="cita in proximas"
            :key="cita.id"
            :to="`/app/ordenes/${cita.ordenId}`"
            class="cita"
          >
            <div class="cita-fecha">
              <strong>{{ fecha(cita.fechaHora) }}</strong>
              <span class="mono">{{ hora(cita.fechaHora) }}</span>
            </div>
            <div class="cita-info">
              <strong>{{ tipoCitaLabel[cita.tipo] }} · {{ cita.codigoOrden }}</strong>
              <span v-if="cita.notas">{{ cita.notas }}</span>
            </div>
            <span class="cita-tecnico">{{ cita.tecnicoNombre }}</span>
          </RouterLink>
        </div>
        <EmptyState
          v-else
          title="Sin citas próximas"
          text="Agenda una visita o una entrega desde la orden correspondiente."
          icono="calendar"
        />
      </section>
    </template>
  </div>
</template>

<style scoped>
.tablero {
  display: flex;
  gap: 0.75rem;
  padding-bottom: 0.75rem;
  overflow-x: auto;
  scroll-snap-type: x proximity;
}

.columna {
  flex: 0 0 17.5rem;
  display: flex;
  flex-direction: column;
  background: color-mix(in srgb, var(--papel) 60%, transparent);
  border: 1px solid var(--linea);
  border-top: 3px solid var(--verde);
  border-radius: var(--radio);
  scroll-snap-align: start;
}

.columna:nth-child(3) {
  border-top-color: var(--mostaza);
}

.columna:nth-child(4) {
  border-top-color: var(--mostaza);
}

.columna:nth-child(5) {
  border-top-color: var(--cobalto);
}

.columna-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  padding: 0.7rem 0.8rem;
  border-bottom: 1px solid var(--linea);
}

.columna-head h2 {
  font-family: var(--fuente-sans);
  font-size: 0.78rem;
  font-weight: 700;
  letter-spacing: 0.01em;
}

.contador {
  display: grid;
  place-items: center;
  min-width: 1.4rem;
  height: 1.4rem;
  padding-inline: 0.3rem;
  background: var(--hueso);
  border: 1px solid var(--linea);
  border-radius: 999px;
  font-size: 0.68rem;
  font-weight: 700;
}

.columna-cuerpo {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  padding: 0.6rem;
  min-height: 8rem;
}

.vacio-columna {
  padding: 1rem 0.3rem;
  color: var(--tinta-50);
  font-size: 0.75rem;
  text-align: center;
}

.agenda {
  margin-top: 2.4rem;
}

.agenda-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1rem;
}

.citas {
  background: var(--papel);
  border: 1px solid var(--linea);
  border-radius: var(--radio);
}

.cita {
  display: grid;
  grid-template-columns: 9rem 1fr auto;
  gap: 1rem;
  align-items: center;
  padding: 0.8rem 1rem;
  border-bottom: 1px solid var(--linea);
  color: inherit;
  text-decoration: none;
}

.cita:last-child {
  border-bottom: 0;
}

.cita:hover {
  background: var(--hueso);
}

.cita-fecha {
  display: flex;
  flex-direction: column;
  gap: 0.05rem;
}

.cita-fecha strong {
  font-size: 0.8rem;
}

.cita-fecha span {
  color: var(--tinta-50);
  font-size: 0.72rem;
}

.cita-info {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
  min-width: 0;
}

.cita-info strong {
  font-size: 0.85rem;
}

.cita-info span {
  overflow: hidden;
  color: var(--tinta-50);
  font-size: 0.76rem;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cita-tecnico {
  color: var(--tinta-50);
  font-size: 0.72rem;
  white-space: nowrap;
}

@media (max-width: 700px) {
  .cita {
    grid-template-columns: 1fr;
    gap: 0.35rem;
  }

  .cita-tecnico {
    display: none;
  }
}
</style>
