<script setup lang="ts">
const props = withDefaults(
  defineProps<{
    modelValue: number
    readonly?: boolean
    size?: number
  }>(),
  { readonly: true, size: 18 },
)

const emit = defineEmits<{ 'update:modelValue': [value: number] }>()

const estrellas = [1, 2, 3, 4, 5]
</script>

<template>
  <div class="estrellas" :aria-label="`${modelValue} de 5 estrellas`" role="img">
    <template v-for="n in estrellas" :key="n">
      <button
        v-if="!readonly"
        type="button"
        class="boton"
        :aria-label="`Calificar con ${n} estrellas`"
        @click="emit('update:modelValue', n)"
      >
        <svg
          :width="size"
          :height="size"
          viewBox="0 0 24 24"
          :fill="n <= modelValue ? 'currentColor' : 'none'"
          stroke="currentColor"
          stroke-width="1.5"
          aria-hidden="true"
        >
          <path d="M12 3l2.7 5.6 6.1.9-4.4 4.3 1 6.1-5.4-2.9-5.4 2.9 1-6.1L3.2 9.5l6.1-.9z" />
        </svg>
      </button>
      <svg
        v-else
        :width="size"
        :height="size"
        viewBox="0 0 24 24"
        :fill="n <= modelValue ? 'currentColor' : 'none'"
        stroke="currentColor"
        stroke-width="1.5"
        aria-hidden="true"
      >
        <path d="M12 3l2.7 5.6 6.1.9-4.4 4.3 1 6.1-5.4-2.9-5.4 2.9 1-6.1L3.2 9.5l6.1-.9z" />
      </svg>
    </template>
  </div>
</template>

<style scoped>
.estrellas {
  display: inline-flex;
  align-items: center;
  gap: 0.1rem;
  color: var(--mostaza);
}

.boton {
  display: inline-flex;
  padding: 0.1rem;
  background: none;
  border: 0;
  color: inherit;
}

.boton:hover {
  transform: scale(1.1);
}
</style>
