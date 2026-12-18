import type { JSX } from '@solidjs/web'
import { createMemo, createSignal, For, onSettled } from 'solid-js'
import { visibleRange } from '../lib/virtual'

type Props<T> = {
  items: readonly T[]
  rowHeight: number
  overscan?: number
  class?: string
  children: (item: T) => JSX.Element
}

/** Fixed-row-height virtual list: only rows near the viewport are in the DOM. */
export default function VirtualList<T>(props: Props<T>) {
  let viewport: HTMLDivElement | undefined
  const [scrollTop, setScrollTop] = createSignal(0)
  const [height, setHeight] = createSignal(0)

  onSettled(() => {
    if (!viewport) return
    const el = viewport
    const observer = new ResizeObserver(() => setHeight(el.clientHeight))
    observer.observe(el)
    setHeight(el.clientHeight)
    return () => observer.disconnect()
  })

  const range = createMemo(() =>
    visibleRange(scrollTop(), height(), props.rowHeight, props.items.length, props.overscan)
  )

  return (
    <div
      ref={(el) => {
        viewport = el
      }}
      class={['overflow-y-auto', props.class]}
      onScroll={(e) => setScrollTop(e.currentTarget.scrollTop)}
    >
      <div style={{ height: `${props.items.length * props.rowHeight}px`, position: 'relative' }}>
        <div style={{ transform: `translateY(${range().start * props.rowHeight}px)` }}>
          <For each={props.items.slice(range().start, range().end)}>
            {(item) => <div style={{ height: `${props.rowHeight}px` }}>{props.children(item)}</div>}
          </For>
        </div>
      </div>
    </div>
  )
}
