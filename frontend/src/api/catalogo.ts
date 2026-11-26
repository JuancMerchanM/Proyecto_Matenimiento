import { api } from './client'
import type { Marca, Repuesto, TipoEquipo } from '@/types'

export const catalogoApi = {
  async tipos(): Promise<TipoEquipo[]> {
    const { data } = await api.get<TipoEquipo[]>('/tipos-equipo')
    return data
  },
  async crearTipo(payload: { nombre: string; icono?: string }): Promise<TipoEquipo> {
    const { data } = await api.post<TipoEquipo>('/tipos-equipo', payload)
    return data
  },
  async actualizarTipo(id: number, payload: { nombre: string; icono?: string }): Promise<TipoEquipo> {
    const { data } = await api.put<TipoEquipo>(`/tipos-equipo/${id}`, payload)
    return data
  },
  async eliminarTipo(id: number): Promise<void> {
    await api.delete(`/tipos-equipo/${id}`)
  },
  async marcas(): Promise<Marca[]> {
    const { data } = await api.get<Marca[]>('/marcas')
    return data
  },
  async crearMarca(payload: { nombre: string }): Promise<Marca> {
    const { data } = await api.post<Marca>('/marcas', payload)
    return data
  },
  async actualizarMarca(id: number, payload: { nombre: string }): Promise<Marca> {
    const { data } = await api.put<Marca>(`/marcas/${id}`, payload)
    return data
  },
  async eliminarMarca(id: number): Promise<void> {
    await api.delete(`/marcas/${id}`)
  },
  async repuestos(): Promise<Repuesto[]> {
    const { data } = await api.get<Repuesto[]>('/repuestos')
    return data
  },
  async crearRepuesto(payload: Omit<Repuesto, 'id' | 'activo' | 'stockBajo'>): Promise<Repuesto> {
    const { data } = await api.post<Repuesto>('/repuestos', payload)
    return data
  },
  async actualizarRepuesto(
    id: number,
    payload: Omit<Repuesto, 'id' | 'activo' | 'stockBajo'>,
  ): Promise<Repuesto> {
    const { data } = await api.put<Repuesto>(`/repuestos/${id}`, payload)
    return data
  },
  async eliminarRepuesto(id: number): Promise<void> {
    await api.delete(`/repuestos/${id}`)
  },
}
