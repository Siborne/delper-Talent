<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { profileApi } from '@/api'
import type { Employee } from '@/api/types'
import { money, statusLabel } from '@/utils/format'

const profile = ref<Employee | null>(null)
const form = reactive({ phone: '', email: '' })
const loading = ref(false)

onMounted(async () => {
  const { data } = await profileApi.get()
  profile.value = data.data
  form.phone = data.data.phone ?? ''
  form.email = data.data.email ?? ''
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
        <h2 class="page-title">个人中心</h2>
        <p class="page-subtitle">员工只能修改自己的联系电话和邮箱，其他字段由 HR 维护。</p>
      </div>
    </div>

    <section v-if="profile" class="panel profile">
      <div class="identity">
        <el-avatar :size="64" :src="profile.avatarUrl">{{ profile.name.slice(0, 1) }}</el-avatar>
        <div>
          <h3>{{ profile.name }}</h3>
          <p class="muted">{{ profile.empNo }} · {{ profile.departmentName }} · {{ profile.positionLabel }}</p>
        </div>
        <el-tag type="success">{{ statusLabel(profile.status) }}</el-tag>
      </div>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="入职日期">{{ profile.hireDate }}</el-descriptions-item>
        <el-descriptions-item label="基本工资">{{ money(profile.baseSalary) }}</el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ profile.birthDate ?? '未填写' }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ profile.gender === 'MALE' ? '男' : '女' }}</el-descriptions-item>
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
