<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { apiErrorMessage } from '@/api/client'
import { usuariosApi } from '@/api/extra'
import AppButton from '@/components/AppButton.vue'
import AppModal from '@/components/AppModal.vue'
import EmptyState from '@/components/EmptyState.vue'
import LoadingBlock from '@/components/LoadingBlock.vue'
import PageHeader from '@/components/PageHeader.vue'
import { useToastStore } from '@/stores/toast'
import type { Rol, Usuario } from '@/types'
import { fecha, iniciales } from '@/utils/format'

const toast = useToastStore()

const usuarios = ref<Usuario[]>([])
const cargando = ref(true)
const guardando = ref(false)
const busqueda = ref('')
const filtroRol = ref<Rol | ''>('')

const modal = ref(false)
const editando = ref<Usuario | null>(null)

const nombre = ref('')
const email = ref('')
const telefono = ref('')
const password = ref('')
const rol = ref<Rol>('CLIENTE')
const activo = ref(true)

const rolLabel: Record<Rol, string> = {
  ADMIN: 'Administración',
  TECNICO: 'Técnico',
  CLIENTE: 'Cliente',
}

const filtrados = computed(() => {
  const texto = busqueda.value.trim().toLowerCase()
  return usuarios.value.filter((usuario) => {
    if (filtroRol.value && usuario.rol !== filtroRol.value) return false
    if (!texto) return true
    return (
      usuario.nombre.toLowerCase().includes(texto) ||
      usuario.email.toLowerCase().includes(texto)
    )
  })
})

const conteos = computed(() => ({
  total: usuarios.value.length,
  clientes: usuarios.value.filter((u) => u.rol === 'CLIENTE').length,
  tecnicos: usuarios.value.filter((u) => u.rol === 'TECNICO').length,
  admins: usuarios.value.filter((u) => u.rol === 'ADMIN').length,
}))

async function cargar() {
  cargando.value = true
  try {
    usuarios.value = await usuariosApi.listar()
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    cargando.value = false
  }
}

function abrirNuevo() {
  editando.value = null
  nombre.value = ''
  email.value = ''
  telefono.value = ''
  password.value = ''
  rol.value = 'CLIENTE'
  activo.value = true
  modal.value = true
}

function abrirEdicion(usuario: Usuario) {
  editando.value = usuario
  nombre.value = usuario.nombre
  email.value = usuario.email
  telefono.value = usuario.telefono ?? ''
  password.value = ''
  rol.value = usuario.rol
  activo.value = usuario.activo
  modal.value = true
}

async function guardar() {
  guardando.value = true
  try {
    if (editando.value) {
      const actualizado = await usuariosApi.actualizar(editando.value.id, {
        nombre: nombre.value.trim(),
        telefono: telefono.value.trim() || undefined,
        rol: rol.value,
        activo: activo.value,
      })
      const indice = usuarios.value.findIndex((u) => u.id === actualizado.id)
      if (indice >= 0) usuarios.value[indice] = actualizado
      toast.success('Usuario actualizado.')
    } else {
      const creado = await usuariosApi.crear({
        nombre: nombre.value.trim(),
        email: email.value.trim(),
        password: password.value,
        telefono: telefono.value.trim() || undefined,
        rol: rol.value,
      })
      usuarios.value.unshift(creado)
      toast.success('Usuario creado.')
    }
    modal.value = false
  } catch (e) {
    toast.error(apiErrorMessage(e))
  } finally {
    guardando.value = false
  }
}

async function alternarActivo(usuario: Usuario) {
  try {
    const actualizado = await usuariosApi.actualizar(usuario.id, {
      nombre: usuario.nombre,
      telefono: usuario.telefono,
      rol: usuario.rol,
      activo: !usuario.activo,
    })
    const indice = usuarios.value.findIndex((u) => u.id === actualizado.id)
    if (indice >= 0) usuarios.value[indice] = actualizado
    toast.info(actualizado.activo ? 'Usuario activado.' : 'Usuario desactivado.')
  } catch (e) {
    toast.error(apiErrorMessage(e))
  }
}

onMounted(cargar)
</script>

<template>
  <div>
    <PageHeader
      title="Usuarios"
      subtitle="Clientes, técnicos y administradores con acceso al taller."
    >
      <button type="button" class="btn btn-primary" @click="abrirNuevo">Nuevo usuario</button>
    </PageHeader>

    <div class="tablero">
      <div class="dato">
        <span class="dato-label">Total</span>
        <strong class="dato-valor">{{ conteos.total }}</strong>
      </div>
      <div class="dato">
        <span class="dato-label">Clientes</span>
        <strong class="dato-valor">{{ conteos.clientes }}</strong>
      </div>
      <div class="dato">
        <span class="dato-label">Técnicos</span>
        <strong class="dato-valor">{{ conteos.tecnicos }}</strong>
      </div>
      <div class="dato">
        <span class="dato-label">Administración</span>
        <strong class="dato-valor">{{ conteos.admins }}</strong>
      </div>
    </div>

    <div class="filtros">
      <input
        v-model="busqueda"
        class="input buscador"
        type="search"
        placeholder="Buscar por nombre o correo…"
        aria-label="Buscar usuario"
      />
      <select v-model="filtroRol" class="select selector" aria-label="Filtrar por rol">
        <option value="">Todos los roles</option>
        <option value="CLIENTE">Clientes</option>
        <option value="TECNICO">Técnicos</option>
        <option value="ADMIN">Administración</option>
      </select>
    </div>

    <div v-if="cargando" class="panel">
      <LoadingBlock :lineas="7" />
    </div>

    <template v-else>
      <div v-if="filtrados.length" class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Usuario</th>
              <th>Contacto</th>
              <th>Rol</th>
              <th>Alta</th>
              <th>Estado</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="usuario in filtrados" :key="usuario.id">
              <td>
                <div class="persona">
                  <span class="avatar" aria-hidden="true">{{ iniciales(usuario.nombre) }}</span>
                  <div>
                    <strong>{{ usuario.nombre }}</strong>
                    <div class="tiny muted">{{ usuario.email }}</div>
                  </div>
                </div>
              </td>
              <td class="tiny">{{ usuario.telefono ?? '—' }}</td>
              <td>
                <span class="rol" :class="`rol-${usuario.rol.toLowerCase()}`">
                  {{ rolLabel[usuario.rol] }}
                </span>
              </td>
              <td class="tiny">{{ fecha(usuario.creadoEn) }}</td>
              <td>
                <span class="estado" :class="{ inactivo: !usuario.activo }">
                  {{ usuario.activo ? 'Activo' : 'Inactivo' }}
                </span>
              </td>
              <td class="acciones-celda">
                <button type="button" class="btn btn-ghost btn-sm" @click="abrirEdicion(usuario)">
                  Editar
                </button>
                <button type="button" class="btn btn-ghost btn-sm" @click="alternarActivo(usuario)">
                  {{ usuario.activo ? 'Desactivar' : 'Activar' }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <EmptyState
        v-else
        title="Sin usuarios que coincidan"
        text="Prueba con otro término de búsqueda o cambia el filtro de rol."
        icono="users"
      >
        <button type="button" class="btn btn-outline" @click="busqueda = ''; filtroRol = ''">
          Limpiar filtros
        </button>
      </EmptyState>
    </template>

    <AppModal
      :open="modal"
      :title="editando ? 'Editar usuario' : 'Nuevo usuario'"
      :subtitle="editando ? editando.email : 'La cuenta se crea con la contraseña que definas.'"
      @close="modal = false"
    >
      <form class="stack" @submit.prevent="guardar">
        <div class="dos">
          <div class="field">
            <label class="label" for="nombre">Nombre completo</label>
            <input id="nombre" v-model="nombre" class="input" maxlength="120" required />
          </div>
          <div class="field">
            <label class="label" for="telefono">Teléfono <span class="hint">(opcional)</span></label>
            <input id="telefono" v-model="telefono" class="input" maxlength="30" />
          </div>
        </div>

        <div v-if="!editando" class="dos">
          <div class="field">
            <label class="label" for="email">Correo</label>
            <input id="email" v-model="email" class="input" type="email" maxlength="160" required />
          </div>
          <div class="field">
            <label class="label" for="password">Contraseña inicial</label>
            <input
              id="password"
              v-model="password"
              class="input"
              type="password"
              minlength="8"
              maxlength="72"
              required
            />
          </div>
        </div>

        <div class="dos">
          <div class="field">
            <label class="label" for="rol">Rol</label>
            <select id="rol" v-model="rol" class="select">
              <option value="CLIENTE">Cliente</option>
              <option value="TECNICO">Técnico</option>
              <option value="ADMIN">Administración</option>
            </select>
          </div>
          <div v-if="editando" class="field">
            <label class="label" for="activo">Estado</label>
            <label class="check">
              <input id="activo" v-model="activo" type="checkbox" />
              <span>Cuenta activa</span>
            </label>
          </div>
        </div>
      </form>
      <template #footer>
        <button type="button" class="btn btn-ghost" @click="modal = false">Cancelar</button>
        <AppButton :loading="guardando" @click="guardar">
          {{ editando ? 'Guardar cambios' : 'Crear usuario' }}
        </AppButton>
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
  line-height: 1;
}

.filtros {
  display: flex;
  gap: 0.7rem;
  margin-bottom: 1rem;
  flex-wrap: wrap;
}

.buscador {
  flex: 1 1 16rem;
}

.selector {
  flex: 0 0 12rem;
}

.persona {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.avatar {
  display: grid;
  place-items: center;
  flex: none;
  width: 2rem;
  height: 2rem;
  background: var(--verde-palido);
  border: 1px solid var(--linea);
  border-radius: 50%;
  font-size: 0.68rem;
  font-weight: 750;
}

.persona strong {
  font-size: 0.85rem;
}

.rol {
  padding: 0.14rem 0.45rem;
  border: 1px solid currentColor;
  border-radius: 999px;
  font-size: 0.68rem;
  font-weight: 650;
  white-space: nowrap;
}

.rol-cliente {
  color: var(--cobalto);
}

.rol-tecnico {
  color: var(--verde-oscuro);
}

.rol-admin {
  color: #8a6100;
}

.estado {
  color: var(--verde-oscuro);
  font-size: 0.74rem;
  font-weight: 650;
}

.estado.inactivo {
  color: var(--tinta-50);
}

.acciones-celda {
  text-align: right;
  white-space: nowrap;
}

.dos {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.8rem;
}

.check {
  display: flex;
  align-items: center;
  gap: 0.45rem;
  padding: 0.55rem 0;
  font-size: 0.88rem;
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

  .dos {
    grid-template-columns: 1fr;
  }
}
</style>
