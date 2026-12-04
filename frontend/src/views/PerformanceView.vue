<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { departmentApi, employeeApi, performanceApi } from '@/api'
import type { Department, Employee, Performance, PerformanceStats } from '@/api/types'
import { currentMonth } from '@/utils/format'

const month = ref(currentMonth())
const departmentId = ref<number | undefined>(undefined)
const records = ref<Performance[]>([])
const stats = ref<PerformanceStats | null>(null)
const departments = ref<Department[]>([])
const employees = ref<Employee[]>([])
const dialogVisible = ref(false)
const form = reactive({
  employeeId: undefined as number | undefined,
  month: currentMonth(),
  score: 80,
  comment: ''
})

const gradeTag = computed(() => (grade: string) => {
  const map: Record<string, string> = { S: 'success', A: 'primary', B: 'info', C: 'warning', D: 'danger' }
  return map[grade] ?? 'info'
})

async function load() {
  const [recordResult, statResult] = await Promise.all([
    performanceApi.list({ month: month.value, departmentId: departmentId.value }),
    performanceApi.stats({ month: month.value, departmentId: departmentId.value })
  ])
  records.value = recordResult.data.data
  stats.value = statResult.data.data
}

async function loadOptions() {
  const [deptResult, empResult] = await Promise.all([
    departmentApi.list(),
    employeeApi.options()
  ])
  departments.value = deptResult.data.data
  employees.value = empResult.data.data.items
}

function openCreate() {
  Object.assign(form, {
    employeeId: employees.value[0]?.id,
    month: month.value,
    score: 80,
    comment: ''
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.employeeId) {
    ElMessage.warning('请选择员工')
    return
  }
  await performanceApi.save(form)
  ElMessage.success('绩效已保存，同月重复提交会覆盖')
  dialogVisible.value = false
  await load()
}

onMounted(async () => {
  await loadOptions()
  await load()
})
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">绩效管理</h2>
        <p class="page-subtitle">分数自动映射 S/A/B/C/D，绩效系数直接进入工资核算。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">录入绩效</el-button>
    </div>

    <section class="stat-grid">
      <article class="stat-card">
        <div class="stat-label">本月已录入</div>
        <div class="stat-value">{{ stats?.total ?? 0 }} <small>人</small></div>
      </article>
      <article class="stat-card">
        <div class="stat-label">平均分</div>
        <div class="stat-value">{{ stats?.averageScore ?? 0 }}</div>
      </article>
      <article v-for="(count, grade) in stats?.gradeCounts ?? {}" :key="grade" class="stat-card">
        <div class="stat-label">{{ grade }} 级</div>
        <div class="stat-value">{{ count }} <small>人</small></div>
      </article>
    </section>

    <section class="panel">
      <div class="toolbar">
        <el-date-picker v-model="month" type="month" value-format="YYYY-MM" @change="load" />
        <el-select
          v-model="departmentId"
          clearable
          placeholder="全部部门"
          style="width: 180px"
          @change="load"
          @clear="load"
        >
          <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
        </el-select>
      </div>
      <el-table :data="records" stripe>
        <el-table-column prop="empNo" label="工号" width="110" />
        <el-table-column prop="employeeName" label="姓名" width="110" />
        <el-table-column prop="departmentName" label="部门" width="120" />
        <el-table-column prop="month" label="月份" width="100" />
        <el-table-column prop="score" label="分数" width="90" />
        <el-table-column prop="grade" label="等级" width="90">
          <template #default="{ row }">
            <el-tag :type="gradeTag(row.grade)" size="small">{{ row.grade }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewerName" label="录入人" width="130" />
        <el-table-column prop="comment" label="评语" min-width="200" show-overflow-tooltip />
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" title="录入绩效" width="460px">
      <el-form label-width="80px">
        <el-form-item label="员工" required>
          <el-select v-model="form.employeeId" filterable placeholder="选择员工">
            <el-option
              v-for="e in employees"
              :key="e.id"
              :label="`${e.empNo} ${e.name}`"
              :value="e.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="月份" required>
          <el-date-picker v-model="form.month" type="month" value-format="YYYY-MM" />
        </el-form-item>
        <el-form-item label="绩效分" required>
          <el-slider v-model="form.score" :min="0" :max="100" show-input />
        </el-form-item>
        <el-form-item label="评语">
          <el-input v-model="form.comment" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
