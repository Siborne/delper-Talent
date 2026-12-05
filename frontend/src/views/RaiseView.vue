<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { profileApi, raiseApi } from '@/api'
import type { Profile, Raise } from '@/api/types'
import { useAuthStore } from '@/stores/auth'
import { money } from '@/utils/format'

const auth = useAuthStore()
const requests = ref<Raise[]>([])
const profile = ref<Profile | null>(null)
const loading = ref(false)
const dialogVisible = ref(false)
const submitting = ref(false)
const form = reactive({ targetSalary: 0, reason: '' })

const canSubmit = computed(() => Boolean(profile.value?.employee) && auth.role === 'EMPLOYEE')

const subtitle = computed(() => {
  if (auth.role === 'EMPLOYEE') {
    return '申请涨薪后，先由部门经理审批，再由 HR 确认。'
  }
  if (auth.role === 'MANAGER') {
    return '审批本部门员工提交的调薪申请，通过后转交 HR 确认。'
  }
  return 'HR 确认部门经理已通过的调薪申请，通过后立即生效。'
})

const statusMeta: Record<string, { label: string; type: 'info' | 'warning' | 'success' | 'danger' }> = {
  PENDING_MANAGER: { label: '待经理审批', type: 'warning' },
  PENDING_HR: { label: '待 HR 审批', type: 'info' },
  APPROVED: { label: '已通过', type: 'success' },
  REJECTED: { label: '已驳回', type: 'danger' }
}

async function load() {
  loading.value = true
  try {
    const [raiseResult, profileResult] = await Promise.all([raiseApi.list(), profileApi.get()])
    requests.value = raiseResult.data.data
    profile.value = profileResult.data.data
  } finally {
    loading.value = false
  }
}

function openSubmit() {
  const current = profile.value?.employee?.baseSalary ?? 0
  form.targetSalary = Math.round(current * 1.1)
  form.reason = ''
  dialogVisible.value = true
}

async function submit() {
  if (!form.reason.trim()) {
    ElMessage.warning('请填写申请理由')
    return
  }
  submitting.value = true
  try {
    await raiseApi.submit({ targetSalary: form.targetSalary, reason: form.reason })
    ElMessage.success('申请已提交，等待部门经理审批')
    dialogVisible.value = false
    await load()
  } finally {
    submitting.value = false
  }
}

async function review(row: Raise, decision: 'APPROVE' | 'REJECT') {
  await raiseApi.review(row.id, { decision })
  ElMessage.success(decision === 'APPROVE' ? '已通过' : '已驳回')
  await load()
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <p class="page-subtitle">{{ subtitle }}</p>
      </div>
      <el-button v-if="canSubmit" type="primary" :icon="Plus" @click="openSubmit">申请涨薪</el-button>
    </div>

    <section v-loading="loading" class="panel">
      <el-empty v-if="!requests.length" description="暂无调薪申请" />
      <el-table v-else :data="requests">
        <el-table-column prop="employeeName" label="员工" width="110" />
        <el-table-column prop="departmentName" label="部门" width="110" />
        <el-table-column label="当前基本工资" width="140">
          <template #default="{ row }">{{ money(row.currentSalary) }}</template>
        </el-table-column>
        <el-table-column label="期望基本工资" width="140">
          <template #default="{ row }">{{ money(row.targetSalary) }}</template>
        </el-table-column>
        <el-table-column prop="reason" label="申请理由" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="130">
          <template #default="{ row }">
            <el-tag :type="statusMeta[row.status]?.type ?? 'info'" size="small">
              {{ statusMeta[row.status]?.label ?? row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审批记录" min-width="200">
          <template #default="{ row }">
            <div v-if="row.managerName" class="log">
              经理 {{ row.managerName }}
              {{ row.status === 'PENDING_HR' || row.status === 'APPROVED' ? '通过' : '驳回' }}
              <span v-if="row.managerComment" class="muted">· {{ row.managerComment }}</span>
            </div>
            <div v-if="row.hrName" class="log">
              HR {{ row.hrName }} {{ row.status === 'APPROVED' ? '通过' : '驳回' }}
              <span v-if="row.hrComment" class="muted">· {{ row.hrComment }}</span>
            </div>
            <span v-if="!row.managerName && !row.hrName" class="muted">—</span>
          </template>
        </el-table-column>
        <el-table-column v-if="auth.role === 'MANAGER' || auth.canManage" label="操作" width="140">
          <template #default="{ row }">
            <div
              v-if="
                (auth.role === 'MANAGER' && row.status === 'PENDING_MANAGER') ||
                (auth.canManage && row.status === 'PENDING_HR')
              "
              class="table-actions"
            >
              <el-button text type="primary" @click="review(row, 'APPROVE')">通过</el-button>
              <el-button text type="danger" @click="review(row, 'REJECT')">驳回</el-button>
            </div>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" title="申请涨薪" width="460px">
      <el-form label-width="110px">
        <el-form-item label="当前基本工资">
          <span>{{ money(profile?.employee?.baseSalary) }}</span>
        </el-form-item>
        <el-form-item label="期望基本工资">
          <el-input-number v-model="form.targetSalary" :step="500" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="申请理由">
          <el-input
            v-model="form.reason"
            type="textarea"
            :rows="4"
            maxlength="512"
            show-word-limit
            placeholder="例如：本季度独立交付两个核心模块"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.log {
  font-size: 13px;
  line-height: 1.7;
}
</style>
