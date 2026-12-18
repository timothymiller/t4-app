import type { Provider } from '@supabase/supabase-js'
import { useNavigate } from '@solidjs/router'
import { createSignal, For, Show } from 'solid-js'
import { signIn, signInWithProvider, signUp } from '../lib/auth'
import { showToast } from '../lib/toast'
import { errorMessage } from '../lib/trpc'
import { button, input, link } from './ui'

const providers: { id: Provider; label: string; icon: string }[] = [
  { id: 'google', label: 'Google', icon: '/auth/google-logo.png' },
  { id: 'apple', label: 'Apple', icon: '/auth/apple-logo.png' },
  { id: 'discord', label: 'Discord', icon: '/auth/discord-logo.png' },
]

export default function AuthForm(props: { mode: 'sign-in' | 'sign-up' }) {
  const navigate = useNavigate()
  const [busy, setBusy] = createSignal(false)
  const isSignUp = () => props.mode === 'sign-up'

  async function run(failure: string, work: () => Promise<void>) {
    setBusy(true)
    try {
      await work()
    } catch (error) {
      showToast(failure, errorMessage(error))
    } finally {
      setBusy(false)
    }
  }

  function onSubmit(event: SubmitEvent) {
    event.preventDefault()
    const data = new FormData(event.currentTarget as HTMLFormElement)
    const email = String(data.get('email') ?? '').trim()
    const password = String(data.get('password') ?? '')
    if (isSignUp()) {
      void run('Sign up failed', async () => {
        const needsConfirmation = await signUp(email, password)
        if (needsConfirmation) showToast('Email Confirmation', 'Check your email')
        navigate('/', { replace: true })
      })
    } else {
      void run('Sign in failed', async () => {
        await signIn(email, password)
        navigate('/', { replace: true })
      })
    }
  }

  return (
    <main class='flex justify-center px-4 py-12'>
      <div class='w-full max-w-sm space-y-5 rounded-3xl bg-white p-8 shadow-xl ring-1 ring-slate-900/5 dark:bg-slate-900 dark:ring-white/10'>
        <h1 class='text-xl font-bold'>
          {isSignUp() ? 'Create your account' : 'Sign in to your account'}
        </h1>

        <div class='grid grid-cols-3 gap-3'>
          <For each={providers}>
            {(p) => (
              <button
                type='button'
                class={`${button.outline} px-0`}
                disabled={busy()}
                aria-label={`Continue with ${p.label}`}
                onClick={() => run(`${p.label} sign in failed`, () => signInWithProvider(p.id))}
              >
                <img
                  src={p.icon}
                  alt=''
                  class={['size-5 object-contain', { 'dark:invert': p.id === 'apple' }]}
                />
              </button>
            )}
          </For>
        </div>

        <div class='flex items-center gap-3 text-xs text-slate-500'>
          <span class='h-px flex-1 bg-slate-200 dark:bg-slate-700' />
          or
          <span class='h-px flex-1 bg-slate-200 dark:bg-slate-700' />
        </div>

        <form class='space-y-3' onSubmit={onSubmit}>
          <input
            class={input}
            name='email'
            type='email'
            autocomplete='email'
            placeholder='Email'
            required
          />
          <input
            class={input}
            name='password'
            type='password'
            autocomplete={isSignUp() ? 'new-password' : 'current-password'}
            placeholder='Password'
            required
          />
          <button type='submit' class={`${button.primary} w-full`} disabled={busy()}>
            {isSignUp() ? 'Sign up' : 'Sign in'}
          </button>
        </form>

        <p class='text-sm text-slate-500'>
          {isSignUp() ? 'Already have an account? ' : 'Don’t have an account? '}
          <a class={link} href={isSignUp() ? '/sign-in' : '/sign-up'}>
            {isSignUp() ? 'Sign in' : 'Sign up'}
          </a>
        </p>
        <Show when={!isSignUp()}>
          <p class='text-sm text-slate-500'>
            Forgot your password?{' '}
            <a class={link} href='/password-reset'>
              Reset it
            </a>
          </p>
        </Show>
      </div>
    </main>
  )
}
