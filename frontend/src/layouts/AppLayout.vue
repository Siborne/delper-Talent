<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  DataAnalysis,
  OfficeBuilding,
  User,
  TrendCharts,
  Money,
  Key,
  Avatar,
  SwitchButton
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { roleLabel } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const menus = computed(() => {
  const items = [
    { path: '/dashboard', label: '工作台', icon: DataAnalysis },
    { path: '/employees', label: '员工管理', icon: User, roles: ['ADMIN', 'HR'] },
    { path: '/departments', label: '部门管理', icon: OfficeBuilding, roles: ['ADMIN', 'HR'] },
    { path: '/performance', label: '绩效管理', icon: TrendCharts, roles: ['ADMIN', 'HR', 'MANAGER'] },
    { path: '/salaries', label: '薪资管理', icon: Money, roles: ['ADMIN', 'HR'] },
    { path: '/users', label: '账号管理', icon: Key, roles: ['ADMIN'] },
    { path: '/profile', label: '个人中心', icon: Avatar },
    { path: '/my-salary', label: '我的工资', icon: Money, roles: ['EMPLOYEE', 'MANAGER'] }
  ]
  return items.filter((item) => !item.roles || (auth.role && item.roles.includes(auth.role)))
})

const activeMenu = computed(() => route.path)
const title = computed(() => (route.meta.title as string) ?? '工作台')

async function handleLogout() {
  await auth.logout()
  router.push('/login')
}
</script>

<template>
  <div class="shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">D</div>
        <div>
          <div class="brand-name">Delper Talent</div>
          <div class="brand-sub">人力资源管理系统</div>
        </div>
      </div>
      <el-menu :default-active="activeMenu" router class="nav">
        <el-menu-item v-for="menu in menus" :key="menu.path" :index="menu.path">
          <el-icon><component :is="menu.icon" /></el-icon>
          <span>{{ menu.label }}</span>
        </el-menu-item>
      </el-menu>
      <div class="sidebar-foot">
        <div class="user-chip">
          <el-avatar :size="34">{{ auth.user?.displayName?.slice(0, 1) }}</el-avatar>
          <div>
            <div class="user-name">{{ auth.user?.displayName }}</div>
            <div class="user-role">{{ roleLabel(auth.role ?? '') }}</div>
          </div>
        </div>
        <el-button text :icon="SwitchButton" @click="handleLogout">退出登录</el-button>
      </div>
    </aside>

    <main class="main">
      <header class="topbar">
        <div>
          <div class="crumb">Delper Talent / {{ title }}</div>
          <h1>{{ title }}</h1>
        </div>
        <div class="topbar-meta">
          <span class="status-dot"></span>
          <span>服务运行中</span>
        </div>
      </header>
      <div class="content">
        <router-view />
      </div>
    </main>
  </div>
</template>

<style scoped>
.shell {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 248px;
  flex: 0 0 248px;
  background: #0f1c24;
  color: #d0d5dd;
  display: flex;
  flex-direction: column;
  padding: 20px 14px;
  position: sticky;
  top: 0;
  height: 100vh;
}

.brand {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 4px 10px 22px;
}

.brand-mark {
  width: 38px;
  height: 38px;
  border-radius: 11px;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #2f8f76, #d97706);
  color: #fff;
  font-weight: 700;
}

.brand-name {
  color: #fff;
  font-weight: 650;
  letter-spacing: -0.01em;
}

.brand-sub {
  font-size: 12px;
  color: #98a2b3;
  margin-top: 2px;
}

.nav {
  border: 0;
  background: transparent;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: #c3cad5;
  --el-menu-hover-bg-color: rgba(255, 255, 255, 0.06);
  --el-menu-active-color: #fff;
}

.nav :deep(.el-menu-item) {
  border-radius: 10px;
  margin-bottom: 4px;
  height: 44px;
}

.nav :deep(.el-menu-item.is-active) {
  background: #1f6f5c;
}

.sidebar-foot {
  margin-top: auto;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding-top: 14px;
}

.user-chip {
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 6px 8px 10px;
}

.user-name {
  color: #fff;
  font-size: 14px;
}

.user-role {
  color: #98a2b3;
  font-size: 12px;
}

.sidebar-foot :deep(.el-button) {
  color: #98a2b3;
}

.main {
  flex: 1;
  min-width: 0;
}

.topbar {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  padding: 26px 32px 20px;
  background: #fff;
  border-bottom: 1px solid var(--talent-line);
}

.topbar h1 {
  margin: 4px 0 0;
  font-size: 24px;
  letter-spacing: -0.02em;
}

.crumb {
  color: var(--talent-muted);
  font-size: 12px;
}

.topbar-meta {
  display: flex;
  gap: 8px;
  align-items: center;
  color: var(--talent-muted);
  font-size: 13px;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #12b76a;
}

.content {
  padding: 24px 32px 40px;
}

@media (max-width: 900px) {
  .sidebar {
    width: 76px;
    flex-basis: 76px;
    padding: 16px 8px;
  }
  .brand-text,
  .brand-name,
  .brand-sub,
  .nav :deep(.el-menu-item span),
  .user-chip div,
  .sidebar-foot :deep(.el-button span) {
    display: none;
  }
  .brand {
    justify-content: center;
    padding: 4px 0 18px;
  }
  .nav :deep(.el-menu-item) {
    justify-content: center;
  }
  .content {
    padding: 18px 14px 32px;
  }
  .topbar {
    padding: 20px 16px 16px;
  }
}
</style>
