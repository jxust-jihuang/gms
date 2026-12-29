<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">教师管理</h2>
      <el-button type="primary" @click="openEdit()">新增教师</el-button>
    </div>
    <div class="filter-bar">
      <el-select v-model="collegeId" placeholder="全部学院" clearable @change="reload">
        <el-option v-for="c in colleges" :key="c.collegeId" :label="c.collegeName" :value="c.collegeId" />
      </el-select>
      <el-input v-model.trim="keyword" placeholder="工号 / 姓名" clearable @keyup.enter="reload" @clear="reload" />
      <el-button type="primary" @click="reload">查询</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="teacherNo" label="工号" width="110" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="collegeName" label="所属学院" min-width="160" />
        <el-table-column prop="title" label="职称" width="100" />
        <el-table-column prop="phone" label="手机" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="170" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="size" v-model:current-page="page" @current-change="load" />
      </div>
    </el-card>

    <el-dialog v-model="visible" :title="form.teacherId ? '编辑教师' : '新增教师'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="工号"><el-input v-model.trim="form.teacherNo" maxlength="20" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model.trim="form.realName" maxlength="20" /></el-form-item>
        <el-form-item label="所属学院">
          <el-select v-model="form.collegeId" style="width: 100%">
            <el-option v-for="c in colleges" :key="c.collegeId" :label="c.collegeName" :value="c.collegeId" />
          </el-select>
        </el-form-item>
        <el-form-item label="职称">
          <el-select v-model="form.title" style="width: 100%">
            <el-option v-for="t in titles" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机"><el-input v-model.trim="form.phone" maxlength="11" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model.trim="form.email" /></el-form-item>
      </el-form>
      <div class="muted" v-if="!form.teacherId">保存后自动创建登录账号（账号为工号，初始密码 123456）</div>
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
import { getColleges, getTeachers, createTeacher, updateTeacher, deleteTeacher } from '@/api/base'

const titles = ['助教', '讲师', '副教授', '教授']
const colleges = ref([])
const collegeId = ref(null)
const keyword = ref('')
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = reactive({ teacherId: null, teacherNo: '', realName: '', collegeId: null, title: '讲师', phone: '', email: '' })

async function load() {
  loading.value = true
  try {
    const res = await getTeachers({ collegeId: collegeId.value || undefined, keyword: keyword.value || undefined, page: page.value, size })
    list.value = res.records
    total.value = res.total
  } finally { loading.value = false }
}
function reload() { page.value = 1; load() }
function openEdit(row) {
  Object.assign(form, row ? { teacherId: row.teacherId, teacherNo: row.teacherNo, realName: row.realName, collegeId: row.collegeId, title: row.title, phone: row.phone, email: row.email }
    : { teacherId: null, teacherNo: '', realName: '', collegeId: null, title: '讲师', phone: '', email: '' })
  visible.value = true
}
async function save() {
  if (!form.teacherNo || !form.realName || !form.collegeId) return ElMessage.warning('请填写完整')
  saving.value = true
  try {
    if (form.teacherId) await updateTeacher(form.teacherId, form)
    else await createTeacher(form)
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally { saving.value = false }
}
async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除教师“${row.realName}”吗？`, '提示', { type: 'warning' })
    await deleteTeacher(row.teacherId)
    ElMessage.success('删除成功')
    load()
  } catch (e) { /* 取消 */ }
}
onMounted(async () => {
  colleges.value = await getColleges()
  load()
})
</script>
