import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/LoginView.vue'),
      meta: { public: true }
    },
    {
      path: '/',
      component: () => import('@/layouts/AppLayout.vue'),
      children: [
        { path: '', redirect: '/dashboard' },
        {
          path: 'dashboard',
          name: 'dashboard',
          component: () => import('@/views/DashboardView.vue'),
          meta: { title: '工作台' }
        },
        {
          path: 'employees',
          name: 'employees',
          component: () => import('@/views/EmployeeView.vue'),
          meta: { title: '员工管理', roles: ['ADMIN', 'HR'] }
        },
        {
          path: 'departments',
          name: 'departments',
          component: () => import('@/views/DepartmentView.vue'),
          meta: { title: '部门管理', roles: ['ADMIN', 'HR'] }
        },
        {
          path: 'performance',
          name: 'performance',
          component: () => import('@/views/PerformanceView.vue'),
          meta: { title: '绩效管理', roles: ['ADMIN', 'HR', 'MANAGER'] }
        },
        {
          path: 'salaries',
          name: 'salaries',
          component: () => import('@/views/SalaryView.vue'),
          meta: { title: '薪资管理', roles: ['ADMIN', 'HR'] }
        },
        {
          path: 'users',
          name: 'users',
          component: () => import('@/views/UserView.vue'),
          meta: { title: '账号管理', roles: ['ADMIN'] }
        },
        {
          path: 'profile',
          name: 'profile',
          component: () => import('@/views/ProfileView.vue'),
          meta: { title: '个人中心' }
        },
        {
          path: 'my-salary',
          name: 'my-salary',
          component: () => import('@/views/MySalaryView.vue'),
          meta: { title: '我的工资' }
        },
        {
          path: 'raises',
          name: 'raises',
          component: () => import('@/views/RaiseView.vue'),
          meta: { title: '调薪申请' }
        }
      ]
    },
    { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
  ]
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (!to.meta.public && !auth.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.name === 'login' && auth.isLoggedIn) {
    return { name: 'dashboard' }
  }
  const roles = to.meta.roles as string[] | undefined
  if (roles && auth.role && !roles.includes(auth.role)) {
    return { name: 'dashboard' }
  }
  return true
})

export default router
