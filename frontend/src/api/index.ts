import http from './http'
import type { ApiResponse } from './http'
import type {
  DashboardSummary,
  DashboardCharts,
  Department,
  Employee,
  LoginResult,
  PageResult,
  Performance,
  PerformanceStats,
  Profile,
  Raise,
  Salary,
  SalarySummary,
  SysUser
} from './types'

export const authApi = {
  login: (username: string, password: string) =>
    http.post<ApiResponse<LoginResult>>('/auth/login', { username, password }),
  logout: () => http.post('/auth/logout'),
  me: () => http.get<ApiResponse<LoginResult>>('/auth/me')
}

export const employeeApi = {
  page: (params: Record<string, unknown>) =>
    http.get<ApiResponse<PageResult<Employee>>>('/employees', { params }),
  get: (id: number) => http.get<ApiResponse<Employee>>(`/employees/${id}`),
  options: () =>
    http.get<ApiResponse<PageResult<Employee>>>('/employees', {
      params: { page: 1, size: 1000, status: 'ACTIVE' }
    }),
  create: (data: Record<string, unknown>) =>
    http.post<ApiResponse<Employee>>('/employees', data),
  update: (id: number, data: Record<string, unknown>) =>
    http.put<ApiResponse<Employee>>(`/employees/${id}`, data),
  resign: (id: number) => http.post(`/employees/${id}/resign`),
  remove: (id: number) => http.delete(`/employees/${id}`),
  exportCsv: (departmentId?: number) =>
    http.get('/employees/export', { params: { departmentId }, responseType: 'blob' })
}

export const departmentApi = {
  list: () => http.get<ApiResponse<Department[]>>('/departments'),
  create: (data: Record<string, unknown>) =>
    http.post<ApiResponse<Department>>('/departments', data),
  update: (id: number, data: Record<string, unknown>) =>
    http.put<ApiResponse<Department>>(`/departments/${id}`, data),
  remove: (id: number) => http.delete(`/departments/${id}`)
}

export const performanceApi = {
  list: (params: Record<string, unknown>) =>
    http.get<ApiResponse<Performance[]>>('/performances', { params }),
  save: (data: Record<string, unknown>) =>
    http.post<ApiResponse<Performance>>('/performances', data),
  stats: (params: Record<string, unknown>) =>
    http.get<ApiResponse<PerformanceStats>>('/performances/stats', { params })
}

export const salaryApi = {
  list: (params: Record<string, unknown>) =>
    http.get<ApiResponse<Salary[]>>('/salaries', { params }),
  generate: (month: string) =>
    http.post<ApiResponse<{ month: string; generated: number }>>('/salaries', { month }),
  summary: (month: string) =>
    http.get<ApiResponse<SalarySummary>>('/salaries/summary', { params: { month } }),
  mine: (month: string) =>
    http.get<ApiResponse<Salary>>('/salaries/me', { params: { month } }),
  adjust: (id: number, data: { adjustment: number; reason?: string }) =>
    http.put<ApiResponse<Salary>>(`/salaries/${id}/adjustment`, data)
}

export const dashboardApi = {
  summary: () => http.get<ApiResponse<DashboardSummary>>('/dashboard/summary'),
  charts: () => http.get<ApiResponse<DashboardCharts>>('/dashboard/charts')
}

export const exportApi = {
  employees: () => http.get('/exports/employees', { responseType: 'blob' }),
  salaries: (month: string) =>
    http.get('/exports/salaries', { params: { month }, responseType: 'blob' })
}

export const userApi = {
  list: () => http.get<ApiResponse<SysUser[]>>('/users'),
  create: (data: Record<string, unknown>) =>
    http.post<ApiResponse<SysUser>>('/users', data),
  update: (id: number, data: Record<string, unknown>) => http.put(`/users/${id}`, data),
  toggle: (id: number, enabled: boolean) =>
    http.put(`/users/${id}/status`, null, { params: { enabled } })
}

export const profileApi = {
  get: () => http.get<ApiResponse<Profile>>('/profile'),
  update: (data: Record<string, unknown>) => http.put<ApiResponse<Profile>>('/profile', data)
}

export const raiseApi = {
  list: () => http.get<ApiResponse<Raise[]>>('/raises'),
  submit: (data: { targetSalary: number; reason: string }) =>
    http.post<ApiResponse<Raise>>('/raises', data),
  review: (id: number, data: { decision: 'APPROVE' | 'REJECT'; comment?: string }) =>
    http.post<ApiResponse<Raise>>(`/raises/${id}/review`, data),
  revoke: (id: number) => http.post<ApiResponse<Raise>>(`/raises/${id}/revoke`),
  sendBack: (id: number) => http.post<ApiResponse<Raise>>(`/raises/${id}/send-back`)
}
