import { createSignal } from 'solid-js'

export type Theme = 'system' | 'light' | 'dark'
export const themes: Theme[] = ['system', 'light', 'dark']

const stored = (typeof localStorage !== 'undefined' &&
  localStorage.getItem('theme')) as Theme | null
const [theme, setThemeSignal] = createSignal<Theme>(
  stored && themes.includes(stored) ? stored : 'system'
)
export { theme }

const media =
  typeof matchMedia !== 'undefined' ? matchMedia('(prefers-color-scheme: dark)') : undefined

function apply(value: Theme) {
  const dark = value === 'dark' || (value === 'system' && !!media?.matches)
  document.documentElement.classList.toggle('dark', dark)
}

media?.addEventListener('change', () => apply(theme()))

export function setTheme(value: Theme) {
  setThemeSignal(value)
  localStorage.setItem('theme', value)
  apply(value)
}
