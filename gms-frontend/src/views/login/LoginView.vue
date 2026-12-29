<template>
  <div class="login-page">
    <div class="login-panel">
      <div class="login-intro">
        <div class="intro-badge">教务 · 教学 · 学习</div>
        <h1>大学成绩管理系统</h1>
        <p class="intro-desc">面向高校成绩管理业务，服务教务管理员、教师和学生三类角色，覆盖基础数据、教学班、选课、成绩录入审核与统计分析全流程。</p>
        <ul class="intro-points">
          <li><el-icon><CircleCheck /></el-icon>成绩构成比例可配置，总评与绩点自动计算</li>
          <li><el-icon><CircleCheck /></el-icon>成绩提交、审核、驳回、重提全程留痕</li>
          <li><el-icon><CircleCheck /></el-icon>成绩分布与排名统计一目了然</li>
        </ul>
      </div>

      <div class="login-card">
        <h2>账号登录</h2>
        <p class="login-sub">请使用学号、工号或管理员账号登录</p>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          size="large"
          @submit.prevent="handleLogin"
        >
          <el-form-item label="账号" prop="username">
            <el-input
              v-model.trim="form.username"
              placeholder="请输入账号"
              :prefix-icon="User"
              clearable
              autocomplete="username"
            />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
              autocomplete="current-password"
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <div class="login-options">
            <el-checkbox v-model="remember">记住账号</el-checkbox>
            <span class="muted">忘记密码请联系教务管理员重置</span>
          </div>

          <el-alert
            v-if="errorMessage"
            :title="errorMessage"
            type="error"
            show-icon
            :closable="false"
            class="login-error"
          />

          <el-button type="primary" class="login-btn" :loading="loading" native-type="submit">
            登 录
          </el-button>
        </el-form>

        <div class="login-foot muted">学生初始密码为 123456，首次登录后可在个人中心修改</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { login } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const formRef = ref()
const loading = ref(false)
const remember = ref(true)
const errorMessage = ref('')

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

onMounted(() => {
  const last = localStorage.getItem('gms_last_username')
  if (last) {
    form.username = last
    remember.value = true
  }
})

async function handleLogin() {
  if (loading.value) return
  errorMessage.value = ''
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    const data = await login({ username: form.username, password: form.password })
    store.setLogin(data)
    if (remember.value) {
      localStorage.setItem('gms_last_username', form.username)
    } else {
      localStorage.removeItem('gms_last_username')
    }
    ElMessage.success(`欢迎回来，${data.realName || data.username}`)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
    // 只允许跳转到站内路径，避免开放重定向
    const target = redirect && redirect.startsWith('/') && !redirect.startsWith('//') ? redirect : '/dashboard'
    router.replace(target)
  } catch (e) {
    errorMessage.value = e.message || '登录失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: radial-gradient(circle at 15% 20%, #2b55c9 0%, #10214a 45%, #0a1533 100%);
}

.login-panel {
  width: 100%;
  max-width: 1000px;
  display: flex;
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 24px 60px rgba(4, 12, 36, 0.45);
}

.login-intro {
  flex: 1.15;
  padding: 48px 44px;
  color: #fff;
  background: linear-gradient(160deg, rgba(47, 107, 255, 0.92), rgba(16, 33, 74, 0.96));
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.intro-badge {
  align-self: flex-start;
  padding: 4px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.16);
  font-size: 12px;
  letter-spacing: 2px;
  margin-bottom: 18px;
}

.login-intro h1 {
  margin: 0 0 14px;
  font-size: 30px;
  letter-spacing: 1px;
}

.intro-desc {
  margin: 0 0 22px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.82);
}

.intro-points {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
  color: rgba(255, 255, 255, 0.9);
}

.intro-points li {
  display: flex;
  align-items: center;
  gap: 8px;
}

.login-card {
  flex: 1;
  background: #fff;
  padding: 44px 40px;
}

.login-card h2 {
  margin: 0 0 6px;
  font-size: 22px;
}

.login-sub {
  margin: 0 0 24px;
  color: #8a9099;
}

.login-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  gap: 8px;
  flex-wrap: wrap;
}

.login-error {
  margin-bottom: 14px;
}

.login-btn {
  width: 100%;
  letter-spacing: 4px;
}

.login-foot {
  margin-top: 18px;
  text-align: center;
}

@media (max-width: 820px) {
  .login-intro {
    display: none;
  }

  .login-panel {
    max-width: 420px;
  }

  .login-card {
    padding: 32px 24px;
  }
}
</style>