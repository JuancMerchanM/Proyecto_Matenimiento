<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import NavIcon from '@/components/NavIcon.vue'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import { iniciales } from '@/utils/format'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const toast = useToastStore()
const abierto = ref(false)

const items = computed(() => {
  if (auth.esCliente) {
    return [
      { name: 'home', label: 'Inicio', icon: 'home' },
      { name: 'equipos', label: 'Mis equipos', icon: 'fridge' },
      { name: 'ordenes', label: 'Mis órdenes', icon: 'tag' },
      { name: 'nueva-solicitud', label: 'Nueva solicitud', icon: 'plus' },
    ]
  }
  if (auth.esTecnico) {
    return [
      { name: 'home', label: 'Cola de trabajo', icon: 'wrench' },
      { name: 'ordenes', label: 'Mis órdenes', icon: 'tag' },
      { name: 'agenda', label: 'Agenda', icon: 'calendar' },
    ]
  }
  return [
    { name: 'home', label: 'Panel', icon: 'chart' },
    { name: 'ordenes', label: 'Órdenes', icon: 'tag' },
    { name: 'agenda', label: 'Agenda', icon: 'calendar' },
    { name: 'usuarios', label: 'Usuarios', icon: 'users' },
    { name: 'catalogo', label: 'Catálogo', icon: 'box' },
  ]
})

const rolLabel = computed(() => {
  if (auth.esCliente) return 'Cuenta de cliente'
  if (auth.esTecnico) return 'Mesa técnica'
  return 'Administración'
})

function activo(name: string) {
  if (name === 'ordenes') return route.name === 'ordenes' || route.name === 'orden-detalle'
  return route.name === name
}

async function salir() {
  await auth.logout()
  toast.info('Cerraste sesión. Hasta pronto.')
  router.push({ name: 'landing' })
}

watch(abierto, (valor) => {
  document.body.style.overflow = valor ? 'hidden' : ''
})
</script>

<template>
  <div class="shell">
    <a class="skip-link" href="#contenido">Saltar al contenido</a>

    <button
      v-if="abierto"
      class="telon"
      type="button"
      aria-label="Cerrar menú"
      @click="abierto = false"
    />

    <aside class="sidebar" :class="{ abierto }">
      <div class="side-top">
        <RouterLink to="/app" class="marca" @click="abierto = false">
          Taller <span class="dos">220</span>
        </RouterLink>
        <button class="cerrar-movil" type="button" aria-label="Cerrar menú" @click="abierto = false">
          <NavIcon name="close" :size="20" />
        </button>
      </div>

      <p class="rol">{{ rolLabel }}</p>

      <nav class="nav" aria-label="Navegación del panel">
        <RouterLink
          v-for="item in items"
          :key="item.name"
          :to="{ name: item.name }"
          class="nav-item"
          :class="{ activo: activo(item.name) }"
          @click="abierto = false"
        >
          <NavIcon :name="item.icon" :size="19" />
          <span>{{ item.label }}</span>
        </RouterLink>
      </nav>

      <RouterLink
        v-if="auth.esCliente"
        to="/app/solicitudes/nueva"
        class="btn btn-primary btn-block cta"
        @click="abierto = false"
      >
        <NavIcon name="plus" :size="18" />
        Solicitar servicio
      </RouterLink>

      <div class="side-foot">
        <div class="usuario">
          <span class="avatar" aria-hidden="true">{{ iniciales(auth.user?.nombre) }}</span>
          <div class="datos">
            <strong>{{ auth.user?.nombre }}</strong>
            <span>{{ auth.user?.email }}</span>
          </div>
        </div>
        <button type="button" class="salir" @click="salir">
          <NavIcon name="logout" :size="17" />
          Cerrar sesión
        </button>
      </div>
    </aside>

    <div class="contenido">
      <header class="topbar">
        <button type="button" class="menu-btn" aria-label="Abrir menú" @click="abierto = true">
          <NavIcon name="menu" :size="22" />
        </button>
        <RouterLink to="/app" class="marca-movil">Taller <span class="dos">220</span></RouterLink>
        <RouterLink to="/app/ordenes" class="btn btn-outline btn-sm">Órdenes</RouterLink>
      </header>

      <main id="contenido" class="principal">
        <RouterView />
      </main>
    </div>
  </div>
</template>

<style scoped>
.shell {
  min-height: 100dvh;
}

.sidebar {
  position: fixed;
  inset: 0 auto 0 0;
  z-index: 50;
  display: flex;
  flex-direction: column;
  width: 264px;
  padding: 1.35rem 1.15rem;
  background: var(--verde-oscuro);
  color: var(--hueso);
  overflow-y: auto;
}

.side-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
}

.marca {
  font-family: var(--fuente-display);
  font-size: 1.5rem;
  font-weight: 650;
  letter-spacing: -0.03em;
  color: var(--hueso);
  text-decoration: none;
}

.dos {
  color: var(--mostaza);
  font-style: italic;
}

.cerrar-movil {
  display: none;
  padding: 0.3rem;
  background: none;
  border: 0;
  color: var(--hueso);
}

.rol {
  margin-top: 0.25rem;
  color: rgba(239, 240, 231, 0.48);
  font-size: 0.7rem;
  letter-spacing: 0.04em;
}

.nav {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
  margin-top: 1.8rem;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 0.7rem;
  padding: 0.62rem 0.7rem;
  border-left: 3px solid transparent;
  border-radius: 0 var(--radio) var(--radio) 0;
  color: rgba(239, 240, 231, 0.74);
  font-size: 0.89rem;
  font-weight: 550;
  text-decoration: none;
  transition:
    background-color 0.14s ease,
    color 0.14s ease;
}

.nav-item:hover {
  background: rgba(239, 240, 231, 0.08);
  color: var(--hueso);
}

.nav-item.activo {
  background: rgba(239, 240, 231, 0.11);
  border-left-color: var(--mostaza);
  color: var(--hueso);
  font-weight: 650;
}

.cta {
  margin-top: 1.4rem;
}

.side-foot {
  margin-top: auto;
  padding-top: 1.4rem;
  border-top: 1px solid rgba(239, 240, 231, 0.16);
}

.usuario {
  display: flex;
  align-items: center;
  gap: 0.65rem;
  margin-bottom: 0.7rem;
}

.avatar {
  display: grid;
  place-items: center;
  flex: none;
  width: 2.25rem;
  height: 2.25rem;
  background: var(--mostaza);
  border-radius: 50%;
  color: var(--tinta);
  font-size: 0.75rem;
  font-weight: 750;
}

.datos {
  display: flex;
  flex-direction: column;
  min-width: 0;
  line-height: 1.3;
}

.datos strong {
  overflow: hidden;
  font-size: 0.82rem;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.datos span {
  overflow: hidden;
  color: rgba(239, 240, 231, 0.5);
  font-size: 0.68rem;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.salir {
  display: flex;
  align-items: center;
  gap: 0.45rem;
  padding: 0.35rem 0;
  background: none;
  border: 0;
  color: rgba(239, 240, 231, 0.6);
  font-size: 0.78rem;
}

.salir:hover {
  color: var(--hueso);
}

.contenido {
  display: flex;
  flex-direction: column;
  min-height: 100dvh;
  margin-left: 264px;
}

.principal {
  flex: 1;
  width: 100%;
  max-width: 1320px;
  margin: 0 auto;
  padding: clamp(1.25rem, 3vw, 2.5rem);
}

.topbar {
  display: none;
}

.telon {
  position: fixed;
  inset: 0;
  z-index: 45;
  display: none;
  background: rgba(27, 31, 26, 0.5);
  border: 0;
}

@media (max-width: 900px) {
  .sidebar {
    transform: translateX(-100%);
    transition: transform 0.22s ease;
  }

  .sidebar.abierto {
    transform: translateX(0);
    box-shadow: 8px 0 0 rgba(27, 31, 26, 0.25);
  }

  .cerrar-movil {
    display: block;
  }

  .telon {
    display: block;
  }

  .contenido {
    margin-left: 0;
  }

  .topbar {
    position: sticky;
    top: 0;
    z-index: 35;
    display: flex;
    align-items: center;
    gap: 0.6rem;
    padding: 0.65rem 1rem;
    background: color-mix(in srgb, var(--hueso) 94%, transparent);
    border-bottom: 1px solid var(--linea);
    backdrop-filter: blur(8px);
  }

  .menu-btn {
    display: grid;
    place-items: center;
    width: 2.25rem;
    height: 2.25rem;
    padding: 0;
    background: transparent;
    border: 1px solid var(--linea-fuerte);
    border-radius: var(--radio);
  }

  .marca-movil {
    margin-right: auto;
    color: var(--tinta);
    font-family: var(--fuente-display);
    font-size: 1.15rem;
    font-weight: 650;
    text-decoration: none;
  }

  .marca-movil .dos {
    color: var(--verde);
  }

  .principal {
    padding: 1.25rem 1rem 2.5rem;
  }
}
</style>
