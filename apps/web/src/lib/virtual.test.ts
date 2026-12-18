import { describe, expect, it } from 'vitest'
import { visibleRange } from './virtual'

describe('visibleRange', () => {
  it('renders the first screen plus overscan at the top', () => {
    expect(visibleRange(0, 400, 80, 1000, 2)).toEqual({ start: 0, end: 7 })
  })

  it('follows the scroll position', () => {
    expect(visibleRange(800, 400, 80, 1000, 2)).toEqual({ start: 8, end: 17 })
  })

  it('clamps to the list length', () => {
    expect(visibleRange(79_000, 2000, 80, 1000, 5)).toEqual({ start: 982, end: 1000 })
  })

  it('handles empty lists, unmeasured viewports and overscroll', () => {
    expect(visibleRange(0, 400, 80, 0)).toEqual({ start: 0, end: 0 })
    expect(visibleRange(0, 0, 80, 10, 0)).toEqual({ start: 0, end: 0 })
    expect(visibleRange(-50, 160, 80, 10, 0)).toEqual({ start: 0, end: 2 })
  })
})
