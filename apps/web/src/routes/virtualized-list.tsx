import { Title } from '@solidjs/meta'
import { createMemo, Errored, Loading, refresh, Show } from 'solid-js'
import VirtualList from '../components/VirtualList'
import { button } from '../components/ui'
import { type Car, errorMessage, trpc } from '../lib/trpc'

const currency = new Intl.NumberFormat('en-US', {
  style: 'currency',
  currency: 'USD',
  maximumFractionDigits: 0,
})
const number = new Intl.NumberFormat('en-US')

export default function VirtualizedList() {
  const cars = createMemo(() => trpc.car.all.query())

  return (
    <main class='mx-auto flex h-[calc(100dvh-57px)] max-w-2xl flex-col px-4 pt-6'>
      <Title>Cars - T4 App</Title>
      <h1 class='mb-4 text-3xl font-bold'>Cars</h1>
      <Errored
        fallback={(error, reset) => (
          <div class='py-12 text-center'>
            <p class='font-semibold'>Couldn’t load cars</p>
            <p class='mt-1 text-red-600 dark:text-red-400'>{errorMessage(error())}</p>
            <button
              type='button'
              class={`${button.secondary} mt-4`}
              onClick={() => {
                refresh(cars)
                reset()
              }}
            >
              Try Again
            </button>
          </div>
        )}
      >
        <Loading fallback={<p class='py-12 text-center text-slate-500'>Loading…</p>}>
          <Show when={cars().length > 0} fallback={<p class='py-12 text-center'>No cars found.</p>}>
            <VirtualList items={cars()} rowHeight={80} class='-mx-4 flex-1 px-4'>
              {(car) => <CarRow car={car} />}
            </VirtualList>
          </Show>
        </Loading>
      </Errored>
    </main>
  )
}

function CarRow(props: { car: Car }) {
  return (
    <div class='flex h-full items-center justify-between gap-4 border-b border-slate-200 dark:border-slate-800'>
      <div class='min-w-0'>
        <p class='truncate font-semibold'>
          {props.car.make} {props.car.model}
        </p>
        <p class='truncate text-sm text-slate-500'>
          {props.car.year} · {props.car.color} · {number.format(props.car.mileage)} mi ·{' '}
          {props.car.fuelType} · {props.car.transmission}
        </p>
      </div>
      <p class='font-semibold tabular-nums'>{currency.format(props.car.price)}</p>
    </div>
  )
}
