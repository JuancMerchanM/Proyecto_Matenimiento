<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { apiErrorMessage } from '@/api/client'
import { citasApi, usuariosApi } from '@/api/extra'
import { ordenesApi } from '@/api/ordenes'
import AppButton from '@/components/AppButton.vue'
import AppModal from '@/components/AppModal.vue'
import EmptyState from '@/components/EmptyState.vue'
import LoadingBlock from '@/components/LoadingBlock.vue'
import PageHeader from '@/components/PageHeader.vue'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import type { Cita, OrdenResumen, TipoCita, Usuario } from '@/types'
import { fecha, hora, tipoCitaLabel } from '@/utils/format'

const auth = useAuthStore()
const toast = useToastStore()

const citas = ref<Cita[]>([])
const ordenes = ref<OrdenResumen[]>([])
const tecnicos = ref<Usuario[]>([])
const cargando = ref(true)
const guardando = ref(false)

const modal = ref(false)
const ordenId = ref<number | ''>('')
const tecnicoId = ref<number | ''>('')
const fechaHora = ref('')
const tipo = ref<TipoCita>('RECEPCION')
const notas = ref('')

const finales = ['CERRADO', 'RECHAZADO', 'CANCELADO']

const ordenesAbiertas = computed(() => ordenes.value.filter((o) => !finales.includes(o.estado)))

const grupos = computed(() => {
  const mapa = new Map<string, Cita[]>()
  for (const cita of citas.value) {
    const dia = cita.fechaHora.slice(0, 10)
    const lista = mapa.get(dia) ?? []
    lista.push(cita)
    mapa.set(dia, lista)
  }
  return Array.from(mapa.entries()).sort(([a], [b]) => a.localeCompare(b))
})

const esHoy = (dia: string) => dia === new Date().toISOString().slice(0, 10)

async function cargar() {
  cargando.value = true
  try {
    const hoy = new Date()
    const desde = hoy.toISOString().slice(0, 10)
    const hasta = new Date(hoy.getTime() + 30 * 86400000).toISOString().slice(0, 10)
    const [listaCitas, paginaOrdenes, listaTecnicos] = await Promise.all([
      citasApi.listar(desde, hasta),
      ordenesApi.listar({ size: 100 }),
      usuariosApi.tecnicos(),
    ])
    citas.value = listaCitas
    ordenes.value = paginaOrdenes.content
    tecnicos.value = listaTecnicos
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    cargando.value = false
  }
}

function abrirNueva() {
  const manana = new Date(Date.now() + 86400000)
  manana.setHours(9, 0, 0, 0)
  const local = new Date(manana.getTime() - manana.getTimezoneOffset() * 60000)
  fechaHora.value = local.toISOString().slice(0, 16)
  tipo.value = 'RECEPCION'
  notas.value = ''
  ordenId.value = ''
  tecnicoId.value = auth.esTecnico ? (auth.user?.id ?? '') : ''
  modal.value = true
}

async function guardar() {
  if (!ordenId.value || !tecnicoId.value || !fechaHora.value) {
    toast.error('Completa la orden, el técnico y la fecha.')
    return
  }
  guardando.value = true
  try {
    await citasApi.crear({
      ordenId: Number(ordenId.value),
      tecnicoId: Number(tecnicoId.value),
      fechaHora: `${fechaHora.value}:00`,
      tipo: tipo.value,
      notas: notas.value.trim() || undefined,
    })
    toast.success('Cita agendada.')
    modal.value = false
    await cargar()
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    guardando.value = false
  }
}

async function eliminar(cita: Cita) {
  if (!window.confirm('¿Cancelar esta cita de la agenda?')) return
  try {
    await citasApi.eliminar(cita.id)
    toast.info('Cita cancelada.')
    await cargar()
  } catch (e) {
    toast.error(apiErrorMessage(e))
  }
}

onMounted(cargar)
</script>

<template>
  <div>
    <PageHeader
      title="Agenda del taller"
      subtitle="Recepciones, visitas técnicas y entregas de los próximos 30 días."
    >
      <button type="button" class="btn btn-primary" @click="abrirNueva">Agendar cita</button>
    </PageHeader>

    <div v-if="cargando" class="panel">
      <LoadingBlock :lineas="6" />
    </div>

    <template v-else>
      <div v-if="grupos.length" class="dias">
        <section v-for="[dia, lista] in grupos" :key="dia" class="dia panel">
          <header class="dia-head">
            <div class="dia-fecha">
              <h2 class="display-s">{{ fecha(dia) }}</h2>
              <span v-if="esHoy(dia)" class="hoy">Hoy</span>
            </div>
            <span class="tiny muted">{{ lista.length }} {{ lista.length === 1 ? 'cita' : 'citas' }}</span>
          </header>

          <ul class="citas">
            <li v-for="cita in lista" :key="cita.id" class="cita">
              <span class="cita-hora mono">{{ hora(cita.fechaHora) }}</span>
              <div class="cita-info">
                <RouterLink :to="`/app/ordenes/${cita.ordenId}`" class="cita-orden">
                  {{ tipoCitaLabel[cita.tipo] }} · {{ cita.codigoOrden }}
                </RouterLink>
                <span class="tiny muted">{{ cita.tecnicoNombre }}</span>
                <span v-if="cita.notas" class="tiny muted notas">{{ cita.notas }}</span>
              </div>
              <button
                type="button"
                class="btn btn-ghost btn-sm"
                aria-label="Cancelar cita"
                @click="eliminar(cita)"
              >
                Cancelar
              </button>
            </li>
          </ul>
        </section>
      </div>

      <EmptyState
        v-else
        title="Agenda libre"
        text="No hay citas en los próximos 30 días. Agenda una recepción, visita o entrega."
        icono="calendar"
      >
        <button type="button" class="btn btn-primary" @click="abrirNueva">Agendar cita</button>
      </EmptyState>
    </template>

    <AppModal
      :open="modal"
      title="Nueva cita"
      subtitle="Coordina la recepción, la visita o la entrega del equipo."
      @close="modal = false"
    >
      <form class="stack" @submit.prevent="guardar">
        <div class="field">
          <label class="label" for="orden">Orden de servicio</label>
          <select id="orden" v-model="ordenId" class="select" required>
            <option value="">Selecciona una orden abierta…</option>
            <option v-for="orden in ordenesAbiertas" :key="orden.id" :value="orden.id">
              {{ orden.codigo }} · {{ orden.equipo }} · {{ orden.clienteNombre }}
            </option>
          </select>
        </div>

        <div class="dos">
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
            <label class="label" for="tipo">Tipo de cita</label>
            <select id="tipo" v-model="tipo" class="select">
              <option value="RECEPCION">Recepción</option>
              <option value="VISITA">Visita técnica</option>
              <option value="ENTREGA">Entrega</option>
            </select>
          </div>
        </div>

        <div class="field">
          <label class="label" for="fecha">Fecha y hora</label>
          <input id="fecha" v-model="fechaHora" class="input" type="datetime-local" required />
        </div>

        <div class="field">
          <label class="label" for="notas">Notas <span class="hint">(opcional)</span></label>
          <textarea id="notas" v-model="notas" class="textarea" maxlength="300" />
        </div>
      </form>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="modal = false">Cancelar</button>
        <AppButton :loading="guardando" @click="guardar">Agendar</AppButton>
      </template>
    </AppModal>
  </div>
</template>

<style scoped>
.dias {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.dia-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  padding: 0.8rem 1rem;
  border-bottom: 1px solid var(--linea);
}

.dia-fecha {
  display: flex;
  align-items: baseline;
  gap: 0.6rem;
}

.dia-fecha h2 {
  font-size: 1.15rem;
  letter-spacing: 0;
}

.hoy {
  padding: 0.1rem 0.45rem;
  background: var(--mostaza);
  border: 1px solid var(--tinta);
  border-radius: 999px;
  font-size: 0.65rem;
  font-weight: 700;
  text-transform: uppercase;
}

.citas {
  margin: 0;
  padding: 0;
  list-style: none;
}

.cita {
  display: grid;
  grid-template-columns: 4rem 1fr auto;
  align-items: center;
  gap: 1rem;
  padding: 0.7rem 1rem;
  border-bottom: 1px solid var(--linea);
}

.cita:last-child {
  border-bottom: 0;
}

.cita-hora {
  font-size: 0.85rem;
  font-weight: 600;
}

.cita-info {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
  min-width: 0;
}

.cita-orden {
  color: var(--tinta);
  font-size: 0.86rem;
  font-weight: 650;
  text-decoration: none;
}

.cita-orden:hover {
  color: var(--cobalto);
}

.notas {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dos {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.8rem;
}

@media (max-width: 600px) {
  .cita {
    grid-template-columns: 3.2rem 1fr;
  }

  .cita .btn {
    grid-column: 2;
    justify-self: start;
  }

  .dos {
    grid-template-columns: 1fr;
  }
}
</style>
