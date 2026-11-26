export type Rol = 'CLIENTE' | 'TECNICO' | 'ADMIN'

export type EstadoOrden =
  | 'RECIBIDO'
  | 'DIAGNOSTICO'
  | 'ESPERANDO_APROBACION'
  | 'APROBADO'
  | 'EN_REPARACION'
  | 'LISTO'
  | 'ENTREGADO'
  | 'CERRADO'
  | 'RECHAZADO'
  | 'CANCELADO'

export type Prioridad = 'BAJA' | 'MEDIA' | 'ALTA' | 'URGENTE'
export type MetodoPago = 'EFECTIVO' | 'TRANSFERENCIA' | 'TARJETA'
export type TipoCita = 'RECEPCION' | 'VISITA' | 'ENTREGA'

export interface Usuario {
  id: number
  nombre: string
  email: string
  telefono?: string
  rol: Rol
  activo: boolean
  creadoEn?: string
}

export interface TipoEquipo {
  id: number
  nombre: string
  icono?: string
  activo: boolean
}

export interface Marca {
  id: number
  nombre: string
  activo: boolean
}

export interface Repuesto {
  id: number
  sku: string
  nombre: string
  categoria?: string
  stock: number
  stockMinimo: number
  precio: number
  activo: boolean
  stockBajo: boolean
}

export interface Equipo {
  id: number
  tipoEquipoId: number
  tipoEquipo: string
  icono?: string
  marcaId: number
  marca: string
  modelo: string
  numeroSerie: string
  fechaCompra?: string
  fotoUrl?: string
  notas?: string
  activo: boolean
  ordenes: number
  creadoEn?: string
}

export interface Detalle {
  id: number
  repuestoId: number
  sku: string
  nombre: string
  cantidad: number
  precioUnitario: number
  subtotal: number
}

export interface Pago {
  id: number
  monto: number
  metodo: MetodoPago
  referencia?: string
  fecha: string
  registradoPor: string
}

export interface Historial {
  id: number
  estadoAnterior?: EstadoOrden
  estadoNuevo: EstadoOrden
  comentario?: string
  usuario: string
  fecha: string
}

export interface Calificacion {
  id: number
  puntuacion: number
  comentario?: string
  fecha: string
}

export interface Cita {
  id: number
  ordenId: number
  codigoOrden: string
  tecnicoId: number
  tecnicoNombre: string
  fechaHora: string
  tipo: TipoCita
  notas?: string
}

export interface OrdenResumen {
  id: number
  codigo: string
  estado: EstadoOrden
  prioridad: Prioridad
  clienteNombre: string
  tecnicoNombre?: string
  equipo: string
  fallaReportada: string
  fechaRecepcion: string
  fechaPromesa?: string
  total: number
  saldo: number
}

export interface Orden {
  id: number
  codigo: string
  estado: EstadoOrden
  prioridad: Prioridad
  fallaReportada: string
  diagnostico?: string
  observaciones?: string
  fechaRecepcion: string
  fechaPromesa?: string
  fechaEntrega?: string
  manoObra: number
  total: number
  pagado: number
  saldo: number
  garantiaDias: number
  garantiaHasta?: string
  cliente: Usuario
  tecnico?: Usuario
  equipo: Equipo
  detalles: Detalle[]
  pagos: Pago[]
  historial: Historial[]
  calificacion?: Calificacion
  citas: Cita[]
  creadoEn?: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface Resumen {
  ordenesAbiertas: number
  ordenesMes: number
  clientes: number
  tecnicos: number
  ingresosMes: number
  tiempoMedioHoras: number
  satisfaccion?: number
  calificaciones: number
  porEstado: Record<string, number>
  stockBajo: Repuesto[]
  recientes: OrdenResumen[]
}

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  expiresInSeconds: number
  usuario: Usuario
}
