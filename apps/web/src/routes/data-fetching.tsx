import { Title } from '@solidjs/meta'
import type { JSX } from '@solidjs/web'
import { createMemo, Errored, Loading } from 'solid-js'
import { session } from '../lib/auth'
import { errorMessage, trpc } from '../lib/trpc'

export default function DataFetching() {
  const hello = createMemo(() => trpc.hello.world.query('world'))
  // Reading session() re-runs the query when the user signs in or out.
  const secret = createMemo(() => {
    session()
    return trpc.auth.secretMessage.query()
  })

  return (
    <main class='mx-auto max-w-xl space-y-6 px-4 py-12'>
      <Title>Data Fetching - T4 App</Title>
      <h1 class='text-3xl font-bold'>Data Fetching</h1>
      <Section title='Public Route'>{hello()}</Section>
      <Section title='Protected Route'>{secret()}</Section>
    </main>
  )
}

function Section(props: { title: string; children: JSX.Element }) {
  return (
    <section class='rounded-2xl bg-slate-50 p-5 dark:bg-slate-900'>
      <h2 class='mb-2 text-sm font-semibold text-slate-500'>{props.title}</h2>
      <Errored
        fallback={(error) => <p class='text-red-600 dark:text-red-400'>{errorMessage(error())}</p>}
      >
        <Loading fallback={<p class='text-slate-400'>Loading…</p>}>
          <p>{props.children}</p>
        </Loading>
      </Errored>
    </section>
  )
}
