import { useNavigate } from '@solidjs/router'
import { createSignal } from 'solid-js'
import { sendPasswordReset, updatePassword } from '../lib/auth'
import { showToast } from '../lib/toast'
import { errorMessage } from '../lib/trpc'
import { button, input } from './ui'

/** `email` requests a reset link; `password` sets a new password after following that link. */
export default function PasswordForm(props: { mode: 'email' | 'password' }) {
  const navigate = useNavigate()
  const [busy, setBusy] = createSignal(false)
  const isEmail = () => props.mode === 'email'

  async function onSubmit(event: SubmitEvent) {
    event.preventDefault()
    const value = String(
      new FormData(event.currentTarget as HTMLFormElement).get('value') ?? ''
    ).trim()
    setBusy(true)
    try {
      if (isEmail()) {
        await sendPasswordReset(value)
        showToast('Check your email', 'A password reset link is on its way.')
      } else {
        await updatePassword(value)
        showToast('Password updated')
      }
      navigate('/', { replace: true })
    } catch (error) {
      showToast(
        isEmail() ? 'Password reset request failed' : 'Password change failed',
        errorMessage(error)
      )
    } finally {
      setBusy(false)
    }
  }

  return (
    <main class='flex justify-center px-4 py-12'>
      <form
        class='w-full max-w-sm space-y-4 rounded-3xl bg-white p-8 shadow-xl ring-1 ring-slate-900/5 dark:bg-slate-900 dark:ring-white/10'
        onSubmit={onSubmit}
      >
        <h1 class='text-xl font-bold'>
          {isEmail() ? 'Reset your password' : 'Choose a new password'}
        </h1>
        <p class='text-sm text-slate-500'>
          {isEmail()
            ? 'We’ll email you a link to set a new password.'
            : 'Enter the new password for your account.'}
        </p>
        <input
          class={input}
          name='value'
          type={isEmail() ? 'email' : 'password'}
          autocomplete={isEmail() ? 'email' : 'new-password'}
          placeholder={isEmail() ? 'Email' : 'New password'}
          required
        />
        <button type='submit' class={`${button.primary} w-full`} disabled={busy()}>
          {isEmail() ? 'Send reset link' : 'Update password'}
        </button>
      </form>
    </main>
  )
}
