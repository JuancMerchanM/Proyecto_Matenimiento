import { api } from './client'
import type { AuthResponse, Usuario } from '@/types'

export const authApi = {
  async login(email: string, password: string): Promise<AuthResponse> {
    const { data } = await api.post<AuthResponse>('/auth/login', { email, password })
    return data
  },
  async register(payload: {
    nombre: string
    email: string
    password: string
    telefono?: string
  }): Promise<AuthResponse> {
    const { data } = await api.post<AuthResponse>('/auth/register', payload)
    return data
  },
  async me(): Promise<Usuario> {
    const { data } = await api.get<Usuario>('/auth/me')
    return data
  },
  async logout(refreshToken: string | null): Promise<void> {
    await api.post('/auth/logout', { refreshToken })
  },
}
