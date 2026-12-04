import { describe, expect, it } from 'vitest'
import { money, roleLabel } from './format'

describe('format helpers', () => {
  it('formats money with two decimals', () => {
    expect(money(12345.6)).toBe('¥12,345.60')
    expect(money(null)).toBe('¥0.00')
  })

  it('maps roles to chinese labels', () => {
    expect(roleLabel('MANAGER')).toBe('部门经理')
    expect(roleLabel('UNKNOWN')).toBe('UNKNOWN')
  })
})
