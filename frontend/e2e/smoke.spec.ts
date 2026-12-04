import { expect, test } from '@playwright/test'

const credentials = {
  admin: 'Admin123!',
  employee: 'Talent123!'
}

async function login(page: import('@playwright/test').Page, username: string) {
  await page.goto('/login')
  await page.fill('input[placeholder="请输入账号"]', username)
  await page.fill('input[placeholder="请输入密码"]', credentials[username as keyof typeof credentials])
  await page.getByRole('button', { name: '进入系统' }).click()
  await page.waitForURL('**/dashboard')
}

test('admin sees seeded employees and salary summary', async ({ page }) => {
  await login(page, 'admin')
  await expect(page.getByText('员工总数')).toBeVisible()
  await expect(page.getByText('在职员工')).toBeVisible()

  await page.goto('/employees')
  await expect(page.locator('tbody tr', { hasText: '陈默' })).toBeVisible()
  await expect(page.locator('tbody tr', { hasText: 'EMP0001' })).toBeVisible()
  await expect(page.locator('tbody tr', { hasText: '开发工程师' })).toBeVisible()
  await page.getByText('全部岗位', { exact: true }).click()
  await page.getByRole('option', { name: '测试工程师' }).click()
  await page.getByRole('button', { name: '查询' }).click()
  await expect(page.locator('tbody tr')).toHaveCount(1)
  await expect(page.getByText('周岚')).toBeVisible()

  await page.goto('/performance')
  await expect(page.getByText('85.25')).toBeVisible()
  await expect(page.getByText('核心模块交付稳定')).toBeVisible()
  const filtered = await page.request.get('/api/performances?month=2026-12&departmentId=3', {
    headers: { Authorization: `Bearer ${await page.evaluate(() => localStorage.getItem('talent_token'))}` }
  })
  expect(filtered.ok()).toBeTruthy()
  const filteredBody = await filtered.json()
  expect(filteredBody.data).toHaveLength(1)
  expect(filteredBody.data[0].employeeName).toBe('许安')

  await page.goto('/salaries')
  await expect(page.getByText('核算人数')).toBeVisible()
  await expect(page.getByText('应发合计')).toBeVisible()
  await expect(page.locator('.stat-card', { hasText: '实发合计' })).toBeVisible()
  await expect(page.locator('tbody tr', { hasText: '陈默' })).toBeVisible()
})

test('employee only sees own payslip', async ({ page }) => {
  await login(page, 'employee')
  await page.goto('/my-salary')
  await expect(page.getByRole('heading', { name: '周岚' })).toBeVisible()
  await expect(page.getByText('测试工程师')).toBeVisible()
  await expect(page.getByText('¥12,896.00')).toBeVisible()
})

test('employee cannot open employee management', async ({ page }) => {
  await login(page, 'employee')
  await page.goto('/employees')
  await expect(page).toHaveURL(/\/dashboard$/)
})
