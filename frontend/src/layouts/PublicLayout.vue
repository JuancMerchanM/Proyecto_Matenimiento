<script setup lang="ts">
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
</script>

<template>
  <div class="public">
    <a class="skip-link" href="#contenido">Saltar al contenido</a>
    <header class="cabecera">
      <div class="container barra">
        <RouterLink to="/" class="marca" aria-label="Taller 220, inicio">
          Taller <span class="dos">220</span>
        </RouterLink>
        <nav class="nav" aria-label="Navegación principal">
          <a href="/#servicios">Servicios</a>
          <a href="/#como-funciona">Cómo funciona</a>
          <a href="/#seguimiento">Seguimiento</a>
        </nav>
        <div class="acciones">
          <RouterLink v-if="auth.isAuthenticated" to="/app" class="btn btn-dark btn-sm">
            Ir al panel
          </RouterLink>
          <template v-else>
            <RouterLink to="/login" class="btn btn-ghost btn-sm">Entrar</RouterLink>
            <RouterLink to="/registro" class="btn btn-primary btn-sm">Solicitar servicio</RouterLink>
          </template>
        </div>
      </div>
    </header>

    <main id="contenido">
      <RouterView />
    </main>

    <footer class="pie">
      <div class="container pie-grid">
        <div class="pie-marca">
          <RouterLink to="/" class="marca marca-pie">Taller <span class="dos">220</span></RouterLink>
          <p class="tiny">
            Servicio técnico de electrodomésticos y dispositivos electrónicos. Diagnóstico honesto,
            repuestos con garantía y seguimiento en línea.
          </p>
        </div>
        <div>
          <p class="pie-titulo">Taller</p>
          <ul>
            <li><a href="/#servicios">Qué reparamos</a></li>
            <li><a href="/#como-funciona">Cómo funciona</a></li>
            <li><a href="/#seguimiento">Seguimiento</a></li>
          </ul>
        </div>
        <div>
          <p class="pie-titulo">Cuenta</p>
          <ul>
            <li><RouterLink to="/login">Entrar</RouterLink></li>
            <li><RouterLink to="/registro">Crear cuenta</RouterLink></li>
            <li><RouterLink to="/app">Panel de servicio</RouterLink></li>
          </ul>
        </div>
        <div>
          <p class="pie-titulo">Contacto</p>
          <ul>
            <li><a href="mailto:hola@taller220.ec">hola@taller220.ec</a></li>
            <li><a href="tel:+593991000000">+593 99 100 0000</a></li>
            <li>Quito, Ecuador</li>
          </ul>
        </div>
      </div>
      <div class="container pie-final">
        <span>© {{ new Date().getFullYear() }} Taller 220</span>
        <span class="mono">OT · servicio · garantía</span>
      </div>
    </footer>
  </div>
</template>

<style scoped>
.public {
  display: flex;
  flex-direction: column;
  min-height: 100dvh;
}

.cabecera {
  position: sticky;
  top: 0;
  z-index: 30;
  background: color-mix(in srgb, var(--hueso) 94%, transparent);
  border-bottom: 1px solid var(--linea);
  backdrop-filter: blur(8px);
}

.barra {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1.5rem;
  min-height: 4.25rem;
}

.marca {
  font-family: var(--fuente-display);
  font-size: 1.42rem;
  font-weight: 650;
  letter-spacing: -0.03em;
  color: var(--tinta);
  text-decoration: none;
  white-space: nowrap;
}

.dos {
  color: var(--verde);
  font-style: italic;
}

.nav {
  display: flex;
  gap: 1.6rem;
  margin-left: auto;
}

.nav a {
  color: var(--tinta-70);
  font-size: 0.86rem;
  font-weight: 600;
  text-decoration: none;
}

.nav a:hover {
  color: var(--tinta);
  text-decoration: underline;
  text-decoration-color: var(--mostaza);
  text-decoration-thickness: 3px;
  text-underline-offset: 5px;
}

.acciones {
  display: flex;
  align-items: center;
  gap: 0.35rem;
}

main {
  flex: 1;
}

.pie {
  margin-top: auto;
  padding-top: clamp(2.5rem, 5vw, 4rem);
  background: var(--tinta);
  color: var(--hueso);
}

.pie-grid {
  display: grid;
  grid-template-columns: 1.6fr repeat(3, 1fr);
  gap: 2rem;
  padding-bottom: 2.5rem;
}

.marca-pie {
  color: var(--hueso);
  font-size: 1.5rem;
}

.marca-pie .dos {
  color: var(--mostaza);
}

.pie-marca p {
  max-width: 34ch;
  margin-top: 0.7rem;
  color: rgba(239, 240, 231, 0.62);
  line-height: 1.6;
}

.pie-titulo {
  margin-bottom: 0.65rem;
  color: var(--mostaza);
  font-size: 0.78rem;
  font-weight: 700;
}

.pie ul {
  display: flex;
  flex-direction: column;
  gap: 0.42rem;
  margin: 0;
  padding: 0;
  list-style: none;
}

.pie a,
.pie li {
  color: rgba(239, 240, 231, 0.75);
  font-size: 0.84rem;
  text-decoration: none;
}

.pie a:hover {
  color: var(--hueso);
  text-decoration: underline;
  text-underline-offset: 3px;
}

.pie-final {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  padding-block: 1rem;
  border-top: 1px solid rgba(239, 240, 231, 0.18);
  color: rgba(239, 240, 231, 0.45);
  font-size: 0.75rem;
}

@media (max-width: 900px) {
  .nav {
    display: none;
  }
}

@media (max-width: 760px) {
  .pie-grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 520px) {
  .barra {
    gap: 0.5rem;
  }

  .acciones .btn-ghost {
    display: none;
  }

  .pie-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
}
</style>
