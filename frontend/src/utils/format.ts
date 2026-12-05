export function money(value: number | string | null | undefined): string {
  const amount = Number(value ?? 0)
  if (Number.isNaN(amount)) {
    return '¥0.00'
  }
  return `¥${amount.toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })}`
}

export function currentMonth(): string {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
}

export function roleLabel(role: string): string {
  const map: Record<string, string> = {
    ADMIN: '管理员',
    HR: 'HR 专员',
    MANAGER: '部门经理',
    EMPLOYEE: '员工'
  }
  return map[role] ?? role
}

export function statusLabel(status: string): string {
  const map: Record<string, string> = {
    ACTIVE: '在职',
    RESIGNED: '离职',
    DISABLED: '停用'
  }
  return map[status] ?? status
}

export function downloadBlob(blob: Blob, filename: string) {
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.click()
  URL.revokeObjectURL(url)
}
