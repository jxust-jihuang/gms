<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">班级管理</h2>
      <el-button type="primary" @click="openEdit()">新增班级</el-button>
    </div>
    <div class="filter-bar">
      <el-select v-model="majorId" placeholder="全部专业" clearable @change="load">
        <el-option v-for="m in majors" :key="m.majorId" :label="m.majorName" :value="m.majorId" />
      </el-select>
      <el-select v-model="gradeYear" placeholder="全部年级" clearable @change="load">
        <el-option v-for="y in [2023, 2024, 2025, 2026]" :key="y" :label="y + ' 级'" :value="y" />
      </el-select>
    </div>
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="classCode" label="班级代码" width="120" />
        <el-table-column prop="className" label="班级名称" min-width="200" />
        <el-table-column prop="majorName" label="专业" min-width="150" />
        <el-table-column prop="collegeName" label="学院" min-width="150" />
        <el-table-column prop="gradeYear" label="年级" width="80" align="center" />
        <el-table-column prop="counselor" label="辅导员" width="100" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="visible" :title="form.classId ? '编辑班级' : '新增班级'" width="460px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="所属专业">
          <el-select v-model="form.majorId" style="width: 100%">
            <el-option v-for="m in majors" :key="m.majorId" :label="m.majorName" :value="m.majorId" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级代码"><el-input v-model.trim="form.classCode" maxlength="12" /></el-form-item>
        <el-form-item label="班级名称"><el-input v-model.trim="form.className" maxlength="40" /></el-form-item>
        <el-form-item label="年级"><el-input-number v-model="form.gradeYear" :min="2020" :max="2030" /></el-form-item>
        <el-form-item label="辅导员"><el-input v-model.trim="form.counselor" maxlength="20" /></el-form-item>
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
import { getMajors, getClasses, createClass, updateClass, deleteClass } from '@/api/base'

const majors = ref([])
const majorId = ref(null)
const gradeYear = ref(null)
const list = ref([])
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = reactive({ classId: null, majorId: null, classCode: '', className: '', gradeYear: 2024, counselor: '' })

async function load() {
  loading.value = true
  try {
    list.value = await getClasses({ majorId: majorId.value || undefined, gradeYear: gradeYear.value || undefined })
  } finally { loading.value = false }
}
function openEdit(row) {
  Object.assign(form, row ? { ...row } : { classId: null, majorId: majorId.value || null, classCode: '', className: '', gradeYear: 2024, counselor: '' })
  visible.value = true
}
async function save() {
  if (!form.majorId || !form.classCode || !form.className) return ElMessage.warning('请填写完整')
  saving.value = true
  try {
    if (form.classId) await updateClass(form.classId, form)
    else await createClass(form)
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally { saving.value = false }
}
async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除班级“${row.className}”吗？`, '提示', { type: 'warning' })
    await deleteClass(row.classId)
    ElMessage.success('删除成功')
    load()
  } catch (e) { /* 取消 */ }
}
onMounted(async () => {
  majors.value = await getMajors()
  load()
})
</script>
