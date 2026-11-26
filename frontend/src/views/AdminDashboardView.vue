<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { apiErrorMessage } from '@/api/client'
import { reportesApi } from '@/api/extra'
import EmptyState from '@/components/EmptyState.vue'
import LoadingBlock from '@/components/LoadingBlock.vue'
import PageHeader from '@/components/PageHeader.vue'
import StatusBadge from '@/components/StatusBadge.vue'
import { useToastStore } from '@/stores/toast'
import type { EstadoOrden, Resumen } from '@/types'
import { estadoLabel, fechaCorta, money } from '@/utils/format'

const toast = useToastStore()
const resumen = ref<Resumen | null>(null)
const cargando = ref(true)

const estados: { estado: EstadoOrden; clase: string }[] = [
  { estado: 'RECIBIDO', clase: 'seg-azul' },
  { estado: 'DIAGNOSTICO', clase: 'seg-azul-claro' },
  { estado: 'ESPERANDO_APROBACION', clase: 'seg-mostaza' },
  { estado: 'APROBADO', clase: 'seg-verde' },
  { estado: 'EN_REPARACION', clase: 'seg-mostaza-oscuro' },
  { estado: 'LISTO', clase: 'seg-verde-claro' },
  { estado: 'ENTREGADO', clase: 'seg-tinta' },
  { estado: 'CERRADO', clase: 'seg-tinta-claro' },
]

const totalEstados = computed(() =>
  resumen.value ? estados.reduce((suma, e) => suma + (resumen.value?.porEstado[e.estado] ?? 0), 0) : 0,
)

const segmentos = computed(() =>
  estados
    .map((e) => ({
      ...e,
      cantidad: resumen.value?.porEstado[e.estado] ?? 0,
    }))
    .filter((e) => e.cantidad > 0),
)

const tiempo = computed(() => {
  const horas = resumen.value?.tiempoMedioHoras ?? 0
  if (horas >= 48) return `${(horas / 24).toFixed(1)} días`
  return `${horas.toFixed(1)} h`
})

async function cargar() {
  cargando.value = true
  try {
    resumen.value = await reportesApi.resumen()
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
      title="Panel del taller"
      subtitle="Órdenes, ingresos y stock en una sola lectura."
    >
      <RouterLink to="/app/ordenes" class="btn btn-outline">Gestionar órdenes</RouterLink>
      <RouterLink to="/app/catalogo" class="btn btn-primary">Catálogo</RouterLink>
    </PageHeader>

    <div v-if="cargando" class="panel">
      <LoadingBlock :lineas="6" />
    </div>

    <template v-else-if="resumen">
      <div class="tablero" aria-label="Indicadores del taller">
        <div class="dato">
          <span class="dato-label">Órdenes abiertas</span>
          <strong class="dato-valor">{{ resumen.ordenesAbiertas }}</strong>
          <span class="tiny muted">{{ resumen.ordenesMes }} ingresaron este mes</span>
        </div>
        <div class="dato">
          <span class="dato-label">Ingresos del mes</span>
          <strong class="dato-valor dato-dinero">{{ money(resumen.ingresosMes) }}</strong>
          <span class="tiny muted">Pagos registrados</span>
        </div>
        <div class="dato">
          <span class="dato-label">Tiempo medio de reparación</span>
          <strong class="dato-valor">{{ tiempo }}</strong>
          <span class="tiny muted">Entre recepción y entrega</span>
        </div>
        <div class="dato">
          <span class="dato-label">Satisfacción</span>
          <strong class="dato-valor">
            {{ resumen.satisfaccion ? resumen.satisfaccion.toFixed(1) : '—' }}
            <span class="sobre">/ 5</span>
          </strong>
          <span class="tiny muted">{{ resumen.calificaciones }} calificaciones</span>
        </div>
      </div>

      <section class="panel panel-pad estados">
        <div class="entre">
          <div>
            <h2 class="display-s">Estado del taller</h2>
            <p class="small muted">
              {{ totalEstados }} órdenes en el flujo · {{ resumen.clientes }} clientes ·
              {{ resumen.tecnicos }} técnicos
            </p>
          </div>
          <RouterLink to="/app/ordenes" class="btn btn-ghost btn-sm">Ver órdenes →</RouterLink>
        </div>

        <div v-if="totalEstados" class="barra" role="img" :aria-label="`Distribución de ${totalEstados} órdenes por estado`">
          <span
            v-for="segmento in segmentos"
            :key="segmento.estado"
            class="segmento"
            :class="segmento.clase"
            :style="{ flexGrow: segmento.cantidad }"
            :title="`${estadoLabel[segmento.estado]}: ${segmento.cantidad}`"
          />
        </div>
        <p v-else class="small muted">Todavía no hay órdenes registradas.</p>

        <ul class="leyenda">
          <li v-for="segmento in segmentos" :key="segmento.estado">
            <span class="punto" :class="segmento.clase" aria-hidden="true" />
            <span>{{ estadoLabel[segmento.estado] }}</span>
            <strong>{{ segmento.cantidad }}</strong>
          </li>
        </ul>
      </section>

      <div class="dos-columnas">
        <section>
          <div class="bloque-head">
            <div>
              <h2 class="display-s">Stock bajo</h2>
              <p class="small muted">Repuestos en o por debajo del mínimo.</p>
            </div>
            <RouterLink to="/app/catalogo" class="btn btn-ghost btn-sm">Ir al catálogo →</RouterLink>
          </div>

          <div v-if="resumen.stockBajo.length" class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Repuesto</th>
                  <th>SKU</th>
                  <th class="num">Stock</th>
                  <th class="num">Mínimo</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="repuesto in resumen.stockBajo" :key="repuesto.id">
                  <td>{{ repuesto.nombre }}</td>
                  <td class="mono tiny">{{ repuesto.sku }}</td>
                  <td class="num"><strong class="stock-bajo">{{ repuesto.stock }}</strong></td>
                  <td class="num muted">{{ repuesto.stockMinimo }}</td>
                </tr>
              </tbody>
            </table>
          </div>
          <EmptyState
            v-else
            title="Inventario al día"
            text="Ningún repuesto está por debajo de su mínimo."
            icono="box"
          />
        </section>

        <section>
          <div class="bloque-head">
            <div>
              <h2 class="display-s">Últimas órdenes</h2>
              <p class="small muted">Ingresos recientes al taller.</p>
            </div>
          </div>

          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Orden</th>
                  <th>Equipo</th>
                  <th>Estado</th>
                  <th class="num">Total</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="orden in resumen.recientes" :key="orden.id">
                  <td>
                    <RouterLink :to="`/app/ordenes/${orden.id}`" class="mono tiny">
                      {{ orden.codigo }}
                    </RouterLink>
                    <div class="tiny muted">{{ fechaCorta(orden.fechaRecepcion) }}</div>
                  </td>
                  <td>
                    <div class="equipo-celda">{{ orden.equipo }}</div>
                    <div class="tiny muted">{{ orden.clienteNombre }}</div>
                  </td>
                  <td><StatusBadge :estado="orden.estado" size="sm" /></td>
                  <td class="num">{{ money(orden.total) }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
      </div>

      <div class="accesos">
        <RouterLink to="/app/usuarios" class="acceso">
          <span class="acceso-titulo">Usuarios</span>
          <span class="small muted">Clientes y técnicos</span>
        </RouterLink>
        <RouterLink to="/app/catalogo" class="acceso">
          <span class="acceso-titulo">Catálogo</span>
          <span class="small muted">Tipos, marcas y repuestos</span>
        </RouterLink>
        <RouterLink to="/app/agenda" class="acceso">
          <span class="acceso-titulo">Agenda</span>
          <span class="small muted">Citas del taller</span>
        </RouterLink>
      </div>
    </template>
  </div>
</template>

<style scoped>
.tablero {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  margin-bottom: 2rem;
  background: var(--papel);
  border: 1px solid var(--linea);
  border-radius: var(--radio);
}

.dato {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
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
  line-height: 1.1;
  font-variant-numeric: tabular-nums;
}

.dato-dinero {
  font-size: 1.45rem;
}

.sobre {
  color: var(--tinta-50);
  font-family: var(--fuente-sans);
  font-size: 0.8rem;
  font-weight: 500;
}

.estados {
  margin-bottom: 2rem;
}

.entre {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 1.1rem;
}

.barra {
  display: flex;
  height: 1.15rem;
  overflow: hidden;
  border: 1px solid var(--tinta);
  border-radius: var(--radio);
  background: var(--hueso);
}

.segmento {
  min-width: 3px;
}

.leyenda {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem 1.4rem;
  margin: 1rem 0 0;
  padding: 0;
  list-style: none;
}

.leyenda li {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  color: var(--tinta-70);
  font-size: 0.76rem;
}

.leyenda strong {
  color: var(--tinta);
  font-variant-numeric: tabular-nums;
}

.punto {
  width: 0.55rem;
  height: 0.55rem;
  border-radius: 2px;
}

.seg-azul {
  background: var(--cobalto);
}

.seg-azul-claro {
  background: #6e8cbf;
}

.seg-mostaza {
  background: var(--mostaza);
}

.seg-mostaza-oscuro {
  background: #b97f12;
}

.seg-verde {
  background: var(--verde);
}

.seg-verde-claro {
  background: var(--verde-claro);
}

.seg-tinta {
  background: var(--tinta);
}

.seg-tinta-claro {
  background: #6f756a;
}

.dos-columnas {
  display: grid;
  grid-template-columns: 1fr 1.2fr;
  gap: 2rem;
  margin-bottom: 2rem;
}

.bloque-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 0.85rem;
}

.stock-bajo {
  color: var(--rojo);
}

.equipo-celda {
  font-size: 0.82rem;
  font-weight: 600;
}

.accesos {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  border-top: 1px solid var(--linea);
}

.acceso {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
  padding: 1rem 1.2rem;
  border-left: 1px solid var(--linea);
  color: inherit;
  text-decoration: none;
}

.acceso:first-child {
  border-left: 0;
  padding-left: 0;
}

.acceso:hover {
  background: var(--papel);
}

.acceso-titulo {
  font-family: var(--fuente-display);
  font-size: 1.1rem;
  font-weight: 600;
}

@media (max-width: 1050px) {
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

@media (max-width: 600px) {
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

  .entre,
  .bloque-head {
    align-items: flex-start;
    flex-direction: column;
  }

  .accesos {
    grid-template-columns: 1fr;
  }

  .acceso {
    border-left: 0;
    border-top: 1px solid var(--linea);
    padding-left: 0;
  }

  .acceso:first-child {
    border-top: 0;
  }
}
</style>
