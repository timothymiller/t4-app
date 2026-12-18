import { createSignal } from 'solid-js'

export type Toast = { id: number; title: string; message?: string }

const [toast, setToast] = createSignal<Toast | null>(null)
export { toast }

let nextId = 0
let timer: ReturnType<typeof setTimeout> | undefined

/** App-wide toast, the counterpart of Tamagui's `useToastController().show`. */
export function showToast(title: string, message?: string) {
  clearTimeout(timer)
  setToast({ id: ++nextId, title, message })
  timer = setTimeout(() => setToast(null), 3500)
}

export function dismissToast() {
  clearTimeout(timer)
  setToast(null)
}
