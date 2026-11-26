<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { apiErrorMessage } from '@/api/client'
import { equiposApi } from '@/api/equipos'
import { ordenesApi } from '@/api/ordenes'
import ApplianceGlyph from '@/components/ApplianceGlyph.vue'
import EmptyState from '@/components/EmptyState.vue'
import LoadingBlock from '@/components/LoadingBlock.vue'
import OrderTag from '@/components/OrderTag.vue'
import PageHeader from '@/components/PageHeader.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import type { Equipo, OrdenResumen } from '@/types'
import { fechaCorta, money } from '@/utils/format'

const auth = useAuthStore()
const toast = useToastStore()

const equipos = ref<Equipo[]>([])
const ordenes = ref<OrdenResumen[]>([])
const cargando = ref(true)

const finales = ['CERRADO', 'RECHAZADO', 'CANCELADO']

const nombre = computed(() => auth.user?.nombre.split(' ')[0] ?? '')
const activas = computed(() => ordenes.value.filter((o) => !finales.includes(o.estado)))
const completadas = computed(() => ordenes.value.filter((o) => o.estado === 'CERRADO'))
const proxima = computed(() =>
  activas.value
    .filter((o) => o.fechaPromesa)
    .sort((a, b) => (a.fechaPromesa ?? '').localeCompare(b.fechaPromesa ?? ''))[0],
)

const saludo = computed(() => {
  const hora = new Date().getHours()
  if (hora < 12) return 'Buenos días'
  if (hora < 19) return 'Buenas tardes'
  return 'Buenas noches'
})

async function cargar() {
  cargando.value = true
  try {
    const [listaEquipos, paginaOrdenes] = await Promise.all([
      equiposApi.listar(),
      ordenesApi.listar({ size: 30 }),
    ])
    equipos.value = listaEquipos
    ordenes.value = paginaOrdenes.content
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    cargando.value = false
  }
}

onMounted(cargar)
</script>

<template>
  <div>
    <PageHeader
      :title="`${saludo}, ${nombre}.`"
      subtitle="Esto es lo que está pasando con tus equipos en el taller."
    >
      <RouterLink to="/app/solicitudes/nueva" class="btn btn-primary">Solicitar servicio</RouterLink>
    </PageHeader>

    <div v-if="cargando" class="panel">
      <LoadingBlock :lineas="5" />
    </div>

    <template v-else>
      <div class="tablero" aria-label="Resumen de tu cuenta">
        <div class="dato">
          <span class="dato-label">Equipos registrados</span>
          <strong class="dato-valor">{{ equipos.length }}</strong>
        </div>
        <div class="dato">
          <span class="dato-label">Órdenes activas</span>
          <strong class="dato-valor">{{ activas.length }}</strong>
        </div>
        <div class="dato">
          <span class="dato-label">Servicios completados</span>
          <strong class="dato-valor">{{ completadas.length }}</strong>
        </div>
        <div class="dato">
          <span class="dato-label">Próxima promesa</span>
          <strong class="dato-valor dato-fecha">
            {{ proxima?.fechaPromesa ? fechaCorta(proxima.fechaPromesa) : '—' }}
          </strong>
          <span v-if="proxima" class="tiny muted">{{ proxima.equipo }}</span>
        </div>
      </div>

      <section class="bloque">
        <div class="bloque-head">
          <div>
            <h2 class="display-m">En el taller ahora</h2>
            <p class="small muted">Cada cambio de estado queda registrado.</p>
          </div>
          <RouterLink to="/app/ordenes" class="btn btn-ghost btn-sm">Ver todas →</RouterLink>
        </div>

        <div v-if="activas.length" class="rejilla-tags">
          <OrderTag
            v-for="orden in activas.slice(0, 6)"
            :key="orden.id"
            :orden="orden"
            :to="`/app/ordenes/${orden.id}`"
          />
        </div>
        <EmptyState
          v-else
          title="Nada en reparación por ahora"
          text="Cuando solicites servicio, tu orden aparecerá aquí con su estado y fecha promesa."
          icono="plug"
        >
          <RouterLink to="/app/solicitudes/nueva" class="btn btn-primary">Solicitar servicio</RouterLink>
        </EmptyState>
      </section>

      <div class="dos-columnas">
        <section class="bloque">
          <div class="bloque-head">
            <div>
              <h2 class="display-s">Tus equipos</h2>
              <p class="small muted">Registrados en tu cuenta.</p>
            </div>
            <RouterLink to="/app/equipos" class="btn btn-ghost btn-sm">Gestionar →</RouterLink>
          </div>

          <div v-if="equipos.length" class="equipos">
            <RouterLink
              v-for="equipo in equipos.slice(0, 5)"
              :key="equipo.id"
              to="/app/equipos"
              class="equipo"
            >
              <ApplianceGlyph :type="equipo.icono" :size="42" class="equipo-glyph" />
              <div class="equipo-info">
                <strong>{{ equipo.tipoEquipo }} {{ equipo.marca }}</strong>
                <span>{{ equipo.modelo }} · <span class="mono">{{ equipo.numeroSerie }}</span></span>
              </div>
              <span class="equipo-ordenes">{{ equipo.ordenes }} {{ equipo.ordenes === 1 ? 'orden' : 'órdenes' }}</span>
            </RouterLink>
          </div>
          <EmptyState
            v-else
            title="Aún no tienes equipos"
            text="Agrega tu primer electrodoméstico para poder solicitar servicio."
            icono="fridge"
          >
            <RouterLink to="/app/equipos" class="btn btn-outline">Registrar equipo</RouterLink>
          </EmptyState>
        </section>

        <section class="bloque">
          <div class="bloque-head">
            <div>
              <h2 class="display-s">Últimas entregas</h2>
              <p class="small muted">Servicios cerrados y calificados.</p>
            </div>
          </div>

          <div v-if="completadas.length" class="entregas">
            <RouterLink
              v-for="orden in completadas.slice(0, 5)"
              :key="orden.id"
              :to="`/app/ordenes/${orden.id}`"
              class="entrega"
            >
              <div class="entrega-top">
                <span class="mono tiny">{{ orden.codigo }}</span>
                <StatusBadge :estado="orden.estado" size="sm" />
              </div>
              <p>{{ orden.equipo }}</p>
              <div class="entrega-pie">
                <span class="tiny muted">{{ fechaCorta(orden.fechaRecepcion) }}</span>
                <strong>{{ money(orden.total) }}</strong>
              </div>
            </RouterLink>
          </div>
          <EmptyState
            v-else
            title="Todavía no hay entregas"
            text="Cuando se complete tu primer servicio, verás aquí su historial y garantía."
            icono="tag"
          />
        </section>
      </div>
    </template>
  </div>
</template>

<style scoped>
.tablero {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  margin-bottom: 2.2rem;
  background: var(--papel);
  border: 1px solid var(--linea);
  border-radius: var(--radio);
}

.dato {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
  padding: 1rem 1.2rem;
  border-left: 1px solid var(--linea);
}

.dato:first-child {
  border-left: 0;
}

.dato-label {
  color: var(--tinta-50);
  font-size: 0.7rem;
  font-weight: 650;
}

.dato-valor {
  font-family: var(--fuente-display);
  font-size: 1.9rem;
  font-weight: 600;
  line-height: 1;
  font-variant-numeric: tabular-nums;
}

.dato-fecha {
  font-size: 1.3rem;
  line-height: 1.3;
}

.bloque {
  margin-bottom: 2.2rem;
}

.bloque-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1rem;
}

.rejilla-tags {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(15.5rem, 1fr));
  gap: 0.9rem;
}

.dos-columnas {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 2rem;
}

.equipos,
.entregas {
  display: flex;
  flex-direction: column;
  background: var(--papel);
  border: 1px solid var(--linea);
  border-radius: var(--radio);
}

.equipo {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 0.8rem 1rem;
  border-bottom: 1px solid var(--linea);
  color: inherit;
  text-decoration: none;
}

.equipo:last-child {
  border-bottom: 0;
}

.equipo:hover {
  background: var(--hueso);
}

.equipo-glyph {
  flex: none;
  color: var(--verde);
}

.equipo-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
  flex: 1;
}

.equipo-info strong {
  font-size: 0.86rem;
}

.equipo-info span {
  overflow: hidden;
  color: var(--tinta-50);
  font-size: 0.75rem;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.equipo-ordenes {
  color: var(--tinta-50);
  font-size: 0.7rem;
  white-space: nowrap;
}

.entrega {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
  padding: 0.75rem 1rem;
  border-bottom: 1px solid var(--linea);
  color: inherit;
  text-decoration: none;
}

.entrega:last-child {
  border-bottom: 0;
}

.entrega:hover {
  background: var(--hueso);
}

.entrega-top,
.entrega-pie {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
}

.entrega p {
  font-size: 0.85rem;
  font-weight: 650;
}

.entrega-pie strong {
  font-size: 0.8rem;
}

@media (max-width: 1000px) {
  .tablero {
    grid-template-columns: 1fr 1fr;
  }

  .dato:nth-child(3) {
    border-left: 0;
    border-top: 1px solid var(--linea);
  }

  .dato:nth-child(4) {
    border-top: 1px solid var(--linea);
  }

  .dos-columnas {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .tablero {
    grid-template-columns: 1fr;
  }

  .dato {
    border-left: 0;
    border-top: 1px solid var(--linea);
  }

  .dato:first-child {
    border-top: 0;
  }

  .bloque-head {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
