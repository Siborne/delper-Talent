import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { authApi } from '@/api'
import type { LoginResult, Role } from '@/api/types'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('talent_token') ?? '')
  const user = ref<LoginResult | null>(
    JSON.parse(localStorage.getItem('talent_user') ?? 'null') as LoginResult | null
  )

  const isLoggedIn = computed(() => Boolean(token.value))
  const role = computed<Role | null>(() => user.value?.role ?? null)
  const isAdmin = computed(() => role.value === 'ADMIN')
  const canManage = computed(() => role.value === 'ADMIN' || role.value === 'HR')

  async function login(username: string, password: string) {
    const { data } = await authApi.login(username, password)
    token.value = data.data.token
    user.value = data.data
    localStorage.setItem('talent_token', token.value)
    localStorage.setItem('talent_user', JSON.stringify(user.value))
  }

  async function logout() {
    try {
      await authApi.logout()
    } finally {
      token.value = ''
      user.value = null
      localStorage.removeItem('talent_token')
      localStorage.removeItem('talent_user')
    }
  }

  return { token, user, isLoggedIn, role, isAdmin, canManage, login, logout }
})
