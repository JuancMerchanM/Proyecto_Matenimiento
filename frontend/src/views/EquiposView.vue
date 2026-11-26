<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { apiErrorMessage } from '@/api/client'
import { catalogoApi } from '@/api/catalogo'
import { equiposApi, type EquipoPayload } from '@/api/equipos'
import AppButton from '@/components/AppButton.vue'
import AppModal from '@/components/AppModal.vue'
import ApplianceGlyph from '@/components/ApplianceGlyph.vue'
import EmptyState from '@/components/EmptyState.vue'
import LoadingBlock from '@/components/LoadingBlock.vue'
import PageHeader from '@/components/PageHeader.vue'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import type { Equipo, Marca, TipoEquipo } from '@/types'
import { fecha } from '@/utils/format'

const auth = useAuthStore()
const toast = useToastStore()

const equipos = ref<Equipo[]>([])
const tipos = ref<TipoEquipo[]>([])
const marcas = ref<Marca[]>([])
const cargando = ref(true)
const guardando = ref(false)

const modal = ref(false)
const editando = ref<Equipo | null>(null)
const formulario = ref<EquipoPayload>({
  tipoEquipoId: 0,
  marcaId: 0,
  modelo: '',
  numeroSerie: '',
  fechaCompra: '',
  notas: '',
})

async function cargar() {
  cargando.value = true
  try {
    const [lista, listaTipos, listaMarcas] = await Promise.all([
      equiposApi.listar(),
      catalogoApi.tipos(),
      catalogoApi.marcas(),
    ])
    equipos.value = lista
    tipos.value = listaTipos.filter((t) => t.activo)
    marcas.value = listaMarcas.filter((m) => m.activo)
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    cargando.value = false
  }
}

function abrirNuevo() {
  editando.value = null
  formulario.value = {
    tipoEquipoId: tipos.value[0]?.id ?? 0,
    marcaId: marcas.value[0]?.id ?? 0,
    modelo: '',
    numeroSerie: '',
    fechaCompra: '',
    notas: '',
  }
  modal.value = true
}

function abrirEdicion(equipo: Equipo) {
  editando.value = equipo
  formulario.value = {
    tipoEquipoId: equipo.tipoEquipoId,
    marcaId: equipo.marcaId,
    modelo: equipo.modelo,
    numeroSerie: equipo.numeroSerie,
    fechaCompra: equipo.fechaCompra ?? '',
    notas: equipo.notas ?? '',
  }
  modal.value = true
}

async function guardar() {
  if (!formulario.value.tipoEquipoId || !formulario.value.marcaId) {
    toast.error('Selecciona el tipo de equipo y la marca.')
    return
  }
  guardando.value = true
  try {
    const payload: EquipoPayload = {
      ...formulario.value,
      fechaCompra: formulario.value.fechaCompra || undefined,
      notas: formulario.value.notas?.trim() || undefined,
    }
    if (editando.value) {
      await equiposApi.actualizar(editando.value.id, payload)
      toast.success('Equipo actualizado.')
    } else {
      await equiposApi.crear(payload)
      toast.success('Equipo registrado.')
    }
    modal.value = false
    await cargar()
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    guardando.value = false
  }
}

async function desactivar(equipo: Equipo) {
  if (!window.confirm(`¿Dar de baja ${equipo.marca} ${equipo.modelo}? El historial se conserva.`)) {
    return
  }
  try {
    await equiposApi.eliminar(equipo.id)
    toast.info('Equipo dado de baja.')
    await cargar()
  } catch (e) {
    toast.error(apiErrorMessage(e))
  }
}

onMounted(cargar)
</script>

<template>
  <div>
    <PageHeader
      title="Equipos registrados"
      :subtitle="
        auth.esCliente
          ? 'Registra cada aparato una sola vez y reutilízalo en tus solicitudes.'
          : 'Todos los equipos registrados por los clientes del taller.'
      "
    >
      <button v-if="auth.esCliente" type="button" class="btn btn-primary" @click="abrirNuevo">
        Registrar equipo
      </button>
    </PageHeader>

    <div v-if="cargando" class="panel">
      <LoadingBlock :lineas="5" />
    </div>

    <template v-else>
      <div v-if="equipos.length" class="rejilla">
        <article v-for="equipo in equipos" :key="equipo.id" class="equipo panel">
          <div class="equipo-top">
            <ApplianceGlyph :type="equipo.icono" :size="52" class="glyph" />
            <span class="ordenes tiny">{{ equipo.ordenes }} {{ equipo.ordenes === 1 ? 'orden' : 'órdenes' }}</span>
          </div>
          <h2 class="equipo-nombre">{{ equipo.tipoEquipo }} {{ equipo.marca }}</h2>
          <p class="equipo-modelo">{{ equipo.modelo }}</p>
          <p class="mono tiny serie">Serie {{ equipo.numeroSerie }}</p>
          <p v-if="equipo.fechaCompra" class="tiny muted">Compra: {{ fecha(equipo.fechaCompra) }}</p>
          <p v-if="equipo.notas" class="tiny muted notas">{{ equipo.notas }}</p>

          <div class="equipo-pie">
            <RouterLink v-if="auth.esCliente" to="/app/solicitudes/nueva" class="btn btn-outline btn-sm">
              Solicitar servicio
            </RouterLink>
            <div class="mini-acciones">
              <button type="button" class="btn btn-ghost btn-sm" @click="abrirEdicion(equipo)">
                Editar
              </button>
              <button
                v-if="auth.esCliente"
                type="button"
                class="btn btn-ghost btn-sm baja"
                @click="desactivar(equipo)"
              >
                Dar de baja
              </button>
            </div>
          </div>
        </article>
      </div>

      <EmptyState
        v-else
        title="Todavía no registras equipos"
        text="Agrega tu refrigerador, lavadora o microondas para poder solicitar servicio."
        icono="fridge"
      >
        <button v-if="auth.esCliente" type="button" class="btn btn-primary" @click="abrirNuevo">
          Registrar mi primer equipo
        </button>
      </EmptyState>
    </template>

    <AppModal
      :open="modal"
      :title="editando ? 'Editar equipo' : 'Registrar equipo'"
      subtitle="Estos datos nos ayudan a identificar tu aparato."
      @close="modal = false"
    >
      <form class="stack" @submit.prevent="guardar">
        <div class="dos">
          <div class="field">
            <label class="label" for="tipo">Tipo de equipo</label>
            <select id="tipo" v-model.number="formulario.tipoEquipoId" class="select" required>
              <option v-for="tipo in tipos" :key="tipo.id" :value="tipo.id">{{ tipo.nombre }}</option>
            </select>
          </div>
          <div class="field">
            <label class="label" for="marca">Marca</label>
            <select id="marca" v-model.number="formulario.marcaId" class="select" required>
              <option v-for="marca in marcas" :key="marca.id" :value="marca.id">{{ marca.nombre }}</option>
            </select>
          </div>
        </div>
        <div class="dos">
          <div class="field">
            <label class="label" for="modelo">Modelo</label>
            <input
              id="modelo"
              v-model="formulario.modelo"
              class="input"
              maxlength="120"
              placeholder="RT38"
              required
            />
          </div>
          <div class="field">
            <label class="label" for="serie">Número de serie</label>
            <input
              id="serie"
              v-model="formulario.numeroSerie"
              class="input"
              maxlength="80"
              placeholder="S/N del equipo"
              required
            />
          </div>
        </div>
        <div class="field">
          <label class="label" for="compra">Fecha de compra <span class="hint">(opcional)</span></label>
          <input id="compra" v-model="formulario.fechaCompra" class="input" type="date" />
        </div>
        <div class="field">
          <label class="label" for="notas">Notas <span class="hint">(opcional)</span></label>
          <textarea
            id="notas"
            v-model="formulario.notas"
            class="textarea"
            maxlength="500"
            placeholder="Detalles que debamos saber: instalación, accesorios, etc."
          />
        </div>
      </form>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="modal = false">Cancelar</button>
        <AppButton :loading="guardando" @click="guardar">
          {{ editando ? 'Guardar cambios' : 'Registrar equipo' }}
        </AppButton>
      </template>
    </AppModal>
  </div>
</template>

<style scoped>
.rejilla {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(16.5rem, 1fr));
  gap: 1rem;
}

.equipo {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  padding: 1rem 1.1rem 0.9rem;
}

.equipo-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 0.5rem;
  margin-bottom: 0.4rem;
}

.glyph {
  color: var(--verde);
}

.ordenes {
  color: var(--tinta-50);
  font-weight: 600;
}

.equipo-nombre {
  font-family: var(--fuente-sans);
  font-size: 0.98rem;
  font-weight: 700;
  letter-spacing: 0;
}

.equipo-modelo {
  color: var(--tinta-70);
  font-size: 0.86rem;
}

.serie {
  color: var(--tinta-50);
}

.notas {
  margin-top: 0.3rem;
  padding-top: 0.35rem;
  border-top: 1px dashed var(--linea);
}

.equipo-pie {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.4rem;
  margin-top: 0.75rem;
  padding-top: 0.7rem;
  border-top: 1px solid var(--linea);
  flex-wrap: wrap;
}

.mini-acciones {
  display: flex;
  gap: 0.1rem;
}

.baja {
  color: var(--rojo);
}

.dos {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.8rem;
}

@media (max-width: 520px) {
  .dos {
    grid-template-columns: 1fr;
  }
}
</style>
