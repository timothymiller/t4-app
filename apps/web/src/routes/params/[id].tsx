import { Title } from '@solidjs/meta'
import type { RouteProps } from '@solidjs/router'
import { button } from '../../components/ui'

export default function Params(props: RouteProps<'/params/:id'>) {
  return (
    <main class='flex flex-col items-center gap-4 px-4 py-24 text-center'>
      <Title>Params - T4 App</Title>
      <h1 class='text-2xl font-bold'>This value is passed via params</h1>
      <p class='font-bold'>User ID: {props.params.id}</p>
      <a class={button.outline} href='/'>
        ‹ Go Home
      </a>
    </main>
  )
}
