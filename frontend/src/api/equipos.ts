import { api } from './client'
import type { Equipo } from '@/types'

export interface EquipoPayload {
  tipoEquipoId: number
  marcaId: number
  modelo: string
  numeroSerie: string
  fechaCompra?: string
  fotoUrl?: string
  notas?: string
}

export const equiposApi = {
  async listar(): Promise<Equipo[]> {
    const { data } = await api.get<Equipo[]>('/equipos')
    return data
  },
  async obtener(id: number): Promise<Equipo> {
    const { data } = await api.get<Equipo>(`/equipos/${id}`)
    return data
  },
  async crear(payload: EquipoPayload): Promise<Equipo> {
    const { data } = await api.post<Equipo>('/equipos', payload)
    return data
  },
  async actualizar(id: number, payload: EquipoPayload): Promise<Equipo> {
    const { data } = await api.put<Equipo>(`/equipos/${id}`, payload)
    return data
  },
  async eliminar(id: number): Promise<void> {
    await api.delete(`/equipos/${id}`)
  },
}
