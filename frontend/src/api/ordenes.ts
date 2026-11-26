import { api } from './client'
import type {
  Calificacion,
  EstadoOrden,
  MetodoPago,
  Orden,
  OrdenResumen,
  PageResponse,
  Prioridad,
} from '@/types'

export interface OrdenFiltros {
  estado?: EstadoOrden | ''
  clienteId?: number
  tecnicoId?: number
  q?: string
  desde?: string
  hasta?: string
  page?: number
  size?: number
}

export interface OrdenPayload {
  equipoId: number
  fallaReportada: string
  prioridad: Prioridad
  fechaPromesa?: string
  observaciones?: string
}

export const ordenesApi = {
  async listar(filtros: OrdenFiltros = {}): Promise<PageResponse<OrdenResumen>> {
    const { data } = await api.get<PageResponse<OrdenResumen>>('/ordenes', {
      params: {
        estado: filtros.estado || undefined,
        clienteId: filtros.clienteId,
        tecnicoId: filtros.tecnicoId,
        q: filtros.q || undefined,
        desde: filtros.desde || undefined,
        hasta: filtros.hasta || undefined,
        page: filtros.page ?? 0,
        size: filtros.size ?? 10,
      },
    })
    return data
  },
  async obtener(id: number): Promise<Orden> {
    const { data } = await api.get<Orden>(`/ordenes/${id}`)
    return data
  },
  async crear(payload: OrdenPayload): Promise<Orden> {
    const { data } = await api.post<Orden>('/ordenes', payload)
    return data
  },
  async asignar(id: number, tecnicoId: number, fechaPromesa?: string): Promise<Orden> {
    const { data } = await api.patch<Orden>(`/ordenes/${id}/asignacion`, { tecnicoId, fechaPromesa })
    return data
  },
  async guardarDiagnostico(id: number, diagnostico: string, manoObra: number): Promise<Orden> {
    const { data } = await api.put<Orden>(`/ordenes/${id}/diagnostico`, { diagnostico, manoObra })
    return data
  },
  async transicionar(id: number, estado: EstadoOrden, comentario?: string): Promise<Orden> {
    const { data } = await api.post<Orden>(`/ordenes/${id}/transiciones`, { estado, comentario })
    return data
  },
  async agregarRepuesto(id: number, repuestoId: number, cantidad: number): Promise<Orden> {
    const { data } = await api.post<Orden>(`/ordenes/${id}/repuestos`, { repuestoId, cantidad })
    return data
  },
  async quitarRepuesto(id: number, detalleId: number): Promise<Orden> {
    const { data } = await api.delete<Orden>(`/ordenes/${id}/repuestos/${detalleId}`)
    return data
  },
  async registrarPago(
    id: number,
    monto: number,
    metodo: MetodoPago,
    referencia?: string,
  ): Promise<Orden> {
    const { data } = await api.post<Orden>(`/ordenes/${id}/pagos`, { monto, metodo, referencia })
    return data
  },
  async calificar(id: number, puntuacion: number, comentario?: string): Promise<Orden> {
    const { data } = await api.post<Orden>(`/ordenes/${id}/calificacion`, {
      puntuacion,
      comentario,
    })
    return data
  },
  async historial(id: number): Promise<Orden['historial']> {
    const { data } = await api.get<Orden['historial']>(`/ordenes/${id}/historial`)
    return data
  },
}
