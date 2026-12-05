<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { exportApi, salaryApi } from '@/api'
import type { Salary, SalarySummary } from '@/api/types'
import { currentMonth, downloadBlob, money } from '@/utils/format'

const month = ref(currentMonth())
const records = ref<Salary[]>([])
const summary = ref<SalarySummary | null>(null)
const loading = ref(false)
const adjustVisible = ref(false)
const adjustTarget = ref<Salary | null>(null)
const adjustForm = reactive({ adjustment: 0, reason: '' })
const adjustLoading = ref(false)

async function load() {
  loading.value = true
  try {
    const [listResult, summaryResult] = await Promise.all([
      salaryApi.list({ month: month.value }),
      salaryApi.summary(month.value)
    ])
    records.value = listResult.data.data
    summary.value = summaryResult.data.data
  } finally {
    loading.value = false
  }
}

async function generate() {
  await ElMessageBox.confirm(`确认生成或重算 ${month.value} 的工资？`, '工资核算', {
    type: 'warning'
  })
  const { data } = await salaryApi.generate(month.value)
  ElMessage.success(`已生成 ${data.data.generated} 人的工资`)
  await load()
}

function openAdjust(row: Salary) {
  adjustTarget.value = row
  adjustForm.adjustment = row.adjustment ?? 0
  adjustForm.reason = row.adjustmentReason ?? ''
  adjustVisible.value = true
}

async function saveAdjust() {
  if (!adjustTarget.value) {
    return
  }
  adjustLoading.value = true
  try {
    await salaryApi.adjust(adjustTarget.value.id, {
      adjustment: adjustForm.adjustment,
      reason: adjustForm.reason
    })
    ElMessage.success('工资已调整')
    adjustVisible.value = false
    await load()
  } finally {
    adjustLoading.value = false
  }
}

async function exportExcel() {
  const { data } = await exportApi.salaries(month.value)
  downloadBlob(data as Blob, `工资明细-${month.value}.xlsx`)
  ElMessage.success('已导出 Excel')
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <p class="page-subtitle">同一个月可以重算，旧记录会在同一事务里替换。</p>
      </div>
      <el-button type="primary" @click="generate">生成 / 重算工资</el-button>
    </div>

    <section class="stat-grid">
      <article class="stat-card">
        <div class="stat-label">核算人数</div>
        <div class="stat-value">{{ summary?.employeeCount ?? 0 }} <small>人</small></div>
      </article>
      <article class="stat-card">
        <div class="stat-label">应发合计</div>
        <div class="stat-value">{{ money(summary?.totalGross) }}</div>
      </article>
      <article class="stat-card">
        <div class="stat-label">个税合计</div>
        <div class="stat-value">{{ money(summary?.totalTax) }}</div>
      </article>
      <article class="stat-card accent">
        <div class="stat-label">实发合计</div>
        <div class="stat-value">{{ money(summary?.totalNet) }}</div>
      </article>
    </section>

    <section class="panel">
      <div class="toolbar">
        <el-date-picker v-model="month" type="month" value-format="YYYY-MM" @change="load" />
        <el-button @click="exportExcel">导出 Excel</el-button>
      </div>
      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="empNo" label="工号" width="110" />
        <el-table-column prop="employeeName" label="姓名" width="110" />
        <el-table-column prop="departmentName" label="部门" width="110" />
        <el-table-column prop="positionLabel" label="岗位" width="120" />
        <el-table-column prop="baseSalary" label="基本工资" width="120">
          <template #default="{ row }">{{ money(row.baseSalary) }}</template>
        </el-table-column>
        <el-table-column prop="positionAllowance" label="津贴" width="110">
          <template #default="{ row }">{{ money(row.positionAllowance) }}</template>
        </el-table-column>
        <el-table-column prop="performancePay" label="绩效工资" width="120">
          <template #default="{ row }">{{ money(row.performancePay) }}</template>
        </el-table-column>
        <el-table-column prop="tax" label="个税" width="110">
          <template #default="{ row }">{{ money(row.tax) }}</template>
        </el-table-column>
        <el-table-column prop="netSalary" label="实发" width="130">
          <template #default="{ row }"><strong>{{ money(row.netSalary) }}</strong></template>
        </el-table-column>
        <el-table-column label="调整" width="130">
          <template #default="{ row }">
            <span v-if="row.adjustment" :class="row.adjustment > 0 ? 'raise' : 'cut'">
              {{ row.adjustment > 0 ? '+' : '' }}{{ money(row.adjustment) }}
            </span>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="备注" min-width="140">
          <template #default="{ row }">
            <el-tag v-if="row.performanceMissing" size="small" type="warning">未录绩效</el-tag>
            <span v-else-if="row.adjustmentReason" class="muted">{{ row.adjustmentReason }}</span>
            <span v-else class="muted">正常</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" @click="openAdjust(row)">调整</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <section v-if="summary?.departments?.length" class="panel">
      <h3>部门实发汇总</h3>
      <el-table :data="summary.departments" size="small">
        <el-table-column prop="departmentName" label="部门" />
        <el-table-column prop="employeeCount" label="人数" width="100" />
        <el-table-column prop="totalNet" label="实发合计">
          <template #default="{ row }">{{ money(row.totalNet) }}</template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="adjustVisible" title="调整当月工资" width="460px">
      <div v-if="adjustTarget" class="adjust-summary">
        <div>{{ adjustTarget.employeeName }} · {{ adjustTarget.month }}</div>
        <div class="muted">当前实发 {{ money(adjustTarget.netSalary) }}</div>
      </div>
      <el-form label-width="90px">
        <el-form-item label="调整金额">
          <el-input-number v-model="adjustForm.adjustment" :step="100" :precision="2" />
          <span class="hint">正数表示补贴，负数表示扣款</span>
        </el-form-item>
        <el-form-item label="调整原因">
          <el-input
            v-model="adjustForm.reason"
            type="textarea"
            :rows="3"
            maxlength="256"
            show-word-limit
            placeholder="例如：本月迟到 2 次，扣款 200 元"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="adjustVisible = false">取消</el-button>
        <el-button type="primary" :loading="adjustLoading" @click="saveAdjust">保存调整</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.raise {
  color: #16a34a;
}

.cut {
  color: #dc2626;
}

.adjust-summary {
  margin-bottom: 16px;
}

.hint {
  margin-left: 10px;
  font-size: 12px;
  color: var(--talent-muted);
}
</style>
