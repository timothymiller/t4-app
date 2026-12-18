import { For } from 'solid-js'
import { setTheme, type Theme, theme, themes } from '../lib/theme'

export default function ThemeToggle() {
  return (
    <label class='inline-flex items-center gap-2 text-sm'>
      <span class='sr-only'>Theme</span>
      <select
        class='rounded-full border border-slate-300 bg-transparent px-3 py-1.5 dark:border-slate-700'
        value={theme()}
        onChange={(e) => setTheme(e.currentTarget.value as Theme)}
      >
        <For each={themes}>
          {(t) => (
            <option value={t} class='text-slate-900'>
              {t[0].toUpperCase() + t.slice(1)}
            </option>
          )}
        </For>
      </select>
    </label>
  )
}
