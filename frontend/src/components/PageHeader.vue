<script setup lang="ts">
withDefaults(
  defineProps<{
    title: string
    subtitle?: string
    backTo?: string
    backLabel?: string
  }>(),
  { backLabel: 'Volver' },
)
</script>

<template>
  <header class="page-head">
    <div class="texto">
      <RouterLink v-if="backTo" :to="backTo" class="volver">
        <span aria-hidden="true">←</span> {{ backLabel }}
      </RouterLink>
      <h1 class="display-l">{{ title }}</h1>
      <p v-if="subtitle" class="muted">{{ subtitle }}</p>
    </div>
    <div v-if="$slots.default" class="acciones">
      <slot />
    </div>
  </header>
</template>

<style scoped>
.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1.5rem;
  margin-bottom: 1.75rem;
  flex-wrap: wrap;
}

.texto {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.texto p {
  max-width: 58ch;
}

.volver {
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  margin-bottom: 0.25rem;
  color: var(--tinta-70);
  font-size: 0.82rem;
  font-weight: 600;
  text-decoration: none;
}

.volver:hover {
  color: var(--cobalto);
}

.acciones {
  display: flex;
  flex-wrap: wrap;
  gap: 0.6rem;
}
</style>
