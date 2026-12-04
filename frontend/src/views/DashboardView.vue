<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { dashboardApi, salaryApi } from '@/api'
import type { DashboardSummary, Salary } from '@/api/types'
import { useAuthStore } from '@/stores/auth'
import { currentMonth, money, roleLabel } from '@/utils/format'

const router = useRouter()
const auth = useAuthStore()
const summary = ref<DashboardSummary | null>(null)
const salaries = ref<Salary[]>([])
const month = currentMonth()

onMounted(async () => {
  const { data } = await dashboardApi.summary()
  summary.value = data.data
  if (auth.role === 'EMPLOYEE' || auth.role === 'MANAGER') {
    const result = await salaryApi.list({ month })
    salaries.value = result.data.data
  }
})

const cards = computed(() => {
  if (auth.role === 'EMPLOYEE') {
    return [
      { key: 'activeEmployeeCount', label: '在职状态', suffix: '人' },
      { key: 'currentMonthNetSalary', label: '本月实发', suffix: '元' }
    ]
  }
  return [
    { key: 'employeeCount', label: '员工总数', suffix: '人' },
    { key: 'activeEmployeeCount', label: '在职员工', suffix: '人' },
    { key: 'departmentCount', label: '部门数量', suffix: '个' },
    { key: 'pendingPerformanceCount', label: '本月待核工资', suffix: '人' }
  ]
})
</script>

<template>
  <div class="page">
    <section class="hero">
      <div>
        <div class="hero-kicker">HR OPERATIONS · {{ month }}</div>
        <h2>{{ auth.user?.displayName }}，今天从这里开始。</h2>
        <p>
          当前身份是 {{ roleLabel(auth.role ?? '') }}。员工、绩效、薪资共用同一套数据，
          每次修改都会写回 MySQL。
        </p>
      </div>
      <div class="hero-actions">
        <el-button v-if="auth.canManage" type="primary" @click="router.push('/employees')">
          新增员工
        </el-button>
        <el-button v-if="auth.canManage" @click="router.push('/salaries')">核算工资</el-button>
        <el-button v-else @click="router.push('/my-salary')">查看工资条</el-button>
      </div>
    </section>

    <section class="stat-grid">
      <article v-for="card in cards" :key="card.key" class="stat-card">
        <div class="stat-label">{{ card.label }}</div>
        <div class="stat-value">
          <template v-if="card.key === 'currentMonthNetSalary'">
            {{ money(summary?.currentMonthNetSalary) }}
          </template>
          <template v-else>
            {{ summary?.[card.key as keyof DashboardSummary] ?? 0 }}
          </template>
          <small v-if="card.key !== 'currentMonthNetSalary'">{{ card.suffix }}</small>
        </div>
      </article>
      <article v-if="auth.role !== 'EMPLOYEE'" class="stat-card accent">
        <div class="stat-label">本月实发合计</div>
        <div class="stat-value">{{ money(summary?.currentMonthNetSalary) }}</div>
      </article>
    </section>

    <section class="panel">
      <div class="panel-head">
        <div>
          <h3>本月工资进度</h3>
          <p class="muted">工资生成后，员工端可以查看自己的工资条。</p>
        </div>
        <el-button v-if="auth.canManage" text type="primary" @click="router.push('/salaries')">
          前往薪资管理
        </el-button>
      </div>
      <el-empty v-if="!summary || summary.currentMonthNetSalary === 0" description="本月工资还未生成">
        <el-button v-if="auth.canManage" type="primary" @click="router.push('/salaries')">
          去生成
        </el-button>
      </el-empty>
      <div v-else class="progress">
        <div class="progress-bar">
          <span
            :style="{
              width: `${Math.round(
                ((summary.employeeCount - summary.pendingPerformanceCount) /
                  Math.max(summary.employeeCount, 1)) *
                  100
              )}%`
            }"
          ></span>
        </div>
        <p class="muted">
          已核算 {{ summary.employeeCount - summary.pendingPerformanceCount }} /
          {{ summary.employeeCount }} 人
        </p>
      </div>
    </section>

    <section v-if="salaries.length" class="panel">
      <div class="panel-head">
        <h3>我的本月工资</h3>
      </div>
      <el-table :data="salaries" size="small">
        <el-table-column prop="month" label="月份" width="100" />
        <el-table-column prop="baseSalary" label="基本工资">
          <template #default="{ row }">{{ money(row.baseSalary) }}</template>
        </el-table-column>
        <el-table-column prop="performancePay" label="绩效工资">
          <template #default="{ row }">{{ money(row.performancePay) }}</template>
        </el-table-column>
        <el-table-column prop="tax" label="个税">
          <template #default="{ row }">{{ money(row.tax) }}</template>
        </el-table-column>
        <el-table-column prop="netSalary" label="实发">
          <template #default="{ row }"><strong>{{ money(row.netSalary) }}</strong></template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<style scoped>
.hero {
  display: flex;
  justify-content: space-between;
  gap: 24px;
  align-items: flex-end;
  padding: 28px;
  border-radius: 18px;
  color: #fff;
  background:
    radial-gradient(circle at 85% 20%, rgba(217, 119, 6, 0.4), transparent 36%),
    linear-gradient(120deg, #0f1c24, #1f4a43);
}

.hero-kicker {
  font-size: 11px;
  letter-spacing: 0.18em;
  color: #9fb3ad;
}

.hero h2 {
  margin: 12px 0 8px;
  font-size: 28px;
  letter-spacing: -0.03em;
}

.hero p {
  margin: 0;
  max-width: 560px;
  color: #c3d0cc;
  line-height: 1.7;
  font-size: 14px;
}

.hero-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.hero-actions :deep(.el-button--primary) {
  background: #d97706;
  border-color: #d97706;
}

.stat-value small {
  font-size: 13px;
  font-weight: 400;
  color: var(--talent-muted);
}

.accent {
  background: var(--talent-primary-soft);
  border-color: #cfe3dc;
}

.panel-head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: flex-start;
}

.panel-head h3 {
  margin: 0;
}

.panel-head p {
  margin: 6px 0 18px;
}

.progress-bar {
  height: 10px;
  border-radius: 999px;
  background: #eef1f4;
  overflow: hidden;
}

.progress-bar span {
  display: block;
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, #1f6f5c, #d97706);
}

@media (max-width: 760px) {
  .hero {
    flex-direction: column;
    align-items: flex-start;
    padding: 22px;
  }
  .hero h2 {
    font-size: 22px;
  }
}
</style>
