<script setup lang="ts">
import { nextTick, onMounted, onUnmounted, ref, watch } from 'vue'

const props = withDefaults(
  defineProps<{
    open: boolean
    title: string
    subtitle?: string
    size?: 'sm' | 'md' | 'lg'
  }>(),
  { size: 'md' },
)

const emit = defineEmits<{ close: [] }>()
const dialog = ref<HTMLElement | null>(null)
const titleId = `modal-${Math.random().toString(36).slice(2, 9)}`

watch(
  () => props.open,
  async (abierto) => {
    if (abierto) {
      document.body.style.overflow = 'hidden'
      await nextTick()
      const first = dialog.value?.querySelector<HTMLElement>(
        'input, select, textarea, button:not([data-close]), a[href]',
      )
      first?.focus()
    } else {
      document.body.style.overflow = ''
    }
  },
)

function alTeclear(event: KeyboardEvent) {
  if (event.key === 'Escape' && props.open) {
    emit('close')
  }
}

onMounted(() => document.addEventListener('keydown', alTeclear))
onUnmounted(() => {
  document.removeEventListener('keydown', alTeclear)
  document.body.style.overflow = ''
})
</script>

<template>
  <Teleport to="body">
    <Transition name="modal">
      <div v-if="open" class="overlay" @mousedown.self="emit('close')">
        <section
          ref="dialog"
          class="dialog"
          :class="`dialog-${size}`"
          role="dialog"
          aria-modal="true"
          :aria-labelledby="titleId"
        >
          <header class="dialog-head">
            <div>
              <h2 :id="titleId" class="display-s">{{ title }}</h2>
              <p v-if="subtitle" class="muted small">{{ subtitle }}</p>
            </div>
            <button class="cerrar" type="button" data-close aria-label="Cerrar" @click="emit('close')">
              <svg viewBox="0 0 24 24" width="20" height="20" aria-hidden="true">
                <path d="M6 6l12 12M18 6L6 18" fill="none" stroke="currentColor" stroke-width="2" />
              </svg>
            </button>
          </header>
          <div class="dialog-body">
            <slot />
          </div>
          <footer v-if="$slots.footer" class="dialog-foot">
            <slot name="footer" />
          </footer>
        </section>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped>
.overlay {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: grid;
  place-items: center;
  padding: 1rem;
  background: rgba(27, 31, 26, 0.55);
  backdrop-filter: blur(2px);
}

.dialog {
  width: min(100%, 34rem);
  max-height: calc(100vh - 2rem);
  overflow: auto;
  background: var(--papel);
  border: 1.5px solid var(--tinta);
  border-radius: var(--radio);
  box-shadow: 7px 7px 0 rgba(27, 31, 26, 0.9);
}

.dialog-sm {
  width: min(100%, 26rem);
}

.dialog-lg {
  width: min(100%, 46rem);
}

.dialog-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
  padding: 1.1rem 1.25rem;
  border-bottom: 1px solid var(--linea);
}

.cerrar {
  display: grid;
  place-items: center;
  width: 2rem;
  height: 2rem;
  padding: 0;
  background: transparent;
  border: 1px solid var(--linea);
  border-radius: var(--radio);
}

.cerrar:hover {
  background: var(--hueso);
}

.dialog-body {
  padding: 1.25rem;
}

.dialog-foot {
  display: flex;
  justify-content: flex-end;
  gap: 0.6rem;
  padding: 1rem 1.25rem;
  border-top: 1px solid var(--linea);
  background: var(--hueso);
}

.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.18s ease;
}

.modal-enter-active .dialog,
.modal-leave-active .dialog {
  transition:
    transform 0.18s ease,
    opacity 0.18s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

.modal-enter-from .dialog,
.modal-leave-to .dialog {
  opacity: 0;
  transform: translateY(10px) scale(0.99);
}
</style>
