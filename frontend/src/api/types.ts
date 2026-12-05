export type Role = 'ADMIN' | 'HR' | 'MANAGER' | 'EMPLOYEE'

export interface LoginResult {
  token: string
  userId: number
  displayName: string
  role: Role
  employeeId?: number
}

export interface Employee {
  id: number
  empNo: string
  name: string
  gender: string
  birthDate?: string
  phone?: string
  email?: string
  departmentId: number
  departmentName?: string
  positionType: string
  positionLabel: string
  hireDate: string
  status: string
  baseSalary: number
  avatarUrl?: string
}

export interface Department {
  id: number
  name: string
  managerEmployeeId?: number
  managerName?: string
  description?: string
  employeeCount: number
  salaryTotal: number
  allowManagerSalaryView: boolean
}

export interface Profile {
  userId: number
  username: string
  displayName: string
  role: Role
  employee?: Employee
}

export interface Raise {
  id: number
  employeeId: number
  empNo?: string
  employeeName?: string
  departmentName?: string
  currentSalary: number
  targetSalary: number
  reason: string
  status: string
  submitterName?: string
  submittedAt?: string
  managerName?: string
  managerComment?: string
  managerReviewedAt?: string
  hrName?: string
  hrComment?: string
  hrReviewedAt?: string
  revokedAt?: string
  createdAt?: string
}

export interface PageResult<T> {
  items: T[]
  total: number
  page: number
  size: number
}

export interface Performance {
  id: number
  employeeId: number
  empNo: string
  employeeName: string
  departmentName?: string
  month: string
  score: number
  grade: string
  reviewerName?: string
  comment?: string
}

export interface PerformanceStats {
  total: number
  averageScore: number
  gradeCounts: Record<string, number>
}

export interface Salary {
  id: number
  employeeId: number
  empNo: string
  employeeName: string
  departmentName?: string
  positionLabel: string
  month: string
  baseSalary: number
  positionAllowance: number
  performancePay: number
  grossSalary: number
  socialInsurance: number
  taxableIncome: number
  tax: number
  netSalary: number
  performanceMissing: boolean
  adjustment: number
  adjustmentReason?: string
}

export interface SalarySummary {
  month: string
  employeeCount: number
  totalGross: number
  totalNet: number
  totalTax: number
  departments: Array<{
    departmentId: number
    departmentName: string
    employeeCount: number
    totalNet: number
  }>
}

export interface DashboardSummary {
  employeeCount: number
  activeEmployeeCount: number
  departmentCount: number
  pendingPerformanceCount: number
  currentMonthNetSalary: number
  salaryVisible: boolean
}

export interface ChartSegment {
  name: string
  value: number
}

export interface DashboardCharts {
  departmentHeadcount: ChartSegment[]
  performanceGrades: ChartSegment[]
  departmentSalary: ChartSegment[]
  salaryTrend: ChartSegment[]
}

export interface SysUser {
  id: number
  username: string
  displayName: string
  role: Role
  employeeId?: number
  employeeName?: string
  status: string
}
