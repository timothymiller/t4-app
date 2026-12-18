import { Title } from '@solidjs/meta'
import PasswordForm from '../../components/PasswordForm'

/** Opened from the reset email; supabase-js exchanges the link's code for a recovery session. */
export default function UpdatePassword() {
  return (
    <>
      <Title>Update Password - T4 App</Title>
      <PasswordForm mode='password' />
    </>
  )
}
