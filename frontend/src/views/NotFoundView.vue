<script setup lang="ts">
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
</script>

<template>
  <main class="no-encontrado">
    <div class="caja">
      <p class="mono codigo">ERROR 404 · PÁGINA NO ENCONTRADA</p>
      <h1 class="display-xl">Esta orden no existe.</h1>
      <p class="lead">
        La página que buscas se movió, cambió de estado o nunca estuvo aquí. Vuelve al taller y
        sigue desde donde estabas.
      </p>
      <div class="acciones">
        <RouterLink :to="auth.isAuthenticated ? '/app' : '/'" class="btn btn-primary btn-lg">
          {{ auth.isAuthenticated ? 'Volver al panel' : 'Volver al inicio' }}
        </RouterLink>
        <RouterLink to="/login" class="btn btn-outline btn-lg">Iniciar sesión</RouterLink>
      </div>
      <span class="sello" aria-hidden="true">Extraviada</span>
    </div>
  </main>
</template>

<style scoped>
.no-encontrado {
  display: grid;
  place-items: center;
  min-height: 100dvh;
  padding: 2rem 1.25rem;
  background: var(--hueso);
}

.caja {
  position: relative;
  width: min(100%, 38rem);
  padding: clamp(1.5rem, 4vw, 3rem);
  background: var(--papel);
  border: 2px solid var(--tinta);
  border-radius: var(--radio);
  box-shadow: 8px 8px 0 rgba(27, 31, 26, 0.9);
}

.codigo {
  margin-bottom: 1rem;
  color: var(--verde);
  font-size: 0.72rem;
  letter-spacing: 0.08em;
}

h1 {
  margin-bottom: 1rem;
}

.lead {
  margin-bottom: 1.6rem;
}

.acciones {
  display: flex;
  flex-wrap: wrap;
  gap: 0.6rem;
}

.sello {
  position: absolute;
  right: 1.2rem;
  bottom: 1rem;
  padding: 0.2rem 0.5rem;
  border: 2px solid var(--rojo);
  border-radius: 2px;
  color: var(--rojo);
  font-family: var(--fuente-mono);
  font-size: 0.65rem;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  transform: rotate(-7deg);
  opacity: 0.7;
}

@media (max-width: 480px) {
  .sello {
    display: none;
  }
}
</style>
