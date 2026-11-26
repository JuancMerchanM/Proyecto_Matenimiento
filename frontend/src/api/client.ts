import axios, { AxiosError, type InternalAxiosRequestConfig } from 'axios'
import type { AuthResponse, Usuario } from '@/types'

const baseURL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api/v1'

const ACCESS_KEY = 'taller220.access'
const REFRESH_KEY = 'taller220.refresh'
const USER_KEY = 'taller220.user'

export const tokenStore = {
  access(): string | null {
    return localStorage.getItem(ACCESS_KEY)
  },
  refresh(): string | null {
    return localStorage.getItem(REFRESH_KEY)
  },
  user(): Usuario | null {
    const raw = localStorage.getItem(USER_KEY)
    if (!raw) return null
    try {
      return JSON.parse(raw) as Usuario
    } catch {
      return null
    }
  },
  save(auth: AuthResponse): void {
    localStorage.setItem(ACCESS_KEY, auth.accessToken)
    localStorage.setItem(REFRESH_KEY, auth.refreshToken)
    localStorage.setItem(USER_KEY, JSON.stringify(auth.usuario))
  },
  saveUser(user: Usuario): void {
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  },
  clear(): void {
    localStorage.removeItem(ACCESS_KEY)
    localStorage.removeItem(REFRESH_KEY)
    localStorage.removeItem(USER_KEY)
  },
}

export const api = axios.create({
  baseURL,
  timeout: 25000,
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use((config) => {
  const token = tokenStore.access()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

let refreshPromise: Promise<string | null> | null = null

async function refreshAccessToken(): Promise<string | null> {
  const refreshToken = tokenStore.refresh()
  if (!refreshToken) return null
  try {
    const { data } = await axios.post<AuthResponse>(
      `${baseURL}/auth/refresh`,
      { refreshToken },
      { headers: { 'Content-Type': 'application/json' } },
    )
    tokenStore.save(data)
    return data.accessToken
  } catch {
    tokenStore.clear()
    return null
  }
}

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const original = error.config as (InternalAxiosRequestConfig & { _retry?: boolean }) | undefined
    const isAuthCall = original?.url?.includes('/auth/')
    if (error.response?.status === 401 && original && !original._retry && !isAuthCall) {
      original._retry = true
      refreshPromise ??= refreshAccessToken().finally(() => {
        refreshPromise = null
      })
      const token = await refreshPromise
      if (token) {
        original.headers.Authorization = `Bearer ${token}`
        return api(original)
      }
      window.dispatchEvent(new Event('taller220:logout'))
    }
    return Promise.reject(error)
  },
)

interface ProblemDetail {
  detail?: string
  title?: string
  errors?: Record<string, string>
}

export function apiErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data as ProblemDetail | undefined
    if (data?.errors) {
      const first = Object.values(data.errors)[0]
      if (first) return first
    }
    if (data?.detail) return data.detail
    if (error.code === 'ECONNABORTED') {
      return 'El taller está tardando en responder. Intenta nuevamente.'
    }
    if (!error.response) {
      return 'No pudimos conectar con el taller. Revisa tu conexión o espera unos segundos.'
    }
    return data?.title ?? 'No pudimos completar la acción.'
  }
  return 'Ocurrió un error inesperado.'
}
