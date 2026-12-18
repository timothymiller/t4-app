import { Title } from '@solidjs/meta'
import PasswordForm from '../../components/PasswordForm'

export default function PasswordReset() {
  return (
    <>
      <Title>Password Reset - T4 App</Title>
      <PasswordForm mode='email' />
    </>
  )
}
