import { describe, expect, it } from 'vitest'
import { canOpen, menusForRole } from './menu'

describe('role menus', () => {
  it('admin sees account management', () => {
    expect(menusForRole('ADMIN').map((menu) => menu.path)).toContain('/users')
  })

  it('hr does not see account management', () => {
    expect(canOpen('/users', 'HR')).toBe(false)
  })

  it('employee only sees self-service pages', () => {
    const paths = menusForRole('EMPLOYEE').map((menu) => menu.path)
    expect(paths).toEqual(['/dashboard', '/profile', '/my-salary', '/raises'])
  })

  it('manager sees department performance but not salary management', () => {
    expect(canOpen('/performance', 'MANAGER')).toBe(true)
    expect(canOpen('/salaries', 'MANAGER')).toBe(false)
  })
})
