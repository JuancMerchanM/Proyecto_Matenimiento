import { ref } from 'vue'
import { defineStore } from 'pinia'

export type ToastTipo = 'success' | 'error' | 'info'

export interface Toast {
  id: number
  tipo: ToastTipo
  texto: string
}

let secuencia = 0

export const useToastStore = defineStore('toast', () => {
  const items = ref<Toast[]>([])

  function remove(id: number) {
    items.value = items.value.filter((toast) => toast.id !== id)
  }

  function push(tipo: ToastTipo, texto: string) {
    const id = ++secuencia
    items.value.push({ id, tipo, texto })
    window.setTimeout(() => remove(id), 4800)
  }

  const success = (texto: string) => push('success', texto)
  const error = (texto: string) => push('error', texto)
  const info = (texto: string) => push('info', texto)

  return { items, push, remove, success, error, info }
})
