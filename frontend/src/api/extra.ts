import { api } from './client'
import type { Cita, Resumen, TipoCita, Usuario } from '@/types'

export const reportesApi = {
  async resumen(): Promise<Resumen> {
    const { data } = await api.get<Resumen>('/reportes/resumen')
    return data
  },
}

export const usuariosApi = {
  async listar(): Promise<Usuario[]> {
    const { data } = await api.get<Usuario[]>('/usuarios')
    return data
  },
  async tecnicos(): Promise<Usuario[]> {
    const { data } = await api.get<Usuario[]>('/usuarios/tecnicos')
    return data
  },
  async crear(payload: {
    nombre: string
    email: string
    password: string
    telefono?: string
    rol: Usuario['rol']
  }): Promise<Usuario> {
    const { data } = await api.post<Usuario>('/usuarios', payload)
    return data
  },
  async actualizar(
    id: number,
    payload: { nombre: string; telefono?: string; rol: Usuario['rol']; activo: boolean },
  ): Promise<Usuario> {
    const { data } = await api.put<Usuario>(`/usuarios/${id}`, payload)
    return data
  },
}

export const citasApi = {
  async listar(desde?: string, hasta?: string): Promise<Cita[]> {
    const { data } = await api.get<Cita[]>('/citas', { params: { desde, hasta } })
    return data
  },
  async crear(payload: {
    ordenId: number
    tecnicoId: number
    fechaHora: string
    tipo: TipoCita
    notas?: string
  }): Promise<Cita> {
    const { data } = await api.post<Cita>('/citas', payload)
    return data
  },
  async eliminar(id: number): Promise<void> {
    await api.delete(`/citas/${id}`)
  },
}
