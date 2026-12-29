<template>
  <div class="page">
    <div class="page-head">
      <h2 class="page-title">学生管理</h2>
      <div>
        <el-button @click="importVisible = true">Excel 导入</el-button>
        <el-button type="primary" @click="openEdit()">新增学生</el-button>
      </div>
    </div>
    <div class="filter-bar">
      <el-select v-model="classId" placeholder="全部班级" clearable filterable @change="reload">
        <el-option v-for="c in classes" :key="c.classId" :label="c.className" :value="c.classId" />
      </el-select>
      <el-input v-model.trim="keyword" placeholder="学号 / 姓名" clearable @keyup.enter="reload" @clear="reload" />
      <el-button type="primary" @click="reload">查询</el-button>
    </div>
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" size="small">
        <el-table-column prop="studentNo" label="学号" width="115" />
        <el-table-column prop="realName" label="姓名" width="90" />
        <el-table-column prop="gender" label="性别" width="56" align="center" />
        <el-table-column prop="className" label="班级" min-width="180" show-overflow-tooltip />
        <el-table-column prop="majorName" label="专业" min-width="150" show-overflow-tooltip />
        <el-table-column prop="enrollmentYear" label="入学年份" width="84" align="center" />
        <el-table-column prop="phone" label="手机" width="120" />
        <el-table-column label="学籍" width="76" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '在读' : '休学' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total" :page-sizes="[10, 20, 50]" v-model:page-size="size" v-model:current-page="page" @current-change="load" @size-change="reload" />
      </div>
    </el-card>

    <!-- 新增/编辑 -->
    <el-dialog v-model="visible" :title="form.studentId ? '编辑学生' : '新增学生'" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="学号"><el-input v-model.trim="form.studentNo" :disabled="!!form.studentId" maxlength="10" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model.trim="form.realName" maxlength="20" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender"><el-radio value="男">男</el-radio><el-radio value="女">女</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="form.classId" filterable style="width: 100%">
            <el-option v-for="c in classes" :key="c.classId" :label="c.className" :value="c.classId" />
          </el-select>
        </el-form-item>
        <el-form-item label="入学年份"><el-input-number v-model="form.enrollmentYear" :min="2020" :max="2030" /></el-form-item>
        <el-form-item label="出生日期"><el-date-picker v-model="form.birthDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
        <el-form-item label="手机"><el-input v-model.trim="form.phone" maxlength="11" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model.trim="form.email" /></el-form-item>
        <el-form-item label="学籍">
          <el-radio-group v-model="form.status"><el-radio :value="1">在读</el-radio><el-radio :value="2">休学</el-radio></el-radio-group>
        </el-form-item>
      </el-form>
      <div class="muted" v-if="!form.studentId">保存后自动创建登录账号（账号为学号，初始密码 123456）</div>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <!-- 导入 -->
    <el-dialog v-model="importVisible" title="Excel 批量导入学生" width="480px">
      <el-alert type="info" :closable="false" show-icon title="Excel 第一行须为表头，列依次为：学号、姓名、性别、班级代码、入学年份" />
      <p class="muted">任一行出错将整批回滚，并返回出错行号与原因。</p>
      <el-upload drag :auto-upload="false" :limit="1" accept=".xlsx,.xls" :on-change="onFileChange" :file-list="fileList">
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">将 Excel 文件拖到此处，或<em>点击选择</em></div>
      </el-upload>
      <template #footer>
        <el-button @click="importVisible = false">取消</el-button>
        <el-button type="primary" :loading="importing" :disabled="!importFile" @click="doImport">开始导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getClasses, getStudents, createStudent, updateStudent, deleteStudent, importStudents } from '@/api/base'

const classes = ref([])
const classId = ref(null)
const keyword = ref('')
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const form = reactive({ studentId: null, studentNo: '', realName: '', gender: '男', classId: null, enrollmentYear: 2024, birthDate: null, phone: '', email: '', status: 1 })

const importVisible = ref(false)
const importing = ref(false)
const importFile = ref(null)
const fileList = ref([])

async function load() {
  loading.value = true
  try {
    const res = await getStudents({ classId: classId.value || undefined, keyword: keyword.value || undefined, page: page.value, size: size.value })
    list.value = res.records
    total.value = res.total
  } finally { loading.value = false }
}
function reload() { page.value = 1; load() }
function openEdit(row) {
  Object.assign(form, row ? { studentId: row.studentId, studentNo: row.studentNo, realName: row.realName, gender: row.gender || '男', classId: row.classId, enrollmentYear: row.enrollmentYear, birthDate: row.birthDate || null, phone: row.phone || '', email: row.email || '', status: row.status ?? 1 }
    : { studentId: null, studentNo: '', realName: '', gender: '男', classId: classId.value || null, enrollmentYear: 2024, birthDate: null, phone: '', email: '', status: 1 })
  visible.value = true
}
async function save() {
  if (!form.studentNo || !form.realName || !form.classId) return ElMessage.warning('请填写学号、姓名和班级')
  if (!/^\d{10}$/.test(form.studentNo)) return ElMessage.warning('学号须为 10 位数字')
  saving.value = true
  try {
    if (form.studentId) await updateStudent(form.studentId, form)
    else await createStudent(form)
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } finally { saving.value = false }
}
async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除学生“${row.realName}（${row.studentNo}）”吗？`, '提示', { type: 'warning' })
    await deleteStudent(row.studentId)
    ElMessage.success('删除成功')
    load()
  } catch (e) { /* 取消 */ }
}
function onFileChange(file) {
  importFile.value = file.raw
  fileList.value = [file]
}
async function doImport() {
  importing.value = true
  try {
    const msg = await importStudents(importFile.value)
    ElMessage.success(msg || '导入成功')
    importVisible.value = false
    importFile.value = null
    fileList.value = []
    reload()
  } finally { importing.value = false }
}
onMounted(async () => {
  classes.value = await getClasses()
  load()
})
</script>
