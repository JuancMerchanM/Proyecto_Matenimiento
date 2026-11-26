import { format, parseISO } from 'date-fns'
import { es } from 'date-fns/locale'
import type { EstadoOrden, MetodoPago, Prioridad, TipoCita } from '@/types'

export const money = (value?: number | null): string =>
  new Intl.NumberFormat('es-EC', {
    style: 'currency',
    currency: 'USD',
    minimumFractionDigits: 2,
  }).format(value ?? 0)

export const fecha = (value?: string | null): string =>
  value ? format(parseISO(value), "d 'de' MMM yyyy", { locale: es }) : '—'

export const fechaCorta = (value?: string | null): string =>
  value ? format(parseISO(value), 'd MMM', { locale: es }) : '—'

export const fechaHora = (value?: string | null): string =>
  value ? format(parseISO(value), "d MMM yyyy · HH:mm", { locale: es }) : '—'

export const hora = (value?: string | null): string =>
  value ? format(parseISO(value), 'HH:mm', { locale: es }) : '—'

export const estadoLabel: Record<EstadoOrden, string> = {
  RECIBIDO: 'Recibido',
  DIAGNOSTICO: 'En diagnóstico',
  ESPERANDO_APROBACION: 'Esperando aprobación',
  APROBADO: 'Aprobado',
  EN_REPARACION: 'En reparación',
  LISTO: 'Listo para entrega',
  ENTREGADO: 'Entregado',
  CERRADO: 'Cerrado',
  RECHAZADO: 'Rechazado',
  CANCELADO: 'Cancelado',
}

export const prioridadLabel: Record<Prioridad, string> = {
  BAJA: 'Baja',
  MEDIA: 'Media',
  ALTA: 'Alta',
  URGENTE: 'Urgente',
}

export const metodoLabel: Record<MetodoPago, string> = {
  EFECTIVO: 'Efectivo',
  TRANSFERENCIA: 'Transferencia',
  TARJETA: 'Tarjeta',
}

export const tipoCitaLabel: Record<TipoCita, string> = {
  RECEPCION: 'Recepción',
  VISITA: 'Visita técnica',
  ENTREGA: 'Entrega',
}

export const estadoTono: Record<EstadoOrden, 'neutro' | 'azul' | 'amarillo' | 'verde' | 'rojo' | 'tinta'> = {
  RECIBIDO: 'azul',
  DIAGNOSTICO: 'azul',
  ESPERANDO_APROBACION: 'amarillo',
  APROBADO: 'verde',
  EN_REPARACION: 'amarillo',
  LISTO: 'verde',
  ENTREGADO: 'tinta',
  CERRADO: 'tinta',
  RECHAZADO: 'rojo',
  CANCELADO: 'rojo',
}

export const iniciales = (nombre?: string): string =>
  (nombre ?? '')
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((parte) => parte[0]?.toUpperCase())
    .join('')
