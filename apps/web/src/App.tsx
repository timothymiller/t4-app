import { Title } from '@solidjs/meta'
import { Errored, Loading } from 'solid-js'
import ThemeToggle from './components/ThemeToggle'
import Toaster from './components/Toaster'
import { errorMessage } from './lib/trpc'
import { Router } from './router'
import './App.css'

export default function App() {
  return (
    <Router>
      {(props) => (
        <>
          <Title>T4 App</Title>
          <header class='sticky top-0 z-40 flex items-center justify-between border-b border-slate-200/70 bg-white/80 px-4 py-3 backdrop-blur dark:border-slate-800 dark:bg-slate-950/80'>
            <a href='/' class='flex items-center gap-2 font-bold'>
              <img src='/t4-logo.png' alt='' class='size-7 rounded-lg' />
              T4 App
            </a>
            <ThemeToggle />
          </header>
          <Errored
            fallback={(error, reset) => (
              <main class='px-4 py-12 text-center'>
                <p class='text-red-600'>{errorMessage(error())}</p>
                <button type='button' class='mt-4 underline' onClick={reset}>
                  Try again
                </button>
              </main>
            )}
          >
            <Loading fallback={<main class='px-4 py-12 text-center text-slate-500'>Loading…</main>}>
              {props.children}
            </Loading>
          </Errored>
          <Toaster />
        </>
      )}
    </Router>
  )
}
