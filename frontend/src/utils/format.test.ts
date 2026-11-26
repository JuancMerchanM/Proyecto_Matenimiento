import { describe, expect, it } from 'vitest'
import {
  estadoLabel,
  estadoTono,
  fecha,
  iniciales,
  metodoLabel,
  money,
  prioridadLabel,
} from '@/utils/format'

describe('formato de datos', () => {
  it('presenta importes en dólares con dos decimales', () => {
    expect(money(54.75)).toContain('54,75')
    expect(money(0)).toContain('0,00')
    expect(money(null)).toContain('0,00')
  })

  it('presenta fechas ISO en español y usa guion cuando falta el dato', () => {
    expect(fecha('2026-11-24')).toBe('24 de nov 2026')
    expect(fecha(null)).toBe('—')
  })

  it('calcula las iniciales del nombre', () => {
    expect(iniciales('Ana Torres')).toBe('AT')
    expect(iniciales('Carlos')).toBe('C')
    expect(iniciales(undefined)).toBe('')
  })

  it('traduce estados, prioridades y métodos de pago', () => {
    expect(estadoLabel.ESPERANDO_APROBACION).toBe('Esperando aprobación')
    expect(estadoLabel.CERRADO).toBe('Cerrado')
    expect(prioridadLabel.URGENTE).toBe('Urgente')
    expect(metodoLabel.TRANSFERENCIA).toBe('Transferencia')
  })

  it('asigna un tono visual a cada estado', () => {
    expect(estadoTono.APROBADO).toBe('verde')
    expect(estadoTono.RECHAZADO).toBe('rojo')
    expect(estadoTono.ENTREGADO).toBe('tinta')
  })
})
