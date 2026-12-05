<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { profileApi } from '@/api'
import type { Profile } from '@/api/types'
import { money, roleLabel, statusLabel } from '@/utils/format'

const profile = ref<Profile | null>(null)
const form = reactive({ phone: '', email: '' })
const loading = ref(false)

onMounted(async () => {
  const { data } = await profileApi.get()
  profile.value = data.data
  form.phone = data.data.employee?.phone ?? ''
  form.email = data.data.employee?.email ?? ''
})

async function save() {
  loading.value = true
  try {
    const { data } = await profileApi.update(form)
    profile.value = data.data
    ElMessage.success('联系方式已更新')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <p class="page-subtitle">
          {{ profile?.employee ? '可修改本人的联系电话和邮箱，其他字段由 HR 维护。' : '当前账号未绑定员工档案，仅展示账号信息。' }}
        </p>
      </div>
    </div>

    <section v-if="profile" class="panel profile">
      <div class="identity">
        <el-avatar :size="64" :src="profile.employee?.avatarUrl">
          {{ profile.displayName.slice(0, 1) }}
        </el-avatar>
        <div>
          <h3>{{ profile.employee?.name ?? profile.displayName }}</h3>
          <p class="muted">
            {{ profile.username }} · {{ roleLabel(profile.role) }}
            <template v-if="profile.employee">
              · {{ profile.employee.empNo }} · {{ profile.employee.departmentName }} ·
              {{ profile.employee.positionLabel }}
            </template>
          </p>
        </div>
        <el-tag v-if="profile.employee" type="success">{{ statusLabel(profile.employee.status) }}</el-tag>
      </div>

      <template v-if="profile.employee">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="入职日期">{{ profile.employee.hireDate }}</el-descriptions-item>
          <el-descriptions-item label="基本工资">{{ money(profile.employee.baseSalary) }}</el-descriptions-item>
          <el-descriptions-item label="出生日期">
            {{ profile.employee.birthDate ?? '未填写' }}
          </el-descriptions-item>
          <el-descriptions-item label="性别">
            {{ profile.employee.gender === 'MALE' ? '男' : '女' }}
          </el-descriptions-item>
        </el-descriptions>
        <el-form label-width="80px" class="contact">
          <el-form-item label="手机">
            <el-input v-model="form.phone" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="form.email" />
          </el-form-item>
          <el-button type="primary" :loading="loading" @click="save">保存联系方式</el-button>
        </el-form>
      </template>
      <el-alert
        v-else
        type="info"
        :closable="false"
        title="该账号用于系统管理，没有绑定员工档案。"
        description="如需展示员工信息，请在账号管理中把账号绑定到员工。"
      />
    </section>
  </div>
</template>

<style scoped>
.identity {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 22px;
}

.identity h3 {
  margin: 0;
  font-size: 20px;
}

.identity p {
  margin: 4px 0 0;
}

.identity .el-tag {
  margin-left: auto;
}

.contact {
  max-width: 420px;
  margin-top: 24px;
}
</style>
