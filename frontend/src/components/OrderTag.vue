<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink } from 'vue-router'
import StatusBadge from '@/components/StatusBadge.vue'
import type { OrdenResumen } from '@/types'
import { fechaCorta, money } from '@/utils/format'

const props = defineProps<{
  orden: OrdenResumen
  to?: string
}>()

const componente = computed(() => (props.to ? RouterLink : 'article'))
</script>

<template>
  <component :is="componente" :to="to" class="order-tag" :class="{ enlace: !!to }">
    <div class="tag-inner">
      <span class="hole" aria-hidden="true" />
      <div class="tag-top">
        <span class="codigo mono">{{ orden.codigo }}</span>
        <StatusBadge :estado="orden.estado" size="sm" />
      </div>
      <h3 class="equipo">{{ orden.equipo }}</h3>
      <p class="falla">{{ orden.fallaReportada }}</p>
      <div class="meta">
        <span>Ingreso {{ fechaCorta(orden.fechaRecepcion) }}</span>
        <span v-if="orden.fechaPromesa">Promesa {{ fechaCorta(orden.fechaPromesa) }}</span>
      </div>
      <div class="pie">
        <span class="tecnico">{{ orden.tecnicoNombre ?? 'Sin técnico asignado' }}</span>
        <strong class="monto">{{ money(orden.total) }}</strong>
      </div>
    </div>
  </component>
</template>

<style scoped>
.order-tag {
  display: block;
  padding: 1.5px;
  background: var(--tinta);
  color: var(--tinta);
  text-decoration: none;
  clip-path: polygon(0 0, calc(100% - 16px) 0, 100% 16px, 100% 100%, 0 100%);
  filter: drop-shadow(3px 3px 0 rgba(27, 31, 26, 0.16));
  transition:
    transform 0.16s ease,
    filter 0.16s ease;
}

.enlace:hover {
  transform: translateY(-2px) rotate(-0.3deg);
  filter: drop-shadow(5px 5px 0 rgba(27, 31, 26, 0.28));
}

.tag-inner {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
  height: 100%;
  padding: 0.85rem 1rem 0.9rem 1.55rem;
  background: var(--papel);
  clip-path: polygon(0 0, calc(100% - 16px) 0, 100% 16px, 100% 100%, 0 100%);
}

.hole {
  position: absolute;
  top: 1rem;
  left: 0.55rem;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--hueso);
  box-shadow: inset 0 1px 1px rgba(27, 31, 26, 0.5);
}

.tag-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  padding-bottom: 0.45rem;
  border-bottom: 1px dashed var(--linea-fuerte);
}

.codigo {
  font-size: 0.72rem;
  font-weight: 600;
  letter-spacing: 0.02em;
}

.equipo {
  font-family: var(--fuente-sans);
  font-size: 0.98rem;
  font-weight: 700;
  line-height: 1.25;
  letter-spacing: 0;
}

.falla {
  display: -webkit-box;
  overflow: hidden;
  color: var(--tinta-70);
  font-size: 0.82rem;
  line-height: 1.4;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.meta {
  display: flex;
  flex-wrap: wrap;
  gap: 0.2rem 0.9rem;
  margin-top: auto;
  color: var(--tinta-50);
  font-size: 0.72rem;
}

.pie {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  padding-top: 0.45rem;
  border-top: 1px solid var(--linea);
}

.tecnico {
  overflow: hidden;
  font-size: 0.76rem;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.monto {
  font-size: 0.85rem;
  font-variant-numeric: tabular-nums;
}
</style>
