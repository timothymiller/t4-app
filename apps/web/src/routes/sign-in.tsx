import { Title } from '@solidjs/meta'
import AuthForm from '../components/AuthForm'

export default function SignIn() {
  return (
    <>
      <Title>Sign In - T4 App</Title>
      <AuthForm mode='sign-in' />
    </>
  )
}
