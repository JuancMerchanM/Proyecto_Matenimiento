<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { apiErrorMessage } from '@/api/client'
import { equiposApi } from '@/api/equipos'
import { ordenesApi } from '@/api/ordenes'
import AppButton from '@/components/AppButton.vue'
import ApplianceGlyph from '@/components/ApplianceGlyph.vue'
import EmptyState from '@/components/EmptyState.vue'
import LoadingBlock from '@/components/LoadingBlock.vue'
import PageHeader from '@/components/PageHeader.vue'
import { useToastStore } from '@/stores/toast'
import type { Equipo, Prioridad } from '@/types'

const router = useRouter()
const toast = useToastStore()

const equipos = ref<Equipo[]>([])
const cargando = ref(true)
const enviando = ref(false)

const equipoId = ref<number | null>(null)
const falla = ref('')
const prioridad = ref<Prioridad>('MEDIA')
const fechaPromesa = ref('')
const observaciones = ref('')
const error = ref('')

const prioridades: { valor: Prioridad; label: string; detalle: string }[] = [
  { valor: 'BAJA', label: 'Baja', detalle: 'Puede esperar' },
  { valor: 'MEDIA', label: 'Media', detalle: 'Esta semana' },
  { valor: 'ALTA', label: 'Alta', detalle: 'Cuanto antes' },
  { valor: 'URGENTE', label: 'Urgente', detalle: 'Hoy o mañana' },
]

const seleccionado = computed(() => equipos.value.find((e) => e.id === equipoId.value))

const minimo = computed(() => new Date().toISOString().slice(0, 10))

async function cargar() {
  cargando.value = true
  try {
    equipos.value = await equiposApi.listar()
    if (equipos.value.length === 1) {
      equipoId.value = equipos.value[0].id
    }
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    cargando.value = false
  }
}

async function enviar() {
  error.value = ''
  if (!equipoId.value) {
    error.value = 'Selecciona el equipo que necesita servicio.'
    return
  }
  if (falla.value.trim().length < 10) {
    error.value = 'Cuéntanos un poco más sobre la falla (mínimo 10 caracteres).'
    return
  }
  enviando.value = true
  try {
    const orden = await ordenesApi.crear({
      equipoId: equipoId.value,
      fallaReportada: falla.value.trim(),
      prioridad: prioridad.value,
      fechaPromesa: fechaPromesa.value || undefined,
      observaciones: observaciones.value.trim() || undefined,
    })
    toast.success(`Solicitud creada: ${orden.codigo}.`)
    router.push(`/app/ordenes/${orden.id}`)
  } catch (e) {
    error.value = apiErrorMessage(e)
  } finally {
    enviando.value = false
  }
}

onMounted(cargar)
</script>

<template>
  <div>
    <PageHeader
      title="Nueva solicitud de servicio"
      subtitle="Cuéntanos qué pasa con tu equipo. El diagnóstico se realiza antes de cualquier reparación."
      back-to="/app/equipos"
      back-label="Mis equipos"
    />

    <div v-if="cargando" class="panel">
      <LoadingBlock :lineas="6" />
    </div>

    <EmptyState
      v-else-if="!equipos.length"
      title="Primero registra tu equipo"
      text="Necesitamos conocer marca, modelo y número de serie para abrir una orden de servicio."
      icono="fridge"
    >
      <RouterLink to="/app/equipos" class="btn btn-primary">Registrar equipo</RouterLink>
    </EmptyState>

    <form v-else class="solicitud" @submit.prevent="enviar">
      <div class="columna">
        <section class="panel panel-pad">
          <h2 class="display-s paso-titulo"><span class="mono paso">01</span> ¿Qué equipo necesita servicio?</h2>
          <div class="equipos">
            <label
              v-for="equipo in equipos"
              :key="equipo.id"
              class="opcion"
              :class="{ elegido: equipoId === equipo.id }"
            >
              <input v-model="equipoId" type="radio" name="equipo" :value="equipo.id" class="sr-only" />
              <ApplianceGlyph :type="equipo.icono" :size="40" class="opcion-glyph" />
              <span class="opcion-info">
                <strong>{{ equipo.tipoEquipo }} {{ equipo.marca }}</strong>
                <span class="tiny muted">{{ equipo.modelo }} · {{ equipo.numeroSerie }}</span>
              </span>
              <span class="marca-check" aria-hidden="true">✓</span>
            </label>
          </div>
        </section>

        <section class="panel panel-pad">
          <h2 class="display-s paso-titulo"><span class="mono paso">02</span> Cuéntanos la falla</h2>
          <div class="field">
            <label class="label" for="falla">¿Qué está pasando?</label>
            <textarea
              id="falla"
              v-model="falla"
              class="textarea"
              maxlength="1000"
              placeholder="Ej. La nevera enfría poco y hace un ruido constante desde hace tres días. El congelador sí funciona."
              required
            />
            <span class="hint">{{ falla.length }} / 1000</span>
          </div>

          <div class="field">
            <label class="label" for="observaciones">Observaciones <span class="hint">(opcional)</span></label>
            <textarea
              id="observaciones"
              v-model="observaciones"
              class="textarea"
              maxlength="1000"
              placeholder="Acceso al domicilio, horarios, accesorios incluidos…"
            />
          </div>
        </section>

        <section class="panel panel-pad">
          <h2 class="display-s paso-titulo"><span class="mono paso">03</span> Prioridad y fecha</h2>
          <div class="prioridades">
            <label
              v-for="opcion in prioridades"
              :key="opcion.valor"
              class="prioridad"
              :class="{ elegido: prioridad === opcion.valor }"
            >
              <input v-model="prioridad" type="radio" name="prioridad" :value="opcion.valor" class="sr-only" />
              <strong>{{ opcion.label }}</strong>
              <span class="tiny muted">{{ opcion.detalle }}</span>
            </label>
          </div>

          <div class="field fecha-campo">
            <label class="label" for="promesa">Fecha en que te gustaría recibirlo <span class="hint">(opcional)</span></label>
            <input id="promesa" v-model="fechaPromesa" class="input" type="date" :min="minimo" />
            <span class="hint">El taller confirmará la fecha al asignar un técnico.</span>
          </div>
        </section>
      </div>

      <aside class="resumen panel panel-pad">
        <h2 class="resumen-titulo">Resumen de la solicitud</h2>
        <dl class="resumen-datos">
          <div>
            <dt>Equipo</dt>
            <dd>
              {{ seleccionado ? `${seleccionado.tipoEquipo} ${seleccionado.marca}` : 'Sin seleccionar' }}
            </dd>
          </div>
          <div>
            <dt>Modelo</dt>
            <dd>{{ seleccionado?.modelo ?? '—' }}</dd>
          </div>
          <div>
            <dt>Serie</dt>
            <dd class="mono tiny">{{ seleccionado?.numeroSerie ?? '—' }}</dd>
          </div>
          <div>
            <dt>Prioridad</dt>
            <dd>{{ prioridades.find((p) => p.valor === prioridad)?.label }}</dd>
          </div>
          <div>
            <dt>Fecha deseada</dt>
            <dd>{{ fechaPromesa || 'La que el taller asigne' }}</dd>
          </div>
        </dl>

        <p class="aviso">
          <strong>Sin sorpresas:</strong> primero diagnosticamos y enviamos la cotización. La
          reparación solo empieza cuando la apruebas.
        </p>

        <p v-if="error" class="error-text" role="alert">{{ error }}</p>

        <AppButton type="submit" variant="primary" size="lg" block :loading="enviando">
          Enviar solicitud
        </AppButton>
        <p class="hint center">No se realiza ningún cobro en este paso.</p>
      </aside>
    </form>
  </div>
</template>

<style scoped>
.solicitud {
  display: grid;
  grid-template-columns: minmax(0, 1.6fr) minmax(17rem, 1fr);
  gap: 1.5rem;
  align-items: start;
}

.columna {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.paso-titulo {
  display: flex;
  align-items: center;
  gap: 0.7rem;
  margin-bottom: 1rem;
}

.paso {
  display: grid;
  place-items: center;
  width: 2rem;
  height: 2rem;
  background: var(--mostaza);
  border: 1.5px solid var(--tinta);
  border-radius: 50%;
  font-size: 0.7rem;
}

.equipos {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.6rem;
}

.opcion {
  position: relative;
  display: flex;
  align-items: center;
  gap: 0.7rem;
  padding: 0.7rem 0.8rem;
  background: var(--papel);
  border: 1.5px solid var(--linea-fuerte);
  border-radius: var(--radio);
  cursor: pointer;
  transition:
    border-color 0.14s ease,
    background-color 0.14s ease;
}

.opcion:hover {
  border-color: var(--verde);
}

.opcion.elegido {
  border-color: var(--tinta);
  background: var(--verde-palido);
  box-shadow: 2px 2px 0 var(--tinta);
}

.opcion-glyph {
  flex: none;
  color: var(--verde-oscuro);
}

.opcion-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.opcion-info strong {
  font-size: 0.85rem;
}

.marca-check {
  display: grid;
  place-items: center;
  width: 1.1rem;
  height: 1.1rem;
  margin-left: auto;
  border: 1px solid var(--linea-fuerte);
  border-radius: 50%;
  color: transparent;
  font-size: 0.65rem;
}

.opcion.elegido .marca-check {
  background: var(--tinta);
  border-color: var(--tinta);
  color: var(--hueso);
}

.field + .field {
  margin-top: 1rem;
}

.prioridades {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 0.5rem;
}

.prioridad {
  display: flex;
  flex-direction: column;
  gap: 0.05rem;
  padding: 0.6rem 0.7rem;
  border: 1.5px solid var(--linea-fuerte);
  border-radius: var(--radio);
  cursor: pointer;
  text-align: center;
}

.prioridad strong {
  font-size: 0.82rem;
}

.prioridad.elegido {
  background: var(--mostaza-palida);
  border-color: var(--tinta);
  box-shadow: 2px 2px 0 var(--tinta);
}

.fecha-campo {
  margin-top: 1rem;
}

.resumen {
  position: sticky;
  top: 1.5rem;
}

.resumen-titulo {
  margin-bottom: 0.8rem;
  font-family: var(--fuente-sans);
  font-size: 0.8rem;
  font-weight: 700;
  letter-spacing: 0.03em;
  text-transform: uppercase;
  color: var(--tinta-50);
}

.resumen-datos {
  display: flex;
  flex-direction: column;
  gap: 0.45rem;
  margin: 0 0 1rem;
}

.resumen-datos > div {
  display: flex;
  justify-content: space-between;
  gap: 0.75rem;
  padding-bottom: 0.45rem;
  border-bottom: 1px solid var(--linea);
  font-size: 0.84rem;
}

.resumen-datos dt {
  color: var(--tinta-50);
  font-size: 0.78rem;
}

.resumen-datos dd {
  margin: 0;
  text-align: right;
  font-weight: 600;
}

.aviso {
  margin-bottom: 1rem;
  padding: 0.75rem 0.85rem;
  background: var(--mostaza-palida);
  border-left: 3px solid var(--mostaza);
  font-size: 0.8rem;
  line-height: 1.45;
}

.aviso strong {
  color: var(--tinta);
}

.center {
  margin-top: 0.5rem;
  text-align: center;
}

@media (max-width: 960px) {
  .solicitud {
    grid-template-columns: 1fr;
  }

  .resumen {
    position: static;
  }
}

@media (max-width: 640px) {
  .equipos {
    grid-template-columns: 1fr;
  }

  .prioridades {
    grid-template-columns: 1fr 1fr;
  }
}
</style>
