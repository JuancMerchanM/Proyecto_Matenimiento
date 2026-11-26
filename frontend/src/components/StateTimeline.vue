<script setup lang="ts">
import { computed } from 'vue'
import type { EstadoOrden, Historial } from '@/types'
import { estadoLabel, fechaHora } from '@/utils/format'

const props = defineProps<{
  estado: EstadoOrden
  historial: Historial[]
}>()

const pasos: EstadoOrden[] = [
  'RECIBIDO',
  'DIAGNOSTICO',
  'ESPERANDO_APROBACION',
  'APROBADO',
  'EN_REPARACION',
  'LISTO',
  'ENTREGADO',
  'CERRADO',
]

const registros = computed(() => {
  const mapa = new Map<EstadoOrden, Historial>()
  for (const h of props.historial) {
    if (!mapa.has(h.estadoNuevo)) {
      mapa.set(h.estadoNuevo, h)
    }
  }
  return mapa
})

const indiceActual = computed(() => {
  if (props.estado === 'RECHAZADO' || props.estado === 'CANCELADO') return -1
  return pasos.indexOf(props.estado)
})

const finalizado = computed(() => props.estado === 'CERRADO')
</script>

<template>
  <div class="timeline">
    <div v-if="estado === 'RECHAZADO' || estado === 'CANCELADO'" class="alerta">
      <strong>{{ estadoLabel[estado] }}</strong>
      <span>La orden se detuvo. Revisa el historial para conocer el motivo.</span>
    </div>

    <ol class="pasos">
      <li
        v-for="(paso, i) in pasos"
        :key="paso"
        class="paso"
        :class="{
          hecho: i < indiceActual || (finalizado && i <= indiceActual),
          actual: i === indiceActual && !finalizado,
          futuro: i > indiceActual,
        }"
        :aria-current="i === indiceActual ? 'step' : undefined"
      >
        <div class="marca" aria-hidden="true">
          <span class="numero mono">{{ String(i + 1).padStart(2, '0') }}</span>
        </div>
        <div class="contenido">
          <div class="linea">
            <span class="nombre">{{ estadoLabel[paso] }}</span>
            <span v-if="registros.get(paso)" class="fecha mono">
              {{ fechaHora(registros.get(paso)?.fecha) }}
            </span>
          </div>
          <p v-if="registros.get(paso)?.comentario" class="comentario">
            {{ registros.get(paso)?.comentario }}
          </p>
          <p v-if="registros.get(paso)" class="por">por {{ registros.get(paso)?.usuario }}</p>
        </div>
      </li>
    </ol>
  </div>
</template>

<style scoped>
.timeline {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.alerta {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
  padding: 0.7rem 0.85rem;
  background: var(--rojo-claro);
  border: 1px solid var(--rojo);
  border-radius: var(--radio);
  color: var(--rojo);
  font-size: 0.85rem;
}

.pasos {
  margin: 0;
  padding: 0;
  list-style: none;
}

.paso {
  display: grid;
  grid-template-columns: 2.15rem 1fr;
  gap: 0.75rem;
  position: relative;
  padding-bottom: 1.05rem;
}

.paso:not(:last-child)::before {
  content: '';
  position: absolute;
  top: 1.85rem;
  left: 1.05rem;
  bottom: 0;
  width: 1px;
  background: var(--linea);
}

.paso.hecho:not(:last-child)::before {
  background: var(--tinta);
}

.marca {
  display: grid;
  place-items: center;
  width: 2.15rem;
  height: 2.15rem;
  background: var(--hueso);
  border: 1px solid var(--linea-fuerte);
  border-radius: 50%;
  color: var(--tinta-50);
}

.numero {
  font-size: 0.65rem;
}

.hecho .marca {
  background: var(--tinta);
  border-color: var(--tinta);
  color: var(--hueso);
}

.actual .marca {
  background: var(--mostaza);
  border-color: var(--tinta);
  color: var(--tinta);
  animation: stamp-in 0.32s ease-out both;
}

.futuro {
  opacity: 0.52;
}

.contenido {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
  padding-top: 0.15rem;
}

.linea {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 0.75rem;
}

.nombre {
  font-size: 0.9rem;
  font-weight: 650;
}

.actual .nombre {
  color: var(--tinta);
}

.fecha {
  color: var(--tinta-50);
  font-size: 0.68rem;
  white-space: nowrap;
}

.comentario {
  color: var(--tinta-70);
  font-size: 0.82rem;
  line-height: 1.4;
}

.por {
  color: var(--tinta-50);
  font-size: 0.72rem;
}
</style>
