<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">用户管理</h2>
      <el-button type="primary" @click="openEdit()">新增用户</el-button>
    </div>
    <div class="filter-bar">
      <el-input v-model.trim="keyword" placeholder="账号 / 姓名" clearable @keyup.enter="reload" @clear="reload" />
      <el-select v-model="role" placeholder="全部角色" clearable @change="reload">
        <el-option label="教务管理员" value="ADMIN" />
        <el-option label="教师" value="TEACHER" />
        <el-option label="学生" value="STUDENT" />
      </el-select>
      <el-button type="primary" @click="reload">查询</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" size="small">
        <el-table-column prop="userId" label="ID" width="64" />
        <el-table-column prop="username" label="账号" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }"><el-tag size="small" :type="ROLE_TAG_TYPES[row.role]">{{ roleLabel(row.role) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="phone" label="手机" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="160" show-overflow-tooltip />
        <el-table-column label="最近登录" width="140">
          <template #default="{ row }">{{ formatDate(row.lastLoginAt, true) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 1" :disabled="row.userId === store.userId" @change="(v) => toggleStatus(row, v)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="resetPwd(row)">重置密码</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="size" v-model:current-page="page" @current-change="load" />
      </div>
    </el-card>

    <el-dialog v-model="visible" :title="form.userId ? '编辑用户' : '新增用户'" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="账号"><el-input v-model.trim="form.username" :disabled="!!form.userId" maxlength="20" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model.trim="form.realName" maxlength="20" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" :disabled="!!form.userId" style="width: 100%">
            <el-option label="教务管理员" value="ADMIN" />
            <el-option label="教师" value="TEACHER" />
            <el-option label="学生" value="STUDENT" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!form.userId" label="初始密码">
          <el-input v-model="form.password" placeholder="默认 123456" show-password />
        </el-form-item>
        <el-form-item label="手机"><el-input v-model.trim="form.phone" maxlength="11" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model.trim="form.email" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getUsers, createUser, updateUser, changeUserStatus, resetUserPassword } from '@/api/user'
import { ROLE_TAG_TYPES, roleLabel, formatDate } from '@/utils/format'

const store = useUserStore()
const keyword = ref('')
const role = ref('')
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = reactive({ userId: null, username: '', realName: '', role: 'STUDENT', phone: '', email: '', password: '' })

async function load() {
  loading.value = true
  try {
    const res = await getUsers({ keyword: keyword.value || undefined, role: role.value || undefined, page: page.value, size })
    list.value = res.records
    total.value = res.total
  } finally { loading.value = false }
}
function reload() { page.value = 1; load() }
function openEdit(row) {
  Object.assign(form, row ? { userId: row.userId, username: row.username, realName: row.realName, role: row.role, phone: row.phone || '', email: row.email || '', password: '' }
    : { userId: null, username: '', realName: '', role: 'STUDENT', phone: '', email: '', password: '' })
  visible.value = true
}
async function save() {
  if (!form.username || !form.realName) return ElMessage.warning('请填写账号和姓名')
  saving.value = true
  try {
    if (form.userId) await updateUser(form.userId, { ...form, status: undefined })
    else await createUser(form)
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally { saving.value = false }
}
async function toggleStatus(row, val) {
  try {
    await changeUserStatus(row.userId, val ? 1 : 0)
    row.status = val ? 1 : 0
    ElMessage.success(val ? '账号已启用' : '账号已停用')
  } catch (e) { /* 拦截器已提示 */ }
}
async function resetPwd(row) {
  try {
    await ElMessageBox.confirm(`确定将“${row.username}”的密码重置为初始密码吗？`, '重置密码', { type: 'warning' })
    await resetUserPassword(row.userId)
    ElMessage.success('密码已重置为初始密码 123456')
  } catch (e) { /* 取消 */ }
}
onMounted(load)
</script>
