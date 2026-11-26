<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import AppButton from '@/components/AppButton.vue'
import { apiErrorMessage } from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'

const auth = useAuthStore()
const toast = useToastStore()
const router = useRouter()

const nombre = ref('')
const email = ref('')
const telefono = ref('')
const password = ref('')
const confirmar = ref('')
const error = ref('')
const enviando = ref(false)

async function crearCuenta() {
  error.value = ''
  if (password.value.length < 8) {
    error.value = 'La contraseña debe tener al menos 8 caracteres.'
    return
  }
  if (password.value !== confirmar.value) {
    error.value = 'Las contraseñas no coinciden.'
    return
  }
  enviando.value = true
  try {
    const usuario = await auth.register({
      nombre: nombre.value.trim(),
      email: email.value.trim(),
      password: password.value,
      telefono: telefono.value.trim() || undefined,
    })
    toast.success(`Cuenta creada. Bienvenida, ${usuario.nombre.split(' ')[0]}.`)
    router.push('/app')
  } catch (e) {
    error.value = apiErrorMessage(e)
  } finally {
    enviando.value = false
  }
}
</script>

<template>
  <section class="registro">
    <div class="registro-grid">
      <aside class="lado">
        <div class="lado-top">
          <RouterLink to="/" class="volver">← Volver al sitio</RouterLink>
          <p class="mono tiny">TALLER 220 · CUENTA NUEVA</p>
        </div>
        <div class="lado-copy">
          <h1 class="display-l">El primer paso es saber qué tiene.</h1>
          <p>
            Registra tus equipos una sola vez y solicita servicio cuando lo necesites. Todo el
            historial queda en tu cuenta.
          </p>
          <ul class="beneficios">
            <li>Diagnóstico y cotización antes de reparar.</li>
            <li>Seguimiento de la orden en tiempo real.</li>
            <li>Garantía de 90 días y repuestos identificados.</li>
          </ul>
        </div>
        <div class="sello-lado">
          <span class="mono">TALLER 220</span>
          <p>Diagnóstico honesto. Reparación con garantía.</p>
        </div>
      </aside>

      <div class="form-wrap">
        <div class="form">
          <div>
            <h2 class="display-m">Crear cuenta de cliente</h2>
            <p class="muted small">
              ¿Ya tienes cuenta?
              <RouterLink to="/login">Inicia sesión</RouterLink>.
            </p>
          </div>

          <form class="stack" @submit.prevent="crearCuenta">
            <div class="field">
              <label class="label" for="nombre">Nombre completo</label>
              <input
                id="nombre"
                v-model="nombre"
                class="input"
                type="text"
                autocomplete="name"
                placeholder="Ana Torres"
                required
              />
            </div>

            <div class="dos">
              <div class="field">
                <label class="label" for="email">Correo</label>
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
                <label class="label" for="telefono">Teléfono <span class="hint">(opcional)</span></label>
                <input
                  id="telefono"
                  v-model="telefono"
                  class="input"
                  type="tel"
                  autocomplete="tel"
                  placeholder="099 000 0000"
                />
              </div>
            </div>

            <div class="dos">
              <div class="field">
                <label class="label" for="password">Contraseña</label>
                <input
                  id="password"
                  v-model="password"
                  class="input"
                  type="password"
                  autocomplete="new-password"
                  placeholder="Mínimo 8 caracteres"
                  required
                />
              </div>
              <div class="field">
                <label class="label" for="confirmar">Repetir contraseña</label>
                <input
                  id="confirmar"
                  v-model="confirmar"
                  class="input"
                  type="password"
                  autocomplete="new-password"
                  placeholder="Otra vez"
                  required
                />
              </div>
            </div>

            <p v-if="error" class="error-text" role="alert">{{ error }}</p>

            <AppButton type="submit" variant="primary" size="lg" block :loading="enviando">
              Crear cuenta y continuar
            </AppButton>
            <p class="hint">
              Al crear tu cuenta podrás registrar equipos y solicitar servicio. No se realiza ningún
              cobro en este paso.
            </p>
          </form>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.registro {
  min-height: calc(100dvh - 4.25rem);
}

.registro-grid {
  display: grid;
  grid-template-columns: 0.92fr 1.08fr;
  min-height: calc(100dvh - 4.25rem);
}

.lado {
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
  max-width: 36ch;
}

.lado-copy h1 {
  margin-bottom: 0.9rem;
  font-size: clamp(2rem, 3.4vw, 3rem);
}

.lado-copy p {
  color: rgba(239, 240, 231, 0.7);
  font-size: 0.95rem;
}

.beneficios {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  margin: 1.3rem 0 0;
  padding: 0;
  list-style: none;
}

.beneficios li {
  position: relative;
  padding-left: 1.3rem;
  color: rgba(239, 240, 231, 0.78);
  font-size: 0.85rem;
}

.beneficios li::before {
  content: '✓';
  position: absolute;
  left: 0;
  color: var(--mostaza);
  font-weight: 750;
}

.sello-lado {
  max-width: 22rem;
  padding-top: 1rem;
  border-top: 1px solid rgba(239, 240, 231, 0.18);
}

.sello-lado .mono {
  color: var(--mostaza);
  font-size: 0.7rem;
  letter-spacing: 0.08em;
}

.sello-lado p {
  margin-top: 0.25rem;
  color: rgba(239, 240, 231, 0.55);
  font-size: 0.78rem;
}

.form-wrap {
  display: grid;
  place-items: center;
  padding: clamp(1.5rem, 5vw, 4rem);
}

.form {
  width: min(100%, 32rem);
  display: flex;
  flex-direction: column;
  gap: 1.6rem;
}

.form h2 {
  margin-bottom: 0.35rem;
}

.dos {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.8rem;
}

@media (max-width: 860px) {
  .registro-grid {
    grid-template-columns: 1fr;
  }

  .lado {
    gap: 1.2rem;
    padding: 1.5rem;
  }

  .lado-copy h1 {
    font-size: 2rem;
  }

  .sello-lado {
    display: none;
  }

  .form-wrap {
    padding: 2rem 1.25rem 3rem;
  }
}

@media (max-width: 520px) {
  .dos {
    grid-template-columns: 1fr;
  }
}
</style>
