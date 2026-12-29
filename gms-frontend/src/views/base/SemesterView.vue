<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">学期管理</h2>
      <el-button type="primary" @click="openEdit()">新增学期</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="semesterCode" label="学期编号" width="140" />
        <el-table-column prop="semesterName" label="学期名称" min-width="200" />
        <el-table-column prop="startDate" label="开始日期" width="120">
          <template #default="{ row }">{{ formatDate(row.startDate) }}</template>
        </el-table-column>
        <el-table-column prop="endDate" label="结束日期" width="120">
          <template #default="{ row }">{{ formatDate(row.endDate) }}</template>
        </el-table-column>
        <el-table-column label="当前学期" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isCurrent === 1" type="success" size="small">当前</el-tag>
            <el-button v-else link type="primary" @click="setCurrent(row)">设为当前</el-button>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="visible" :title="form.semesterId ? '编辑学期' : '新增学期'" width="460px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="学期编号"><el-input v-model.trim="form.semesterCode" placeholder="如 2026-2027-1" /></el-form-item>
        <el-form-item label="学期名称"><el-input v-model.trim="form.semesterName" /></el-form-item>
        <el-form-item label="开始日期"><el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
        <el-form-item label="结束日期"><el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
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
import { ElMessage } from 'element-plus'
import { getSemesters, createSemester, updateSemester, setCurrentSemester } from '@/api/base'
import { formatDate } from '@/utils/format'

const list = ref([])
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = reactive({ semesterId: null, semesterCode: '', semesterName: '', startDate: '', endDate: '' })

async function load() {
  loading.value = true
  try { list.value = await getSemesters() } finally { loading.value = false }
}
function openEdit(row) {
  Object.assign(form, row ? { semesterId: row.semesterId, semesterCode: row.semesterCode, semesterName: row.semesterName, startDate: formatDate(row.startDate), endDate: formatDate(row.endDate) }
    : { semesterId: null, semesterCode: '', semesterName: '', startDate: '', endDate: '' })
  visible.value = true
}
async function save() {
  if (!form.semesterCode || !form.semesterName || !form.startDate || !form.endDate) return ElMessage.warning('请填写完整')
  saving.value = true
  try {
    if (form.semesterId) await updateSemester(form.semesterId, { ...form, isCurrent: undefined })
    else await createSemester({ ...form, isCurrent: 0 })
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally { saving.value = false }
}
async function setCurrent(row) {
  await setCurrentSemester(row.semesterId)
  ElMessage.success(`已将“${row.semesterName}”设为当前学期`)
  load()
}
onMounted(load)
</script>
