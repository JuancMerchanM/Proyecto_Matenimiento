import { mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'
import StatusBadge from '@/components/StatusBadge.vue'

describe('StatusBadge', () => {
  it('muestra la etiqueta legible del estado', () => {
    const wrapper = mount(StatusBadge, { props: { estado: 'ESPERANDO_APROBACION' } })
    expect(wrapper.text()).toContain('Esperando aprobación')
  })

  it('aplica el tono correspondiente y el tamaño pequeño', () => {
    const wrapper = mount(StatusBadge, { props: { estado: 'RECHAZADO', size: 'sm' } })
    expect(wrapper.classes()).toContain('tono-rojo')
    expect(wrapper.classes()).toContain('badge-sm')
    expect(wrapper.text()).toContain('Rechazado')
  })
})
