<script setup lang="ts">
import { computed } from 'vue'
import type { EstadoOrden } from '@/types'
import { estadoLabel, estadoTono } from '@/utils/format'

const props = withDefaults(
  defineProps<{
    estado: EstadoOrden
    size?: 'sm' | 'md'
  }>(),
  { size: 'md' },
)

const tono = computed(() => estadoTono[props.estado])
</script>

<template>
  <span class="badge" :class="[`tono-${tono}`, size === 'sm' ? 'badge-sm' : '']">
    <span class="punto" aria-hidden="true" />
    {{ estadoLabel[estado] }}
  </span>
</template>

<style scoped>
.badge {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.24rem 0.55rem;
  border: 1px solid currentColor;
  border-radius: 999px;
  font-size: 0.78rem;
  font-weight: 650;
  line-height: 1.2;
  white-space: nowrap;
}

.badge-sm {
  padding: 0.16rem 0.45rem;
  font-size: 0.7rem;
}

.punto {
  width: 0.42rem;
  height: 0.42rem;
  border-radius: 50%;
  background: currentColor;
}

.tono-neutro {
  color: var(--tinta-70);
}

.tono-azul {
  color: var(--cobalto);
}

.tono-amarillo {
  color: #8a6100;
  background: var(--mostaza-palida);
}

.tono-verde {
  color: var(--verde-oscuro);
  background: var(--verde-palido);
}

.tono-rojo {
  color: var(--rojo);
  background: var(--rojo-claro);
}

.tono-tinta {
  color: var(--hueso);
  background: var(--tinta);
  border-color: var(--tinta);
}
</style>
