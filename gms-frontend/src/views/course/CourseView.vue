<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">课程管理</h2>
      <el-button type="primary" @click="openEdit()">新增课程</el-button>
    </div>
    <div class="filter-bar">
      <el-input v-model.trim="keyword" placeholder="课程编号 / 名称" clearable @keyup.enter="reload" @clear="reload" />
      <el-select v-model="courseType" placeholder="全部性质" clearable @change="reload">
        <el-option v-for="t in COURSE_TYPES" :key="t" :label="t" :value="t" />
      </el-select>
      <el-button type="primary" @click="reload">查询</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading">
        <el-table-column prop="courseCode" label="课程编号" width="110" />
        <el-table-column prop="courseName" label="课程名称" min-width="170" />
        <el-table-column prop="courseType" label="性质" width="80" align="center">
          <template #default="{ row }"><el-tag size="small" :type="row.courseType === '必修' ? 'danger' : row.courseType === '选修' ? 'warning' : 'info'">{{ row.courseType }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="credit" label="学分" width="70" align="center" />
        <el-table-column prop="hours" label="学时" width="70" align="center" />
        <el-table-column prop="collegeName" label="开课学院" min-width="150" />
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

    <el-dialog v-model="visible" :title="form.courseId ? '编辑课程' : '新增课程'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="课程编号"><el-input v-model.trim="form.courseCode" maxlength="12" /></el-form-item>
        <el-form-item label="课程名称"><el-input v-model.trim="form.courseName" maxlength="40" /></el-form-item>
        <el-form-item label="课程性质">
          <el-select v-model="form.courseType" style="width: 100%">
            <el-option v-for="t in COURSE_TYPES" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="学分"><el-input-number v-model="form.credit" :min="0.5" :max="10" :step="0.5" :precision="1" /></el-form-item>
        <el-form-item label="学时"><el-input-number v-model="form.hours" :min="8" :max="200" :step="8" /></el-form-item>
        <el-form-item label="开课学院">
          <el-select v-model="form.collegeId" style="width: 100%">
            <el-option v-for="c in colleges" :key="c.collegeId" :label="c.collegeName" :value="c.collegeId" />
          </el-select>
        </el-form-item>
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
import { getCourses, createCourse, updateCourse, deleteCourse, getColleges } from '@/api/base'
import { COURSE_TYPES } from '@/utils/format'

const colleges = ref([])
const keyword = ref('')
const courseType = ref('')
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = reactive({ courseId: null, courseCode: '', courseName: '', courseType: '必修', credit: 2, hours: 32, collegeId: null })

async function load() {
  loading.value = true
  try {
    const res = await getCourses({ keyword: keyword.value || undefined, courseType: courseType.value || undefined, page: page.value, size })
    list.value = res.records
    total.value = res.total
  } finally { loading.value = false }
}
function reload() { page.value = 1; load() }
function openEdit(row) {
  Object.assign(form, row ? { courseId: row.courseId, courseCode: row.courseCode, courseName: row.courseName, courseType: row.courseType, credit: Number(row.credit), hours: row.hours, collegeId: row.collegeId }
    : { courseId: null, courseCode: '', courseName: '', courseType: '必修', credit: 2, hours: 32, collegeId: null })
  visible.value = true
}
async function save() {
  if (!form.courseCode || !form.courseName || !form.collegeId) return ElMessage.warning('请填写完整')
  saving.value = true
  try {
    if (form.courseId) await updateCourse(form.courseId, { ...form, status: 1 })
    else await createCourse({ ...form, status: 1 })
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally { saving.value = false }
}
async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除课程“${row.courseName}”吗？`, '提示', { type: 'warning' })
    await deleteCourse(row.courseId)
    ElMessage.success('删除成功')
    load()
  } catch (e) { /* 取消 */ }
}
onMounted(async () => {
  colleges.value = await getColleges()
  load()
})
</script>
