<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">学院管理</h2>
      <el-button type="primary" @click="openEdit()">新增学院</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="collegeId" label="ID" width="70" />
        <el-table-column prop="collegeCode" label="学院代码" width="140" />
        <el-table-column prop="collegeName" label="学院名称" min-width="200" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="visible" :title="form.collegeId ? '编辑学院' : '新增学院'" width="440px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="学院代码"><el-input v-model.trim="form.collegeCode" maxlength="10" /></el-form-item>
        <el-form-item label="学院名称"><el-input v-model.trim="form.collegeName" maxlength="30" /></el-form-item>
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
import { getColleges, createCollege, updateCollege, deleteCollege } from '@/api/base'

const list = ref([])
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = reactive({ collegeId: null, collegeCode: '', collegeName: '' })

async function load() {
  loading.value = true
  try { list.value = await getColleges() } finally { loading.value = false }
}
function openEdit(row) {
  Object.assign(form, row ? { collegeId: row.collegeId, collegeCode: row.collegeCode, collegeName: row.collegeName } : { collegeId: null, collegeCode: '', collegeName: '' })
  visible.value = true
}
async function save() {
  if (!form.collegeCode || !form.collegeName) return ElMessage.warning('请填写完整')
  saving.value = true
  try {
    if (form.collegeId) await updateCollege(form.collegeId, form)
    else await createCollege(form)
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally { saving.value = false }
}
async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除学院“${row.collegeName}”吗？`, '提示', { type: 'warning' })
    await deleteCollege(row.collegeId)
    ElMessage.success('删除成功')
    load()
  } catch (e) { /* 取消 */ }
}
onMounted(load)
</script>
