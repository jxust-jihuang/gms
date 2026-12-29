<template>
  <div class="page">
    <h2 class="page-title" style="margin-bottom: 12px">个人中心</h2>
    <el-row :gutter="12">
      <el-col :xs="24" :md="10">
        <el-card shadow="never" class="profile-card">
          <div class="avatar-box">
            <el-avatar :size="72" class="avatar">{{ initial }}</el-avatar>
            <div class="avatar-name">{{ store.realName || store.username }}</div>
            <el-tag size="small" round>{{ store.roleLabel }}</el-tag>
          </div>
          <div class="info-list">
            <div class="info-item"><span>登录账号</span><b>{{ store.username }}</b></div>
            <div class="info-item"><span>姓名</span><b>{{ store.realName }}</b></div>
            <div class="info-item"><span>角色</span><b>{{ store.roleLabel }}</b></div>
            <div class="info-item"><span>用户编号</span><b>{{ store.userId }}</b></div>
          </div>
          <div class="muted">如需修改姓名、手机等档案信息，请联系教务管理员。</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="14">
        <el-card shadow="never">
          <template #header><span style="font-weight: 600">修改登录密码</span></template>
          <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" style="max-width: 420px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="form.oldPassword" type="password" show-password autocomplete="current-password" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="form.newPassword" type="password" show-password autocomplete="new-password" placeholder="6～20 位" />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirm">
              <el-input v-model="form.confirm" type="password" show-password autocomplete="new-password" @keyup.enter="submit" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="submit">保存并重新登录</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { changePassword } from '@/api/auth'
import { initialOf } from '@/utils/format'

const store = useUserStore()
const router = useRouter()
const formRef = ref()
const saving = ref(false)
const initial = computed(() => initialOf(store.realName || store.username))
const form = reactive({ oldPassword: '', newPassword: '', confirm: '' })

const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '新密码长度须为 6～20 位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: (rule, value, cb) => (value === form.newPassword ? cb() : cb(new Error('两次输入的新密码不一致'))), trigger: 'blur' }
  ]
}

async function submit() {
  try { await formRef.value.validate() } catch (e) { return }
  saving.value = true
  try {
    await changePassword({ oldPassword: form.oldPassword, newPassword: form.newPassword })
    ElMessage.success('密码修改成功，请使用新密码重新登录')
    await store.logout()
    router.replace('/login')
  } catch (e) {
    /* 拦截器已提示 */
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.profile-card { border-radius: 10px; border: 1px solid #edf0f5; margin-bottom: 12px; }
.avatar-box { display: flex; flex-direction: column; align-items: center; gap: 8px; padding: 8px 0 16px; }
.avatar { background: linear-gradient(135deg, #4f8bff, #2f6bff); font-size: 28px; font-weight: 700; color: #fff; }
.avatar-name { font-size: 18px; font-weight: 600; }
.info-list { border-top: 1px solid #edf0f5; padding-top: 8px; margin-bottom: 10px; }
.info-item { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px dashed #edf0f5; color: #6b7280; }
.info-item:last-child { border-bottom: none; }
.info-item b { color: #1f2329; }
</style>
