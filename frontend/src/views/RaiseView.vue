<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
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
  REJECTED: { label: '已驳回', type: 'danger' },
  REVOKED: { label: '已撤销', type: 'info' }
}

const detailVisible = ref(false)
const detail = ref<Raise | null>(null)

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
  const comment =
    decision === 'REJECT'
      ? await ElMessageBox.prompt('请填写驳回原因', '驳回申请', {
          inputPlaceholder: '例如：本季度绩效未达标',
          inputValidator: (value) => (value?.trim() ? true : '驳回原因不能为空')
        }).then((result) => result.value)
      : undefined
  await raiseApi.review(row.id, { decision, comment })
  ElMessage.success(decision === 'APPROVE' ? '已通过' : '已驳回')
  await load()
}

async function revoke(row: Raise) {
  await ElMessageBox.confirm('撤销后该申请需要重新提交，确认撤销？', '撤销申请', { type: 'warning' })
  await raiseApi.revoke(row.id)
  ElMessage.success('已撤销')
  await load()
}

async function sendBack(row: Raise) {
  await ElMessageBox.confirm('打回后申请回到部门经理审批，确认打回？', '打回申请', { type: 'warning' })
  await raiseApi.sendBack(row.id)
  ElMessage.success('已打回部门经理')
  await load()
}

function openDetail(row: Raise) {
  detail.value = row
  detailVisible.value = true
}

function reviewStatus(row: Raise, stage: 'manager' | 'hr') {
  if (stage === 'manager') {
    if (!row.managerName) {
      return '待审批'
    }
    return row.status === 'REJECTED' && !row.hrName ? '驳回' : '通过'
  }
  if (!row.hrName) {
    return '待审批'
  }
  return row.status === 'APPROVED' ? '通过' : '驳回'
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
        <el-table-column prop="employeeName" label="员工" width="90" />
        <el-table-column prop="departmentName" label="部门" width="90" />
        <el-table-column label="当前基本工资" width="125">
          <template #default="{ row }">{{ money(row.currentSalary) }}</template>
        </el-table-column>
        <el-table-column label="期望基本工资" width="125">
          <template #default="{ row }">{{ money(row.targetSalary) }}</template>
        </el-table-column>
        <el-table-column prop="reason" label="申请理由" min-width="150" show-overflow-tooltip />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusMeta[row.status]?.type ?? 'info'" size="small">
              {{ statusMeta[row.status]?.label ?? row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审批记录" min-width="200">
          <template #default="{ row }">
            <div class="log-list">
              <span v-if="row.managerName" class="log-item">
                <em>经理</em>{{ row.managerName }} {{ reviewStatus(row, 'manager') }}
              </span>
              <span v-if="row.hrName" class="log-item">
                <em>HR</em>{{ row.hrName }} {{ reviewStatus(row, 'hr') }}
              </span>
              <span v-if="!row.managerName && !row.hrName" class="muted">—</span>
            </div>
            <el-button text type="primary" size="small" @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
        <el-table-column
          v-if="auth.role === 'MANAGER' || auth.canManage || auth.role === 'EMPLOYEE'"
          label="操作"
          width="150"
        >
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
            <el-button
              v-else-if="auth.canManage && row.status === 'PENDING_HR'"
              text
              @click="sendBack(row)"
            >
              打回
            </el-button>
            <el-button
              v-else-if="auth.role === 'EMPLOYEE' && row.status === 'PENDING_MANAGER'"
              text
              type="danger"
              @click="revoke(row)"
            >
              撤销
            </el-button>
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

    <el-dialog v-model="detailVisible" title="调薪申请详情" width="560px">
      <template v-if="detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="员工">
            {{ detail.employeeName }}（{{ detail.empNo }}）
          </el-descriptions-item>
          <el-descriptions-item label="部门">{{ detail.departmentName }}</el-descriptions-item>
          <el-descriptions-item label="当前基本工资">{{ money(detail.currentSalary) }}</el-descriptions-item>
          <el-descriptions-item label="期望基本工资">{{ money(detail.targetSalary) }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusMeta[detail.status]?.type ?? 'info'" size="small">
              {{ statusMeta[detail.status]?.label ?? detail.status }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">
            {{ detail.submittedAt?.replace('T', ' ').slice(0, 16) ?? '—' }}
          </el-descriptions-item>
          <el-descriptions-item label="申请理由" :span="2">{{ detail.reason }}</el-descriptions-item>
        </el-descriptions>

        <el-timeline class="timeline">
          <el-timeline-item :timestamp="detail.submittedAt?.replace('T', ' ').slice(0, 16)" type="primary">
            提交申请 · {{ detail.submitterName ?? detail.employeeName }}
          </el-timeline-item>
          <el-timeline-item
            :timestamp="detail.managerReviewedAt?.replace('T', ' ').slice(0, 16)"
            :type="detail.managerName ? 'success' : 'info'"
          >
            部门经理审批
            <template v-if="detail.managerName">
              · {{ detail.managerName }} {{ reviewStatus(detail, 'manager') }}
              <div v-if="detail.managerComment" class="muted">意见：{{ detail.managerComment }}</div>
            </template>
            <span v-else class="muted">待审批</span>
          </el-timeline-item>
          <el-timeline-item
            :timestamp="detail.hrReviewedAt?.replace('T', ' ').slice(0, 16)"
            :type="detail.status === 'APPROVED' ? 'success' : detail.hrName ? 'danger' : 'info'"
          >
            HR 审批
            <template v-if="detail.hrName">
              · {{ detail.hrName }} {{ reviewStatus(detail, 'hr') }}
              <div v-if="detail.hrComment" class="muted">意见：{{ detail.hrComment }}</div>
            </template>
            <span v-else class="muted">待审批</span>
          </el-timeline-item>
          <el-timeline-item
            v-if="detail.revokedAt"
            :timestamp="detail.revokedAt.replace('T', ' ').slice(0, 16)"
            type="info"
          >
            申请人撤销
          </el-timeline-item>
        </el-timeline>
      </template>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.log-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: 12px;
  line-height: 1.6;
}

.log-item em {
  display: inline-block;
  min-width: 34px;
  margin-right: 6px;
  padding: 0 6px;
  border-radius: 4px;
  background: var(--talent-primary-soft);
  color: var(--talent-primary);
  font-style: normal;
  font-size: 11px;
  text-align: center;
}

.timeline {
  margin-top: 20px;
  padding-left: 4px;
}
</style>
