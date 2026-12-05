<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { departmentApi, employeeApi } from '@/api'
import type { Department, Employee } from '@/api/types'
import { money } from '@/utils/format'

const departments = ref<Department[]>([])
const employees = ref<Employee[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  name: '',
  managerEmployeeId: undefined as number | undefined,
  description: '',
  allowManagerSalaryView: false
})

async function load() {
  loading.value = true
  try {
    const [deptResult, empResult] = await Promise.all([
      departmentApi.list(),
      employeeApi.options()
    ])
    departments.value = deptResult.data.data
    employees.value = empResult.data.data.items
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    name: '',
    managerEmployeeId: undefined,
    description: '',
    allowManagerSalaryView: false
  })
  dialogVisible.value = true
}

function openEdit(row: Department) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    managerEmployeeId: row.managerEmployeeId,
    description: row.description ?? '',
    allowManagerSalaryView: row.allowManagerSalaryView
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.name.trim()) {
    ElMessage.warning('请输入部门名称')
    return
  }
  if (editingId.value) {
    await departmentApi.update(editingId.value, form)
    ElMessage.success('部门已更新')
  } else {
    await departmentApi.create(form)
    ElMessage.success('部门已创建')
  }
  dialogVisible.value = false
  await load()
}

async function remove(row: Department) {
  await ElMessageBox.confirm(`确认删除部门「${row.name}」？`, '删除确认', { type: 'warning' })
  await departmentApi.remove(row.id)
  ElMessage.success('部门已删除')
  await load()
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <p class="page-subtitle">部门人数和基本工资合计来自员工表，删除前会检查是否还有成员。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增部门</el-button>
    </div>

    <section class="panel">
      <el-table v-loading="loading" :data="departments">
        <el-table-column prop="name" label="部门" min-width="140" />
        <el-table-column prop="managerName" label="负责人" width="130">
          <template #default="{ row }">{{ row.managerName ?? '未设置' }}</template>
        </el-table-column>
        <el-table-column prop="employeeCount" label="人数" width="90" />
        <el-table-column prop="salaryTotal" label="基本工资合计" width="160">
          <template #default="{ row }">{{ money(row.salaryTotal) }}</template>
        </el-table-column>
        <el-table-column prop="description" label="说明" min-width="220" show-overflow-tooltip />
        <el-table-column label="经理看薪资" width="110">
          <template #default="{ row }">
            <el-tag :type="row.allowManagerSalaryView ? 'success' : 'info'" size="small">
              {{ row.allowManagerSalaryView ? '已开放' : '未开放' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="170">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button text type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button text type="danger" @click="remove(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑部门' : '新增部门'" width="480px">
      <el-form label-width="80px">
        <el-form-item label="部门名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-select v-model="form.managerEmployeeId" clearable placeholder="选择员工">
            <el-option
              v-for="e in employees"
              :key="e.id"
              :label="`${e.name} · ${e.positionLabel}`"
              :value="e.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="薪资查看">
          <el-switch
            v-model="form.allowManagerSalaryView"
            active-text="允许部门经理查看本部门薪资"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
