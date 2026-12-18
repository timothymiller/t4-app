import { Show } from 'solid-js'
import { dismissToast, toast } from '../lib/toast'

export default function Toaster() {
  return (
    <div
      class='pointer-events-none fixed inset-x-0 top-4 z-50 flex justify-center px-4'
      aria-live='polite'
    >
      <Show when={toast()}>
        {(t) => (
          <button
            type='button'
            onClick={dismissToast}
            class='pointer-events-auto w-full max-w-sm rounded-2xl bg-white/90 p-4 text-left shadow-lg ring-1 ring-slate-900/10 backdrop-blur dark:bg-slate-800/90 dark:ring-white/10'
          >
            <p class='font-semibold'>{t().title}</p>
            <Show when={t().message}>
              <p class='mt-1 text-sm text-slate-600 dark:text-slate-300'>{t().message}</p>
            </Show>
          </button>
        )}
      </Show>
    </div>
  )
}
