<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Download, Upload } from '@element-plus/icons-vue'
import { departmentApi, employeeApi, exportApi } from '@/api'
import type { Department, Employee } from '@/api/types'
import { downloadBlob, money, statusLabel } from '@/utils/format'

const loading = ref(false)
const employees = ref<Employee[]>([])
const departments = ref<Department[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const filters = reactive({
  keyword: '',
  departmentId: undefined as number | undefined,
  positionType: '',
  status: ''
})
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  name: '',
  gender: 'MALE',
  birthDate: '',
  phone: '',
  email: '',
  departmentId: undefined as number | undefined,
  positionType: 'DEVELOPER',
  hireDate: '',
  baseSalary: 0,
  avatarUrl: ''
})

const positions = [
  { value: 'DEVELOPER', label: '开发工程师' },
  { value: 'TESTER', label: '测试工程师' },
  { value: 'PRODUCT_MANAGER', label: '产品经理' },
  { value: 'ADMIN_STAFF', label: '行政专员' }
]

async function load() {
  loading.value = true
  try {
    const { data } = await employeeApi.page({
      page: page.value,
      size: size.value,
      keyword: filters.keyword || undefined,
      departmentId: filters.departmentId,
      positionType: filters.positionType || undefined,
      status: filters.status || undefined
    })
    employees.value = data.data.items
    total.value = data.data.total
  } finally {
    loading.value = false
  }
}

async function loadDepartments() {
  const { data } = await departmentApi.list()
  departments.value = data.data
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    name: '',
    gender: 'MALE',
    birthDate: '',
    phone: '',
    email: '',
    departmentId: departments.value[0]?.id,
    positionType: 'DEVELOPER',
    hireDate: '',
    baseSalary: 0,
    avatarUrl: ''
  })
  dialogVisible.value = true
}

function openEdit(row: Employee) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    gender: row.gender,
    birthDate: row.birthDate ?? '',
    phone: row.phone ?? '',
    email: row.email ?? '',
    departmentId: row.departmentId,
    positionType: row.positionType,
    hireDate: row.hireDate,
    baseSalary: row.baseSalary,
    avatarUrl: row.avatarUrl ?? ''
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.name || !form.departmentId || !form.hireDate) {
    ElMessage.warning('姓名、部门、入职日期为必填项')
    return
  }
  const payload = { ...form, birthDate: form.birthDate || null }
  if (editingId.value) {
    await employeeApi.update(editingId.value, payload)
    ElMessage.success('员工信息已更新')
  } else {
    await employeeApi.create(payload)
    ElMessage.success('员工已入职')
  }
  dialogVisible.value = false
  await load()
}

async function resign(row: Employee) {
  await ElMessageBox.confirm(`确认将 ${row.name} 标记为离职？`, '离职确认', { type: 'warning' })
  await employeeApi.resign(row.id)
  ElMessage.success('已标记离职')
  await load()
}

async function remove(row: Employee) {
  await ElMessageBox.confirm(`确认删除 ${row.name}？有绩效或工资记录的员工不能删除。`, '删除确认', {
    type: 'warning'
  })
  await employeeApi.remove(row.id)
  ElMessage.success('员工已删除')
  await load()
}

async function exportCsv() {
  const response = await employeeApi.exportCsv(filters.departmentId)
  const blob = new Blob([response.data as BlobPart], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = 'employees.csv'
  link.click()
  URL.revokeObjectURL(url)
}

async function exportExcel() {
  const { data } = await exportApi.employees()
  downloadBlob(data as Blob, '员工花名册.xlsx')
  ElMessage.success('已导出 Excel')
}

function reset() {
  filters.keyword = ''
  filters.departmentId = undefined
  filters.positionType = ''
  filters.status = ''
  page.value = 1
  load()
}

async function uploadAvatar(file: { raw?: File }) {
  if (!file.raw) return
  const body = new FormData()
  body.append('file', file.raw)
  const { data } = await import('@/api/http').then((m) =>
    m.default.post('/files/upload', body, { headers: { 'Content-Type': 'multipart/form-data' } })
  )
  form.avatarUrl = data.data.url
  ElMessage.success('头像已上传')
}

onMounted(async () => {
  await loadDepartments()
  await load()
})
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <p class="page-subtitle">入职、调岗、离职都从这张表开始，工号由系统生成。</p>
      </div>
      <div class="toolbar">
        <el-button :icon="Download" @click="exportCsv">导出 CSV</el-button>
        <el-button :icon="Download" @click="exportExcel">导出 Excel</el-button>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增员工</el-button>
      </div>
    </div>

    <section class="panel">
      <div class="toolbar">
        <el-input
          v-model="filters.keyword"
          placeholder="姓名或工号"
          clearable
          style="width: 200px"
          :prefix-icon="Search"
          @keyup.enter="load"
        />
        <el-select v-model="filters.departmentId" placeholder="全部部门" clearable style="width: 150px">
          <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
        </el-select>
        <el-select v-model="filters.positionType" placeholder="全部岗位" clearable style="width: 150px">
          <el-option v-for="p in positions" :key="p.value" :label="p.label" :value="p.value" />
        </el-select>
        <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 130px">
          <el-option label="在职" value="ACTIVE" />
          <el-option label="离职" value="RESIGNED" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="employees" stripe>
        <el-table-column prop="empNo" label="工号" width="110" />
        <el-table-column prop="name" label="姓名" width="110">
          <template #default="{ row }">
            <div class="person">
              <el-avatar :size="26" :src="row.avatarUrl">{{ row.name.slice(0, 1) }}</el-avatar>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="departmentName" label="部门" width="120" />
        <el-table-column prop="positionLabel" label="岗位" width="130" />
        <el-table-column prop="hireDate" label="入职日期" width="120" />
        <el-table-column prop="baseSalary" label="基本工资" width="130">
          <template #default="{ row }">{{ money(row.baseSalary) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button text type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button v-if="row.status === 'ACTIVE'" text @click="resign(row)">离职</el-button>
              <el-button text type="danger" @click="remove(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="load"
        />
      </div>
    </section>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑员工' : '新增员工'"
      width="620px"
      destroy-on-close
      class="employee-dialog"
    >
      <el-form label-width="86px" class="employee-form">
        <div class="form-grid">
          <el-form-item label="姓名" required>
            <el-input v-model="form.name" placeholder="员工姓名" />
          </el-form-item>
          <el-form-item label="性别">
            <el-select v-model="form.gender">
              <el-option label="男" value="MALE" />
              <el-option label="女" value="FEMALE" />
            </el-select>
          </el-form-item>
          <el-form-item label="部门" required>
            <el-select v-model="form.departmentId" placeholder="选择部门">
              <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="岗位" required>
            <el-select v-model="form.positionType">
              <el-option v-for="p in positions" :key="p.value" :label="p.label" :value="p.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="入职日期" required>
            <el-date-picker v-model="form.hireDate" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="出生日期">
            <el-date-picker v-model="form.birthDate" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="手机">
            <el-input v-model="form.phone" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="form.email" />
          </el-form-item>
          <el-form-item label="基本工资" required>
            <el-input-number v-model="form.baseSalary" :min="0" :step="500" controls-position="right" />
          </el-form-item>
          <el-form-item label="头像">
            <el-upload :show-file-list="false" :http-request="uploadAvatar" accept="image/*">
              <el-button :icon="Upload">上传头像</el-button>
            </el-upload>
            <el-avatar v-if="form.avatarUrl" :size="32" :src="form.avatarUrl" class="avatar-preview" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.person {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}

.employee-form :deep(.el-form-item) {
  min-width: 0;
}

.employee-form :deep(.el-input),
.employee-form :deep(.el-select),
.employee-form :deep(.el-date-editor),
.employee-form :deep(.el-input-number) {
  width: 100%;
}

.avatar-preview {
  margin-left: 10px;
}

@media (max-width: 720px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
