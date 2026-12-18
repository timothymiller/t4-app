import { Title } from '@solidjs/meta'
import { For, Show } from 'solid-js'
import { button, link } from '../components/ui'
import { session, signOut } from '../lib/auth'
import { showToast } from '../lib/toast'

const demos = [
  { label: 'Virtualized List', href: '/virtualized-list' },
  { label: 'Fetching Data', href: '/data-fetching' },
  { label: 'Params', href: '/params/tim' },
]

export default function Home() {
  let sheet: HTMLDialogElement | undefined

  return (
    <main class='mx-auto flex max-w-xl flex-col items-center gap-6 px-4 py-12 text-center'>
      <Title>T4 App</Title>
      <img src='/t4-logo.png' width='128' height='128' alt='T4 logo' class='rounded-2xl' />
      <h1 class='text-4xl font-bold tracking-tight'>👋 Hello, T4 App</h1>
      <hr class='w-full border-slate-200 dark:border-slate-800' />
      <p class='text-slate-600 dark:text-slate-300'>
        Solid 2 + Tailwind on web, SwiftUI and Compose on native.
      </p>
      <p class='text-slate-600 dark:text-slate-300'>
        The T4 Stack is made by{' '}
        <a class={link} href='https://twitter.com/ogtimothymiller' target='_blank' rel='noreferrer'>
          Tim Miller
        </a>
        , give it a star{' '}
        <a
          class={link}
          href='https://github.com/timothymiller/t4-app'
          target='_blank'
          rel='noreferrer'
        >
          on GitHub
        </a>
        .
      </p>
      <a class={button.outline} href='https://t4stack.com/' target='_blank' rel='noreferrer'>
        Learn More…
      </a>

      <h2 class='mt-4 text-xl font-bold'>🦮🐴 App Demos</h2>
      <div class='flex w-full max-w-xs flex-col gap-2'>
        <For each={demos}>
          {(demo) => (
            <a class={button.secondary} href={demo.href}>
              {demo.label}
            </a>
          )}
        </For>
        <button
          type='button'
          class={button.secondary}
          onClick={() => showToast('Hello world!', 'Description here')}
        >
          Show Toast
        </button>
        <button type='button' class={button.secondary} onClick={() => sheet?.showModal()}>
          Bottom Sheet
        </button>
      </div>

      <Show
        when={session()}
        fallback={
          <div class='flex gap-2'>
            <a class={button.primary} href='/sign-in'>
              Sign In
            </a>
            <a class={button.primary} href='/sign-up'>
              Sign Up
            </a>
          </div>
        }
      >
        <button type='button' class={button.primary} onClick={() => void signOut()}>
          Sign Out
        </button>
      </Show>

      <dialog
        ref={(el) => {
          sheet = el
        }}
        class='fixed inset-x-0 top-auto bottom-0 m-0 h-[80dvh] w-full max-w-none rounded-t-3xl bg-white p-6 text-inherit shadow-2xl backdrop:bg-black/40 dark:bg-slate-900'
        // Native light dismiss: a click outside or Esc closes it.
        closedby='any'
      >
        <div class='mx-auto mb-10 h-1.5 w-12 rounded-full bg-slate-300 dark:bg-slate-700' />
        <div class='flex h-full items-start justify-center pt-24'>
          <button
            type='button'
            aria-label='Close sheet'
            class='flex size-16 items-center justify-center rounded-full bg-slate-100 text-2xl dark:bg-slate-800'
            onClick={() => sheet?.close()}
          >
            ⌄
          </button>
        </div>
      </dialog>
    </main>
  )
}
