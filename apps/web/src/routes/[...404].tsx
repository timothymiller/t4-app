import { Title } from '@solidjs/meta'
import type { RouteDefinition } from '@solidjs/router'
import { httpStatus } from '@solidjs/web'
import { link } from '../components/ui'

export const route = {
  preload: () => httpStatus(404),
} satisfies RouteDefinition

export default function NotFound() {
  return (
    <main class='px-4 py-24 text-center'>
      <Title>Not Found - T4 App</Title>
      <h1 class='text-3xl font-bold'>Page Not Found</h1>
      <p class='mt-4'>
        <a class={link} href='/'>
          Go home
        </a>
      </p>
    </main>
  )
}
