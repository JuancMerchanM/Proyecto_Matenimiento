<script setup lang="ts">
import ApplianceGlyph from '@/components/ApplianceGlyph.vue'

withDefaults(
  defineProps<{
    title: string
    text?: string
    icono?: string
  }>(),
  { icono: 'plug' },
)
</script>

<template>
  <div class="empty">
    <ApplianceGlyph :type="icono" :size="64" class="glyph" />
    <h3 class="display-s">{{ title }}</h3>
    <p v-if="text" class="muted small">{{ text }}</p>
    <div v-if="$slots.default" class="acciones">
      <slot />
    </div>
  </div>
</template>

<style scoped>
.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.6rem;
  padding: clamp(2rem, 5vw, 3.5rem) 1.5rem;
  background: color-mix(in srgb, var(--papel) 72%, transparent);
  border: 1px dashed var(--linea-fuerte);
  border-radius: var(--radio);
  text-align: center;
}

.glyph {
  color: var(--verde);
  opacity: 0.8;
}

.empty p {
  max-width: 38ch;
}

.acciones {
  margin-top: 0.6rem;
}
</style>
