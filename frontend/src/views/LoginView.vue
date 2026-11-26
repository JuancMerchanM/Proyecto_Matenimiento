<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppButton from '@/components/AppButton.vue'
import { apiErrorMessage } from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'

const auth = useAuthStore()
const toast = useToastStore()
const router = useRouter()
const route = useRoute()

const email = ref('')
const password = ref('')
const mostrar = ref(false)
const error = ref('')
const enviando = ref(false)

const demo = [
  { rol: 'Administrador', email: 'admin@taller220.ec' },
  { rol: 'Técnico', email: 'tecnico@taller220.ec' },
  { rol: 'Cliente', email: 'cliente@taller220.ec' },
]

function usarDemo(correo: string) {
  email.value = correo
  password.value = 'Demo1234!'
  error.value = ''
}

async function entrar() {
  error.value = ''
  enviando.value = true
  try {
    const usuario = await auth.login(email.value.trim(), password.value)
    toast.success(`Bienvenido, ${usuario.nombre.split(' ')[0]}.`)
    const destino = typeof route.query.redirect === 'string' ? route.query.redirect : '/app'
    router.push(destino)
  } catch (e) {
    error.value = apiErrorMessage(e)
  } finally {
    enviando.value = false
  }
}
</script>

<template>
  <section class="auth">
    <div class="auth-grid">
      <aside class="auth-side">
        <div class="lado-top">
          <RouterLink to="/" class="volver">← Volver al sitio</RouterLink>
          <p class="mono tiny">TALLER 220 · ACCESO</p>
        </div>
        <div class="lado-copy">
          <h1 class="display-l">Entra a tu taller.</h1>
          <p>
            Revisa el estado de tus equipos, aprueba cotizaciones y consulta el historial completo
            de cada reparación.
          </p>
        </div>
        <div class="mini-tag">
          <div class="mini-top">
            <span class="mono">OT-2026-0148</span>
            <span class="mini-estado">En reparación</span>
          </div>
          <p class="mini-equipo">Nevera Samsung RT38</p>
          <div class="mini-pie">
            <span>Promesa 28 nov</span>
            <strong>$265,00</strong>
          </div>
        </div>
        <p class="lado-nota">Servicio técnico honesto, con seguimiento en línea.</p>
      </aside>

      <div class="auth-form-wrap">
        <div class="auth-form">
          <div class="form-head">
            <h2 class="display-m">Iniciar sesión</h2>
            <p class="muted small">
              ¿Aún no tienes cuenta?
              <RouterLink to="/registro">Registra tu equipo</RouterLink>.
            </p>
          </div>

          <form class="stack" @submit.prevent="entrar">
            <div class="field">
              <label class="label" for="email">Correo electrónico</label>
              <input
                id="email"
                v-model="email"
                class="input"
                type="email"
                autocomplete="email"
                placeholder="tu@correo.com"
                required
              />
            </div>

            <div class="field">
              <label class="label" for="password">Contraseña</label>
              <div class="campo-password">
                <input
                  id="password"
                  v-model="password"
                  class="input"
                  :type="mostrar ? 'text' : 'password'"
                  autocomplete="current-password"
                  placeholder="••••••••"
                  required
                />
                <button type="button" class="ver" @click="mostrar = !mostrar">
                  {{ mostrar ? 'Ocultar' : 'Mostrar' }}
                </button>
              </div>
            </div>

            <p v-if="error" class="error-text" role="alert">{{ error }}</p>

            <AppButton type="submit" variant="primary" size="lg" block :loading="enviando">
              Entrar
            </AppButton>
          </form>

          <div class="demo">
            <p class="demo-titulo">Cuentas de demostración</p>
            <p class="hint">Contraseña para todas: <span class="mono">Demo1234!</span></p>
            <div class="demo-botones">
              <button
                v-for="cuenta in demo"
                :key="cuenta.email"
                type="button"
                class="demo-btn"
                @click="usarDemo(cuenta.email)"
              >
                <strong>{{ cuenta.rol }}</strong>
                <span>{{ cuenta.email }}</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.auth {
  min-height: calc(100dvh - 4.25rem);
  background: var(--hueso);
}

.auth-grid {
  display: grid;
  grid-template-columns: 0.92fr 1.08fr;
  min-height: calc(100dvh - 4.25rem);
}

.auth-side {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 2rem;
  padding: clamp(1.5rem, 4vw, 3.5rem);
  background: var(--verde-oscuro);
  color: var(--hueso);
}

.volver {
  color: rgba(239, 240, 231, 0.7);
  font-size: 0.82rem;
  font-weight: 600;
  text-decoration: none;
}

.volver:hover {
  color: var(--hueso);
}

.lado-top {
  display: flex;
  flex-direction: column;
  gap: 0.9rem;
}

.lado-top .mono {
  color: var(--mostaza);
  letter-spacing: 0.08em;
}

.lado-copy {
  max-width: 34ch;
}

.lado-copy h1 {
  margin-bottom: 0.9rem;
}

.lado-copy p {
  color: rgba(239, 240, 231, 0.7);
  font-size: 0.95rem;
}

.mini-tag {
  width: min(100%, 21rem);
  padding: 0.85rem 1rem;
  background: var(--papel);
  border: 1.5px solid var(--tinta);
  border-radius: var(--radio);
  color: var(--tinta);
  transform: rotate(-1deg);
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.35);
}

.mini-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  padding-bottom: 0.45rem;
  border-bottom: 1px dashed var(--linea-fuerte);
  font-size: 0.7rem;
}

.mini-estado {
  padding: 0.12rem 0.4rem;
  background: var(--mostaza-palida);
  border: 1px solid #8a6100;
  border-radius: 999px;
  color: #7a5600;
  font-size: 0.64rem;
  font-weight: 650;
}

.mini-equipo {
  margin: 0.5rem 0;
  font-family: var(--fuente-sans);
  font-size: 0.88rem;
  font-weight: 700;
}

.mini-pie {
  display: flex;
  justify-content: space-between;
  gap: 0.5rem;
  padding-top: 0.4rem;
  border-top: 1px solid var(--linea);
  color: var(--tinta-50);
  font-size: 0.7rem;
}

.mini-pie strong {
  color: var(--tinta);
}

.lado-nota {
  color: rgba(239, 240, 231, 0.45);
  font-size: 0.74rem;
}

.auth-form-wrap {
  display: grid;
  place-items: center;
  padding: clamp(1.5rem, 5vw, 4rem);
}

.auth-form {
  width: min(100%, 27rem);
  display: flex;
  flex-direction: column;
  gap: 1.6rem;
}

.form-head h2 {
  margin-bottom: 0.35rem;
}

.campo-password {
  position: relative;
}

.campo-password .input {
  padding-right: 4.5rem;
}

.ver {
  position: absolute;
  top: 50%;
  right: 0.55rem;
  transform: translateY(-50%);
  padding: 0.2rem 0.3rem;
  background: none;
  border: 0;
  color: var(--cobalto);
  font-size: 0.72rem;
  font-weight: 650;
}

.demo {
  padding-top: 1.2rem;
  border-top: 1px solid var(--linea);
}

.demo-titulo {
  font-size: 0.8rem;
  font-weight: 700;
  margin-bottom: 0.2rem;
}

.demo-botones {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.45rem;
  margin-top: 0.65rem;
}

.demo-btn {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
  padding: 0.55rem 0.6rem;
  background: var(--papel);
  border: 1px solid var(--linea-fuerte);
  border-radius: var(--radio);
  text-align: left;
}

.demo-btn:hover {
  background: var(--verde-palido);
  border-color: var(--verde);
}

.demo-btn strong {
  font-size: 0.75rem;
}

.demo-btn span {
  overflow: hidden;
  color: var(--tinta-50);
  font-size: 0.62rem;
  text-overflow: ellipsis;
}

@media (max-width: 860px) {
  .auth-grid {
    grid-template-columns: 1fr;
  }

  .auth-side {
    gap: 1.2rem;
    padding: 1.5rem;
  }

  .lado-copy h1 {
    font-size: 2rem;
  }

  .mini-tag,
  .lado-nota {
    display: none;
  }

  .auth-form-wrap {
    padding: 2rem 1.25rem 3rem;
  }
}

@media (max-width: 420px) {
  .demo-botones {
    grid-template-columns: 1fr;
  }
}
</style>
