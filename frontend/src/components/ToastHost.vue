<script setup lang="ts">
import { useToastStore } from '@/stores/toast'

const toast = useToastStore()

const iconos = {
  success: 'M4 12.5l5 5L20 6.5',
  error: 'M6 6l12 12M18 6L6 18',
  info: 'M12 8h.01M11 12h1v5h1',
}
</script>

<template>
  <div class="toasts" aria-live="polite" aria-atomic="false">
    <TransitionGroup name="toast">
      <div
        v-for="item in toast.items"
        :key="item.id"
        class="toast"
        :class="`toast-${item.tipo}`"
        role="status"
      >
        <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true">
          <path
            :d="iconos[item.tipo]"
            fill="none"
            stroke="currentColor"
            stroke-width="2"
            stroke-linecap="round"
          />
        </svg>
        <span>{{ item.texto }}</span>
        <button type="button" class="cerrar" aria-label="Cerrar aviso" @click="toast.remove(item.id)">
          ×
        </button>
      </div>
    </TransitionGroup>
  </div>
</template>

<style scoped>
.toasts {
  position: fixed;
  right: 1rem;
  bottom: 1rem;
  z-index: 120;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  width: min(100% - 2rem, 24rem);
  pointer-events: none;
}

.toast {
  display: flex;
  align-items: flex-start;
  gap: 0.6rem;
  padding: 0.75rem 0.8rem;
  background: var(--papel);
  border: 1.5px solid var(--tinta);
  border-left-width: 6px;
  border-radius: var(--radio);
  box-shadow: 4px 4px 0 rgba(27, 31, 26, 0.85);
  font-size: 0.88rem;
  pointer-events: auto;
}

.toast svg {
  flex: none;
  margin-top: 0.1rem;
}

.toast-success {
  border-left-color: var(--verde);
}

.toast-error {
  border-left-color: var(--rojo);
}

.toast-info {
  border-left-color: var(--cobalto);
}

.cerrar {
  margin-left: auto;
  padding: 0 0.2rem;
  background: none;
  border: 0;
  font-size: 1.1rem;
  line-height: 1;
}

.toast-enter-active,
.toast-leave-active {
  transition:
    opacity 0.18s ease,
    transform 0.18s ease;
}

.toast-enter-from,
.toast-leave-to {
  opacity: 0;
  transform: translateX(12px);
}
</style>
