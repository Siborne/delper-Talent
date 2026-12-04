<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { employeeApi, userApi } from '@/api'
import type { Employee, SysUser } from '@/api/types'
import { roleLabel, statusLabel } from '@/utils/format'

const users = ref<SysUser[]>([])
const employees = ref<Employee[]>([])
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  username: '',
  password: '',
  displayName: '',
  role: 'EMPLOYEE',
  employeeId: undefined as number | undefined
})

async function load() {
  const [userResult, empResult] = await Promise.all([
    userApi.list(),
    employeeApi.page({ page: 1, size: 1000, status: 'ACTIVE' })
  ])
  users.value = userResult.data.data
  employees.value = empResult.data.data.items
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    username: '',
    password: '',
    displayName: '',
    role: 'EMPLOYEE',
    employeeId: undefined
  })
  dialogVisible.value = true
}

function openEdit(row: SysUser) {
  editingId.value = row.id
  Object.assign(form, {
    username: row.username,
    password: '',
    displayName: row.displayName,
    role: row.role,
    employeeId: row.employeeId
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.username || !form.displayName) {
    ElMessage.warning('账号和显示名不能为空')
    return
  }
  if (editingId.value) {
    await userApi.update(editingId.value, form)
    ElMessage.success('账号已更新')
  } else {
    await userApi.create(form)
    ElMessage.success('账号已创建')
  }
  dialogVisible.value = false
  await load()
}

async function toggle(row: SysUser) {
  const enabled = row.status !== 'ACTIVE'
  await userApi.toggle(row.id, enabled)
  ElMessage.success(enabled ? '账号已启用' : '账号已停用')
  await load()
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">账号管理</h2>
        <p class="page-subtitle">账号和员工一对一绑定，角色决定菜单和接口权限。</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增账号</el-button>
    </div>

    <section class="panel">
      <el-table :data="users">
        <el-table-column prop="username" label="账号" width="140" />
        <el-table-column prop="displayName" label="显示名" width="150" />
        <el-table-column prop="role" label="角色" width="120">
          <template #default="{ row }">{{ roleLabel(row.role) }}</template>
        </el-table-column>
        <el-table-column prop="employeeName" label="绑定员工" width="130">
          <template #default="{ row }">{{ row.employeeName ?? '未绑定' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">{{ statusLabel(row.status) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button text type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button text @click="toggle(row)">{{ row.status === 'ACTIVE' ? '停用' : '启用' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑账号' : '新增账号'" width="480px">
      <el-form label-width="86px">
        <el-form-item label="账号" required>
          <el-input v-model="form.username" :disabled="Boolean(editingId)" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="编辑时留空表示不修改" />
        </el-form-item>
        <el-form-item label="显示名" required>
          <el-input v-model="form.displayName" />
        </el-form-item>
        <el-form-item label="角色" required>
          <el-select v-model="form.role">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="HR 专员" value="HR" />
            <el-option label="部门经理" value="MANAGER" />
            <el-option label="普通员工" value="EMPLOYEE" />
          </el-select>
        </el-form-item>
        <el-form-item label="绑定员工">
          <el-select v-model="form.employeeId" clearable filterable placeholder="可选">
            <el-option
              v-for="e in employees"
              :key="e.id"
              :label="`${e.empNo} ${e.name}`"
              :value="e.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
