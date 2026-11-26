import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { authApi } from '@/api/auth'
import { tokenStore } from '@/api/client'
import type { AuthResponse, Rol, Usuario } from '@/types'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<Usuario | null>(tokenStore.user())
  const accessToken = ref<string | null>(tokenStore.access())
  const ready = ref(false)
  const loading = ref(false)

  const isAuthenticated = computed(() => Boolean(accessToken.value))
  const rol = computed<Rol | undefined>(() => user.value?.rol)
  const esAdmin = computed(() => rol.value === 'ADMIN')
  const esTecnico = computed(() => rol.value === 'TECNICO')
  const esCliente = computed(() => rol.value === 'CLIENTE')

  function aplicarSesion(data: AuthResponse) {
    tokenStore.save(data)
    accessToken.value = data.accessToken
    user.value = data.usuario
  }

  async function init() {
    if (ready.value) return
    if (accessToken.value) {
      try {
        const me = await authApi.me()
        user.value = me
        tokenStore.saveUser(me)
      } catch {
        clearSession()
      }
    }
    ready.value = true
  }

  async function login(email: string, password: string) {
    loading.value = true
    try {
      const data = await authApi.login(email, password)
      aplicarSesion(data)
      ready.value = true
      return data.usuario
    } finally {
      loading.value = false
    }
  }

  async function register(payload: {
    nombre: string
    email: string
    password: string
    telefono?: string
  }) {
    loading.value = true
    try {
      const data = await authApi.register(payload)
      aplicarSesion(data)
      ready.value = true
      return data.usuario
    } finally {
      loading.value = false
    }
  }

  function clearSession() {
    tokenStore.clear()
    accessToken.value = null
    user.value = null
  }

  async function logout() {
    try {
      await authApi.logout(tokenStore.refresh())
    } catch {
      // La sesión local se cierra igual.
    }
    clearSession()
    ready.value = true
  }

  return {
    user,
    accessToken,
    ready,
    loading,
    isAuthenticated,
    rol,
    esAdmin,
    esTecnico,
    esCliente,
    init,
    login,
    register,
    logout,
    clearSession,
  }
})
