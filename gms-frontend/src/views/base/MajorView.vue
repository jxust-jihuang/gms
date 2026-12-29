<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">专业管理</h2>
      <el-button type="primary" @click="openEdit()">新增专业</el-button>
    </div>
    <div class="filter-bar">
      <el-select v-model="collegeId" placeholder="全部学院" clearable @change="load">
        <el-option v-for="c in colleges" :key="c.collegeId" :label="c.collegeName" :value="c.collegeId" />
      </el-select>
    </div>
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="majorCode" label="专业代码" width="120" />
        <el-table-column prop="majorName" label="专业名称" min-width="180" />
        <el-table-column prop="collegeName" label="所属学院" min-width="160" />
        <el-table-column prop="duration" label="学制(年)" width="90" align="center" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="visible" :title="form.majorId ? '编辑专业' : '新增专业'" width="460px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="所属学院">
          <el-select v-model="form.collegeId" style="width: 100%">
            <el-option v-for="c in colleges" :key="c.collegeId" :label="c.collegeName" :value="c.collegeId" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业代码"><el-input v-model.trim="form.majorCode" maxlength="10" /></el-form-item>
        <el-form-item label="专业名称"><el-input v-model.trim="form.majorName" maxlength="40" /></el-form-item>
        <el-form-item label="学制(年)"><el-input-number v-model="form.duration" :min="2" :max="8" /></el-form-item>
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
import { getColleges, getMajors, createMajor, updateMajor, deleteMajor } from '@/api/base'

const colleges = ref([])
const collegeId = ref(null)
const list = ref([])
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = reactive({ majorId: null, collegeId: null, majorCode: '', majorName: '', duration: 4 })

async function load() {
  loading.value = true
  try { list.value = await getMajors({ collegeId: collegeId.value || undefined }) } finally { loading.value = false }
}
function openEdit(row) {
  Object.assign(form, row ? { ...row } : { majorId: null, collegeId: collegeId.value || null, majorCode: '', majorName: '', duration: 4 })
  visible.value = true
}
async function save() {
  if (!form.collegeId || !form.majorCode || !form.majorName) return ElMessage.warning('请填写完整')
  saving.value = true
  try {
    if (form.majorId) await updateMajor(form.majorId, form)
    else await createMajor(form)
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally { saving.value = false }
}
async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除专业“${row.majorName}”吗？`, '提示', { type: 'warning' })
    await deleteMajor(row.majorId)
    ElMessage.success('删除成功')
    load()
  } catch (e) { /* 取消 */ }
}
onMounted(async () => {
  colleges.value = await getColleges()
  load()
})
</script>
