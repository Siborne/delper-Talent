import type { Role } from '@/api/types'

export interface MenuItem {
  path: string
  label: string
  roles?: Role[]
}

export const menuItems: MenuItem[] = [
  { path: '/dashboard', label: '工作台' },
  { path: '/employees', label: '员工管理', roles: ['ADMIN', 'HR'] },
  { path: '/departments', label: '部门管理', roles: ['ADMIN', 'HR'] },
  { path: '/performance', label: '绩效管理', roles: ['ADMIN', 'HR', 'MANAGER'] },
  { path: '/salaries', label: '薪资管理', roles: ['ADMIN', 'HR'] },
  { path: '/users', label: '账号管理', roles: ['ADMIN'] },
  { path: '/profile', label: '个人中心' },
  { path: '/my-salary', label: '我的工资', roles: ['EMPLOYEE', 'MANAGER'] },
  { path: '/raises', label: '调薪申请', roles: ['ADMIN', 'HR', 'MANAGER', 'EMPLOYEE'] }
]

export function menusForRole(role: Role | null): MenuItem[] {
  if (!role) {
    return []
  }
  return menuItems.filter((item) => !item.roles || item.roles.includes(role))
}

export function canOpen(path: string, role: Role | null): boolean {
  const item = menuItems.find((menu) => menu.path === path)
  return !item || !item.roles || (role !== null && item.roles.includes(role))
}
