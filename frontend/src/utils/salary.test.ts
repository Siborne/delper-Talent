import { describe, expect, it } from 'vitest'
import { gradeOf, performanceFactor } from './salary'

describe('performance grading', () => {
  it('maps boundaries to grades', () => {
    expect(gradeOf(90)).toBe('S')
    expect(gradeOf(89.99)).toBe('A')
    expect(gradeOf(80)).toBe('A')
    expect(gradeOf(70)).toBe('B')
    expect(gradeOf(60)).toBe('C')
    expect(gradeOf(59.99)).toBe('D')
  })

  it('falls back to grade B when performance is missing', () => {
    expect(gradeOf(null)).toBe('B')
    expect(performanceFactor(undefined)).toBe(1.0)
  })
})
