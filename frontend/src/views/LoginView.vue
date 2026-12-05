<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const form = reactive({ username: 'admin', password: '' })

const accounts = [
  { label: '管理员', username: 'admin', password: 'Admin123!' },
  { label: 'HR 专员', username: 'hr', password: 'Talent123!' },
  { label: '部门经理', username: 'manager', password: 'Talent123!' },
  { label: '普通员工', username: 'employee', password: 'Talent123!' }
]

function fill(account: (typeof accounts)[number]) {
  form.username = account.username
  form.password = account.password
}

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    await auth.login(form.username, form.password)
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login">
    <section class="intro">
      <div class="intro-top">
        <div class="brand-mark">D</div>
        <span>Delper Talent</span>
      </div>
      <h1>把员工、绩效和工资<br />放进同一张工作台</h1>
      <p>
        面向政企 HR 的花名册与薪资系统。四类角色、四种岗位核算规则，
        从入职到工资条都在一条链路里完成。
      </p>
      <div class="points">
        <div><strong>4</strong><span>角色权限</span></div>
        <div><strong>4</strong><span>岗位薪资策略</span></div>
        <div><strong>1</strong><span>月度核算入口</span></div>
      </div>
      <div class="stack">Vue 3 · Spring Boot · MySQL · Redis · SeaweedFS</div>
    </section>

    <section class="form-wrap">
      <div class="form-card">
        <h2>登录工作台</h2>
        <p class="muted">使用课程演示账号，或输入管理员分配的账号。</p>
        <el-form @submit.prevent="submit">
          <el-form-item label="账号">
            <el-input v-model="form.username" size="large" placeholder="请输入账号" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input
              v-model="form.password"
              size="large"
              type="password"
              show-password
              placeholder="请输入密码"
              @keyup.enter="submit"
            />
          </el-form-item>
          <el-button
            type="primary"
            size="large"
            class="submit"
            :loading="loading"
            @click="submit"
          >
            进入系统
          </el-button>
        </el-form>
        <div class="quick">
          <div class="quick-title">快速填入演示账号</div>
          <div class="quick-list">
            <el-button
              v-for="account in accounts"
              :key="account.username"
              size="small"
              plain
              @click="fill(account)"
            >
              {{ account.label }}
            </el-button>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.login {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.15fr 1fr;
  background: var(--talent-bg);
}

.intro {
  padding: 56px 64px;
  background:
    radial-gradient(circle at 18% 20%, rgba(56, 189, 248, 0.28), transparent 34%),
    radial-gradient(circle at 80% 80%, rgba(34, 211, 238, 0.18), transparent 30%),
    linear-gradient(150deg, #0c4a6e, #075985 60%, #0b2a4a);
  color: #e4e7ec;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.intro-top {
  display: flex;
  gap: 10px;
  align-items: center;
  font-weight: 600;
  margin-bottom: 40px;
}

.brand-mark {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #0ea5e9, #22d3ee);
  color: #fff;
}

.intro h1 {
  margin: 0;
  font-size: clamp(32px, 4vw, 52px);
  line-height: 1.12;
  letter-spacing: -0.04em;
}

.intro p {
  max-width: 520px;
  margin: 22px 0 0;
  color: #bae6fd;
  line-height: 1.8;
}

.points {
  display: flex;
  gap: 34px;
  margin-top: 42px;
}

.points div {
  display: flex;
  flex-direction: column;
}

.points strong {
  font-size: 30px;
  color: #fff;
}

.points span {
  color: #7dd3fc;
  font-size: 13px;
}

.stack {
  margin-top: 44px;
  font-size: 12px;
  color: #7dd3fc;
  letter-spacing: 0.04em;
}

.form-wrap {
  display: grid;
  place-items: center;
  padding: 32px;
}

.form-card {
  width: min(420px, 100%);
  background: #fff;
  border: 1px solid var(--talent-line);
  border-radius: 20px;
  padding: 34px;
  box-shadow: 0 24px 60px rgba(16, 24, 40, 0.08);
}

.form-card h2 {
  margin: 0;
  font-size: 24px;
  letter-spacing: -0.02em;
}

.form-card > p {
  margin: 8px 0 26px;
  font-size: 13px;
}

.submit {
  width: 100%;
  margin-top: 6px;
  background: var(--talent-primary);
  border-color: var(--talent-primary);
}

.quick {
  margin-top: 24px;
  border-top: 1px dashed var(--talent-line);
  padding-top: 18px;
}

.quick-title {
  font-size: 12px;
  color: var(--talent-muted);
  margin-bottom: 10px;
}

.quick-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

@media (max-width: 900px) {
  .login {
    grid-template-columns: 1fr;
  }
  .intro {
    padding: 32px 24px;
  }
  .points,
  .stack {
    display: none;
  }
  .intro h1 {
    font-size: 30px;
  }
}
</style>
