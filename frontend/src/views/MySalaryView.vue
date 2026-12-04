<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { salaryApi } from '@/api'
import type { Salary } from '@/api/types'
import { currentMonth, money } from '@/utils/format'

const month = ref(currentMonth())
const salary = ref<Salary | null>(null)
const error = ref('')
const loading = ref(false)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const { data } = await salaryApi.mine(month.value)
    salary.value = data.data
  } catch {
    salary.value = null
    error.value = '该月工资单还未生成'
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">我的工资</h2>
        <p class="page-subtitle">工资条只显示当前账号绑定的员工。</p>
      </div>
      <el-date-picker v-model="month" type="month" value-format="YYYY-MM" @change="load" />
    </div>

    <section v-loading="loading" class="panel">
      <el-empty v-if="error" :description="error" />
      <template v-else-if="salary">
        <div class="payslip-head">
          <div>
            <div class="muted">工资条 · {{ salary.month }}</div>
            <h3>{{ salary.employeeName }}</h3>
            <p class="muted">{{ salary.empNo }} · {{ salary.departmentName }} · {{ salary.positionLabel }}</p>
          </div>
          <div class="net">
            <div class="muted">实发工资</div>
            <strong>{{ money(salary.netSalary) }}</strong>
          </div>
        </div>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="基本工资">{{ money(salary.baseSalary) }}</el-descriptions-item>
          <el-descriptions-item label="岗位津贴">{{ money(salary.positionAllowance) }}</el-descriptions-item>
          <el-descriptions-item label="绩效工资">{{ money(salary.performancePay) }}</el-descriptions-item>
          <el-descriptions-item label="应发合计">{{ money(salary.grossSalary) }}</el-descriptions-item>
          <el-descriptions-item label="社保扣款">{{ money(salary.socialInsurance) }}</el-descriptions-item>
          <el-descriptions-item label="应纳税所得额">{{ money(salary.taxableIncome) }}</el-descriptions-item>
          <el-descriptions-item label="个税">{{ money(salary.tax) }}</el-descriptions-item>
          <el-descriptions-item label="绩效状态">
            {{ salary.performanceMissing ? '未录入，按 B 级计算' : '已录入' }}
          </el-descriptions-item>
        </el-descriptions>
      </template>
    </section>
  </div>
</template>

<style scoped>
.payslip-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
  margin-bottom: 22px;
}

.payslip-head h3 {
  margin: 6px 0 4px;
  font-size: 22px;
}

.payslip-head p {
  margin: 0;
}

.net {
  text-align: right;
}

.net strong {
  display: block;
  margin-top: 6px;
  font-size: 28px;
  color: var(--talent-primary);
}
</style>
