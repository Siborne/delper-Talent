<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { dashboardApi, salaryApi } from '@/api'
import type { DashboardCharts, DashboardSummary, Salary } from '@/api/types'
import type { EChartsOption } from 'echarts'
import ChartCard from '@/components/ChartCard.vue'
import { useAuthStore } from '@/stores/auth'
import { currentMonth, money, roleLabel } from '@/utils/format'

const router = useRouter()
const auth = useAuthStore()
const summary = ref<DashboardSummary | null>(null)
const charts = ref<DashboardCharts | null>(null)
const salaries = ref<Salary[]>([])
const month = currentMonth()

onMounted(async () => {
  const { data } = await dashboardApi.summary()
  summary.value = data.data
  const chartResult = await dashboardApi.charts()
  charts.value = chartResult.data.data
  if (auth.role === 'EMPLOYEE') {
    const result = await salaryApi.list({ month })
    salaries.value = result.data.data
  }
})

const cards = computed(() => {
  if (auth.role === 'EMPLOYEE') {
    return [{ key: 'currentMonthNetSalary', label: '我的本月实发', suffix: '元' }]
  }
  return [
    { key: 'employeeCount', label: '员工总数', suffix: '人' },
    { key: 'activeEmployeeCount', label: '在职员工', suffix: '人' },
    { key: 'departmentCount', label: '部门数量', suffix: '个' },
    { key: 'pendingPerformanceCount', label: '本月待核工资', suffix: '人' }
  ]
})

const palette = ['#0284c7', '#0ea5e9', '#38bdf8', '#7dd3fc', '#bae6fd', '#0369a1']

const headcountOption = computed<EChartsOption>(() => ({
  color: palette,
  tooltip: { trigger: 'item' },
  legend: { bottom: 0, icon: 'circle', itemWidth: 8, textStyle: { fontSize: 11 } },
  series: [
    {
      type: 'pie',
      radius: ['45%', '68%'],
      center: ['50%', '44%'],
      avoidLabelOverlap: true,
      itemStyle: { borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      data: charts.value?.departmentHeadcount ?? []
    }
  ]
}))

const gradeOption = computed<EChartsOption>(() => ({
  color: palette,
  tooltip: { trigger: 'item' },
  legend: { bottom: 0, icon: 'circle', itemWidth: 8, textStyle: { fontSize: 11 } },
  series: [
    {
      type: 'pie',
      radius: ['45%', '68%'],
      center: ['50%', '44%'],
      itemStyle: { borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      data: charts.value?.performanceGrades ?? []
    }
  ]
}))

const departmentSalaryOption = computed<EChartsOption>(() => ({
  color: ['#0284c7'],
  tooltip: { trigger: 'axis', valueFormatter: (value) => money(Number(value)) },
  grid: { left: 12, right: 16, top: 16, bottom: 8, containLabel: true },
  xAxis: {
    type: 'category',
    data: (charts.value?.departmentSalary ?? []).map((item) => item.name),
    axisTick: { show: false },
    axisLine: { lineStyle: { color: '#e2e8f0' } },
    axisLabel: { fontSize: 11 }
  },
  yAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: '#f1f5f9' } },
    axisLabel: { fontSize: 11, formatter: (value: number) => `${Math.round(value / 1000)}k` }
  },
  series: [
    {
      type: 'bar',
      barMaxWidth: 34,
      itemStyle: { borderRadius: [6, 6, 0, 0] },
      data: (charts.value?.departmentSalary ?? []).map((item) => item.value)
    }
  ]
}))

const trendOption = computed<EChartsOption>(() => ({
  color: ['#0ea5e9'],
  tooltip: { trigger: 'axis', valueFormatter: (value) => money(Number(value)) },
  grid: { left: 12, right: 16, top: 16, bottom: 8, containLabel: true },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: (charts.value?.salaryTrend ?? []).map((item) => item.name),
    axisTick: { show: false },
    axisLine: { lineStyle: { color: '#e2e8f0' } },
    axisLabel: { fontSize: 11 }
  },
  yAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: '#f1f5f9' } },
    axisLabel: { fontSize: 11, formatter: (value: number) => `${Math.round(value / 1000)}k` }
  },
  series: [
    {
      type: 'line',
      smooth: true,
      symbolSize: 6,
      areaStyle: { color: 'rgba(14,165,233,0.14)' },
      data: (charts.value?.salaryTrend ?? []).map((item) => item.value)
    }
  ]
}))
</script>

<template>
  <div class="page">
    <section class="hero">
      <div>
        <div class="hero-kicker">HR OPERATIONS · {{ month }}</div>
        <h2>{{ auth.user?.displayName }}，今天从这里开始。</h2>
        <p>
          当前身份是 {{ roleLabel(auth.role ?? '') }}。
          {{ auth.canManage ? '员工、绩效和薪资都在这里统一管理。' : '这里汇总了和你相关的员工与薪资信息。' }}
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
      <article v-if="auth.role !== 'EMPLOYEE' && summary?.salaryVisible" class="stat-card accent">
        <div class="stat-label">本月实发合计</div>
        <div class="stat-value">{{ money(summary?.currentMonthNetSalary) }}</div>
      </article>
    </section>

    <section v-if="auth.role !== 'EMPLOYEE'" class="panel">
      <div class="panel-head">
        <div>
          <h3>{{ summary?.salaryVisible ? '本月工资进度' : '薪资查看权限' }}</h3>
          <p v-if="summary?.salaryVisible" class="muted">工资生成后，员工端可以查看自己的工资条。</p>
        </div>
        <el-button v-if="auth.canManage" text type="primary" @click="router.push('/salaries')">
          前往薪资管理
        </el-button>
      </div>
      <el-alert
        v-if="!summary?.salaryVisible"
        type="info"
        :closable="false"
        title="本部门薪资查看未开放"
        description="薪资数据由 HR 管理，如需查看本部门工资汇总，请联系 HR 开放权限。"
      />
      <el-empty
        v-else-if="!summary || summary.currentMonthNetSalary === 0"
        description="本月工资还未生成"
      >
        <el-button v-if="auth.canManage" type="primary" @click="router.push('/salaries')">
          去生成
        </el-button>
      </el-empty>
      <div v-else-if="summary?.salaryVisible" class="progress">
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
        <h3>我的工资条</h3>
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

    <section v-if="charts" class="chart-grid">
      <ChartCard
        title="部门人数分布"
        subtitle="在职员工按部门统计"
        :option="headcountOption"
      />
      <ChartCard
        title="本月绩效等级"
        subtitle="S/A/B/C/D 人数分布"
        :option="gradeOption"
      />
      <template v-if="summary?.salaryVisible">
        <ChartCard
          title="部门实发工资"
          subtitle="本月各部门实发合计"
          :option="departmentSalaryOption"
        />
        <ChartCard
          title="近 6 个月实发趋势"
          subtitle="按月汇总实发工资"
          :option="trendOption"
        />
      </template>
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
    radial-gradient(circle at 85% 20%, rgba(56, 189, 248, 0.45), transparent 36%),
    linear-gradient(120deg, #0c4a6e, #0284c7);
}

.hero-kicker {
  font-size: 11px;
  letter-spacing: 0.18em;
  color: #bae6fd;
}

.hero h2 {
  margin: 12px 0 8px;
  font-size: 28px;
  letter-spacing: -0.03em;
}

.hero p {
  margin: 0;
  max-width: 560px;
  color: #e0f2fe;
  line-height: 1.7;
  font-size: 14px;
}

.hero-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.hero-actions :deep(.el-button--primary) {
  background: #0ea5e9;
  border-color: #0ea5e9;
}

.stat-value small {
  font-size: 13px;
  font-weight: 400;
  color: var(--talent-muted);
}

.accent {
  background: var(--talent-primary-soft);
  border-color: #bae6fd;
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
  background: #e2e8f0;
  overflow: hidden;
}

.progress-bar span {
  display: block;
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, #0ea5e9, #38bdf8);
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

@media (max-width: 900px) {
  .chart-grid {
    grid-template-columns: 1fr;
  }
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
