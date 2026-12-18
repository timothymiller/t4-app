import { Title } from '@solidjs/meta'
import AuthForm from '../components/AuthForm'

export default function SignUp() {
  return (
    <>
      <Title>Sign Up - T4 App</Title>
      <AuthForm mode='sign-up' />
    </>
  )
}
