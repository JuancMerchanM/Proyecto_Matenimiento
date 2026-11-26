<script setup lang="ts">
withDefaults(defineProps<{ lineas?: number }>(), { lineas: 4 })
</script>

<template>
  <div class="carga" aria-label="Cargando" role="status">
    <div class="skeleton" style="height: 1.6rem; width: 42%" />
    <div v-for="n in lineas" :key="n" class="skeleton" style="height: 0.9rem" />
  </div>
</template>

<style scoped>
.carga {
  display: flex;
  flex-direction: column;
  gap: 0.65rem;
  padding: 1.25rem;
}
</style>
