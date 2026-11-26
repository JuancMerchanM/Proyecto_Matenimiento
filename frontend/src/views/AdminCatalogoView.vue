<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { apiErrorMessage } from '@/api/client'
import { catalogoApi } from '@/api/catalogo'
import AppButton from '@/components/AppButton.vue'
import AppModal from '@/components/AppModal.vue'
import ApplianceGlyph from '@/components/ApplianceGlyph.vue'
import EmptyState from '@/components/EmptyState.vue'
import LoadingBlock from '@/components/LoadingBlock.vue'
import PageHeader from '@/components/PageHeader.vue'
import { useToastStore } from '@/stores/toast'
import type { Marca, Repuesto, TipoEquipo } from '@/types'
import { money } from '@/utils/format'

const toast = useToastStore()

const tipos = ref<TipoEquipo[]>([])
const marcas = ref<Marca[]>([])
const repuestos = ref<Repuesto[]>([])
const cargando = ref(true)
const guardando = ref(false)
const tab = ref<'repuestos' | 'tipos' | 'marcas'>('repuestos')
const busqueda = ref('')

const iconos = [
  { valor: 'fridge', label: 'Refrigerador' },
  { valor: 'washer', label: 'Lavadora' },
  { valor: 'microwave', label: 'Microondas' },
  { valor: 'ac', label: 'Aire acondicionado' },
  { valor: 'tv', label: 'Televisor' },
  { valor: 'laptop', label: 'Portátil' },
  { valor: 'plug', label: 'Genérico' },
]

type Editor = 'tipo' | 'marca' | 'repuesto' | null
const editor = ref<Editor>(null)
const editandoId = ref<number | null>(null)

const tipoNombre = ref('')
const tipoIcono = ref('plug')
const marcaNombre = ref('')
const repuesto = ref({
  sku: '',
  nombre: '',
  categoria: '',
  stock: 0,
  stockMinimo: 0,
  precio: 0,
})

const repuestosFiltrados = computed(() => {
  const texto = busqueda.value.trim().toLowerCase()
  if (!texto) return repuestos.value
  return repuestos.value.filter(
    (r) =>
      r.nombre.toLowerCase().includes(texto) ||
      r.sku.toLowerCase().includes(texto) ||
      (r.categoria ?? '').toLowerCase().includes(texto),
  )
})

const stockBajo = computed(() => repuestos.value.filter((r) => r.stockBajo).length)
const valorInventario = computed(() =>
  repuestos.value.reduce((suma, r) => suma + r.precio * r.stock, 0),
)

async function cargar() {
  cargando.value = true
  try {
    const [listaTipos, listaMarcas, listaRepuestos] = await Promise.all([
      catalogoApi.tipos(),
      catalogoApi.marcas(),
      catalogoApi.repuestos(),
    ])
    tipos.value = listaTipos
    marcas.value = listaMarcas
    repuestos.value = listaRepuestos
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    cargando.value = false
  }
}

function abrirTipo(tipo?: TipoEquipo) {
  editandoId.value = tipo?.id ?? null
  tipoNombre.value = tipo?.nombre ?? ''
  tipoIcono.value = tipo?.icono ?? 'plug'
  editor.value = 'tipo'
}

function abrirMarca(marca?: Marca) {
  editandoId.value = marca?.id ?? null
  marcaNombre.value = marca?.nombre ?? ''
  editor.value = 'marca'
}

function abrirRepuesto(item?: Repuesto) {
  editandoId.value = item?.id ?? null
  repuesto.value = {
    sku: item?.sku ?? '',
    nombre: item?.nombre ?? '',
    categoria: item?.categoria ?? '',
    stock: item?.stock ?? 0,
    stockMinimo: item?.stockMinimo ?? 0,
    precio: item?.precio ?? 0,
  }
  editor.value = 'repuesto'
}

async function guardar() {
  guardando.value = true
  try {
    if (editor.value === 'tipo') {
      const payload = { nombre: tipoNombre.value.trim(), icono: tipoIcono.value }
      if (editandoId.value) await catalogoApi.actualizarTipo(editandoId.value, payload)
      else await catalogoApi.crearTipo(payload)
      toast.success('Tipo de equipo guardado.')
    } else if (editor.value === 'marca') {
      const payload = { nombre: marcaNombre.value.trim() }
      if (editandoId.value) await catalogoApi.actualizarMarca(editandoId.value, payload)
      else await catalogoApi.crearMarca(payload)
      toast.success('Marca guardada.')
    } else if (editor.value === 'repuesto') {
      const payload = {
        ...repuesto.value,
        sku: repuesto.value.sku.trim(),
        nombre: repuesto.value.nombre.trim(),
        categoria: repuesto.value.categoria.trim() || undefined,
        stock: Number(repuesto.value.stock),
        stockMinimo: Number(repuesto.value.stockMinimo),
        precio: Number(repuesto.value.precio),
      }
      if (editandoId.value) await catalogoApi.actualizarRepuesto(editandoId.value, payload)
      else await catalogoApi.crearRepuesto(payload)
      toast.success('Repuesto guardado.')
    }
    editor.value = null
    await cargar()
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    guardando.value = false
  }
}

async function darDeBaja(tipo: 'tipo' | 'marca' | 'repuesto', id: number, nombre: string) {
  if (!window.confirm(`¿Desactivar "${nombre}"? No se borra el historial.`)) return
  try {
    if (tipo === 'tipo') await catalogoApi.eliminarTipo(id)
    else if (tipo === 'marca') await catalogoApi.eliminarMarca(id)
    else await catalogoApi.eliminarRepuesto(id)
    toast.info('Elemento desactivado.')
    await cargar()
  } catch (e) {
    toast.error(apiErrorMessage(e))
  }
}

const tituloEditor = computed(() => {
  if (editor.value === 'tipo') return editandoId.value ? 'Editar tipo de equipo' : 'Nuevo tipo de equipo'
  if (editor.value === 'marca') return editandoId.value ? 'Editar marca' : 'Nueva marca'
  return editandoId.value ? 'Editar repuesto' : 'Nuevo repuesto'
})

onMounted(cargar)
</script>

<template>
  <div>
    <PageHeader
      title="Catálogo del taller"
      subtitle="Tipos de equipo, marcas y repuestos disponibles en inventario."
    >
      <button
        type="button"
        class="btn btn-primary"
        @click="tab === 'tipos' ? abrirTipo() : tab === 'marcas' ? abrirMarca() : abrirRepuesto()"
      >
        {{ tab === 'tipos' ? 'Nuevo tipo' : tab === 'marcas' ? 'Nueva marca' : 'Nuevo repuesto' }}
      </button>
    </PageHeader>

    <div class="tablero">
      <div class="dato">
        <span class="dato-label">Repuestos activos</span>
        <strong class="dato-valor">{{ repuestos.length }}</strong>
      </div>
      <div class="dato">
        <span class="dato-label">Stock bajo</span>
        <strong class="dato-valor" :class="{ alerta: stockBajo > 0 }">{{ stockBajo }}</strong>
      </div>
      <div class="dato">
        <span class="dato-label">Valor del inventario</span>
        <strong class="dato-valor dato-dinero">{{ money(valorInventario) }}</strong>
      </div>
      <div class="dato">
        <span class="dato-label">Tipos / marcas</span>
        <strong class="dato-valor">{{ tipos.length }} / {{ marcas.length }}</strong>
      </div>
    </div>

    <div class="tabs" role="tablist" aria-label="Secciones del catálogo">
      <button
        type="button"
        role="tab"
        :aria-selected="tab === 'repuestos'"
        class="tab"
        :class="{ activo: tab === 'repuestos' }"
        @click="tab = 'repuestos'"
      >
        Repuestos
      </button>
      <button
        type="button"
        role="tab"
        :aria-selected="tab === 'tipos'"
        class="tab"
        :class="{ activo: tab === 'tipos' }"
        @click="tab = 'tipos'"
      >
        Tipos de equipo
      </button>
      <button
        type="button"
        role="tab"
        :aria-selected="tab === 'marcas'"
        class="tab"
        :class="{ activo: tab === 'marcas' }"
        @click="tab = 'marcas'"
      >
        Marcas
      </button>
    </div>

    <div v-if="cargando" class="panel">
      <LoadingBlock :lineas="7" />
    </div>

    <template v-else>
      <section v-if="tab === 'repuestos'" role="tabpanel">
        <div class="filtros">
          <input
            v-model="busqueda"
            class="input buscador"
            type="search"
            placeholder="Buscar repuesto por nombre, SKU o categoría…"
            aria-label="Buscar repuesto"
          />
        </div>

        <div v-if="repuestosFiltrados.length" class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>SKU</th>
                <th>Repuesto</th>
                <th>Categoría</th>
                <th class="num">Stock</th>
                <th class="num">Mínimo</th>
                <th class="num">Precio</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in repuestosFiltrados" :key="item.id">
                <td class="mono tiny">{{ item.sku }}</td>
                <td>
                  <div class="nombre-repuesto">{{ item.nombre }}</div>
                  <span v-if="item.stockBajo" class="stock-tag">Stock bajo</span>
                </td>
                <td class="tiny">{{ item.categoria ?? '—' }}</td>
                <td class="num">
                  <strong :class="{ 'stock-rojo': item.stockBajo }">{{ item.stock }}</strong>
                </td>
                <td class="num muted">{{ item.stockMinimo }}</td>
                <td class="num">{{ money(item.precio) }}</td>
                <td class="acciones-celda">
                  <button type="button" class="btn btn-ghost btn-sm" @click="abrirRepuesto(item)">
                    Editar
                  </button>
                  <button
                    type="button"
                    class="btn btn-ghost btn-sm"
                    @click="darDeBaja('repuesto', item.id, item.nombre)"
                  >
                    Desactivar
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <EmptyState v-else title="Sin repuestos" text="Agrega el primer repuesto al inventario." icono="box">
          <button type="button" class="btn btn-primary" @click="abrirRepuesto()">Nuevo repuesto</button>
        </EmptyState>
      </section>

      <section v-else-if="tab === 'tipos'" role="tabpanel">
        <div v-if="tipos.length" class="tarjetas">
          <article v-for="tipo in tipos" :key="tipo.id" class="tarjeta panel">
            <ApplianceGlyph :type="tipo.icono" :size="46" class="tarjeta-glyph" />
            <div class="tarjeta-info">
              <strong>{{ tipo.nombre }}</strong>
              <span class="tiny muted">{{ tipo.activo ? 'Activo' : 'Inactivo' }}</span>
            </div>
            <div class="tarjeta-acciones">
              <button type="button" class="btn btn-ghost btn-sm" @click="abrirTipo(tipo)">Editar</button>
              <button
                type="button"
                class="btn btn-ghost btn-sm"
                @click="darDeBaja('tipo', tipo.id, tipo.nombre)"
              >
                Desactivar
              </button>
            </div>
          </article>
        </div>
        <EmptyState v-else title="Sin tipos de equipo" text="Crea el primer tipo para clasificar equipos." icono="plug">
          <button type="button" class="btn btn-primary" @click="abrirTipo()">Nuevo tipo</button>
        </EmptyState>
      </section>

      <section v-else role="tabpanel">
        <div v-if="marcas.length" class="tarjetas">
          <article v-for="marca in marcas" :key="marca.id" class="tarjeta panel">
            <div class="marca-inicial" aria-hidden="true">{{ marca.nombre.charAt(0) }}</div>
            <div class="tarjeta-info">
              <strong>{{ marca.nombre }}</strong>
              <span class="tiny muted">{{ marca.activo ? 'Activa' : 'Inactiva' }}</span>
            </div>
            <div class="tarjeta-acciones">
              <button type="button" class="btn btn-ghost btn-sm" @click="abrirMarca(marca)">Editar</button>
              <button
                type="button"
                class="btn btn-ghost btn-sm"
                @click="darDeBaja('marca', marca.id, marca.nombre)"
              >
                Desactivar
              </button>
            </div>
          </article>
        </div>
        <EmptyState v-else title="Sin marcas" text="Agrega las marcas que atiende el taller." icono="tag">
          <button type="button" class="btn btn-primary" @click="abrirMarca()">Nueva marca</button>
        </EmptyState>
      </section>
    </template>

    <AppModal :open="editor !== null" :title="tituloEditor" size="sm" @close="editor = null">
      <form v-if="editor === 'tipo'" class="stack" @submit.prevent="guardar">
        <div class="field">
          <label class="label" for="tipoNombre">Nombre</label>
          <input id="tipoNombre" v-model="tipoNombre" class="input" maxlength="80" required />
        </div>
        <div class="field">
          <label class="label" for="tipoIcono">Ícono</label>
          <select id="tipoIcono" v-model="tipoIcono" class="select">
            <option v-for="icono in iconos" :key="icono.valor" :value="icono.valor">
              {{ icono.label }}
            </option>
          </select>
        </div>
        <div class="vista-previa">
          <ApplianceGlyph :type="tipoIcono" :size="56" />
        </div>
      </form>

      <form v-else-if="editor === 'marca'" class="stack" @submit.prevent="guardar">
        <div class="field">
          <label class="label" for="marcaNombre">Nombre de la marca</label>
          <input id="marcaNombre" v-model="marcaNombre" class="input" maxlength="80" required />
        </div>
      </form>

      <form v-else class="stack" @submit.prevent="guardar">
        <div class="dos">
          <div class="field">
            <label class="label" for="sku">SKU</label>
            <input id="sku" v-model="repuesto.sku" class="input" maxlength="40" required />
          </div>
          <div class="field">
            <label class="label" for="categoria">Categoría <span class="hint">(opcional)</span></label>
            <input id="categoria" v-model="repuesto.categoria" class="input" maxlength="80" />
          </div>
        </div>
        <div class="field">
          <label class="label" for="repNombre">Nombre del repuesto</label>
          <input id="repNombre" v-model="repuesto.nombre" class="input" maxlength="160" required />
        </div>
        <div class="tres">
          <div class="field">
            <label class="label" for="stock">Stock</label>
            <input id="stock" v-model.number="repuesto.stock" class="input" type="number" min="0" required />
          </div>
          <div class="field">
            <label class="label" for="minimo">Mínimo</label>
            <input
              id="minimo"
              v-model.number="repuesto.stockMinimo"
              class="input"
              type="number"
              min="0"
              required
            />
          </div>
          <div class="field">
            <label class="label" for="precio">Precio (USD)</label>
            <input
              id="precio"
              v-model.number="repuesto.precio"
              class="input"
              type="number"
              min="0"
              step="0.01"
              required
            />
          </div>
        </div>
      </form>

      <template #footer>
        <button type="button" class="btn btn-ghost" @click="editor = null">Cancelar</button>
        <AppButton :loading="guardando" @click="guardar">Guardar</AppButton>
      </template>
    </AppModal>
  </div>
</template>

<style scoped>
.tablero {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  margin-bottom: 1.2rem;
  background: var(--papel);
  border: 1px solid var(--linea);
  border-radius: var(--radio);
}

.dato {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
  padding: 0.75rem 1.1rem;
  border-left: 1px solid var(--linea);
}

.dato:first-child {
  border-left: 0;
}

.dato-label {
  color: var(--tinta-50);
  font-size: 0.7rem;
  font-weight: 650;
}

.dato-valor {
  font-family: var(--fuente-display);
  font-size: 1.6rem;
  font-weight: 600;
  line-height: 1.1;
  font-variant-numeric: tabular-nums;
}

.dato-dinero {
  font-size: 1.2rem;
}

.alerta {
  color: var(--rojo);
}

.tabs {
  display: flex;
  gap: 0.2rem;
  margin-bottom: 1rem;
  border-bottom: 1px solid var(--linea);
}

.tab {
  padding: 0.55rem 0.9rem;
  background: none;
  border: 0;
  border-bottom: 3px solid transparent;
  color: var(--tinta-50);
  font-size: 0.86rem;
  font-weight: 650;
}

.tab:hover {
  color: var(--tinta);
}

.tab.activo {
  border-bottom-color: var(--mostaza);
  color: var(--tinta);
}

.filtros {
  margin-bottom: 0.9rem;
}

.buscador {
  max-width: 26rem;
}

.nombre-repuesto {
  font-size: 0.86rem;
  font-weight: 600;
}

.stock-tag {
  display: inline-block;
  margin-top: 0.1rem;
  padding: 0.05rem 0.35rem;
  background: var(--rojo-claro);
  border-radius: 999px;
  color: var(--rojo);
  font-size: 0.62rem;
  font-weight: 700;
}

.stock-rojo {
  color: var(--rojo);
}

.acciones-celda {
  text-align: right;
  white-space: nowrap;
}

.tarjetas {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(15rem, 1fr));
  gap: 0.8rem;
}

.tarjeta {
  display: flex;
  align-items: center;
  gap: 0.7rem;
  padding: 0.75rem 0.9rem;
  flex-wrap: wrap;
}

.tarjeta-glyph {
  flex: none;
  color: var(--verde);
}

.marca-inicial {
  display: grid;
  place-items: center;
  flex: none;
  width: 2.6rem;
  height: 2.6rem;
  background: var(--verde-palido);
  border-radius: 50%;
  font-family: var(--fuente-display);
  font-size: 1.2rem;
  font-weight: 650;
}

.tarjeta-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.tarjeta-info strong {
  font-size: 0.88rem;
}

.tarjeta-acciones {
  display: flex;
  gap: 0.1rem;
  margin-left: auto;
}

.vista-previa {
  display: grid;
  place-items: center;
  padding: 0.8rem;
  background: var(--hueso);
  border: 1px dashed var(--linea-fuerte);
  border-radius: var(--radio);
  color: var(--verde);
}

.dos {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.8rem;
}

.tres {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.8rem;
}

@media (max-width: 700px) {
  .tablero {
    grid-template-columns: 1fr 1fr;
  }

  .dato:nth-child(3) {
    border-left: 0;
    border-top: 1px solid var(--linea);
  }

  .dato:nth-child(4) {
    border-top: 1px solid var(--linea);
  }

  .dos,
  .tres {
    grid-template-columns: 1fr;
  }
}
</style>
